package com.simats.breathtrack;

import android.content.SharedPreferences;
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

public class CheckuptemperatureActivity extends BaseActivity {

    private TextView textTemperature;
    private int temperature = 100;
    private String patientId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkuptemperature);

        textTemperature = findViewById(R.id.text_temperature);
        ImageButton btnIncrease = findViewById(R.id.btnIncreaseTemp);
        ImageButton btnDecrease = findViewById(R.id.btnDecreaseTemp);
        Button btnNext = findViewById(R.id.btnNext);

        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        patientId = prefs.getString("patient_id", "");

        textTemperature.setText(String.valueOf(temperature));

        new FetchCheckupDataTask().execute(patientId); // ✅ fetch previous data

        final int MIN_TEMP = 30, MAX_TEMP = 120;

        btnIncrease.setOnClickListener(v -> {
            if (temperature < MAX_TEMP) {
                temperature++;
                textTemperature.setText(String.valueOf(temperature));
            }
        });

        btnDecrease.setOnClickListener(v -> {
            if (temperature > MIN_TEMP) {
                temperature--;
                textTemperature.setText(String.valueOf(temperature));
            }
        });

        btnNext.setOnClickListener(v -> {
            Intent intent = new Intent(CheckuptemperatureActivity.this, OxygenActivity.class);
            intent.putExtra("temperature", temperature);
            intent.putExtra("patient_id", patientId);
            startActivity(intent);
        });
    }

    // ✅ AsyncTask to load data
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
                    temperature = data.getInt("temperature");
                    textTemperature.setText(String.valueOf(temperature));
                }
            } catch (Exception e) {
                Toast.makeText(CheckuptemperatureActivity.this, "Error loading data", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
