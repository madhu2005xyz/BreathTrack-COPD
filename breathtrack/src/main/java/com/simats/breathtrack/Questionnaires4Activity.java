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

public class Questionnaires4Activity extends BaseActivity {

    private RadioGroup q5Group, q6Group;
    private Button btnSubmit, btnNext;
    private ImageButton btnBack4;
    private int answer5 = -1, answer6 = -1;
    private static final String LOAD_URL = "http://14.139.187.229:8081/breathtrack/get_questionnaires.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_questionnaires4);

        q5Group = findViewById(R.id.q5Group);
        q6Group = findViewById(R.id.q6Group);
        btnSubmit = findViewById(R.id.btnSubmit4);
        btnNext = findViewById(R.id.btnNext4);
        btnBack4 = findViewById(R.id.btnBack4);

        btnSubmit.setVisibility(Button.GONE);
        btnNext.setVisibility(Button.GONE);

        btnBack4.setOnClickListener(v -> {
            startActivity(new Intent(Questionnaires4Activity.this, Questionnaires3Activity.class));
            finish();
        });

        q5Group.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId != -1) {
                answer5 = getAnswerFromRadioGroup(group, checkedId);
                updateButtons();
            }
        });

        q6Group.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId != -1) {
                answer6 = getAnswerFromRadioGroup(group, checkedId);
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
            startActivity(new Intent(Questionnaires4Activity.this, Questionnaires5Activity.class));
            finish();
        });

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
        if (answer5 != -1 && answer6 != -1) btnSubmit.setVisibility(Button.VISIBLE);
    }

    private boolean validateAnswers() {
        return answer5 != -1 && answer6 != -1;
    }

    private void saveAnswers() {
        getSharedPreferences("copd_prefs", MODE_PRIVATE).edit()
                .putInt("q5", answer5)
                .putInt("q6", answer6)
                .apply();
    }

    private static class LoadAnswersTask extends AsyncTask<Void, Void, String> {
        private final Questionnaires4Activity activity;

        LoadAnswersTask(Questionnaires4Activity a) { this.activity = a; }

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
                    int q5 = data.optInt("q5_activity_limitation", 0);
                    int q6 = data.optInt("q6_confidence_leaving_home", 0);
                    if (q5 > 0 && q5 <= activity.q5Group.getChildCount())
                        ((RadioButton) activity.q5Group.getChildAt(q5 - 1)).setChecked(true);
                    if (q6 > 0 && q6 <= activity.q6Group.getChildCount())
                        ((RadioButton) activity.q6Group.getChildAt(q6 - 1)).setChecked(true);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
