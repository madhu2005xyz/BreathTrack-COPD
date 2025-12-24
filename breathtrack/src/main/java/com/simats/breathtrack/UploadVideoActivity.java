package com.simats.breathtrack;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import com.simats.breathtrack.R;

public class UploadVideoActivity extends BaseActivity {

    private EditText etVideoUrl;
    private Button btnSelectLocalVideo, btnUploadVideo;
    private Uri selectedVideoUri;

    private static final String uploadUrl = "http://14.139.187.229:8081/breathtrack/upload_video.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_video);

        etVideoUrl = findViewById(R.id.etVideoUrl);
        btnSelectLocalVideo = findViewById(R.id.btnSelectLocalVideo);
        btnUploadVideo = findViewById(R.id.btnUploadVideo);

        ImageView backArrow = findViewById(R.id.backArrow);

        // 🔙 Navigate back to MyVideosActivity
        backArrow.setOnClickListener(v -> {
            Intent intent = new Intent(UploadVideoActivity.this, MyVideosActivity.class);
            startActivity(intent);
            finish();
        });

        // 📂 Select local video
        btnSelectLocalVideo.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("video/*");
            startActivityForResult(intent, 101);
        });

        // ⬆️ Upload button logic
        btnUploadVideo.setOnClickListener(v -> {
            String urlText = etVideoUrl.getText().toString().trim();

            if (!urlText.isEmpty()) {

                // Validate YouTube URL
                if (!isValidYouTubeUrl(urlText)) {
                    Toast.makeText(this, "❌ Only YouTube video links are allowed!", Toast.LENGTH_SHORT).show();
                    return;
                }

                new UploadUrlTask().execute(urlText);

            } else if (selectedVideoUri != null) {
                new UploadLocalVideoTask().execute(selectedVideoUri);
            } else {
                Toast.makeText(this, "Please enter a URL or select a video.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ✔️ YouTube-only validation
    private boolean isValidYouTubeUrl(String url) {
        return url.matches("^(https?://)?(www\\.)?(youtube\\.com/watch\\?v=|youtu\\.be/)[\\w-]{11}.*$");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 101 && resultCode == Activity.RESULT_OK && data != null) {
            selectedVideoUri = data.getData();
            Toast.makeText(this, "Video selected: " + getFileName(selectedVideoUri), Toast.LENGTH_SHORT).show();
        }
    }

    private String getFileName(Uri uri) {
        String result = null;

        if ("content".equals(uri.getScheme())) {
            Cursor cursor = getContentResolver().query(uri, null, null, null, null);

            try {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME);
                    result = cursor.getString(nameIndex);
                }
            } finally {
                if (cursor != null) cursor.close();
            }
        }

        if (result == null) {
            result = uri.getLastPathSegment();
        }

        return result;
    }

    // ⬆️ Upload YouTube URL
    private class UploadUrlTask extends AsyncTask<String, Void, Boolean> {
        String serverResponse = "";

        @Override
        protected Boolean doInBackground(String... urls) {

            String videoUrl = urls[0];

            try {
                String encodedUrl = URLEncoder.encode(videoUrl, "UTF-8");
                URL url = new URL(uploadUrl);

                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setDoOutput(true);
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                String postData = "action=add_url&video_url=" + encodedUrl;

                OutputStreamWriter writer = new OutputStreamWriter(conn.getOutputStream());
                writer.write(postData);
                writer.flush();
                writer.close();

                int responseCode = conn.getResponseCode();

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();

                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();
                serverResponse = response.toString();
                conn.disconnect();

                return responseCode == 200 && serverResponse.contains("success");

            } catch (Exception e) {
                serverResponse = e.getMessage();
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            if (success) {
                Toast.makeText(UploadVideoActivity.this, "✅ Video URL uploaded successfully!", Toast.LENGTH_LONG).show();
                etVideoUrl.setText("");
            } else {
                Toast.makeText(UploadVideoActivity.this, "❌ Failed to upload URL.\n" + serverResponse, Toast.LENGTH_LONG).show();
            }
        }
    }

    // ⬆️ Upload Local Video File
    private class UploadLocalVideoTask extends AsyncTask<Uri, Void, Boolean> {

        String serverResponse = "";

        @Override
        protected Boolean doInBackground(Uri... uris) {

            Uri videoUri = uris[0];

            try {

                String boundary = "*****" + System.currentTimeMillis() + "*****";
                URL url = new URL(uploadUrl);

                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setDoOutput(true);
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);

                DataOutputStream request = new DataOutputStream(conn.getOutputStream());

                request.writeBytes("--" + boundary + "\r\n");
                request.writeBytes("Content-Disposition: form-data; name=\"action\"\r\n\r\nupload\r\n");

                request.writeBytes("--" + boundary + "\r\n");
                request.writeBytes("Content-Disposition: form-data; name=\"video\"; filename=\"" + getFileName(videoUri) + "\"\r\n");
                request.writeBytes("Content-Type: video/mp4\r\n\r\n");

                InputStream inputStream = getContentResolver().openInputStream(videoUri);
                byte[] buffer = new byte[4096];
                int bytesRead;

                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    request.write(buffer, 0, bytesRead);
                }

                inputStream.close();
                request.writeBytes("\r\n--" + boundary + "--\r\n");

                request.flush();
                request.close();

                int responseCode = conn.getResponseCode();

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();

                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();
                serverResponse = response.toString();

                conn.disconnect();
                return responseCode == 200 && serverResponse.contains("success");

            } catch (Exception e) {
                serverResponse = e.getMessage();
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            if (success) {
                Toast.makeText(UploadVideoActivity.this, "✅ Local video uploaded successfully!", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(UploadVideoActivity.this, "❌ Failed to upload local video.\n" + serverResponse, Toast.LENGTH_LONG).show();
            }
        }
    }
}
