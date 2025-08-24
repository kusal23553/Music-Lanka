package com.vidu.musiclanka;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class Showdetails extends AppCompatActivity {

    private TextView showTitle, showDate, showTime, showLocation, showDescription;
    private Button locationBtn;
    private String eventId;
    private FirebaseFirestore db;

    private TextView showLatitude, showLongitude;
    private Double destLatitude, destLongitude;

    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private Location currentLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_showdetails);

        // Initialize Views
        showTitle = findViewById(R.id.showTitle);
        showDate = findViewById(R.id.showDate);
        showTime = findViewById(R.id.showTime);
        showLocation = findViewById(R.id.showLocation);
        showDescription = findViewById(R.id.showDescription);
        locationBtn = findViewById(R.id.locationBtn);
        showLatitude = findViewById(R.id.showLatitude);
        showLongitude = findViewById(R.id.showLongitude);

        locationBtn.setEnabled(false);

        db = FirebaseFirestore.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        Intent intent = getIntent();
        eventId = intent.getStringExtra("showId");

        if (eventId != null) {
            loadEventDetails();
        }

        prepareCurrentLocation();

        locationBtn.setOnClickListener(v -> {
            if (destLatitude == null || destLongitude == null) {
                Toast.makeText(this, "Destination location is not ready.", Toast.LENGTH_SHORT).show();
                return;
            }
            // If current location is not ready, try to get it again.
            if (currentLocation == null) {
                Toast.makeText(this, "Finding your location... please wait.", Toast.LENGTH_SHORT).show();
                prepareCurrentLocation();
            } else {
                launchMapsNavigation();
            }
        });
    }

    private void loadEventDetails() {
        DocumentReference docRef = db.collection("events").document(eventId);
        docRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                showTitle.setText(documentSnapshot.getString("title"));
                showDate.setText("Date: " + documentSnapshot.getString("date"));
                showTime.setText("Time: " + documentSnapshot.getString("time"));
                showLocation.setText("Venue: " + documentSnapshot.getString("venue"));
                showDescription.setText("Description: " + documentSnapshot.getString("description"));

                destLatitude = documentSnapshot.getDouble("latitude");
                destLongitude = documentSnapshot.getDouble("longitude");

                if (destLatitude != null && destLongitude != null) {
                    locationBtn.setEnabled(true);
                    showLatitude.setText("Latitude: " + destLatitude);
                    showLongitude.setText("Longitude: " + destLongitude);
                } else {
                    showLatitude.setText("Latitude: Not available");
                    showLongitude.setText("Longitude: Not available");
                }
            } else {
                Toast.makeText(this, "Show details not found", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> Toast.makeText(this, "Error loading details", Toast.LENGTH_SHORT).show());
    }

    private void prepareCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            fetchAndStoreCurrentLocation();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                fetchAndStoreCurrentLocation();
            } else {
                Toast.makeText(this, "Location permission is required", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void fetchAndStoreCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        // Show a message so the user knows the app is working
        Toast.makeText(this, "Getting your current location...", Toast.LENGTH_SHORT).show();

        // This requests a fresh, high-accuracy location. It may take a few seconds.
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        currentLocation = location;
                        Toast.makeText(this, "Location found!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Could not get current location. Please ensure location is enabled.", Toast.LENGTH_LONG).show();
                    }
                });
    }

    /**
     * Launches Google Maps with the correct start and end points.
     */
    private void launchMapsNavigation() {
        // --- THIS IS THE FINAL AND CORRECT GOOGLE MAPS LINK FORMAT ---
        String uri = "http://maps.google.com/maps?saddr=" + currentLocation.getLatitude() + "," + currentLocation.getLongitude() + "&daddr=" + destLatitude + "," + destLongitude;
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        mapIntent.setPackage("com.google.android.apps.maps");

        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Toast.makeText(this, "Google Maps is not installed.", Toast.LENGTH_SHORT).show();
        }
    }
}