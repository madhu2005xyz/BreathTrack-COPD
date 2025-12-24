package com.simats.breathtrack;

import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import com.simats.breathtrack.R;


import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class NotificationActivity extends BaseActivity {

    private RecyclerView rvPatients;
    private NotificationAdapter adapter;
    private List<NotificationPatient> patientList = new ArrayList<>();
    private EditText etSearch;
    private ImageView ivBack;

    // 🔗 Replace with your actual local or hosted server path
    private static final String FETCH_URL = "http://14.139.187.229:8081/breathtrack/fetch_appointments.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        rvPatients = findViewById(R.id.rvPatients);
        etSearch = findViewById(R.id.etSearch);
        ivBack = findViewById(R.id.ivBack);

        ivBack.setOnClickListener(v -> finish());

        rvPatients.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotificationAdapter(this, patientList);
        rvPatients.setAdapter(adapter);

        // Fetch data on start
        new FetchAppointmentsTask().execute();

        // 🔍 Search filter
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }
        });
    }

    // ✅ Public method to refresh list after Accept/Reject
    public void refreshAppointments() {
        new FetchAppointmentsTask().execute();
    }

    // ✅ AsyncTask to fetch appointments from backend
    public class FetchAppointmentsTask extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL(FETCH_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                InputStream is = conn.getResponseCode() < HttpURLConnection.HTTP_BAD_REQUEST
                        ? conn.getInputStream()
                        : conn.getErrorStream();

                BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                reader.close();
                conn.disconnect();
                return sb.toString();

            } catch (Exception e) {
                return "{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONObject obj = new JSONObject(result);
                if (obj.getString("status").equals("success")) {
                    JSONArray arr = obj.getJSONArray("appointments");
                    patientList.clear();

                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject p = arr.getJSONObject(i);

                        String appointmentId = p.optString("appointment_id", "0");
                        String name = p.optString("name", "Unknown");
                        int age = p.optInt("age", 0);
                        String gender = p.optString("gender", "Other");
                        String contact = p.optString("contact", "N/A");
                        String email = p.optString("email", "N/A");
                        String address = p.optString("address", "N/A");
                        String duration = p.optString("duration_symptoms", "N/A");
                        String copd = p.optString("copd_confirmed", "N/A");
                        String symptoms = p.optString("symptoms", "N/A");
                        String medications = p.optString("medications", "N/A");
                        String allergies = p.optString("allergies", "N/A");
                        String smoking = p.optString("smoking_status", "N/A");
                        String preferredDate = p.optString("preferred_date", "N/A");
                        String preferredTime = p.optString("preferred_time", "N/A");
                        String mode = p.optString("consultation_mode", "N/A");
                        String status = p.optString("status", "pending");

                        patientList.add(new NotificationPatient(
                                appointmentId, name, age, gender, contact, email, address,
                                duration, copd, symptoms, medications, allergies,
                                smoking, preferredDate, preferredTime, mode, status
                        ));
                    }

                    adapter = new NotificationAdapter(NotificationActivity.this, patientList);
                    rvPatients.setAdapter(adapter);

                } else {
                    Toast.makeText(NotificationActivity.this, "No appointments found", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(NotificationActivity.this, "Error parsing data", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
