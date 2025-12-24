package com.simats.breathtrack;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.LayoutRes;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.simats.breathtrack.R;


public class BaseActivity extends AppCompatActivity {

    private TextView textHome, textProfile, textLogout;
    private String userType; // "doctor" or "patient"

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        super.setContentView(R.layout.activity_base);

        // Load user type from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        userType = prefs.getString("userType", null);

        // 🔹 Safety: fallback to "patient" only if nothing saved
        if (userType == null) {
            userType = "patient";
        }

        setupBottomBar();
    }

    @Override
    public void setContentView(@LayoutRes int layoutResID) {
        FrameLayout frameLayout = findViewById(R.id.baseContent);
        if (frameLayout != null) {
            getLayoutInflater().inflate(layoutResID, frameLayout, true);
        }
    }

    private void setupBottomBar() {
        textHome = findViewById(R.id.textHome);
        textProfile = findViewById(R.id.textProfile);
        textLogout = findViewById(R.id.textLogout);

        findViewById(R.id.menuHome).setOnClickListener(v -> {
            showText(textHome);
            navigateToHome();
        });

        findViewById(R.id.menuProfile).setOnClickListener(v -> {
            showText(textProfile);
            navigateToProfile();
        });

        findViewById(R.id.menuLogout).setOnClickListener(v -> {
            showText(textLogout);
            navigateToLogout();
        });
    }

    private void showText(TextView textView) {
        textHome.setVisibility(TextView.GONE);
        textProfile.setVisibility(TextView.GONE);
        textLogout.setVisibility(TextView.GONE);

        textView.setVisibility(TextView.VISIBLE);
        textView.postDelayed(() -> textView.setVisibility(TextView.GONE), 1500);
    }

    // --------------------------------------------------------------------
    // NAVIGATION METHODS
    // --------------------------------------------------------------------
    private void navigateToHome() {
        Intent intent;

        if (isDoctorActivity()) {
            intent = new Intent(this, DoctorDashboardActivity.class);
        } else if (isPatientActivity()) {
            intent = new Intent(this, PatientDashboardActivity.class);
        } else {
            intent = new Intent(this, PatientDashboardActivity.class);
        }

        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void navigateToProfile() {
        Intent intent;

        if (isDoctorActivity()) {
            intent = new Intent(this, ProfileActivity.class);
        } else if (isPatientActivity()) {
            intent = new Intent(this, PatientProfileActivity.class);
        } else {
            intent = new Intent(this, PatientProfileActivity.class);
        }

        startActivity(intent);
    }

    // --------------------------------------------------------------------
    // UPDATED LOGOUT WITH CONFIRMATION DIALOG
    // --------------------------------------------------------------------
    private void navigateToLogout() {

        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setCancelable(true)
                .setPositiveButton("Yes", (dialog, which) -> {

                    // Clear session
                    SharedPreferences.Editor editor = getSharedPreferences("UserSession", MODE_PRIVATE).edit();
                    editor.clear();
                    editor.apply();

                    Intent intent;
                    if (isDoctorActivity()) {
                        intent = new Intent(this, DoctorLoginActivity.class);
                    } else {
                        intent = new Intent(this, PatientLoginActivity.class);
                    }

                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show();
    }

    // --------------------------------------------------------------------
    // USER TYPE CHECK HELPERS
    // --------------------------------------------------------------------
    private boolean isDoctorActivity() {
        return (this instanceof DoctorDashboardActivity ||
                this instanceof ProfileActivity ||
                this instanceof AppointmentsActivity ||
                this instanceof PatientListActivity ||
                this instanceof ABGReportActivity ||
                this instanceof PFTValuesActivity ||
                this instanceof SubmitPatientReportActivity ||
                this instanceof NotificationActivity ||
                this instanceof MyVideosActivity ||
                this instanceof UploadVideoActivity ||
                this instanceof PatientDetailActivity ||
                this instanceof PatientFormActivity ||
                this instanceof NotificationActivity && "doctor".equalsIgnoreCase(userType));
    }

    private boolean isPatientActivity() {
        return (this instanceof PatientDashboardActivity ||
                this instanceof PatientProfileActivity ||
                this instanceof PFTValuesActivity ||
                this instanceof ABGReportActivity ||
                this instanceof CheckuptemperatureActivity && "patient".equalsIgnoreCase(userType));
    }
}
