package com.simats.breathtrack;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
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


public class DoctorSignUpActivity extends AppCompatActivity {

    EditText etDoctorID, etDoctorName, etDoctorAge, etDoctorEmail, etDoctorPhone, etDoctorPassword, etDoctorConfirmPassword;
    Button btnDoctorSignup;

    // 🔗 Replace with your actual API URL
    private static final String API_URL = "http://14.139.187.229:8081/breathtrack/doctor_signup.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_signup);

        // Initialize views
        etDoctorID = findViewById(R.id.etDoctorID);
        etDoctorName = findViewById(R.id.etDoctorName);
        etDoctorAge = findViewById(R.id.etDoctorAge);
        etDoctorEmail = findViewById(R.id.etDoctorEmail);
        etDoctorPhone = findViewById(R.id.etDoctorPhone);
        etDoctorPassword = findViewById(R.id.etDoctorPassword);
        etDoctorConfirmPassword = findViewById(R.id.etDoctorConfirmPassword);
        btnDoctorSignup = findViewById(R.id.btnDoctorSignup);

        btnDoctorSignup.setOnClickListener(v -> {
            String id = etDoctorID.getText().toString().trim();
            String name = etDoctorName.getText().toString().trim();
            String age = etDoctorAge.getText().toString().trim();
            String email = etDoctorEmail.getText().toString().trim();
            String phone = etDoctorPhone.getText().toString().trim();
            String password = etDoctorPassword.getText().toString().trim();
            String confirmPassword = etDoctorConfirmPassword.getText().toString().trim();

            // 🧩 Check for empty fields
            if (TextUtils.isEmpty(id) || TextUtils.isEmpty(name) || TextUtils.isEmpty(age) ||
                    TextUtils.isEmpty(email) || TextUtils.isEmpty(phone) ||
                    TextUtils.isEmpty(password) || TextUtils.isEmpty(confirmPassword)) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // 🧩 Name validation — only alphabets and spaces allowed
            if (!name.matches("^[a-zA-Z ]+$")) {
                Toast.makeText(this, "Name should contain only letters", Toast.LENGTH_SHORT).show();
                return;
            }

            // 🧩 Email validation — must follow standard email pattern
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Enter a valid email (e.g., name@simats.com)", Toast.LENGTH_SHORT).show();
                return;
            }

            // 🧩 Phone validation — must contain exactly 10 digits
            if (!phone.matches("^[0-9]{10}$")) {
                Toast.makeText(this, "Phone number must be exactly 10 digits", Toast.LENGTH_SHORT).show();
                return;
            }

            // 🧩 Age validation — must be a number and reasonable
            if (!age.matches("^[0-9]{1,3}$") || Integer.parseInt(age) < 21 || Integer.parseInt(age) > 90) {
                Toast.makeText(this, "Enter a valid age between 21 and 90", Toast.LENGTH_SHORT).show();
                return;
            }

            // 🧩 Password confirmation
            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            // ✅ Proceed with signup
            new RegisterDoctorTask(id, name, age, email, phone, password).execute();
        });
    }

    // 🔧 Background task for server call
    private class RegisterDoctorTask extends AsyncTask<Void, Void, String> {
        private final String id, name, age, email, phone, password;

        RegisterDoctorTask(String id, String name, String age, String email, String phone, String password) {
            this.id = id;
            this.name = name;
            this.age = age;
            this.email = email;
            this.phone = phone;
            this.password = password;
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL(API_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setDoInput(true);
                conn.setDoOutput(true);

                JSONObject json = new JSONObject();
                json.put("doctor_id", id);
                json.put("name", name);
                json.put("age", age);
                json.put("email", email);
                json.put("phone", phone);
                json.put("password", password);

                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                writer.write(json.toString());
                writer.flush();
                writer.close();
                os.close();

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = in.readLine()) != null) sb.append(line);
                    in.close();
                    return sb.toString();
                } else {
                    return "{\"status\":\"error\",\"message\":\"Server returned: " + responseCode + "\"}";
                }

            } catch (Exception e) {
                e.printStackTrace();
                return "{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONObject response = new JSONObject(result);
                String status = response.optString("status");
                String message = response.optString("message");

                Toast.makeText(DoctorSignUpActivity.this, message, Toast.LENGTH_LONG).show();

                if (status.equalsIgnoreCase("success")) {
                    Intent intent = new Intent(DoctorSignUpActivity.this, DoctorLoginActivity.class);
                    startActivity(intent);
                    finish();
                }

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(DoctorSignUpActivity.this, "Error parsing server response", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
