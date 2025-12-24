package com.simats.breathtrack;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import com.simats.breathtrack.R;


public class PatientSignupActivity extends AppCompatActivity {

    private EditText etPatientName, etAge, etGender, etHeight, etWeight, etDiagnosis, etOccupation, etPassword, etConfirmPassword;
    private Button btnSignup;

    private static final String SIGNUP_URL = "http://14.139.187.229:8081/breathtrack/patient_signup.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_signup);

        etPatientName = findViewById(R.id.etPatientName);
        etAge = findViewById(R.id.etAge);
        etGender = findViewById(R.id.etGender);
        etHeight = findViewById(R.id.etHeight);
        etWeight = findViewById(R.id.etWeight);
        etDiagnosis = findViewById(R.id.etDiagnosis);
        etOccupation = findViewById(R.id.etOccupation);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnSignup = findViewById(R.id.btnSignup);

        btnSignup.setOnClickListener(v -> {
            String name = etPatientName.getText().toString().trim();
            String age = etAge.getText().toString().trim();
            String gender = etGender.getText().toString().trim();
            String height = etHeight.getText().toString().trim();
            String weight = etWeight.getText().toString().trim();
            String diagnosis = etDiagnosis.getText().toString().trim();
            String occupation = etOccupation.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String confirmPassword = etConfirmPassword.getText().toString().trim();

            // ✅ Validation checks
            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(age) || TextUtils.isEmpty(gender)
                    || TextUtils.isEmpty(height) || TextUtils.isEmpty(weight)
                    || TextUtils.isEmpty(diagnosis) || TextUtils.isEmpty(occupation)
                    || TextUtils.isEmpty(password) || TextUtils.isEmpty(confirmPassword)) {

                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // ✅ Name should only contain alphabets and spaces
            if (!name.matches("^[A-Za-z ]+$")) {
                Toast.makeText(this, "Name should contain only letters", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            // ✅ All checks passed, proceed with signup
            new PatientSignupTask().execute(name, age, gender, height, weight, diagnosis, occupation, password);
        });
    }

    private class PatientSignupTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            try {
                URL url = new URL(SIGNUP_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setDoInput(true);
                conn.setDoOutput(true);

                JSONObject jsonParam = new JSONObject();
                jsonParam.put("name", params[0]);
                jsonParam.put("age", params[1]);
                jsonParam.put("gender", params[2]);
                jsonParam.put("height", params[3]);
                jsonParam.put("weight", params[4]);
                jsonParam.put("diagnosis", params[5]);
                jsonParam.put("occupation", params[6]);
                jsonParam.put("password", params[7]);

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
                String status = response.getString("status");
                String message = response.getString("message");

                if (status.equals("success")) {
                    String patientId = response.getString("patient_id");

                    Toast.makeText(PatientSignupActivity.this,
                            "Signup successful! Your Patient ID is: " + patientId,
                            Toast.LENGTH_LONG).show();

                    Intent intent = new Intent(PatientSignupActivity.this, PatientLoginActivity.class);
                    intent.putExtra("PATIENT_ID", patientId);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(PatientSignupActivity.this, message, Toast.LENGTH_SHORT).show();
                }

            } catch (Exception e) {
                Toast.makeText(PatientSignupActivity.this, "Invalid server response", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
