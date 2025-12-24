package com.simats.breathtrack;

import android.app.ProgressDialog;
import android.content.SharedPreferences;  // ✅ ADD THIS
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import com.simats.breathtrack.R;


public class MyCOPDActivity extends BaseActivity {

    private ImageView btnBack;
    private TextView tvName, tvAge, tvGender, tvHeight, tvWeight, tvDiagnosis, tvOccupation, tvAnalysis;

    private static final String GET_MYCOPD_URL = "http://14.139.187.229:8081/breathtrack/get_my_copd.php";

    // Patient details
    private String patientId;
    private String password;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_copd);

        btnBack = findViewById(R.id.btnBack);
        tvName = findViewById(R.id.tvName);
        tvAge = findViewById(R.id.tvAge);
        tvGender = findViewById(R.id.tvGender);
        tvHeight = findViewById(R.id.tvHeight);
        tvWeight = findViewById(R.id.tvWeight);
        tvDiagnosis = findViewById(R.id.tvDiagnosis);
        tvOccupation = findViewById(R.id.tvOccupation);
        tvAnalysis = findViewById(R.id.tvAnalysis);

        btnBack.setOnClickListener(v -> finish());

        // ✅ Fetch from correct SharedPreferences file
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        patientId = prefs.getString("patient_id", "");
        password = prefs.getString("password", "");

        if (patientId.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Fetch data from backend
        new FetchMyCOPDTask().execute();
    }

    private class FetchMyCOPDTask extends AsyncTask<Void, Void, String> {
        private ProgressDialog progressDialog;

        @Override
        protected void onPreExecute() {
            progressDialog = new ProgressDialog(MyCOPDActivity.this);
            progressDialog.setMessage("Loading My COPD details...");
            progressDialog.setCancelable(false);
            progressDialog.show();
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                // Send patient_id and password to backend
                JSONObject jsonParam = new JSONObject();
                jsonParam.put("patient_id", patientId);
                jsonParam.put("password", password);

                URL url = new URL(GET_MYCOPD_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setDoOutput(true);

                OutputStream os = conn.getOutputStream();
                OutputStreamWriter writer = new OutputStreamWriter(os, "UTF-8");
                writer.write(jsonParam.toString());
                writer.flush();
                writer.close();
                os.close();

                Scanner s = new Scanner(conn.getInputStream()).useDelimiter("\\A");
                String response = s.hasNext() ? s.next() : "";
                s.close();
                conn.disconnect();

                return response;

            } catch (Exception e) {
                e.printStackTrace();
                return "{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            progressDialog.dismiss();
            try {
                JSONObject response = new JSONObject(result);
                if (response.getString("status").equals("success")) {
                    JSONObject data = response.getJSONObject("data");

                    tvName.setText("Name: " + data.optString("name", "N/A"));
                    tvAge.setText("Age: " + data.optInt("age", 0) + " yrs");
                    tvGender.setText("Gender: " + data.optString("gender", "N/A"));
                    tvHeight.setText("Height: " + data.optInt("height", 0) + " cm");
                    tvWeight.setText("Weight: " + data.optInt("weight", 0) + " kg");
                    tvDiagnosis.setText("Diagnosis: " + data.optString("diagnosis", "N/A"));
                    tvOccupation.setText("Occupation: " + data.optString("occupation", "N/A"));
                    tvAnalysis.setText("My Analysis: " + data.optDouble("my_analysis", 0));

                } else {
                    Toast.makeText(MyCOPDActivity.this, response.optString("message", "Error"), Toast.LENGTH_LONG).show();
                }

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(MyCOPDActivity.this, "Unexpected server response", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
