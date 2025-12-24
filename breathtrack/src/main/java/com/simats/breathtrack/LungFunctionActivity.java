package com.simats.breathtrack;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import com.simats.breathtrack.R;


public class LungFunctionActivity extends BaseActivity {

    private TextView lungCounterText;
    private int lungFunction = 100; // default
    private int temperature;
    private int oxygenLevel;
    private String patientId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lung_function);

        lungCounterText = findViewById(R.id.lungCounterText);
        ImageButton btnIncrease = findViewById(R.id.btnIncreaseLung);
        ImageButton btnDecrease = findViewById(R.id.btnDecreaseLung);
        Button btnSubmit = findViewById(R.id.btnSubmitLung);

        // ✅ Get passed values
        temperature = getIntent().getIntExtra("temperature", 100);
        oxygenLevel = getIntent().getIntExtra("oxygen_level", 100);
        patientId = getIntent().getStringExtra("patient_id");

        // ✅ If patientId is missing, try SharedPreferences
        if (patientId == null || patientId.isEmpty()) {
            SharedPreferences prefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
            patientId = prefs.getString("patient_id", "");
        }

        // ✅ Pre-fill existing data from backend
        new FetchCheckupDataTask().execute(patientId);

        lungCounterText.setText(String.valueOf(lungFunction));

        // Increase and decrease lung function value
        btnIncrease.setOnClickListener(v -> {
            if (lungFunction < 999) {
                lungFunction++;
                lungCounterText.setText(String.valueOf(lungFunction));
            }
        });

        btnDecrease.setOnClickListener(v -> {
            if (lungFunction > 0) {
                lungFunction--;
                lungCounterText.setText(String.valueOf(lungFunction));
            }
        });

        // ✅ Submit button click — sends data to backend
        btnSubmit.setOnClickListener(v -> {
            if (patientId == null || patientId.isEmpty()) {
                Toast.makeText(this, "Missing Patient ID. Please log in again.", Toast.LENGTH_SHORT).show();
                return;
            }
            new SubmitCheckupTask(this, patientId, temperature, oxygenLevel, lungFunction).execute();
        });
    }

    // ✅ Fetch existing checkup data
    private class FetchCheckupDataTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            try {
                String pid = params[0];
                if (pid == null || pid.isEmpty()) return null;

                URL url = new URL("http://14.139.187.229:8081/breathtrack/get_checkup.php?patient_id=" + pid);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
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
                if (json.optBoolean("success")) {
                    JSONObject data = json.getJSONObject("data");
                    if (data.has("lung_function")) {
                        lungFunction = data.getInt("lung_function");
                        lungCounterText.setText(String.valueOf(lungFunction));
                    }
                }
            } catch (Exception e) {
                Toast.makeText(LungFunctionActivity.this, "Error loading data", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // ✅ Submit updated checkup data
    private static class SubmitCheckupTask extends AsyncTask<Void, Void, String> {
        private final String patientId;
        private final int temperature;
        private final int oxygen;
        private final int lungFunction;
        private final Context context;

        SubmitCheckupTask(Context ctx, String patientId, int temperature, int oxygen, int lungFunction) {
            this.context = ctx;
            this.patientId = patientId;
            this.temperature = temperature;
            this.oxygen = oxygen;
            this.lungFunction = lungFunction;
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL("http://14.139.187.229:8081/breathtrack/save_checkup.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setDoInput(true);
                conn.setDoOutput(true);

                // ✅ Prepare JSON payload
                JSONObject json = new JSONObject();
                json.put("patient_id", patientId);
                json.put("temperature", temperature);
                json.put("oxygen_level", oxygen);
                json.put("lung_function", lungFunction);

                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                writer.write(json.toString());
                writer.flush();
                writer.close();
                os.close();

                InputStream is = (conn.getResponseCode() < HttpURLConnection.HTTP_BAD_REQUEST)
                        ? conn.getInputStream()
                        : conn.getErrorStream();

                BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                StringBuilder result = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) result.append(line);
                reader.close();
                conn.disconnect();

                return result.toString();
            } catch (Exception e) {
                e.printStackTrace();
                return "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONObject response = new JSONObject(result);
                if (response.optBoolean("success", false)) {
                    Toast.makeText(context, "Checkup submitted successfully!", Toast.LENGTH_SHORT).show();
                    context.startActivity(new Intent(context, PatientDashboardActivity.class));
                } else {
                    Toast.makeText(context, "Error: " + response.optString("message", "Unknown error"), Toast.LENGTH_LONG).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(context, "Unexpected response from server", Toast.LENGTH_LONG).show();
            }
        }
    }
}
