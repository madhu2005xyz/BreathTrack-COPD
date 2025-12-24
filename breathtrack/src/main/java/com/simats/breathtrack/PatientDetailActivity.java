package com.simats.breathtrack;

import android.app.ProgressDialog;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.widget.*;
import android.graphics.Typeface;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import com.simats.breathtrack.R;


public class PatientDetailActivity extends BaseActivity {

    private TextView tvHeader, tvName, tvAgeGender, tvHeightWeight, tvOccupation, tvDiagnosis;
    private TextView tvScore, tvTemp, tvSpo2, tvLungFunction;
    private TextView tvPneumo, tvFlu, tvPertussis, tvShingles1, tvShingles2;
    private ImageView ivPatientIcon, backArrow;
    private TableLayout tableContainer;
    private String patientId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_detail);

        initViews();
        backArrow.setOnClickListener(v -> finish());

        patientId = getIntent().getStringExtra("patient_id");
        if (patientId == null || patientId.isEmpty()) {
            Toast.makeText(this, "Patient ID missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        new FetchPatientDetailsTask().execute(patientId);
    }

    private void initViews() {
        tvHeader = findViewById(R.id.tvHeader);
        backArrow = findViewById(R.id.backArrow);
        ivPatientIcon = findViewById(R.id.ivPatientIcon);
        tvName = findViewById(R.id.tvName);
        tvAgeGender = findViewById(R.id.tvAgeGender);
        tvHeightWeight = findViewById(R.id.tvHeightWeight);
        tvOccupation = findViewById(R.id.tvOccupation);
        tvDiagnosis = findViewById(R.id.tvDiagnosis);
        tvScore = findViewById(R.id.tvScore);
        tvTemp = findViewById(R.id.tvTemp);
        tvSpo2 = findViewById(R.id.tvSpo2);
        tvLungFunction = findViewById(R.id.tvLungFunction);
        tvPneumo = findViewById(R.id.tvPneumo);
        tvFlu = findViewById(R.id.tvFlu);
        tvPertussis = findViewById(R.id.tvPertussis);
        tvShingles1 = findViewById(R.id.tvShingles1);
        tvShingles2 = findViewById(R.id.tvShingles2);
        tableContainer = findViewById(R.id.tableQuestionnaire);
    }

    private class FetchPatientDetailsTask extends AsyncTask<String, Void, JSONObject> {
        ProgressDialog progressDialog;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            progressDialog = new ProgressDialog(PatientDetailActivity.this);
            progressDialog.setMessage("Fetching patient details...");
            progressDialog.setCancelable(false);
            progressDialog.show();
        }

        @Override
        protected JSONObject doInBackground(String... params) {
            HttpURLConnection conn = null;
            try {
                String patientId = params[0];

                JSONObject jsonInput = new JSONObject();
                jsonInput.put("patient_id", patientId);
                Log.d("PATIENT_DEBUG", "Sending JSON: " + jsonInput.toString());

                URL url = new URL("http://14.139.187.229:8081/breathtrack/get_patient_details.php");
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setRequestProperty("Accept", "application/json");
                conn.setDoOutput(true);
                conn.setDoInput(true);

                // ✅ Send JSON body encoded in UTF-8
                try (OutputStream os = conn.getOutputStream()) {
                    byte[] input = jsonInput.toString().getBytes("UTF-8");
                    os.write(input, 0, input.length);
                    os.flush();
                }

                int responseCode = conn.getResponseCode();
                Log.d("PATIENT_DEBUG", "Response Code: " + responseCode);

                InputStream is = (responseCode >= 200 && responseCode < 300)
                        ? conn.getInputStream()
                        : conn.getErrorStream();

                // ✅ Read response body
                StringBuilder response = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(is, "UTF-8"))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                }

                Log.d("PATIENT_DEBUG", "Server Response: " + response.toString());

                return new JSONObject(response.toString());

            } catch (Exception e) {
                Log.e("PATIENT_DEBUG", "Error: " + e.getMessage(), e);
                return null;
            } finally {
                if (conn != null) conn.disconnect();
            }
        }

        @Override
        protected void onPostExecute(JSONObject result) {
            super.onPostExecute(result);
            if (progressDialog != null && progressDialog.isShowing())
                progressDialog.dismiss();

            if (result == null) {
                Toast.makeText(PatientDetailActivity.this, "Error fetching data", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                Log.d("PATIENT_DEBUG", "Parsed Result: " + result.toString(2));

                if (!result.getString("status").equals("success")) {
                    Toast.makeText(PatientDetailActivity.this, result.optString("message", "Failed"), Toast.LENGTH_SHORT).show();
                    return;
                }

                JSONObject patient = result.getJSONObject("patient");
                JSONObject checkup = result.optJSONObject("checkup");
                JSONObject questionnaire = result.optJSONObject("questionnaire");

                // 🩺 Basic Info
                tvHeader.setText("Patient Report");
                ivPatientIcon.setImageResource(android.R.drawable.ic_menu_info_details);
                tvName.setText(patient.optString("name", "-"));
                tvAgeGender.setText("Age: " + patient.optInt("age") + " | Gender: " + patient.optString("gender", "-"));
                tvHeightWeight.setText("Height: " + patient.optDouble("height", 0) + " | Weight: " + patient.optDouble("weight", 0));
                tvOccupation.setText("Occupation: " + patient.optString("occupation", "-"));
                tvDiagnosis.setText("Diagnosis: " + patient.optString("diagnosis", "-"));

                // 🌡️ Checkup Info
                if (checkup != null) {
                    tvTemp.setText("Temperature: " + checkup.optString("temperature", "-"));
                    tvSpo2.setText("SpO₂: " + checkup.optString("oxygen_level", "-"));
                    tvLungFunction.setText("Lung Function: " + checkup.optString("lung_function", "-"));
                }

                // 💉 Vaccination Info
                if (questionnaire != null) {
                    tvPneumo.setText(questionnaire.optString("date_pneumococcal", "Not recorded"));
                    tvFlu.setText(questionnaire.optString("date_flu", "Not recorded"));
                    tvPertussis.setText(questionnaire.optString("date_pertussis", "Not recorded"));
                    tvShingles1.setText(questionnaire.optString("date_shingles1", "Not recorded"));
                    tvShingles2.setText(questionnaire.optString("date_shingles2", "Not recorded"));
                    fillQuestionnaireTable(questionnaire);
                }

            } catch (Exception e) {
                Log.e("PATIENT_DEBUG", "Parsing error", e);
                Toast.makeText(PatientDetailActivity.this, "Error parsing data", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void fillQuestionnaireTable(JSONObject qData) {
        tableContainer.removeAllViews();

        TableLayout table = new TableLayout(this);
        table.setStretchAllColumns(true);

        String[][] questions = {
                {"Q1. I never cough (0) – I cough all the time (5)", "q1_cough"},
                {"Q2. No phlegm (0) – Chest full of phlegm (5)", "q2_phlegm"},
                {"Q3. Chest does not feel tight (0) – Feels tight (5)", "q3_chest_tightness"},
                {"Q4. Not breathless (0) – Very breathless (5)", "q4_breathlessness"},
                {"Q5. No limitation (0) – Very limited (5)", "q5_activity_limitation"},
                {"Q6. Confident leaving home (0) – Not confident (5)", "q6_confidence_leaving_home"},
                {"Q7. Sleep soundly (0) – Do not sleep soundly (5)", "q7_sleep_quality"},
                {"Q8. Lots of energy (0) – No energy (5)", "q8_energy_level"}
        };

        int total = 0, answered = 0;

        // Header
        TableRow header = new TableRow(this);
        TextView h1 = new TextView(this);
        h1.setText("Question");
        h1.setTypeface(null, Typeface.BOLD);
        TextView h2 = new TextView(this);
        h2.setText("Answer");
        h2.setTypeface(null, Typeface.BOLD);
        header.addView(h1);
        header.addView(h2);
        table.addView(header);

        // Questions
        for (String[] q : questions) {
            TableRow row = new TableRow(this);
            TextView qText = new TextView(this);
            qText.setText(q[0]);
            TextView aText = new TextView(this);

            int ans = qData.optInt(q[1], -1);
            if (ans == -1) {
                aText.setText("Not answered");
            } else {
                aText.setText(ans + interpretAnswer(ans));
                total += ans;
                answered++;
            }
            row.addView(qText);
            row.addView(aText);
            table.addView(row);
        }

        // Average
        TableRow avgRow = new TableRow(this);
        TextView tLabel = new TextView(this);
        tLabel.setTypeface(null, Typeface.BOLD);
        tLabel.setText("Average Score");
        TextView tValue = new TextView(this);
        tValue.setTypeface(null, Typeface.BOLD);

        if (answered > 0) {
            float avg = (float) total / answered;
            String severity = avg <= 2 ? "Mild" : avg <= 4 ? "Moderate" : "Severe";
            tValue.setText(String.format("%.2f (%s)", avg, severity));
            tvScore.setText(String.format("%.2f (%s)", avg, severity));
        } else {
            tValue.setText("-");
        }

        avgRow.addView(tLabel);
        avgRow.addView(tValue);
        table.addView(avgRow);

        tableContainer.addView(table);
    }

    private String interpretAnswer(int answer) {
        switch (answer) {
            case 0: return " – No symptom";
            case 1: return " – Very mild";
            case 2: return " – Mild";
            case 3: return " – Moderate";
            case 4: return " – Severe";
            case 5: return " – Very severe";
            default: return "";
        }
    }
}
