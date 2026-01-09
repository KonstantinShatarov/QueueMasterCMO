package com.example.queuemaster;

import android.content.Intent;
import android.os.Bundle;
import android.os.Looper;
import android.widget.TextView;
import android.os.Handler;


import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private TextView tvAppName;
    private String text = "QueueMaster CMO";
    private int index = 0;
    private Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        tvAppName = findViewById(R.id.tvAppName);
        startTyping();
        handler.postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            finish();
        }, 2500);
    }

    private void startTyping() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (index <= text.length()) {
                    tvAppName.setText(text.substring(0, index));
                    index++;
                    handler.postDelayed(this, 80);
                }
            }
        }, 80);
    }
}
