package com.simats.breathtrack;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.*;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import com.simats.breathtrack.R;

public class Questionnaires2Activity extends BaseActivity {

    private RadioGroup q1Group, q2Group;
    private Button btnSubmit, btnNext;
    private ImageButton btnBack2;
    private int answer1 = -1, answer2 = -1;
    private static final String LOAD_URL = "http://14.139.187.229:8081/breathtrack/get_questionnaires.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_questionnaires2);

        q1Group = findViewById(R.id.q1Group);
        q2Group = findViewById(R.id.q2Group);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnNext = findViewById(R.id.btnNext2);
        btnBack2 = findViewById(R.id.btnBack2);

        btnSubmit.setVisibility(Button.GONE);
        btnNext.setVisibility(Button.GONE);

        btnBack2.setOnClickListener(v -> {
            startActivity(new Intent(this, QuestionnairesActivity.class));
            finish();
        });

        q1Group.setOnCheckedChangeListener((group, id) -> { answer1 = getAnswer(group, id); updateButtons(); });
        q2Group.setOnCheckedChangeListener((group, id) -> { answer2 = getAnswer(group, id); updateButtons(); });

        btnSubmit.setOnClickListener(v -> {
            if (answer1 != -1 && answer2 != -1) {
                saveAnswers();
                Toast.makeText(this, "Answers saved!", Toast.LENGTH_SHORT).show();
                btnSubmit.setVisibility(Button.GONE);
                btnNext.setVisibility(Button.VISIBLE);
            } else Toast.makeText(this, "Please answer all.", Toast.LENGTH_SHORT).show();
        });

        btnNext.setOnClickListener(v -> {
            startActivity(new Intent(this, Questionnaires3Activity.class));
            finish();
        });

        new LoadAnswersTask(this).execute();
    }

    private int getAnswer(RadioGroup g, int id) {
        if (id == -1) return -1;
        RadioButton rb = findViewById(id);
        return g.indexOfChild(rb) + 1;
    }

    private void updateButtons() {
        if (answer1 != -1 && answer2 != -1) btnSubmit.setVisibility(Button.VISIBLE);
    }

    private void saveAnswers() {
        getSharedPreferences("copd_prefs", MODE_PRIVATE).edit()
                .putInt("q1", answer1).putInt("q2", answer2).apply();
    }

    private static class LoadAnswersTask extends AsyncTask<Void, Void, String> {
        private final Questionnaires2Activity a;
        LoadAnswersTask(Questionnaires2Activity act) { this.a = act; }

        @Override
        protected String doInBackground(Void... v) {
            try {
                SharedPreferences prefs = a.getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
                String pid = prefs.getString("patient_id", "");
                JSONObject json = new JSONObject();
                json.put("patient_id", pid);
                URL url = new URL(LOAD_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setDoOutput(true);
                OutputStream os = conn.getOutputStream();
                os.write(json.toString().getBytes());
                os.close();
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder(); String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close(); conn.disconnect();
                return sb.toString();
            } catch (Exception e) { return ""; }
        }

        @Override
        protected void onPostExecute(String res) {
            try {
                JSONObject r = new JSONObject(res);
                if (r.optString("status").equals("success")) {
                    JSONObject d = r.getJSONObject("data");
                    int q1 = d.optInt("q1_cough", 0);
                    int q2 = d.optInt("q2_phlegm", 0);
                    if (q1 > 0 && q1 <= a.q1Group.getChildCount())
                        ((RadioButton) a.q1Group.getChildAt(q1 - 1)).setChecked(true);
                    if (q2 > 0 && q2 <= a.q2Group.getChildCount())
                        ((RadioButton) a.q2Group.getChildAt(q2 - 1)).setChecked(true);
                }
            } catch (Exception ignored) {}
        }
    }
}
