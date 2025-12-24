package com.simats.breathtrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import com.simats.breathtrack.R;


public class LoginActivity extends AppCompatActivity {

    Button btnDoctor, btnPatient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        btnDoctor = findViewById(R.id.btnDoctor);
        btnPatient = findViewById(R.id.btnPatient);

        // Doctor button click → Navigate to DoctorLoginActivity
        btnDoctor.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, DoctorLoginActivity.class);
            startActivity(intent);
        });

        // Patient button click → Go to PatientLoginActivity
        btnPatient.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, PatientLoginActivity.class);
            startActivity(intent);
        });
    }
}
