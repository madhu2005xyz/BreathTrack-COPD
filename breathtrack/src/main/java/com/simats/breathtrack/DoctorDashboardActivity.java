package com.simats.breathtrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.simats.breathtrack.R;


import androidx.drawerlayout.widget.DrawerLayout;

public class DoctorDashboardActivity extends BaseActivity {

    private LinearLayout appointmentsLayout, patientListLayout, videosLayout;
    private ImageView backIcon, menuIcon, notificationIcon;
    private DrawerLayout drawerLayout;
    private TextView navProfile, navLogout, notificationBadge;
    private View navigationView;

    private int notificationCount = 3; // simats badge count

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_dashboard);

        initViews();
        updateNotificationBadge();

        // --- Dashboard Buttons ---
        appointmentsLayout.setOnClickListener(v ->
                startActivity(new Intent(DoctorDashboardActivity.this, AppointmentsActivity.class)));

        patientListLayout.setOnClickListener(v ->
                startActivity(new Intent(DoctorDashboardActivity.this, PatientListActivity.class)));

        videosLayout.setOnClickListener(v ->
                startActivity(new Intent(DoctorDashboardActivity.this, MyVideosActivity.class)));

        // --- Notifications ---
        notificationIcon.setOnClickListener(v -> {
            startActivity(new Intent(DoctorDashboardActivity.this, NotificationActivity.class));
            notificationCount = 0;
            updateNotificationBadge();
        });

        // --- Drawer Menu ---
        menuIcon.setOnClickListener(v -> drawerLayout.openDrawer(navigationView));

        navProfile.setOnClickListener(v -> {
            drawerLayout.closeDrawer(navigationView);
            startActivity(new Intent(DoctorDashboardActivity.this, ProfileActivity.class));
        });

        navLogout.setOnClickListener(v -> {
            drawerLayout.closeDrawer(navigationView);
            Toast.makeText(DoctorDashboardActivity.this, "Logged out", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(DoctorDashboardActivity.this, DoctorLoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void initViews() {
        appointmentsLayout = findViewById(R.id.appointmentsLayout);
        patientListLayout = findViewById(R.id.patientListLayout);
        videosLayout = findViewById(R.id.videosLayout);
        menuIcon = findViewById(R.id.menuIcon);
        notificationIcon = findViewById(R.id.notificationIcon);
        backIcon = findViewById(R.id.backIcon);
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        navProfile = findViewById(R.id.navProfile);
        navLogout = findViewById(R.id.navLogout);
        notificationBadge = findViewById(R.id.notificationBadge);
    }

    private void updateNotificationBadge() {
        if (notificationCount > 0) {
            notificationBadge.setText(String.valueOf(notificationCount));
            notificationBadge.setVisibility(View.VISIBLE);
        } else {
            notificationBadge.setVisibility(View.GONE);
        }
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(navigationView)) {
            drawerLayout.closeDrawer(navigationView);
        } else {
            super.onBackPressed();
        }
    }
}
