package com.simats.breathtrack;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MyMedicationDiaryActivity extends BaseActivity {

    ImageView btnBack, imgPFTReport, imgABGReport;
    TextView tvPFTCondition, tvPFTRemarks, tvABGCondition, tvABGRemarks, tvMedications, tvMedRemarks;
    String patientId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_medication_diary);

        // Initialize Views
        btnBack = findViewById(R.id.btnBack);
        imgPFTReport = findViewById(R.id.imgPFTReport);
        imgABGReport = findViewById(R.id.imgABGReport);

        tvPFTCondition = findViewById(R.id.tvPFTCondition);
        tvPFTRemarks = findViewById(R.id.tvPFTRemarks);
        tvABGCondition = findViewById(R.id.tvABGCondition);
        tvABGRemarks = findViewById(R.id.tvABGRemarks);
        tvMedications = findViewById(R.id.tvMedications);
        tvMedRemarks = findViewById(R.id.tvMedRemarks);

        // Get patient_id
        SharedPreferences prefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        patientId = prefs.getString("patient_id", null);

        if (patientId == null) {
            Toast.makeText(this, "Patient ID not found!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Fetch all reports
        new FetchPFTTask().execute();   // ← NO IMAGE ANYMORE
        new FetchABGTask().execute();   // ← ABG IMAGE ONLY
        new FetchMedicationTask().execute();

        // Back button
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(MyMedicationDiaryActivity.this, AdviceActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private String fixUrl(String url) {
        return url;  // unchanged
    }

    // ---------------------------------------------------
    // Fetch PFT Report (NO IMAGE)
    // ---------------------------------------------------
    private class FetchPFTTask extends AsyncTask<Void, Void, String> {

        @Override
        protected String doInBackground(Void... voids) {
            return postData("http://14.139.187.229:8081/breathtrack/get_pft.php");
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                if (result == null) return;

                JSONObject json = new JSONObject(result);

                if (json.optString("status").equals("success")) {
                    JSONObject data = json.getJSONObject("data");

                    tvPFTCondition.setText(data.optString("condition", "N/A"));
                    tvPFTRemarks.setText(data.optString("comments", "N/A"));

                    // ❌ Remove & hide PFT image
                    imgPFTReport.setVisibility(View.GONE);

                } else {
                    tvPFTCondition.setText("No data");
                    tvPFTRemarks.setText("-");
                    imgPFTReport.setVisibility(View.GONE);
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // ---------------------------------------------------
    // Fetch ABG Report (IMAGE FETCH ENABLED)
    // ---------------------------------------------------
    private class FetchABGTask extends AsyncTask<Void, Void, String> {

        @Override
        protected String doInBackground(Void... voids) {
            return postData("http://14.139.187.229:8081/breathtrack/get_abg.php");
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                if (result == null) return;

                JSONObject json = new JSONObject(result);

                if (json.optString("status").equals("success")) {

                    JSONObject data = json.getJSONObject("data");

                    tvABGCondition.setText(data.optString("condition", "N/A"));
                    tvABGRemarks.setText(data.optString("comments", "N/A"));

                    String imageUrl = fixUrl(data.optString("image_url", ""));

                    // ✔ Load image only for ABG
                    if (!imageUrl.isEmpty()) {
                        imgABGReport.setVisibility(View.VISIBLE);
                        new ImageLoaderTask(imgABGReport).execute(imageUrl);
                    }

                } else {
                    tvABGCondition.setText("No data");
                    tvABGRemarks.setText("-");
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // ---------------------------------------------------
    // Fetch Medication Diary
    // ---------------------------------------------------
    private class FetchMedicationTask extends AsyncTask<Void, Void, String> {

        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL("http://14.139.187.229:8081/breathtrack/get_medication_diary.php?patient_id=" + patientId);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null)
                    sb.append(line);

                reader.close();
                conn.disconnect();
                return sb.toString();

            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result == null) return;

            try {
                JSONObject json = new JSONObject(result);

                if (json.optString("status").equals("success")) {

                    JSONArray meds = json.getJSONArray("medicines");
                    StringBuilder medList = new StringBuilder();

                    for (int i = 0; i < meds.length(); i++) {
                        medList.append("• ").append(meds.getString(i)).append("\n");
                    }

                    tvMedications.setText(medList.toString().trim());
                    tvMedRemarks.setText(json.optString("remarks", "N/A"));

                } else {
                    tvMedications.setText("No medicines found");
                    tvMedRemarks.setText("-");
                }

            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    // ---------------------------------------------------
    // Common POST for PFT & ABG
    // ---------------------------------------------------
    private String postData(String urlStr) {
        try {
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            JSONObject json = new JSONObject();
            json.put("patient_id", patientId);

            OutputStream os = conn.getOutputStream();
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));

            writer.write(json.toString());
            writer.flush();
            writer.close();
            os.close();

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null)
                sb.append(line);

            reader.close();
            conn.disconnect();
            return sb.toString();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // ---------------------------------------------------
    // Image Loader Task
    // ---------------------------------------------------
    private static class ImageLoaderTask extends AsyncTask<String, Void, Bitmap> {

        private final ImageView imageView;

        ImageLoaderTask(ImageView imageView) {
            this.imageView = imageView;
        }

        @Override
        protected Bitmap doInBackground(String... urls) {
            String url = urls[0];
            try {
                InputStream in = new URL(url).openStream();
                return BitmapFactory.decodeStream(in);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(Bitmap result) {
            if (result != null) {
                imageView.setImageBitmap(result);
            }
        }
    }
}
