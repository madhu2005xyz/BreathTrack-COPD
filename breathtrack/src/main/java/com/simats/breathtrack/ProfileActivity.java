package com.simats.breathtrack;

import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.Button;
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

public class ProfileActivity extends BaseActivity {

    private ImageView backIcon, personIcon;
    private TextView tvName, tvAge, tvEmail, tvPhone;
    private Button btnLogout;

    private static final String PROFILE_URL = "http://14.139.187.229:8081/breathtrack/get_doctor_profile.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        backIcon = findViewById(R.id.backIcon);
        personIcon = findViewById(R.id.personIcon);
        tvName = findViewById(R.id.tvName);
        tvAge = findViewById(R.id.tvAge);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        btnLogout = findViewById(R.id.btnLogout);

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String doctorId = prefs.getString("doctor_id", "");

        if (doctorId.isEmpty()) {
            Toast.makeText(this, "Doctor ID missing. Please log in again.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        new FetchProfileTask(doctorId).execute();

        backIcon.setOnClickListener(v -> finish());

        btnLogout.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private class FetchProfileTask extends AsyncTask<Void, Void, String> {
        private final String doctorId;

        FetchProfileTask(String doctorId) {
            this.doctorId = doctorId;
        }

        @Override
        protected String doInBackground(Void... voids) {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(PROFILE_URL);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setRequestProperty("Accept", "application/json");
                conn.setDoInput(true);
                conn.setDoOutput(true);

                JSONObject json = new JSONObject();
                json.put("doctor_id", doctorId);

                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                writer.write(json.toString());
                writer.flush();
                writer.close();
                os.close();

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                reader.close();
                return sb.toString();

            } catch (Exception e) {
                e.printStackTrace();
                return null;
            } finally {
                if (conn != null) conn.disconnect();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result == null) {
                Toast.makeText(ProfileActivity.this, "Failed to fetch profile", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                JSONObject response = new JSONObject(result);
                if ("success".equals(response.optString("status"))) {
                    JSONObject data = response.getJSONObject("data");
                    tvName.setText(data.optString("name", "N/A"));
                    tvAge.setText("Age: " + data.optString("age", "N/A"));
                    tvEmail.setText("Email: " + data.optString("email", "N/A"));
                    tvPhone.setText("Phone: " + data.optString("phone", "N/A"));
                } else {
                    Toast.makeText(ProfileActivity.this, response.optString("message"), Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(ProfileActivity.this, "Error parsing profile data", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
