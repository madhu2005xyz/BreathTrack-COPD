package com.simats.breathtrack;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Base64;
import android.widget.*;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.simats.breathtrack.network.AIInsightService;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;

public class ABGReportActivity extends BaseActivity {

    ImageView imgPatient;
    EditText etPH, etPCO2, etPO2, etHCO3, etComments, etAIQuestion;
    TextView tvAIInsight, tvAIChatAnswer;
    Button btnSubmit, btnAskAI;
    ImageButton btnBack;

    Bitmap capturedImage;

    double lastPH = -1, lastPCO2 = -1, lastPO2 = -1, lastHCO3 = -1;
    StringBuilder chatHistory = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_abg_report);

        imgPatient = findViewById(R.id.imgPatient);
        etPH = findViewById(R.id.etPH);
        etPCO2 = findViewById(R.id.etPCO2);
        etPO2 = findViewById(R.id.etPO2);
        etHCO3 = findViewById(R.id.etHCO3);
        etComments = findViewById(R.id.etComments);
        etAIQuestion = findViewById(R.id.etAIQuestion);
        tvAIInsight = findViewById(R.id.tvAIInsight);
        tvAIChatAnswer = findViewById(R.id.tvAIChatAnswer);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnAskAI = findViewById(R.id.btnAskAI);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
        imgPatient.setOnClickListener(v -> openCamera());

        btnSubmit.setOnClickListener(v -> submitABG());
        btnAskAI.setOnClickListener(v -> askAI());
    }

    private void submitABG() {
        try {
            lastPH = Double.parseDouble(etPH.getText().toString());
            lastPCO2 = Double.parseDouble(etPCO2.getText().toString());
            lastPO2 = Double.parseDouble(etPO2.getText().toString());
            lastHCO3 = Double.parseDouble(etHCO3.getText().toString());

            tvAIInsight.setText(
                    AIInsightService.getAIInsight(
                            lastPH, lastPCO2, lastPO2, lastHCO3
                    )
            );

            Toast.makeText(this, "ABG analyzed. Ask AI questions now.", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Enter valid ABG values", Toast.LENGTH_SHORT).show();
        }
    }

    private void askAI() {
        String question = etAIQuestion.getText().toString().trim();
        if (question.isEmpty()) return;

        String answer = AIInsightService.answerUserQuestion(
                question, lastPH, lastPCO2, lastPO2, lastHCO3
        );

        chatHistory.append("👤 You: ").append(question).append("\n");
        chatHistory.append("🤖 AI: ").append(answer).append("\n\n");

        tvAIChatAnswer.setText(chatHistory.toString());
        etAIQuestion.setText("");
    }

    private void openCamera() {
        startActivityForResult(
                new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE),
                100
        );
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == Activity.RESULT_OK) {
            capturedImage = (Bitmap) data.getExtras().get("data");
            imgPatient.setImageBitmap(capturedImage);
        }
    }
}

