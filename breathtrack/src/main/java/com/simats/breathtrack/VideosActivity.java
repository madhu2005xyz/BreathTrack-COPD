package com.simats.breathtrack;

import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import com.simats.breathtrack.R;

public class VideosActivity extends BaseActivity {

    private LinearLayout videosContainer;
    private ImageView ivBack;

    // ✅ Your PHP API endpoint
    private static final String VIDEO_API_URL = "http://14.139.187.229:8081/breathtrack/upload_video.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_videos);

        ivBack = findViewById(R.id.ivBack);
        videosContainer = findViewById(R.id.videosContainer);

        ivBack.setOnClickListener(v -> {
            Intent intent = new Intent(VideosActivity.this, AdviceActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        // Fetch videos
        new FetchVideosTask().execute();
    }

    private class FetchVideosTask extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL(VIDEO_API_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.connect();

                int responseCode = conn.getResponseCode();
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    return "ERROR_CODE:" + responseCode;
                }

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                reader.close();
                conn.disconnect();
                return sb.toString();

            } catch (Exception e) {
                return "EXCEPTION:" + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result == null || result.isEmpty()) {
                Toast.makeText(VideosActivity.this, "No response from server.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (result.startsWith("ERROR_CODE:") || result.startsWith("EXCEPTION:")) {
                Toast.makeText(VideosActivity.this, result, Toast.LENGTH_LONG).show();
                return;
            }

            try {
                JSONObject json = new JSONObject(result);
                if (!json.getString("status").equalsIgnoreCase("success")) {
                    Toast.makeText(VideosActivity.this, "No videos found.", Toast.LENGTH_SHORT).show();
                    return;
                }

                JSONArray videosArray = json.getJSONArray("videos");
                if (videosArray.length() == 0) {
                    TextView tv = new TextView(VideosActivity.this);
                    tv.setText("No videos available.");
                    tv.setTextSize(16);
                    videosContainer.addView(tv);
                    return;
                }

                for (int i = 0; i < videosArray.length(); i++) {
                    JSONObject video = videosArray.getJSONObject(i);
                    String title = video.optString("title", "Untitled");
                    String videoUrl = video.optString("video_url", "");
                    String videoType = video.optString("video_type", "external");

                    TextView tv = new TextView(VideosActivity.this);
                    tv.setText("• " + title + " (" + videoType + ")");
                    tv.setTextSize(16);
                    tv.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
                    tv.setPadding(8, 12, 8, 12);

                    tv.setOnClickListener(v -> {
                        try {
                            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl));
                            startActivity(intent);
                        } catch (Exception e) {
                            Toast.makeText(VideosActivity.this, "Cannot open video.", Toast.LENGTH_SHORT).show();
                        }
                    });

                    videosContainer.addView(tv);
                }

            } catch (Exception e) {
                Toast.makeText(VideosActivity.this, "Error parsing data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                e.printStackTrace();
            }
        }
    }
}
