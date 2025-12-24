package com.simats.breathtrack;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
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

public class Questionnaires5Activity extends BaseActivity {

    private RadioGroup q7Group, q8Group;
    private Button btnSubmit, btnFinish;
    private ImageButton btnBack5;
    private int answer7 = -1, answer8 = -1;

    private static final String LOAD_URL = "http://14.139.187.229:8081/breathtrack/get_questionnaires.php";
    private static final String SUBMIT_URL = "http://14.139.187.229:8081/breathtrack/submit_questionnaires.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_questionnaires5);

        q7Group = findViewById(R.id.q7Group);
        q8Group = findViewById(R.id.q8Group);
        btnSubmit = findViewById(R.id.btnSubmit5);
        btnFinish = findViewById(R.id.btnFinish5);
        btnBack5 = findViewById(R.id.btnBack5);

        btnSubmit.setVisibility(Button.GONE);
        btnFinish.setVisibility(Button.GONE);

        // Back button
        btnBack5.setOnClickListener(v -> {
            startActivity(new Intent(Questionnaires5Activity.this, Questionnaires4Activity.class));
            finish();
        });

        q7Group.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId != -1) {
                answer7 = getAnswerFromRadioGroup(group, checkedId);
                updateButtons();
            }
        });

        q8Group.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId != -1) {
                answer8 = getAnswerFromRadioGroup(group, checkedId);
                updateButtons();
            }
        });

        btnSubmit.setOnClickListener(v -> {
            if (validateAnswers()) {
                saveAnswersLocally();
                Toast.makeText(this, "Answers saved locally!", Toast.LENGTH_SHORT).show();
                btnSubmit.setVisibility(Button.GONE);
                btnFinish.setVisibility(Button.VISIBLE);
            } else {
                Toast.makeText(this, "Please answer all questions.", Toast.LENGTH_SHORT).show();
            }
        });

        btnFinish.setOnClickListener(v -> {
            if (validateAnswers()) {
                saveAnswersLocally();
                new SubmitQuestionnaireTask(this).execute();
            } else {
                Toast.makeText(this, "Please complete all questions.", Toast.LENGTH_SHORT).show();
            }
        });

        // Load previous values (dates & previous Qs already loaded by earlier activities; here we just load q7/q8)
        new LoadAnswersTask(this).execute();
    }

    // Extract numeric value from RadioGroup
    private int getAnswerFromRadioGroup(RadioGroup group, int checkedId) {
        RadioButton selected = findViewById(checkedId);
        try {
            return Integer.parseInt(selected.getText().toString());
        } catch (NumberFormatException e) {
            return group.indexOfChild(selected) + 1;
        }
    }

    private void updateButtons() {
        if (answer7 != -1 && answer8 != -1) btnSubmit.setVisibility(Button.VISIBLE);
    }

    private boolean validateAnswers() {
        return answer7 != -1 && answer8 != -1;
    }

    private void saveAnswersLocally() {
        SharedPreferences prefs = getSharedPreferences("copd_prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("q7", answer7);
        editor.putInt("q8", answer8);
        editor.apply();
    }

    // Load q7/q8 from backend
    private static class LoadAnswersTask extends AsyncTask<Void, Void, String> {
        private final Questionnaires5Activity activity;

        LoadAnswersTask(Questionnaires5Activity a) { this.activity = a; }

        @Override
        protected String doInBackground(Void... voids) {
            HttpURLConnection conn = null;
            try {
                SharedPreferences prefs = activity.getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
                String patientId = prefs.getString("patient_id", "");
                if (patientId == null || patientId.isEmpty()) {
                    return "{\"status\":\"error\",\"message\":\"Missing patient_id\"}";
                }

                JSONObject jsonParam = new JSONObject();
                jsonParam.put("patient_id", patientId);

                URL url = new URL(LOAD_URL);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setDoOutput(true);
                OutputStream os = conn.getOutputStream();
                os.write(jsonParam.toString().getBytes("UTF-8"));
                os.flush();
                os.close();

                InputStream inputStream = conn.getResponseCode() < HttpURLConnection.HTTP_BAD_REQUEST
                        ? conn.getInputStream()
                        : conn.getErrorStream();

                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                StringBuilder result = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) result.append(line);
                reader.close();
                return result.toString();

            } catch (Exception e) {
                e.printStackTrace();
                return "{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}";
            } finally {
                if (conn != null) conn.disconnect();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONObject response = new JSONObject(result);
                if ("success".equals(response.optString("status"))) {
                    JSONObject data = response.getJSONObject("data");
                    int q7 = data.optInt("q7_sleep_quality", 0);
                    int q8 = data.optInt("q8_energy_level", 0);

                    if (q7 > 0 && q7 <= activity.q7Group.getChildCount())
                        ((RadioButton) activity.q7Group.getChildAt(q7 - 1)).setChecked(true);
                    if (q8 > 0 && q8 <= activity.q8Group.getChildCount())
                        ((RadioButton) activity.q8Group.getChildAt(q8 - 1)).setChecked(true);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // Final submit to server (same approach as you had previously)
    private static class SubmitQuestionnaireTask extends AsyncTask<Void, Void, String> {
        private final Context context;

        SubmitQuestionnaireTask(Context ctx) {
            this.context = ctx;
        }

        @Override
        protected String doInBackground(Void... voids) {
            HttpURLConnection conn = null;
            try {
                SharedPreferences prefsLocal = context.getSharedPreferences("copd_prefs", Context.MODE_PRIVATE);
                SharedPreferences prefsUser = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE);

                String patientId = prefsUser.getString("patient_id", "");
                if (patientId == null || patientId.isEmpty()) {
                    patientId = prefsLocal.getString("patient_id", "");
                }

                if (patientId == null || patientId.isEmpty()) {
                    return "{\"status\":\"error\",\"message\":\"Missing patient_id. Please login again.\"}";
                }

                JSONObject jsonParam = new JSONObject();
                jsonParam.put("patient_id", patientId);
                jsonParam.put("date_pneumococcal", prefsLocal.getString("date_pneumococcal", ""));
                jsonParam.put("date_flu", prefsLocal.getString("date_flu", ""));
                jsonParam.put("date_pertussis", prefsLocal.getString("date_pertussis", ""));
                jsonParam.put("date_shingles1", prefsLocal.getString("date_shingles1", ""));
                jsonParam.put("date_shingles2", prefsLocal.getString("date_shingles2", ""));
                jsonParam.put("q1_cough", prefsLocal.getInt("q1", 0));
                jsonParam.put("q2_phlegm", prefsLocal.getInt("q2", 0));
                jsonParam.put("q3_chest_tightness", prefsLocal.getInt("q3", 0));
                jsonParam.put("q4_breathlessness", prefsLocal.getInt("q4", 0));
                jsonParam.put("q5_activity_limitation", prefsLocal.getInt("q5", 0));
                jsonParam.put("q6_confidence_leaving_home", prefsLocal.getInt("q6", 0));
                jsonParam.put("q7_sleep_quality", prefsLocal.getInt("q7", 0));
                jsonParam.put("q8_energy_level", prefsLocal.getInt("q8", 0));

                URL url = new URL(SUBMIT_URL);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setDoInput(true);
                conn.setDoOutput(true);

                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                writer.write(jsonParam.toString());
                writer.flush();
                writer.close();
                os.close();

                InputStream inputStream = conn.getResponseCode() < HttpURLConnection.HTTP_BAD_REQUEST
                        ? conn.getInputStream()
                        : conn.getErrorStream();

                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                StringBuilder result = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) result.append(line);
                reader.close();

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
                String status = response.optString("status", "error");
                String message = response.optString("message", "Unexpected response from server.");

                Toast.makeText(context, message, Toast.LENGTH_LONG).show();

                if (status.equals("success")) {
                    Intent intent = new Intent(context, PatientDashboardActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    context.startActivity(intent);
                }

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(context, "Unexpected server response", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
