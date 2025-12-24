package com.simats.breathtrack;

import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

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
import com.simats.breathtrack.R;


public class AppointmentsActivity extends BaseActivity {

    private RecyclerView rvPatients;
    private PatientAdapter adapter;
    private ArrayList<Patient> patientList;
    private EditText etSearch;
    private TextView tvAccept, tvReject, tvPending;
    private ImageView ivBack;

    // 🧠 Replace with your server IP
    private static final String FETCH_URL = "http://14.139.187.229:8081/breathtrack/fetch_appointments.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointments);

        rvPatients = findViewById(R.id.rvPatients);
        etSearch = findViewById(R.id.etSearch);
        tvAccept = findViewById(R.id.tvAccept);
        tvReject = findViewById(R.id.tvReject);
        tvPending = findViewById(R.id.tvPending);
        ivBack = findViewById(R.id.ivBack);

        ivBack.setOnClickListener(v -> finish());

        rvPatients.setLayoutManager(new LinearLayoutManager(this));
        patientList = new ArrayList<>();
        adapter = new PatientAdapter(patientList);
        rvPatients.setAdapter(adapter);

        // ✅ Fetch from server
        new FetchAppointmentsTask().execute();

        // 🔍 Search functionality
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }
        });

        // 📌 Filter by status
        tvAccept.setOnClickListener(v -> filterList("accepted"));
        tvReject.setOnClickListener(v -> filterList("rejected"));
        tvPending.setOnClickListener(v -> filterList("pending"));
    }

    // 🟨 Filter by status
    private void filterList(String status) {
        ArrayList<Patient> filtered = new ArrayList<>();
        for (Patient p : patientList) {
            if (p.getStatus().equalsIgnoreCase(status)) {
                filtered.add(p);
            }
        }
        adapter.updateList(filtered);
    }

    // 🟦 AsyncTask to fetch from PHP API
    private class FetchAppointmentsTask extends AsyncTask<Void, Void, String> {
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

                        // 🧾 Parse appointment fields
                        String id = p.optString("patient_id", "");
                        String name = p.optString("name", "Unknown");
                        int age = p.optInt("age", 0);
                        String contact = p.optString("contact", "N/A");
                        String diagnosis = p.optString("symptoms", "N/A");
                        String status = p.optString("status", "pending");


                        // ✅ Add to list
                        patientList.add(new Patient(id, name, diagnosis, String.valueOf(age), status, contact));
                    }

                    adapter.updateList(patientList);
                } else {
                    Toast.makeText(AppointmentsActivity.this, "No appointments found", Toast.LENGTH_SHORT).show();
                }

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(AppointmentsActivity.this, "Error loading appointments", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
