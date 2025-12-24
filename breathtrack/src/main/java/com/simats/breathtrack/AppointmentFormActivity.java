package com.simats.breathtrack;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Calendar;
import com.simats.breathtrack.R;


public class AppointmentFormActivity extends BaseActivity {

    private EditText etName, etAge, etContact, etEmail, etAddress, etDuration, etMedications, etAllergies, etDate;
    private RadioGroup rgGender;
    private CheckBox cbCopdYes, cbSymptom1, cbSymptom2, cbSymptom3, cbSymptom4, cbSymptom5, cbSymptom6;
    private CheckBox cbSmoker, cbFormerSmoker, cbNeverSmoked;
    private CheckBox cbMorning, cbAfternoon, cbEvening, cbInPerson, cbOnline;
    private Button btnSubmit;
    private ImageView btnBack;

    private static final String SUBMIT_URL = "http://14.139.187.229:8081/breathtrack/submit_appointment.php";
    private static final String FETCH_URL = "http://14.139.187.229:8081/breathtrack/get_appointment.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointment_form);

        // Initialize views
        etName = findViewById(R.id.etName);
        etAge = findViewById(R.id.etAge);
        etContact = findViewById(R.id.etContact);
        etEmail = findViewById(R.id.etEmail);
        etAddress = findViewById(R.id.etAddress);
        etDuration = findViewById(R.id.etDuration);
        etMedications = findViewById(R.id.etMedications);
        etAllergies = findViewById(R.id.etAllergies);
        etDate = findViewById(R.id.etDate);
        rgGender = findViewById(R.id.rgGender);
        cbCopdYes = findViewById(R.id.cbCopdYes);
        cbSymptom1 = findViewById(R.id.cbSymptom1);
        cbSymptom2 = findViewById(R.id.cbSymptom2);
        cbSymptom3 = findViewById(R.id.cbSymptom3);
        cbSymptom4 = findViewById(R.id.cbSymptom4);
        cbSymptom5 = findViewById(R.id.cbSymptom5);
        cbSymptom6 = findViewById(R.id.cbSymptom6);
        cbSmoker = findViewById(R.id.cbSmoker);
        cbFormerSmoker = findViewById(R.id.cbFormerSmoker);
        cbNeverSmoked = findViewById(R.id.cbNeverSmoked);
        cbMorning = findViewById(R.id.cbMorning);
        cbAfternoon = findViewById(R.id.cbAfternoon);
        cbEvening = findViewById(R.id.cbEvening);
        cbInPerson = findViewById(R.id.cbInPerson);
        cbOnline = findViewById(R.id.cbOnline);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
        etDate.setOnClickListener(v -> showDatePicker());

        // Exclusive smoking checkboxes
        cbSmoker.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                cbFormerSmoker.setChecked(false);
                cbNeverSmoked.setChecked(false);
            }
        });
        cbFormerSmoker.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                cbSmoker.setChecked(false);
                cbNeverSmoked.setChecked(false);
            }
        });
        cbNeverSmoked.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                cbSmoker.setChecked(false);
                cbFormerSmoker.setChecked(false);
            }
        });

        // Fetch existing data
        SharedPreferences userPrefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String patientId = userPrefs.getString("patient_id", "");
        if (!patientId.isEmpty()) {
            new FetchAppointmentTask(this, patientId).execute();
        }

        btnSubmit.setOnClickListener(v -> {
            if (validateInputs()) {
                saveToLocal();
                new SubmitAppointmentTask(this).execute();
            }
        });
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dpd = new DatePickerDialog(this,
                (view, year1, month1, dayOfMonth) ->
                        etDate.setText(String.format("%04d-%02d-%02d", year1, month1 + 1, dayOfMonth)),
                year, month, day);
        dpd.show();
    }

    // ✅ Input validation (includes phone, email, address)
// ✅ Input validation (strict name & email validation)
    // ✅ Strict Input validation for Name and Email
    private boolean validateInputs() {
        String name = etName.getText().toString().trim();
        String age = etAge.getText().toString().trim();
        String contact = etContact.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String duration = etDuration.getText().toString().trim();
        String date = etDate.getText().toString().trim();

        // ✅ STRICT Name Validation — Only alphabets and spaces (no numbers, no special characters)
        if (name.isEmpty()) {
            etName.setError("Please enter your name");
            etName.requestFocus();
            return false;
        }
        if (!name.matches("^[A-Za-z ]+$")) {
            etName.setError("Name can only contain letters and spaces");
            etName.requestFocus();
            return false;
        }

        if (age.isEmpty()) {
            etAge.setError("Please enter your age");
            etAge.requestFocus();
            return false;
        }

        // ✅ Phone validation
        if (contact.isEmpty() || !contact.matches("^[6-9]\\d{9}$")) {
            etContact.setError("Enter a valid 10-digit phone number");
            etContact.requestFocus();
            return false;
        }

        // ✅ STRICT Email Validation — Only proper email format (letters/numbers before @, proper domain)
        // Pattern: abc@gmail.com ✅ | abc@gmail123.com ❌
        String strictEmailRegex = "^[A-Za-z0-9]+([._-][A-Za-z0-9]+)*@[A-Za-z]+\\.[A-Za-z]{2,}$";
        if (email.isEmpty()) {
            etEmail.setError("Please enter your email");
            etEmail.requestFocus();
            return false;
        }
        if (!email.matches(strictEmailRegex)) {
            etEmail.setError("Enter a valid email (e.g., abc@gmail.com)");
            etEmail.requestFocus();
            return false;
        }

        // ✅ Address validation
        if (address.isEmpty() || address.length() < 5) {
            etAddress.setError("Enter a valid address (min 5 characters)");
            etAddress.requestFocus();
            return false;
        }

        if (duration.isEmpty()) {
            etDuration.setError("Please specify symptom duration");
            etDuration.requestFocus();
            return false;
        }

        if (date.isEmpty()) {
            etDate.setError("Please select a preferred date");
            etDate.requestFocus();
            return false;
        }

        if (rgGender.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select your gender", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!cbCopdYes.isChecked()) {
            Toast.makeText(this, "Please confirm if you have COPD", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!(cbSymptom1.isChecked() || cbSymptom2.isChecked() || cbSymptom3.isChecked() ||
                cbSymptom4.isChecked() || cbSymptom5.isChecked() || cbSymptom6.isChecked())) {
            Toast.makeText(this, "Please select at least one symptom", Toast.LENGTH_SHORT).show();
            return false;
        }

        int smokeCount = 0;
        if (cbSmoker.isChecked()) smokeCount++;
        if (cbFormerSmoker.isChecked()) smokeCount++;
        if (cbNeverSmoked.isChecked()) smokeCount++;
        if (smokeCount == 0) {
            Toast.makeText(this, "Please select your smoking status", Toast.LENGTH_SHORT).show();
            return false;
        } else if (smokeCount > 1) {
            Toast.makeText(this, "Please select only one smoking status", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!(cbMorning.isChecked() || cbAfternoon.isChecked() || cbEvening.isChecked())) {
            Toast.makeText(this, "Please select at least one preferred time slot", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!(cbInPerson.isChecked() || cbOnline.isChecked())) {
            Toast.makeText(this, "Please select at least one consultation mode", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void saveToLocal() {
        SharedPreferences prefs = getSharedPreferences("appointment_prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString("name", etName.getText().toString().trim());
        editor.putString("age", etAge.getText().toString().trim());
        editor.putString("contact", etContact.getText().toString().trim());
        editor.putString("email", etEmail.getText().toString().trim());
        editor.putString("address", etAddress.getText().toString().trim());
        editor.putString("duration", etDuration.getText().toString().trim());
        editor.putString("medications", etMedications.getText().toString().trim());
        editor.putString("allergies", etAllergies.getText().toString().trim());
        editor.putString("preferred_date", etDate.getText().toString().trim());

        int selectedGenderId = rgGender.getCheckedRadioButtonId();
        RadioButton rb = findViewById(selectedGenderId);
        editor.putString("gender", rb != null ? rb.getText().toString() : "Other");

        editor.putBoolean("copd_confirmed", cbCopdYes.isChecked());
        editor.putBoolean("symptom1", cbSymptom1.isChecked());
        editor.putBoolean("symptom2", cbSymptom2.isChecked());
        editor.putBoolean("symptom3", cbSymptom3.isChecked());
        editor.putBoolean("symptom4", cbSymptom4.isChecked());
        editor.putBoolean("symptom5", cbSymptom5.isChecked());
        editor.putBoolean("symptom6", cbSymptom6.isChecked());
        editor.putBoolean("smoker", cbSmoker.isChecked());
        editor.putBoolean("former_smoker", cbFormerSmoker.isChecked());
        editor.putBoolean("never_smoked", cbNeverSmoked.isChecked());
        editor.putBoolean("morning", cbMorning.isChecked());
        editor.putBoolean("afternoon", cbAfternoon.isChecked());
        editor.putBoolean("evening", cbEvening.isChecked());
        editor.putBoolean("in_person", cbInPerson.isChecked());
        editor.putBoolean("online", cbOnline.isChecked());
        editor.apply();
    }

    // 🔹 Fetch Appointment Data
    private static class FetchAppointmentTask extends AsyncTask<Void, Void, String> {
        private final Context context;
        private final String patientId;

        FetchAppointmentTask(Context ctx, String patientId) {
            this.context = ctx;
            this.patientId = patientId;
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL(FETCH_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setDoOutput(true);

                JSONObject json = new JSONObject();
                json.put("patient_id", patientId);

                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                writer.write(json.toString());
                writer.flush();
                writer.close();
                os.close();

                InputStream is = conn.getResponseCode() < HttpURLConnection.HTTP_BAD_REQUEST ?
                        conn.getInputStream() : conn.getErrorStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                reader.close();
                conn.disconnect();

                return sb.toString();

            } catch (Exception e) {
                e.printStackTrace();
                return "{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONObject response = new JSONObject(result);
                if (!response.getString("status").equals("success")) {
                    Toast.makeText(context, response.optString("message"), Toast.LENGTH_SHORT).show();
                    return;
                }

                JSONObject data = response.getJSONObject("appointment");
                AppointmentFormActivity activity = (AppointmentFormActivity) context;

                activity.etName.setText(data.optString("name", ""));
                activity.etAge.setText(String.valueOf(data.optInt("age", 0)));
                activity.etContact.setText(data.optString("contact", ""));
                activity.etEmail.setText(data.optString("email", ""));
                activity.etAddress.setText(data.optString("address", ""));
                activity.etDuration.setText(data.optString("duration_symptoms", ""));
                activity.etMedications.setText(data.optString("medications", ""));
                activity.etAllergies.setText(data.optString("allergies", ""));
                activity.etDate.setText(data.optString("preferred_date", ""));

                String gender = data.optString("gender", "Other");
                if (gender.equalsIgnoreCase("Male"))
                    ((RadioButton) activity.findViewById(R.id.rbMale)).setChecked(true);
                else if (gender.equalsIgnoreCase("Female"))
                    ((RadioButton) activity.findViewById(R.id.rbFemale)).setChecked(true);

                activity.cbCopdYes.setChecked(data.optInt("copd_confirmed", 0) == 1);

                String smoke = data.optString("smoking_status", "Never Smoked");
                activity.cbSmoker.setChecked(smoke.equalsIgnoreCase("Current Smoker"));
                activity.cbFormerSmoker.setChecked(smoke.equalsIgnoreCase("Former Smoker"));
                activity.cbNeverSmoked.setChecked(smoke.equalsIgnoreCase("Never Smoked"));

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(context, "Error loading data", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // 🔹 Submit Appointment
    private static class SubmitAppointmentTask extends AsyncTask<Void, Void, String> {
        private final Context context;

        SubmitAppointmentTask(Context ctx) {
            this.context = ctx;
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                SharedPreferences prefs = context.getSharedPreferences("appointment_prefs", Context.MODE_PRIVATE);
                SharedPreferences userPrefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
                String patientId = userPrefs.getString("patient_id", "");

                if (patientId.isEmpty()) {
                    return "{\"status\":\"error\",\"message\":\"Missing patient_id. Please login again.\"}";
                }

                JSONObject json = new JSONObject();
                json.put("patient_id", patientId);
                json.put("name", prefs.getString("name", ""));
                json.put("age", prefs.getString("age", ""));
                json.put("contact", prefs.getString("contact", ""));
                json.put("email", prefs.getString("email", ""));
                json.put("address", prefs.getString("address", ""));
                json.put("duration_symptoms", prefs.getString("duration", ""));
                json.put("medications", prefs.getString("medications", ""));
                json.put("allergies", prefs.getString("allergies", ""));
                json.put("preferred_date", prefs.getString("preferred_date", ""));
                json.put("gender", prefs.getString("gender", "Other"));
                json.put("copd_confirmed", prefs.getBoolean("copd_confirmed", false));

                JSONArray symptoms = new JSONArray();
                if (prefs.getBoolean("symptom1", false)) symptoms.put("Shortness of breath");
                if (prefs.getBoolean("symptom2", false)) symptoms.put("Persistent cough");
                if (prefs.getBoolean("symptom3", false)) symptoms.put("Wheezing");
                if (prefs.getBoolean("symptom4", false)) symptoms.put("Chest tightness");
                if (prefs.getBoolean("symptom5", false)) symptoms.put("Fatigue");
                if (prefs.getBoolean("symptom6", false)) symptoms.put("Other");
                json.put("symptoms", symptoms);

                String smokingStatus = "Never Smoked";
                if (prefs.getBoolean("smoker", false)) smokingStatus = "Current Smoker";
                else if (prefs.getBoolean("former_smoker", false)) smokingStatus = "Former Smoker";
                json.put("smoking_status", smokingStatus);

                JSONArray preferredTime = new JSONArray();
                if (prefs.getBoolean("morning", false)) preferredTime.put("Morning");
                if (prefs.getBoolean("afternoon", false)) preferredTime.put("Afternoon");
                if (prefs.getBoolean("evening", false)) preferredTime.put("Evening");
                json.put("preferred_time", preferredTime);

                JSONArray consultationMode = new JSONArray();
                if (prefs.getBoolean("in_person", false)) consultationMode.put("In-Person");
                if (prefs.getBoolean("online", false)) consultationMode.put("Online");
                json.put("consultation_mode", consultationMode);

                URL url = new URL(SUBMIT_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setDoOutput(true);

                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                writer.write(json.toString());
                writer.flush();
                writer.close();
                os.close();

                InputStream is = conn.getResponseCode() < HttpURLConnection.HTTP_BAD_REQUEST ?
                        conn.getInputStream() : conn.getErrorStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                reader.close();
                conn.disconnect();

                return sb.toString();

            } catch (Exception e) {
                e.printStackTrace();
                return "{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONObject response = new JSONObject(result);
                Toast.makeText(context, response.optString("message"), Toast.LENGTH_LONG).show();

                if (response.optString("status").equals("success")) {
                    Intent intent = new Intent(context, PatientDashboardActivity.class);
                    context.startActivity(intent);
                    if (context instanceof AppCompatActivity) {
                        ((AppCompatActivity) context).finish();
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(context, "Error submitting data", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
