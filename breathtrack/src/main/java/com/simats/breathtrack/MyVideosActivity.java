package com.simats.breathtrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import com.simats.breathtrack.R;


import androidx.appcompat.app.AppCompatActivity;

public class MyVideosActivity extends BaseActivity {

    private ImageView backButton;
    private Button btnUploadVideo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_videos);

        backButton = findViewById(R.id.backButton);
        btnUploadVideo = findViewById(R.id.btnUploadVideo);

        // 🔙 Go back to previous screen
        backButton.setOnClickListener(v -> finish());

        // 📹 Upload video logic (open upload screen)
        btnUploadVideo.setOnClickListener(v -> {
            Intent intent = new Intent(MyVideosActivity.this, UploadVideoActivity.class);
            startActivity(intent);
        });
    }
}
