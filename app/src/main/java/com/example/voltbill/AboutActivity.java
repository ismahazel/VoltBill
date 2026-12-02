package com.example.voltbill;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        MaterialToolbar toolbar = findViewById(R.id.toolbarAbout);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        TextView tvGithubLink = findViewById(R.id.tvGithubLink);
        MaterialButton btnOpenGithub = findViewById(R.id.btnOpenGithub);

        String url = getString(R.string.github_url);
        tvGithubLink.setText(url);

        tvGithubLink.setOnClickListener(v -> openWebsite(url));
        btnOpenGithub.setOnClickListener(v -> openWebsite(url));
    }

    private void openWebsite(String url) {
        try {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(browserIntent);
        } catch (Exception e) {
            Toast.makeText(this, "Unable to open URL. Check your browser.", Toast.LENGTH_SHORT).show();
        }
    }
}
