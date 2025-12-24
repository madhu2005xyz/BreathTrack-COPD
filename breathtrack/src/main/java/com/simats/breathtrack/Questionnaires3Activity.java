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

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import com.simats.breathtrack.R;

public class Questionnaires3Activity extends BaseActivity {

    private RadioGroup q3Group, q4Group;
    private Button btnSubmit, btnNext;
    private ImageButton btnBack3;
    private int answer3 = -1, answer4 = -1;
    private static final String LOAD_URL = "http://14.139.187.229:8081/breathtrack/get_questionnaires.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_questionnaires3);

        q3Group = findViewById(R.id.q3Group);
        q4Group = findViewById(R.id.q4Group);
        btnSubmit = findViewById(R.id.btnSubmit3);
        btnNext = findViewById(R.id.btnNext3);
        btnBack3 = findViewById(R.id.btnBack3);

        btnSubmit.setVisibility(Button.GONE);
        btnNext.setVisibility(Button.GONE);

        btnBack3.setOnClickListener(v -> {
            startActivity(new Intent(Questionnaires3Activity.this, Questionnaires2Activity.class));
            finish();
        });

        q3Group.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId != -1) {
                answer3 = getAnswerFromRadioGroup(group, checkedId);
                updateButtons();
            }
        });

        q4Group.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId != -1) {
                answer4 = getAnswerFromRadioGroup(group, checkedId);
                updateButtons();
            }
        });

        btnSubmit.setOnClickListener(v -> {
            if (validateAnswers()) {
                saveAnswers();
                Toast.makeText(this, "Answers saved!", Toast.LENGTH_SHORT).show();
                btnSubmit.setVisibility(Button.GONE);
                btnNext.setVisibility(Button.VISIBLE);
            } else {
                Toast.makeText(this, "Please answer all questions.", Toast.LENGTH_SHORT).show();
            }
        });

        btnNext.setOnClickListener(v -> {
            startActivity(new Intent(Questionnaires3Activity.this, Questionnaires4Activity.class));
            finish();
        });

        // load existing answers
        new LoadAnswersTask(this).execute();
    }

    private int getAnswerFromRadioGroup(RadioGroup group, int checkedId) {
        RadioButton selected = findViewById(checkedId);
        try {
            return Integer.parseInt(selected.getText().toString());
        } catch (NumberFormatException e) {
            return group.indexOfChild(selected) + 1;
        }
    }

    private void updateButtons() {
        if (answer3 != -1 && answer4 != -1) btnSubmit.setVisibility(Button.VISIBLE);
    }

    private boolean validateAnswers() {
        return answer3 != -1 && answer4 != -1;
    }

    private void saveAnswers() {
        getSharedPreferences("copd_prefs", MODE_PRIVATE).edit()
                .putInt("q3", answer3)
                .putInt("q4", answer4)
                .apply();
    }

    private static class LoadAnswersTask extends AsyncTask<Void, Void, String> {
        private final Questionnaires3Activity activity;

        LoadAnswersTask(Questionnaires3Activity a) { this.activity = a; }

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

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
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
                    int q3 = data.optInt("q3_chest_tightness", 0);
                    int q4 = data.optInt("q4_breathlessness", 0);

                    // preselect radio buttons (assuming 1-based scores map to child index +1)
                    if (q3 > 0 && q3 <= activity.q3Group.getChildCount())
                        ((RadioButton) activity.q3Group.getChildAt(q3 - 1)).setChecked(true);
                    if (q4 > 0 && q4 <= activity.q4Group.getChildCount())
                        ((RadioButton) activity.q4Group.getChildAt(q4 - 1)).setChecked(true);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
