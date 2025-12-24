package com.simats.breathtrack;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import com.simats.breathtrack.R;


public class PatientProfileActivity extends BaseActivity {

    private ImageView backIcon, personIcon;
    private TextView tvName, tvAge, tvGender, tvOccupation;
    private Button btnLogout;

    // 🔗 Update your IP or domain if needed
    private static final String PROFILE_URL = "http://14.139.187.229:8081/breathtrack/get_patient_profile.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_profile);

        // Initialize UI components
        backIcon = findViewById(R.id.backIcon);
        personIcon = findViewById(R.id.personIcon);
        tvName = findViewById(R.id.tvName);
        tvAge = findViewById(R.id.tvAge);
        tvGender = findViewById(R.id.tvGender);
        tvOccupation = findViewById(R.id.tvOccupation);
        btnLogout = findViewById(R.id.btnLogout);

        // 🔙 Back navigation
        backIcon.setOnClickListener(v -> finish());

        // 🚪 Logout button
        btnLogout.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
            prefs.edit().clear().apply();

            Intent intent = new Intent(PatientProfileActivity.this, PatientLoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // 🧩 Fetch logged-in patient_id from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        String patientId = prefs.getString("patient_id", "");

        Log.d("PROFILE_DEBUG", "Sending patient_id: " + patientId);

        if (patientId != null && !patientId.isEmpty()) {
            new FetchPatientProfileTask().execute(patientId);
        } else {
            Toast.makeText(this, "Error: No patient logged in", Toast.LENGTH_SHORT).show();
        }
    }

    // 🔹 AsyncTask to fetch patient profile data
    private class FetchPatientProfileTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            try {
                URL url = new URL(PROFILE_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                conn.setDoInput(true);
                conn.setDoOutput(true);

                // Send JSON body
                JSONObject jsonParam = new JSONObject();
                jsonParam.put("patient_id", params[0]);

                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                writer.write(jsonParam.toString());
                writer.flush();
                writer.close();
                os.close();

                // Read response
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                reader.close();
                conn.disconnect();

                return sb.toString();

            } catch (Exception e) {
                Log.e("PROFILE_DEBUG", "Error: " + e.getMessage(), e);
                return "{\"status\":\"error\",\"message\":\"Network error: " + e.getMessage() + "\"}";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            Log.d("PROFILE_DEBUG", "Response: " + result);

            try {
                JSONObject response = new JSONObject(result);
                String status = response.optString("status", "error");
                String message = response.optString("message");

                if (status.equals("success")) {
                    // ✅ Expecting JSON: {"status":"success","data":{...}}
                    JSONObject data = response.getJSONObject("data");

                    tvName.setText("Name: " + data.optString("name", "N/A"));
                    tvAge.setText("Age: " + data.optInt("age", 0));
                    tvGender.setText("Gender: " + data.optString("gender", "N/A"));
                    tvOccupation.setText("Occupation: " + data.optString("occupation", "N/A"));
                } else {
                    Toast.makeText(PatientProfileActivity.this, message, Toast.LENGTH_SHORT).show();
                }

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(PatientProfileActivity.this, "Error parsing profile data", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
