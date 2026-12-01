package com.example.myelectric;

import android.content.Intent;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("About & Guide");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView tvGithubUrl = findViewById(R.id.tvGithubUrl);
        tvGithubUrl.setPaintFlags(tvGithubUrl.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        // Tukar URL ini kepada pautan repository GitHub sebenar anda
        String githubRepoUrl = "https://github.com/Yuiikino/MyElectric_ICT602";
        tvGithubUrl.setText(githubRepoUrl);

        tvGithubUrl.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(githubRepoUrl));
            startActivity(intent);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}