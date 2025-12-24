package com.simats.breathtrack;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.simats.breathtrack.R;


import androidx.drawerlayout.widget.DrawerLayout;

public class PatientDashboardActivity extends BaseActivity {

    private DrawerLayout drawerLayout;
    private View drawerView;
    private TextView tvWelcomeName; // 👈 for displaying patient's name
    private String patientId, patientName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_dashboard);

        drawerLayout = findViewById(R.id.drawer_layout);
        drawerView = findViewById(R.id.sidebar);
        ImageView ivSidebar = findViewById(R.id.ivSidebarToggle);
        tvWelcomeName = findViewById(R.id.tvWelcomeName); // 👈 Add this in XML

        // 🔹 Load logged-in patient info
        SharedPreferences prefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        patientId = prefs.getString("patient_id", "");
        patientName = prefs.getString("name", "Patient");

        // 👋 Display welcome message
        tvWelcomeName.setText("Welcome, " + patientName + "!");

        // --- Sidebar toggle ---
        ivSidebar.setOnClickListener(v -> {
            if (drawerLayout.isDrawerOpen(drawerView)) {
                drawerLayout.closeDrawer(drawerView);
            } else {
                drawerLayout.openDrawer(drawerView);
            }
        });

        // --- Sidebar: Profile ---
        LinearLayout sidebarProfile = findViewById(R.id.sidebarProfile);
        sidebarProfile.setOnClickListener(v -> {
            drawerLayout.closeDrawer(drawerView);
            Intent i = new Intent(PatientDashboardActivity.this, PatientProfileActivity.class);
            i.putExtra("PATIENT_ID", patientId); // ✅ Pass logged-in patient ID
            startActivity(i);
        });

        // --- Sidebar: Appointments ---
        LinearLayout sidebarAppointments = findViewById(R.id.sidebarAppointments);
        sidebarAppointments.setOnClickListener(v -> {
            drawerLayout.closeDrawer(drawerView);
            Intent i = new Intent(PatientDashboardActivity.this, AppointmentFormActivity.class);
            i.putExtra("PATIENT_ID", patientId);
            startActivity(i);
        });

        // --- Sidebar: Logout ---
        LinearLayout sidebarLogout = findViewById(R.id.sidebarLogout);
        sidebarLogout.setOnClickListener(v -> {
            drawerLayout.closeDrawer(drawerView);

            // ✅ Clear session
            SharedPreferences.Editor editor = prefs.edit();
            editor.clear();
            editor.apply();

            // Redirect to login
            Intent intent = new Intent(PatientDashboardActivity.this, PatientLoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // --- Dashboard buttons ---
        setupMainButtons();
    }

    private void setupMainButtons() {
        // 🔹 Checkup
        LinearLayout btnCheckup = findViewById(R.id.btnCheckup);
        ImageView checkupIcon = findViewById(R.id.checkup_icon);
        View.OnClickListener checkupListener = v -> {
            Intent i = new Intent(PatientDashboardActivity.this, CheckuptemperatureActivity.class);
            i.putExtra("PATIENT_ID", patientId);
            startActivity(i);
        };
        btnCheckup.setOnClickListener(checkupListener);
        checkupIcon.setOnClickListener(checkupListener);

        // 🔹 Questionnaires
        LinearLayout btnQuestionnaires = findViewById(R.id.btnQuestionnaires);
        ImageView questionnairesIcon = findViewById(R.id.questionnaires_icon);
        View.OnClickListener questionnaireListener = v -> {
            Intent i = new Intent(PatientDashboardActivity.this, QuestionnairesActivity.class);
            i.putExtra("PATIENT_ID", patientId);
            startActivity(i);
        };
        btnQuestionnaires.setOnClickListener(questionnaireListener);
        questionnairesIcon.setOnClickListener(questionnaireListener);

        // 🔹 Advice
        LinearLayout btnAdvice = findViewById(R.id.btnAdvice);
        btnAdvice.setOnClickListener(v -> {
            Intent i = new Intent(PatientDashboardActivity.this, AdviceActivity.class);
            i.putExtra("PATIENT_ID", patientId);
            startActivity(i);
        });
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(drawerView)) {
            drawerLayout.closeDrawer(drawerView);
        } else {
            super.onBackPressed();
        }
    }
}
