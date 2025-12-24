package com.simats.breathtrack;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Calendar;
import com.simats.breathtrack.R;

public class QuestionnairesActivity extends BaseActivity {

    EditText datePneumococcal, dateFlu, datePertussis, dateShingles1, dateShingles2;
    Button btnSubmit, btnNext;
    ImageView editPneumococcal, editFlu, editPertussis, editShingles;
    ImageButton btnBack;

    private static final String LOAD_URL = "http://14.139.187.229:8081/breathtrack/get_questionnaires.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_questionnaires);

        btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            startActivity(new Intent(this, PatientDashboardActivity.class));
            finish();
        });

        datePneumococcal = findViewById(R.id.datePneumococcal);
        dateFlu = findViewById(R.id.dateFlu);
        datePertussis = findViewById(R.id.datePertussis);
        dateShingles1 = findViewById(R.id.dateShingles1);
        dateShingles2 = findViewById(R.id.dateShingles2);

        editPneumococcal = findViewById(R.id.editPneumococcal);
        editFlu = findViewById(R.id.editFlu);
        editPertussis = findViewById(R.id.editPertussis);
        editShingles = findViewById(R.id.editShingles);

        btnSubmit = findViewById(R.id.btnSubmit);
        btnNext = findViewById(R.id.btnNext);

        // --- Date Pickers ---
        View.OnClickListener dateListener = v -> {
            if (v == editPneumococcal || v == datePneumococcal) showDatePicker(datePneumococcal);
            else if (v == editFlu || v == dateFlu) showDatePicker(dateFlu);
            else if (v == editPertussis || v == datePertussis) showDatePicker(datePertussis);
            else if (v == editShingles || v == dateShingles1) showDatePicker(dateShingles1);
            else if (v == dateShingles2) showDatePicker(dateShingles2);
        };
        editPneumococcal.setOnClickListener(dateListener);
        editFlu.setOnClickListener(dateListener);
        editPertussis.setOnClickListener(dateListener);
        editShingles.setOnClickListener(dateListener);
        datePneumococcal.setOnClickListener(dateListener);
        dateFlu.setOnClickListener(dateListener);
        datePertussis.setOnClickListener(dateListener);
        dateShingles1.setOnClickListener(dateListener);
        dateShingles2.setOnClickListener(dateListener);

        // 🔹 Validate & Save
        btnSubmit.setOnClickListener(v -> {
            if (validateInputs()) {
                saveVaccinationDates();
                Toast.makeText(this, "Vaccination Dates Saved!", Toast.LENGTH_SHORT).show();
                btnNext.setVisibility(View.VISIBLE);
            }
        });

        btnNext.setOnClickListener(v -> {
            startActivity(new Intent(this, Questionnaires2Activity.class));
            finish();
        });

        // Load saved data from backend
        new LoadQuestionnaireTask(this).execute();
    }

    private void showDatePicker(EditText target) {
        Calendar c = Calendar.getInstance();
        int y = c.get(Calendar.YEAR), m = c.get(Calendar.MONTH), d = c.get(Calendar.DAY_OF_MONTH);
        DatePickerDialog dpd = new DatePickerDialog(this, (view, yy, mm, dd) -> {
            target.setText(String.format("%02d/%02d/%04d", dd, (mm + 1), yy));
        }, y, m, d);
        dpd.show();
    }

    // ✅ Validation to ensure no empty fields
    private boolean validateInputs() {
        if (isEmpty(datePneumococcal)) {
            datePneumococcal.setText("NA");
        }
        if (isEmpty(dateFlu)) {
            dateFlu.setText("NA");
        }
        if (isEmpty(datePertussis)) {
            datePertussis.setText("NA");
        }
        if (isEmpty(dateShingles1)) {
            dateShingles1.setText("NA");
        }
        if (isEmpty(dateShingles2)) {
            dateShingles2.setText("NA");
        }

        // If all are NA, warn user to confirm
        if (datePneumococcal.getText().toString().equals("NA") &&
                dateFlu.getText().toString().equals("NA") &&
                datePertussis.getText().toString().equals("NA") &&
                dateShingles1.getText().toString().equals("NA") &&
                dateShingles2.getText().toString().equals("NA")) {
            Toast.makeText(this, "Please confirm: no vaccination dates available.", Toast.LENGTH_SHORT).show();
        }

        return true; // Always returns true since NA is acceptable
    }

    private boolean isEmpty(EditText et) {
        return et.getText().toString().trim().isEmpty();
    }

    private void saveVaccinationDates() {
        getSharedPreferences("copd_prefs", MODE_PRIVATE).edit()
                .putString("date_pneumococcal", datePneumococcal.getText().toString())
                .putString("date_flu", dateFlu.getText().toString())
                .putString("date_pertussis", datePertussis.getText().toString())
                .putString("date_shingles1", dateShingles1.getText().toString())
                .putString("date_shingles2", dateShingles2.getText().toString())
                .apply();
    }

    private static class LoadQuestionnaireTask extends AsyncTask<Void, Void, String> {
        private final QuestionnairesActivity activity;
        LoadQuestionnaireTask(QuestionnairesActivity a) { this.activity = a; }

        @Override
        protected String doInBackground(Void... v) {
            try {
                SharedPreferences prefsUser = activity.getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
                String patientId = prefsUser.getString("patient_id", "");
                if (patientId.isEmpty())
                    return "{\"status\":\"error\",\"message\":\"Missing patient_id\"}";

                JSONObject json = new JSONObject();
                json.put("patient_id", patientId);

                URL url = new URL(LOAD_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setDoOutput(true);

                OutputStream os = conn.getOutputStream();
                BufferedWriter w = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                w.write(json.toString());
                w.flush();
                w.close();
                os.close();

                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();
                conn.disconnect();
                return sb.toString();
            } catch (Exception e) {
                return "{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONObject res = new JSONObject(result);
                if (res.optString("status").equals("success")) {
                    JSONObject d = res.getJSONObject("data");
                    activity.datePneumococcal.setText(d.optString("date_pneumococcal", ""));
                    activity.dateFlu.setText(d.optString("date_flu", ""));
                    activity.datePertussis.setText(d.optString("date_pertussis", ""));
                    activity.dateShingles1.setText(d.optString("date_shingles1", ""));
                    activity.dateShingles2.setText(d.optString("date_shingles2", ""));
                } else {
                    Toast.makeText(activity, res.optString("message"), Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(activity, "Failed to load saved data", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
