package com.simats.breathtrack;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import com.simats.breathtrack.R;


import androidx.appcompat.app.AppCompatActivity;

public class PatientFormActivity extends BaseActivity {

    private TextView tvName, tvAge, tvGender, tvContact, tvEmail, tvAddress,
            tvCopd, tvDuration, tvSymptoms, tvMedications, tvAllergies, tvSmoking,
            tvDate, tvTime, tvMode;
    private ImageView ivBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_form);

        ivBack = findViewById(R.id.ivBack);
        tvName = findViewById(R.id.tvName);
        tvAge = findViewById(R.id.tvAge);
        tvGender = findViewById(R.id.tvGender);
        tvContact = findViewById(R.id.tvContact);
        tvEmail = findViewById(R.id.tvEmail);
        tvAddress = findViewById(R.id.tvAddress);
        tvCopd = findViewById(R.id.tvCopd);
        tvDuration = findViewById(R.id.tvDuration);
        tvSymptoms = findViewById(R.id.tvSymptoms);
        tvMedications = findViewById(R.id.tvMedications);
        tvAllergies = findViewById(R.id.tvAllergies);
        tvSmoking = findViewById(R.id.tvSmoking);
        tvDate = findViewById(R.id.tvDate);
        tvTime = findViewById(R.id.tvTime);
        tvMode = findViewById(R.id.tvMode);

        ivBack.setOnClickListener(v -> finish());

        // Get all data from intent
        String name = getIntent().getStringExtra("name");
        String age = getIntent().getStringExtra("age");
        String contact = getIntent().getStringExtra("contact");
        String gender = getIntent().getStringExtra("gender");
        String address = getIntent().getStringExtra("address");
        String email = getIntent().getStringExtra("email");
        String duration = getIntent().getStringExtra("durationSymptoms");
        String copd = getIntent().getStringExtra("copdConfirmed");
        String symptoms = getIntent().getStringExtra("symptoms");
        String medications = getIntent().getStringExtra("medications");
        String allergies = getIntent().getStringExtra("allergies");
        String smoking = getIntent().getStringExtra("smokingStatus");
        String preferredDate = getIntent().getStringExtra("preferredDate");
        String preferredTime = getIntent().getStringExtra("preferredTime");
        String consultationMode = getIntent().getStringExtra("consultationMode");

        // Display data
        tvName.setText("Name: " + name);
        tvAge.setText("Age: " + age);
        tvGender.setText("Gender: " + gender);
        tvContact.setText("Contact: " + contact);
        tvEmail.setText("Email: " + email);
        tvAddress.setText("Address: " + address);
        tvCopd.setText("COPD Diagnosis: " + copd);
        tvDuration.setText("Duration of symptoms: " + duration);
        tvSymptoms.setText("Current symptoms: " + symptoms);
        tvMedications.setText("Current medications: " + medications);
        tvAllergies.setText("Allergies: " + allergies);
        tvSmoking.setText("Smoking history: " + smoking);
        tvDate.setText("Preferred Date: " + preferredDate);
        tvTime.setText("Preferred Time: " + preferredTime);
        tvMode.setText("Mode of Consultation: " + consultationMode);
    }
}
