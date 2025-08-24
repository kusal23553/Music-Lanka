package com.vidu.musiclanka;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.firestore.FirebaseFirestore;

public class Map extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private FirebaseFirestore db;
    private String eventId;

    // For getting current location
    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;

    // To store the destination location
    private LatLng destinationLatLng;
    private String destinationTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        db = FirebaseFirestore.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Get Event ID from the previous activity
        eventId = getIntent().getStringExtra("eventId");
        if (eventId == null) {
            Toast.makeText(this, "No event selected", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize the map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        // Fetch event details first
        fetchEventDetailsAndThenLocation();
    }

    /**
     * Fetches event location from Firestore. On success, it proceeds
     * to check permissions and get the user's current location.
     */
    private void fetchEventDetailsAndThenLocation() {
        db.collection("events").document(eventId).get()
                .addOnSuccessListener(eventDoc -> {
                    if (eventDoc.exists()) {
                        Double lat = eventDoc.getDouble("latitude");
                        Double lng = eventDoc.getDouble("longitude");
                        destinationTitle = eventDoc.getString("venue");

                        if (lat != null && lng != null) {
                            destinationLatLng = new LatLng(lat, lng);
                            // Now that we have the destination, get the current location
                            checkLocationPermissionAndShowMap();
                        } else {
                            Toast.makeText(this, "Event location not available", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Event not found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error loading event location", Toast.LENGTH_SHORT).show());
    }

    /**
     * Checks for location permission. If granted, gets the location.
     * If not, requests it from the user.
     */
    private void checkLocationPermissionAndShowMap() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            // Permission already granted
            getCurrentLocationAndDisplayMarkers();
        }
    }

    /**
     * Handles the result of the permission request.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission was granted
                getCurrentLocationAndDisplayMarkers();
            } else {
                // Permission denied. Show only the destination.
                Toast.makeText(this, "Permission denied. Showing event location only.", Toast.LENGTH_SHORT).show();
                mMap.addMarker(new MarkerOptions().position(destinationLatLng).title(destinationTitle));
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(destinationLatLng, 15));
            }
        }
    }

    /**
     * Gets the user's current location and adds markers for both
     * current location and destination to the map.
     */
    private void getCurrentLocationAndDisplayMarkers() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return; // Should not happen as we check permissions before calling
        }

        mMap.setMyLocationEnabled(true); // Shows the blue dot for current location
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        // Current location found
                        LatLng currentLocation = new LatLng(location.getLatitude(), location.getLongitude());

                        // Add a marker for current location
                        mMap.addMarker(new MarkerOptions()
                                .position(currentLocation)
                                .title("You are here")
                                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));

                        // Add a marker for the destination
                        mMap.addMarker(new MarkerOptions().position(destinationLatLng).title(destinationTitle));

                        // Create a bounds that includes both markers
                        LatLngBounds.Builder builder = new LatLngBounds.Builder();
                        builder.include(currentLocation);
                        builder.include(destinationLatLng);
                        LatLngBounds bounds = builder.build();

                        // Animate camera to show both markers with a 100px padding
                        int padding = 100;
                        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding));

                    } else {
                        // Could not get location, show only destination
                        Toast.makeText(this, "Could not get current location. Showing event location only.", Toast.LENGTH_LONG).show();
                        mMap.addMarker(new MarkerOptions().position(destinationLatLng).title(destinationTitle));
                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(destinationLatLng, 15));
                    }

                    // Set a listener to launch navigation when the info window of a marker is clicked
                    mMap.setOnInfoWindowClickListener(marker -> {
                        // Check if the clicked marker is the destination
                        if (marker.getPosition().equals(destinationLatLng)) {
                            // Create a Uri for navigation
                            Uri gmmIntentUri = Uri.parse("google.navigation:q=" + destinationLatLng.latitude + "," + destinationLatLng.longitude);
                            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                            mapIntent.setPackage("com.google.android.apps.maps");
                            startActivity(mapIntent);
                        }
                    });
                });
    }
}