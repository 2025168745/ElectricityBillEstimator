package com.aqil.electricitybill;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;



public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // ── Clickable GitHub URL ─────────────────────────────────────
        TextView tvUrl = findViewById(R.id.tvGithubUrl);
        tvUrl.setOnClickListener(v -> {
            Intent browser = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://github.com/aqilaiman/electricitybill"));
            startActivity(browser);
        });
    }
}