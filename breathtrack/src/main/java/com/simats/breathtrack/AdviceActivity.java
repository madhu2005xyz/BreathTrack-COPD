package com.simats.breathtrack;


import android.content.Intent;
import android.os.Bundle;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;


import androidx.appcompat.app.AppCompatActivity;

public class AdviceActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_advice);

        // Back arrow
        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            navigateToPatientDashboard();
        });

        // Card clicks
        FrameLayout cardCopd = findViewById(R.id.card_copd);
        FrameLayout cardMed = findViewById(R.id.card_medication);
        FrameLayout cardActivity = findViewById(R.id.card_activity);

        // Navigate to MyCOPDActivity
        cardCopd.setOnClickListener(v -> {
            Intent intent = new Intent(AdviceActivity.this, MyCOPDActivity.class);
            startActivity(intent);
        });

        // Navigate to MedicationDiaryActivity
        cardMed.setOnClickListener(v -> {
            Intent intent = new Intent(AdviceActivity.this, MyMedicationDiaryActivity.class);
            startActivity(intent);
        });

        // ✅ Navigate to VideosActivity instead of showing Toast
        cardActivity.setOnClickListener(v -> {
            Intent intent = new Intent(AdviceActivity.this, VideosActivity.class);
            startActivity(intent);
        });
    }

    private void navigateToPatientDashboard() {
        Intent intent = new Intent(AdviceActivity.this, PatientDashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        navigateToPatientDashboard();
    }
}
