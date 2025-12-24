package com.simats.breathtrack;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import com.simats.breathtrack.R;


public class DoctorLoginActivity extends AppCompatActivity {

    private EditText etDoctorID, etDoctorPassword;
    private Button btnDoctorLogin;
    private TextView tvDoctorSignup;
    private ImageView imgBackArrow;

    // 🔹 Use 10.0.2.2 when using Android Emulator (points to localhost)
    private static final String LOGIN_URL = "http://14.139.187.229:8081/breathtrack/doctor_login.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_login);

        etDoctorID = findViewById(R.id.etDoctorID);
        etDoctorPassword = findViewById(R.id.etDoctorPassword);
        btnDoctorLogin = findViewById(R.id.btnDoctorLogin);
        tvDoctorSignup = findViewById(R.id.tvDoctorSignup);
        imgBackArrow = findViewById(R.id.imgBackArrow);

        // 🔙 Back button
        imgBackArrow.setOnClickListener(v -> {
            Intent intent = new Intent(DoctorLoginActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });

        // 🔹 Login button
        btnDoctorLogin.setOnClickListener(v -> {
            String doctorID = etDoctorID.getText().toString().trim();
            String password = etDoctorPassword.getText().toString().trim();

            if (doctorID.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter both Doctor ID and Password", Toast.LENGTH_SHORT).show();
                return;
            }

            new DoctorLoginTask().execute(doctorID, password);
        });

        // 🔹 Signup click
        tvDoctorSignup.setOnClickListener(v -> {
            Intent intent = new Intent(DoctorLoginActivity.this, DoctorSignUpActivity.class);
            startActivity(intent);
        });
    }

    /**
     * 🔹 AsyncTask to handle backend API call for doctor login
     */
    private class DoctorLoginTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            String doctorID = params[0];
            String password = params[1];

            HttpURLConnection conn = null;
            try {
                URL url = new URL(LOGIN_URL);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setRequestProperty("Accept", "application/json");
                conn.setDoInput(true);
                conn.setDoOutput(true);

                // ✅ Create JSON request
                JSONObject jsonParam = new JSONObject();
                jsonParam.put("doctor_id", doctorID);
                jsonParam.put("password", password);

                // ✅ Send request
                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                writer.write(jsonParam.toString());
                writer.flush();
                writer.close();
                os.close();

                // ✅ Read response
                InputStream inputStream = (conn.getResponseCode() < HttpURLConnection.HTTP_BAD_REQUEST)
                        ? conn.getInputStream()
                        : conn.getErrorStream();

                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                StringBuilder result = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                reader.close();
                conn.disconnect();

                return result.toString();

            } catch (Exception e) {
                e.printStackTrace();
                return "{\"status\":\"error\",\"message\":\"Network error: " + e.getMessage() + "\"}";
            } finally {
                if (conn != null) conn.disconnect();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONObject response = new JSONObject(result);
                String status = response.optString("status");
                String message = response.optString("message");

                if ("success".equals(status)) {
                    JSONObject data = response.getJSONObject("data");
                    String doctorId = data.optString("doctor_id");

                    // ✅ Save doctor_id in SharedPreferences for later use
                    SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                    prefs.edit().putString("doctor_id", doctorId).apply();

                    Toast.makeText(DoctorLoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();

                    // ✅ Navigate to Doctor Dashboard (or Profile)
                    Intent intent = new Intent(DoctorLoginActivity.this, DoctorDashboardActivity.class);
                    startActivity(intent);
                    finish();

                } else {
                    Toast.makeText(DoctorLoginActivity.this, message, Toast.LENGTH_SHORT).show();
                }

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(DoctorLoginActivity.this, "Unexpected response from server", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
