package com.simats.breathtrack;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import com.simats.breathtrack.R;


public class MedicationDiaryActivity extends AppCompatActivity {

    LinearLayout medicineListLayout;
    EditText remarkEditText;
    Button submitButton;
    ImageView backIcon;
    ArrayList<String> selectedMedicines = new ArrayList<>();

    String patientId = "";
    String patientName = "";

    String[] medicines = {
            "MDI Glycohale FB (LABA + LAMA + ICS) - Formoterol fumarate 6 mcg, Glycopyrronium 12.5 mcg and budesonide 200 mcg",
            "MDI Budamate (LABA + ICS) - Formoterol fumarate 6 mcg and budesonide 200/400 mcg",
            "MDI Duolin (SABA + SAMA) - Levosalbutamol 50 mcg and ipratropium bromide 20 mcg",
            "MDI Trimium (LABA + LAMA + ICS) - Formoterol fumarate 6 mcg, tiotropium bromide 9 mcg and cyclosonide 200 mcg",
            "MDI Tiova (LAMA) - Tiotropium bromide 9 mcg",
            "MDI Forglyn (LABA + LAMA) - Formoterol fumarate 4.8 mcg and glycopyrrolate 9 mcg"
    };

    private static final String SAVE_URL = "http://14.139.187.229:8081/breathtrack/save_medication_diary.php";
    private static final String FETCH_URL = "http://14.139.187.229:8081/breathtrack/get_medication_diary.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medication_diary);

        medicineListLayout = findViewById(R.id.medicineListLayout);
        remarkEditText = findViewById(R.id.remarkEditText);
        submitButton = findViewById(R.id.submitButton);
        backIcon = findViewById(R.id.backIcon);

        // ✅ Get patient_id and name from Intent or SharedPreferences
        Intent intent = getIntent();
        patientId = intent.getStringExtra("patient_id");
        patientName = intent.getStringExtra("patient_name");

        if (patientId == null || patientId.isEmpty()) {
            SharedPreferences prefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
            patientId = prefs.getString("patient_id", "");
            patientName = prefs.getString("patient_name", "");
        }

        if (patientId == null || patientId.isEmpty()) {
            Toast.makeText(this, "Patient ID not found. Please go back and select a patient.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // 🔙 Back icon action
        backIcon.setOnClickListener(v -> {
            Intent i = new Intent(MedicationDiaryActivity.this, SubmitPatientReportActivity.class);
            i.putExtra("patient_id", patientId);
            i.putExtra("patient_name", patientName);
            startActivity(i);
            finish();
        });

        // Dynamically add medicine items
        for (String med : medicines) {
            addMedicineItem(med);
        }

        // ✅ Fetch previously saved data for this patient
        new FetchMedicationTask(patientId).execute();

        // ✅ On submit click
        submitButton.setOnClickListener(v -> {
            // ✅ Refresh selected medicines by checking all icons dynamically
            selectedMedicines.clear();
            for (int i = 0; i < medicineListLayout.getChildCount(); i++) {
                LinearLayout item = (LinearLayout) medicineListLayout.getChildAt(i);
                String medName = (String) item.getTag();
                ImageView icon = (ImageView) item.getChildAt(0);
                if (icon.getTag() != null && icon.getTag().equals("checked")) {
                    selectedMedicines.add(medName);
                }
            }

            if (selectedMedicines.isEmpty()) {
                Toast.makeText(this, "Please select at least one medicine", Toast.LENGTH_SHORT).show();
                return;
            }

            String remarks = remarkEditText.getText().toString().trim();
            new SaveMedicationTask(selectedMedicines, remarks, patientId, patientName).execute();
        });
    }

    private void addMedicineItem(String medicineName) {
        LinearLayout itemLayout = new LinearLayout(this);
        itemLayout.setOrientation(LinearLayout.HORIZONTAL);
        itemLayout.setGravity(Gravity.CENTER_VERTICAL);
        itemLayout.setPadding(0, 16, 0, 16);

        ImageView circleIcon = new ImageView(this);
        circleIcon.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_circle_outline));
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(55, 55);
        circleIcon.setLayoutParams(iconParams);
        circleIcon.setTag("unchecked");

        TextView medicineText = new TextView(this);
        medicineText.setText(medicineName);
        medicineText.setTextColor(ContextCompat.getColor(this, android.R.color.black));
        medicineText.setTextSize(14);
        medicineText.setPadding(16, 0, 0, 0);

        circleIcon.setOnClickListener(v -> {
            if ("unchecked".equals(circleIcon.getTag())) {
                circleIcon.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_check_circle_green));
                circleIcon.setTag("checked");
            } else {
                circleIcon.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_circle_outline));
                circleIcon.setTag("unchecked");
            }
        });

        itemLayout.setTag(medicineName);
        itemLayout.addView(circleIcon);
        itemLayout.addView(medicineText);
        medicineListLayout.addView(itemLayout);
    }

    private class FetchMedicationTask extends AsyncTask<Void, Void, String> {
        String patientId;
        FetchMedicationTask(String pid) { this.patientId = pid; }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL(FETCH_URL + "?patient_id=" + patientId);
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
                return "{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONObject obj = new JSONObject(result);
                if ("success".equals(obj.optString("status"))) {
                    JSONArray medArray = obj.getJSONArray("medicines");
                    String remarks = obj.optString("remarks", "");
                    remarkEditText.setText(remarks);
                    selectedMedicines.clear();
                    for (int i = 0; i < medArray.length(); i++) {
                        selectedMedicines.add(medArray.getString(i));
                    }

                    // ✅ Mark visually + tag state properly
                    for (int i = 0; i < medicineListLayout.getChildCount(); i++) {
                        LinearLayout item = (LinearLayout) medicineListLayout.getChildAt(i);
                        String medName = (String) item.getTag();
                        ImageView icon = (ImageView) item.getChildAt(0);
                        if (selectedMedicines.contains(medName)) {
                            icon.setImageDrawable(ContextCompat.getDrawable(MedicationDiaryActivity.this, R.drawable.ic_check_circle_green));
                            icon.setTag("checked");
                        } else {
                            icon.setImageDrawable(ContextCompat.getDrawable(MedicationDiaryActivity.this, R.drawable.ic_circle_outline));
                            icon.setTag("unchecked");
                        }
                    }

                } else if ("not_found".equals(obj.optString("status"))) {
                    Toast.makeText(MedicationDiaryActivity.this, "No previous record found", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(MedicationDiaryActivity.this, "Error loading data", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private class SaveMedicationTask extends AsyncTask<Void, Void, String> {
        ArrayList<String> medicines;
        String remarks, patientId, patientName;

        SaveMedicationTask(ArrayList<String> meds, String rem, String pid, String pname) {
            this.medicines = meds;
            this.remarks = rem;
            this.patientId = pid;
            this.patientName = pname;
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL(SAVE_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setDoOutput(true);

                JSONObject json = new JSONObject();
                json.put("patient_id", patientId);
                json.put("remarks", remarks);
                json.put("medicines", new JSONArray(medicines));

                OutputStreamWriter writer = new OutputStreamWriter(conn.getOutputStream(), "UTF-8");
                writer.write(json.toString());
                writer.flush();
                writer.close();

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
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
                JSONObject res = new JSONObject(result);
                String status = res.optString("status");
                String message = res.optString("message");

                Toast.makeText(MedicationDiaryActivity.this, message, Toast.LENGTH_LONG).show();

                if ("success".equals(status)) {
                    // ✅ Go back to SubmitPatientReportActivity after saving
                    Intent intent = new Intent(MedicationDiaryActivity.this, SubmitPatientReportActivity.class);
                    intent.putExtra("patient_id", patientId);
                    intent.putExtra("patient_name", patientName);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                }

            } catch (Exception e) {
                Toast.makeText(MedicationDiaryActivity.this, "Unexpected server response", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
