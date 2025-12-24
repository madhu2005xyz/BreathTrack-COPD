package com.simats.breathtrack;

import android.content.Context;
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
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import com.simats.breathtrack.R;


public class PatientLoginActivity extends AppCompatActivity {

    private EditText etPatientId, etPassword;
    private Button btnLogin;
    private TextView tvSignup;
    private ImageView imgBackArrow;

    private static final String LOGIN_URL = "http://14.139.187.229:8081/breathtrack/patient_login.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_login);

        etPatientId = findViewById(R.id.etPatientId);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvSignup = findViewById(R.id.tvSignup);
        imgBackArrow = findViewById(R.id.imgBackArrow);

        String patientIdFromSignup = getIntent().getStringExtra("PATIENT_ID");
        if (patientIdFromSignup != null && !patientIdFromSignup.isEmpty()) {
            etPatientId.setText(patientIdFromSignup);
            etPatientId.setEnabled(false);
        }

        imgBackArrow.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        btnLogin.setOnClickListener(v -> {
            String patientId = etPatientId.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (patientId.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Enter Patient ID and Password", Toast.LENGTH_SHORT).show();
            } else {
                new PatientLoginTask().execute(patientId, password);
            }
        });

        tvSignup.setOnClickListener(v -> startActivity(new Intent(this, PatientSignupActivity.class)));
    }

    private class PatientLoginTask extends AsyncTask<String, Void, String> {
        private String inputPatientId;
        private String inputPassword;

        @Override
        protected String doInBackground(String... params) {
            inputPatientId = params[0];
            inputPassword = params[1];

            try {
                URL url = new URL(LOGIN_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setDoInput(true);
                conn.setDoOutput(true);

                JSONObject jsonParam = new JSONObject();
                jsonParam.put("patient_id", inputPatientId);
                jsonParam.put("password", inputPassword);

                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                writer.write(jsonParam.toString());
                writer.flush();
                writer.close();
                os.close();

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                reader.close();
                conn.disconnect();

                return sb.toString();

            } catch (Exception e) {
                return "{\"status\":\"error\",\"message\":\"Network error: " + e.getMessage() + "\"}";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONObject response = new JSONObject(result);
                String status = response.optString("status", "error");
                String message = response.optString("message", "Unknown error");

                if (status.equals("success")) {
                    String patientId = response.optString("patient_id");
                    String name = response.optString("name");
                    int age = response.optInt("age");
                    String gender = response.optString("gender");
                    String occupation = response.optString("occupation");

                    SharedPreferences prefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
                    prefs.edit()
                            .clear() // ✅ clears previous patient data
                            .putString("patient_id", patientId)
                            .putString("name", name)
                            .putInt("age", age)
                            .putString("gender", gender)
                            .putString("occupation", occupation)
                            .putString("password", inputPassword)
                            .apply();

                    Toast.makeText(PatientLoginActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(PatientLoginActivity.this, PatientDashboardActivity.class);
                    intent.putExtra("PATIENT_ID", patientId);
                    startActivity(intent);
                    finish();

                } else {
                    Toast.makeText(PatientLoginActivity.this, message, Toast.LENGTH_SHORT).show();
                }

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(PatientLoginActivity.this, "Invalid server response", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
