package com.vidu.musiclanka;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class SettingsActivity extends AppCompatActivity {

    private Button btnLogout;
    private TextView textEditProfile, textAppVersion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        btnLogout = findViewById(R.id.btnLogout);
        textEditProfile = findViewById(R.id.textEditProfile);
        textAppVersion = findViewById(R.id.textAppVersion);

        // --- Logout Button Logic ---
        btnLogout.setOnClickListener(v -> {
            // Sign out from Firebase
            FirebaseAuth.getInstance().signOut();

            // Redirect to the Login screen
            Intent intent = new Intent(SettingsActivity.this, Login.class); // Change Login.class to your actual login activity
            // Clear all previous activities from the stack
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish(); // Close the settings activity
        });

        // --- Placeholder for Edit Profile ---
        textEditProfile.setOnClickListener(v -> {
            Toast.makeText(this, "Edit Profile Clicked!", Toast.LENGTH_SHORT).show();
            // TODO: Start a new activity for editing the user's profile
        });

        // --- Set App Version Dynamically ---
        try {
            String versionName = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            textAppVersion.setText("Version " + versionName);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
    }
}