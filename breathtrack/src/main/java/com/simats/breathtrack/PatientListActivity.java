package com.simats.breathtrack;

import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import com.simats.breathtrack.R;


public class PatientListActivity extends BaseActivity {

    ImageView ivBack;
    EditText etSearch;
    RecyclerView recyclerPatients;
    PatientListAdapter adapter;
    ArrayList<Patient> patients;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_list);

        ivBack = findViewById(R.id.ivBack);
        etSearch = findViewById(R.id.etSearch);
        recyclerPatients = findViewById(R.id.recyclerPatients);

        ivBack.setOnClickListener(v -> finish());

        patients = new ArrayList<>();
        adapter = new PatientListAdapter(this, patients);
        recyclerPatients.setLayoutManager(new LinearLayoutManager(this));
        recyclerPatients.setAdapter(adapter);

        // ✅ Fetch patient data
        new FetchPatientsTask().execute("http://14.139.187.229:8081/breathtrack/get_patients.php");

        // ✅ Search filter
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s == null ? "" : s.toString());
            }
        });
    }

    private class FetchPatientsTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... urls) {
            try {
                URL url = new URL(urls[0]);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                reader.close();
                return sb.toString();

            } catch (Exception e) {
                return "{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONObject json = new JSONObject(result);
                if (json.getString("status").equals("success")) {
                    JSONArray arr = json.getJSONArray("data");
                    patients.clear();

                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject p = arr.getJSONObject(i);
                        String id = p.getString("patient_id");
                        String name = p.getString("name");
                        String diagnosis = p.getString("diagnosis");
                        int age = p.optInt("age", 0);

                        patients.add(new Patient(id, name, diagnosis, String.valueOf(age), "", ""));
                    }

                    // ✅ Refresh adapter
                    adapter.setPatients(patients);

                    Toast.makeText(PatientListActivity.this,
                            "Loaded " + patients.size() + " patients",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(PatientListActivity.this, "No patients found", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(PatientListActivity.this, "Error parsing data: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }
}
