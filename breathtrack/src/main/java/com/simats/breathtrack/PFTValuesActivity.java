package com.simats.breathtrack;

import android.Manifest;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.simats.breathtrack.R;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;

public class PFTValuesActivity extends BaseActivity {

    private static final int CAMERA_REQUEST = 100;
    private static final int CAMERA_PERMISSION = 200;

    ImageView imgPatient;
    EditText etComments;
    Button btnSubmit;
    ImageButton btnBack;

    View normalYes, normalNo, mildYes, mildNo, moderateYes, moderateNo, severeYes, severeNo;

    private String normal = "No", mild = "No", moderate = "No", severe = "No";
    private Bitmap capturedImage = null;

    private static final String SUBMIT_URL = "http://14.139.187.229:8081/breathtrack/submit_pft.php";
    private static final String FETCH_URL = "http://14.139.187.229:8081/breathtrack/get_pft.php";

    private String patientId = "", patientName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pft_values);

        imgPatient = findViewById(R.id.imgPatient);
        etComments = findViewById(R.id.etComments);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnBack = findViewById(R.id.btnBack);

        normalYes = findViewById(R.id.circleNormalYes);
        normalNo = findViewById(R.id.circleNormalNo);
        mildYes = findViewById(R.id.circleMildYes);
        mildNo = findViewById(R.id.circleMildNo);
        moderateYes = findViewById(R.id.circleModerateYes);
        moderateNo = findViewById(R.id.circleModerateNo);
        severeYes = findViewById(R.id.circleSevereYes);
        severeNo = findViewById(R.id.circleSevereNo);

        setupExclusiveCondition(normalYes, "Normal");
        setupExclusiveCondition(mildYes, "Mild");
        setupExclusiveCondition(moderateYes, "Moderate");
        setupExclusiveCondition(severeYes, "Severe");
        setupNoClick(normalNo, "Normal");
        setupNoClick(mildNo, "Mild");
        setupNoClick(moderateNo, "Moderate");
        setupNoClick(severeNo, "Severe");

        btnBack.setOnClickListener(v -> finish());
        imgPatient.setOnClickListener(v -> openCamera());

        // ✅ Get and save patient ID from Intent or SharedPreferences
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        patientId = getIntent().getStringExtra("patient_id");
        patientName = getIntent().getStringExtra("patient_name");

        if (patientId == null || patientId.isEmpty())
            patientId = prefs.getString("patient_id", "");

        if (patientName == null || patientName.isEmpty())
            patientName = prefs.getString("patient_name", "");

        // ✅ Save patient data persistently
        prefs.edit()
                .putString("patient_id", patientId)
                .putString("patient_name", patientName)
                .apply();

        if (!patientId.isEmpty())
            new FetchPFTTask(this, patientId).execute();

        btnSubmit.setOnClickListener(v -> {
            String comments = etComments.getText().toString().trim();

            if (capturedImage == null) {
                Toast.makeText(this, "Please capture patient image", Toast.LENGTH_SHORT).show();
                return;
            }
            if (comments.isEmpty()) {
                Toast.makeText(this, "Please enter remarks/comments", Toast.LENGTH_SHORT).show();
                return;
            }
            if (normal.equals("No") && mild.equals("No") && moderate.equals("No") && severe.equals("No")) {
                Toast.makeText(this, "Please select a condition", Toast.LENGTH_SHORT).show();
                return;
            }

            new SubmitPFTTask(comments, capturedImage, this, patientId, patientName).execute();
        });
    }

    private void setupExclusiveCondition(View yesView, String type) {
        yesView.setOnClickListener(v -> {
            resetAllConditions();
            yesView.setBackgroundResource(R.drawable.circle_selected_green);
            normal = mild = moderate = severe = "No";
            switch (type) {
                case "Normal": normal = "Yes"; break;
                case "Mild": mild = "Yes"; break;
                case "Moderate": moderate = "Yes"; break;
                case "Severe": severe = "Yes"; break;
            }
        });
    }

    private void setupNoClick(View noView, String type) {
        noView.setOnClickListener(v -> {
            if ((type.equals("Normal") && normal.equals("Yes")) ||
                    (type.equals("Mild") && mild.equals("Yes")) ||
                    (type.equals("Moderate") && moderate.equals("Yes")) ||
                    (type.equals("Severe") && severe.equals("Yes")))
                return;
            noView.setBackgroundResource(R.drawable.circle_selected_red);
        });
    }

    private void resetAllConditions() {
        normalYes.setBackgroundResource(R.drawable.circle_unselected);
        mildYes.setBackgroundResource(R.drawable.circle_unselected);
        moderateYes.setBackgroundResource(R.drawable.circle_unselected);
        severeYes.setBackgroundResource(R.drawable.circle_unselected);
        normalNo.setBackgroundResource(R.drawable.circle_unselected);
        mildNo.setBackgroundResource(R.drawable.circle_unselected);
        moderateNo.setBackgroundResource(R.drawable.circle_unselected);
        severeNo.setBackgroundResource(R.drawable.circle_unselected);
    }

    private void openCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION);
        } else {
            Intent intent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
            startActivityForResult(intent, CAMERA_REQUEST);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CAMERA_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            capturedImage = (Bitmap) data.getExtras().get("data");
            imgPatient.setImageBitmap(capturedImage);
        }
    }

    private static class FetchPFTTask extends AsyncTask<Void, Void, String> {
        private final Context context;
        private final String patientId;

        FetchPFTTask(Context ctx, String id) {
            this.context = ctx;
            this.patientId = id;
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL("http://14.139.187.229:8081/breathtrack/get_pft.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setDoOutput(true);
                JSONObject json = new JSONObject();
                json.put("patient_id", patientId);
                OutputStreamWriter writer = new OutputStreamWriter(conn.getOutputStream(), "UTF-8");
                writer.write(json.toString());
                writer.flush();
                writer.close();
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder(); String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                reader.close(); conn.disconnect();
                return sb.toString();
            } catch (Exception e) { return "{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}"; }
        }
    }

    private static class SubmitPFTTask extends AsyncTask<Void, Void, String> {
        private final String comments, patientId, patientName;
        private final Bitmap image;
        private final Context context;
        private ProgressDialog progressDialog;

        SubmitPFTTask(String comments, Bitmap image, Context ctx, String pid, String pname) {
            this.comments = comments; this.image = image;
            this.context = ctx; this.patientId = pid; this.patientName = pname;
        }

        @Override
        protected void onPreExecute() {
            progressDialog = new ProgressDialog(context);
            progressDialog.setMessage("Submitting PFT values...");
            progressDialog.show();
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                PFTValuesActivity act = (PFTValuesActivity) context;
                JSONObject jsonParam = new JSONObject();
                jsonParam.put("patient_id", patientId);
                jsonParam.put("normal", act.normal);
                jsonParam.put("mild", act.mild);
                jsonParam.put("moderate", act.moderate);
                jsonParam.put("severe", act.severe);
                jsonParam.put("comments", comments);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                image.compress(Bitmap.CompressFormat.JPEG, 80, baos);
                jsonParam.put("image", Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT));
                URL url = new URL(SUBMIT_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setDoOutput(true);
                OutputStreamWriter writer = new OutputStreamWriter(conn.getOutputStream(), "UTF-8");
                writer.write(jsonParam.toString()); writer.flush(); writer.close();
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder(); String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                reader.close(); conn.disconnect(); return sb.toString();
            } catch (Exception e) { return "{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}"; }
        }

        @Override
        protected void onPostExecute(String result) {
            progressDialog.dismiss();
            try {
                JSONObject response = new JSONObject(result);
                Toast.makeText(context, response.optString("message"), Toast.LENGTH_SHORT).show();
                if (response.optString("status").equals("success")) {
                    Intent intent = new Intent(context, SubmitPatientReportActivity.class);
                    intent.putExtra("patient_id", patientId);
                    intent.putExtra("patient_name", patientName);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    context.startActivity(intent);
                    ((Activity) context).finish();
                }
            } catch (Exception e) {
                Toast.makeText(context, "Unexpected response", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
