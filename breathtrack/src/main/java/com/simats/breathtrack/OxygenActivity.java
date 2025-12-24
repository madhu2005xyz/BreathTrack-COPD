package com.simats.breathtrack;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import com.simats.breathtrack.R;


public class OxygenActivity extends BaseActivity {

    private TextView oxygenCounterText;
    private int oxygenLevel = 100;
    private String patientId;
    private int temperature;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_oxygen);

        oxygenCounterText = findViewById(R.id.oxygenCounterText);
        ImageButton btnIncrease = findViewById(R.id.btnIncreaseOxygen);
        ImageButton btnDecrease = findViewById(R.id.btnDecreaseOxygen);
        Button btnNext = findViewById(R.id.btnNextOxygen);

        temperature = getIntent().getIntExtra("temperature", 100);
        patientId = getIntent().getStringExtra("patient_id");

        new FetchCheckupDataTask().execute(patientId);

        oxygenCounterText.setText(String.valueOf(oxygenLevel));

        btnIncrease.setOnClickListener(v -> {
            if (oxygenLevel < 150) {
                oxygenLevel++;
                oxygenCounterText.setText(String.valueOf(oxygenLevel));
            }
        });

        btnDecrease.setOnClickListener(v -> {
            if (oxygenLevel > 50) {
                oxygenLevel--;
                oxygenCounterText.setText(String.valueOf(oxygenLevel));
            }
        });

        btnNext.setOnClickListener(v -> {
            Intent intent = new Intent(OxygenActivity.this, LungFunctionActivity.class);
            intent.putExtra("temperature", temperature);
            intent.putExtra("oxygen_level", oxygenLevel);
            intent.putExtra("patient_id", patientId);
            startActivity(intent);
        });
    }

    private class FetchCheckupDataTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            try {
                URL url = new URL("http://14.139.187.229:8081/breathtrack/get_checkup.php?patient_id=" + params[0]);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                reader.close();
                conn.disconnect();
                return sb.toString();
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result == null) return;
            try {
                JSONObject json = new JSONObject(result);
                if (json.getBoolean("success")) {
                    JSONObject data = json.getJSONObject("data");
                    oxygenLevel = data.getInt("oxygen_level");
                    oxygenCounterText.setText(String.valueOf(oxygenLevel));
                }
            } catch (Exception e) {
                Toast.makeText(OxygenActivity.this, "Error loading data", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
