package com.simats.breathtrack;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import com.simats.breathtrack.R;
import androidx.appcompat.app.AppCompatActivity;

public class SubmitPatientReportActivity extends BaseActivity {

    ImageView backButton, profileIcon;
    Button btnPFTValues, btnABGReport, btnMedicationDiary;
    TextView tvTitle;

    String patientId;
    String patientName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_submit_patient_report);

        backButton = findViewById(R.id.backButton);
        profileIcon = findViewById(R.id.profileIcon);
        btnPFTValues = findViewById(R.id.btnPFTValues);
        btnABGReport = findViewById(R.id.btnABGReport);
        btnMedicationDiary = findViewById(R.id.btnMedicationDiary);
        tvTitle = findViewById(R.id.tvTitle);

        // Get patient info from Intent (may be null)
        Intent intent = getIntent();
        patientId = intent.getStringExtra("patient_id");
        patientName = intent.getStringExtra("patient_name");

        // ✅ Only save non-empty values to SharedPreferences (prevents accidental clearing)
        if (patientId != null && !patientId.isEmpty()) {
            SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("patient_id", patientId);
            if (patientName != null && !patientName.isEmpty()) {
                editor.putString("patient_name", patientName);
            }
            editor.apply();
        } else {
            // If intent didn't contain patientId, fall back to existing prefs
            SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
            if (patientId == null || patientId.isEmpty()) {
                patientId = prefs.getString("patient_id", "");
            }
            if (patientName == null || patientName.isEmpty()) {
                patientName = prefs.getString("patient_name", "");
            }
        }

        // Update UI title if we have a name
        if (patientName != null && !patientName.isEmpty()) {
            tvTitle.setText("Submit Report for " + patientName);
        }

        backButton.setOnClickListener(v -> finish());

        // Pass patient_id explicitly to child activities
        btnPFTValues.setOnClickListener(v -> {
            Intent i = new Intent(SubmitPatientReportActivity.this, PFTValuesActivity.class);
            i.putExtra("patient_id", patientId);
            i.putExtra("patient_name", patientName);
            startActivity(i);
        });

        btnABGReport.setOnClickListener(v -> {
            Intent i = new Intent(SubmitPatientReportActivity.this, ABGReportActivity.class);
            i.putExtra("patient_id", patientId);
            i.putExtra("patient_name", patientName);
            startActivity(i);
        });

        btnMedicationDiary.setOnClickListener(v -> {
            Intent i = new Intent(SubmitPatientReportActivity.this, MedicationDiaryActivity.class);
            i.putExtra("patient_id", patientId);
            i.putExtra("patient_name", patientName);
            startActivity(i);
        });
    }
}
