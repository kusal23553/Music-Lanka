package com.vidu.musiclanka;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

// The class is now named StepCounterActivity
public class StepCounterActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor stepCounterSensor;
    private boolean isSensorPresent;

    private TextView stepCountValue;
    private int stepCount = 0;

    private static final int ACTIVITY_RECOGNITION_PERMISSION_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sensor);

        // Check for permission
        if (isPermissionGranted()) {
            setupStepCounter();
        } else {
            requestActivityPermission();
        }

        stepCountValue = findViewById(R.id.stepCountValue);
        Button btnBack = findViewById(R.id.btnBack);
        Button btnReset = findViewById(R.id.btnReset);

        btnBack.setOnClickListener(v -> finish());
        btnReset.setOnClickListener(v -> showResetConfirmationDialog());

        loadStepCount();
    }

    private void setupStepCounter() {
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null) {
            stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
            isSensorPresent = true;
        } else {
            Toast.makeText(this, "Step counter sensor is not available!", Toast.LENGTH_LONG).show();
            isSensorPresent = false;
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            stepCount = (int) event.values[0];
            stepCountValue.setText(String.valueOf(stepCount));
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not used
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isSensorPresent) {
            sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isSensorPresent) {
            sensorManager.unregisterListener(this);
            saveStepCount();
        }
    }

    private void saveStepCount() {
        SharedPreferences prefs = getSharedPreferences("StepCounterPrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("stepCount", stepCount);
        editor.apply();
    }

    private void loadStepCount() {
        SharedPreferences prefs = getSharedPreferences("StepCounterPrefs", Context.MODE_PRIVATE);
        stepCount = prefs.getInt("stepCount", 0);
        stepCountValue.setText(String.valueOf(stepCount));
    }

    private void resetSteps() {
        stepCount = 0;
        stepCountValue.setText("0");
        saveStepCount();

        if (isSensorPresent) {
            sensorManager.unregisterListener(this);
            sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_UI);
        }
        Toast.makeText(this, "Count Reset!", Toast.LENGTH_SHORT).show();
    }

    private void showResetConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Reset Step Count")
                .setMessage("Are you sure you want to reset your steps to zero?")
                .setPositiveButton("Yes, Reset", (dialog, which) -> resetSteps())
                .setNegativeButton("No", null)
                .show();
    }

    private void requestActivityPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACTIVITY_RECOGNITION},
                    ACTIVITY_RECOGNITION_PERMISSION_CODE);
        }
    }

    private boolean isPermissionGranted() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == ACTIVITY_RECOGNITION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                setupStepCounter();
            } else {
                Toast.makeText(this, "Permission denied. Step counter will not work.", Toast.LENGTH_LONG).show();
            }
        }
    }
}