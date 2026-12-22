package com.example.androidlocationandnotificationservices;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingClient;
import com.google.android.gms.location.GeofencingRequest;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private TextView tvLocation, tvAddress, tvPlaces;
    private ProgressBar progressBar;
    private Button btnLiveTracking;

    private FusedLocationProviderClient locationClient;
    private GeofencingClient geofencingClient;
    private LocationCallback locationCallback;
    private boolean isTracking = false;

    private double latitude = 0.0;
    private double longitude = 0.0;
    private String currentAddressStr = "Unknown Location";

    private GoogleMap mMap;
    private Marker currentMarker;

    private static final int PERMISSION_REQUEST_CODE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvLocation = findViewById(R.id.tvLocation);
        tvAddress = findViewById(R.id.tvAddress);
        tvPlaces = findViewById(R.id.tvPlaces);
        progressBar = findViewById(R.id.progressBar);

        Button btnLocation = findViewById(R.id.btnLocation);
        btnLiveTracking = findViewById(R.id.btnLiveTracking);
        Button btnGeofence = findViewById(R.id.btnGeofence);
        Button btnNotification = findViewById(R.id.btnNotification);

        locationClient = LocationServices.getFusedLocationProviderClient(this);
        geofencingClient = LocationServices.getGeofencingClient(this);

        createNotificationChannel();

        btnLocation.setOnClickListener(v -> fetchCurrentLocation());
        btnLiveTracking.setOnClickListener(v -> toggleLiveTracking());
        btnGeofence.setOnClickListener(v -> setupGeofence());
        btnNotification.setOnClickListener(v -> sendTestNotification());

        setupLocationCallback();

        // Initialize Map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        LatLng defaultLoc = new LatLng(37.7749, -122.4194);
        currentMarker = mMap.addMarker(new MarkerOptions().position(defaultLoc).title("Current Location").snippet("Waiting for GPS fix..."));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLoc, 12f));

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
        }
    }

    private void updateMapLocation(double lat, double lng, String title, String snippet) {
        if (mMap == null) return;
        LatLng latLng = new LatLng(lat, lng);
        if (currentMarker != null) {
            currentMarker.remove();
        }
        currentMarker = mMap.addMarker(new MarkerOptions().position(latLng).title(title).snippet(snippet));
        if (currentMarker != null) {
            currentMarker.showInfoWindow();
        }
        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16f));
    }

    private void checkPermissionsAndRun(Runnable action) {
        String[] permissions;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions = new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.POST_NOTIFICATIONS
            };
        } else {
            permissions = new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            };
        }

        boolean allGranted = true;
        for (String perm : permissions) {
            if (ContextCompat.checkSelfPermission(this, perm) != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
                break;
            }
        }

        if (!allGranted) {
            ActivityCompat.requestPermissions(this, permissions, PERMISSION_REQUEST_CODE);
        } else {
            action.run();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean granted = true;
            for (int res : grantResults) {
                if (res != PackageManager.PERMISSION_GRANTED) {
                    granted = false;
                    break;
                }
            }
            if (granted) {
                Toast.makeText(this, "Permissions granted! Try again.", Toast.LENGTH_SHORT).show();
                if (mMap != null && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    mMap.setMyLocationEnabled(true);
                }
            } else {
                Toast.makeText(this, "Location and notification permissions are required for real features.", Toast.LENGTH_LONG).show();
            }
        }
    }

    @SuppressLint("MissingPermission")
    private void fetchCurrentLocation() {
        checkPermissionsAndRun(() -> {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                return;
            }

            progressBar.setVisibility(View.VISIBLE);
            tvLocation.setText("Acquiring high-accuracy GPS location...");

            locationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnSuccessListener(location -> {
                        progressBar.setVisibility(View.GONE);
                        if (location != null) {
                            updateLocationData(location);
                        } else {
                            locationClient.getLastLocation().addOnSuccessListener(lastLocation -> {
                                if (lastLocation != null) {
                                    updateLocationData(lastLocation);
                                } else {
                                    tvLocation.setText("Location unavailable. Ensure GPS is enabled.");
                                    Toast.makeText(MainActivity.this, "Unable to get GPS fix. Please ensure location is enabled.", Toast.LENGTH_LONG).show();
                                }
                            });
                        }
                    })
                    .addOnFailureListener(e -> {
                        progressBar.setVisibility(View.GONE);
                        tvLocation.setText("Error getting location: " + e.getMessage());
                    });
        });
    }

    private void updateLocationData(Location location) {
        latitude = location.getLatitude();
        longitude = location.getLongitude();
        double accuracy = location.getAccuracy();
        double altitude = location.getAltitude();
        float speed = location.getSpeed();

        String details = String.format(Locale.getDefault(),
                "Latitude: %.6f\nLongitude: %.6f\nAccuracy: %.1f m\nAltitude: %.1f m\nSpeed: %.1f m/s",
                latitude, longitude, accuracy, altitude, speed);

        tvLocation.setText(details);
        getAddressFromCoordinates(latitude, longitude);
    }

    private void getAddressFromCoordinates(double lat, double lng) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            @SuppressWarnings("deprecation")
            List<Address> addresses = geocoder.getFromLocation(lat, lng, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                StringBuilder sb = new StringBuilder();
                if (address.getAddressLine(0) != null) {
                    sb.append(address.getAddressLine(0));
                } else {
                    sb.append(address.getLocality()).append(", ").append(address.getCountryName());
                }
                currentAddressStr = sb.toString();
                tvAddress.setText("Address: " + currentAddressStr);
            } else {
                currentAddressStr = "Unknown Address";
                tvAddress.setText("Address: Resolving failed");
            }
        } catch (IOException e) {
            currentAddressStr = "Address Unavailable";
            tvAddress.setText("Address: Geocoder unavailable (" + e.getMessage() + ")");
        }

        updateMapLocation(lat, lng, "Current Location", currentAddressStr);
    }

    private void setupLocationCallback() {
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location location = locationResult.getLastLocation();
                if (location != null) {
                    updateLocationData(location);
                    tvPlaces.setText("Live tracking active: Updated at " + System.currentTimeMillis());
                }
            }
        };
    }

    @SuppressLint("MissingPermission")
    private void toggleLiveTracking() {
        checkPermissionsAndRun(() -> {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                return;
            }

            if (!isTracking) {
                LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000)
                        .setMinUpdateIntervalMillis(2000)
                        .build();

                locationClient.requestLocationUpdates(locationRequest, locationCallback, getMainLooper());
                isTracking = true;
                btnLiveTracking.setText("Stop Live Tracking");
                Toast.makeText(this, "Live GPS tracking started", Toast.LENGTH_SHORT).show();
            } else {
                locationClient.removeLocationUpdates(locationCallback);
                isTracking = false;
                btnLiveTracking.setText("Start Live Tracking");
                Toast.makeText(this, "Live GPS tracking stopped", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @SuppressLint("MissingPermission")
    private void setupGeofence() {
        if (latitude == 0.0 && longitude == 0.0) {
            Toast.makeText(this, "Please get your current location first before setting a geofence.", Toast.LENGTH_LONG).show();
            return;
        }

        checkPermissionsAndRun(() -> {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                return;
            }

            String geofenceId = "CurrentLocationGeofence";
            Geofence geofence = new Geofence.Builder()
                    .setRequestId(geofenceId)
                    .setCircularRegion(latitude, longitude, 100f) // 100 meters radius
                    .setExpirationDuration(Geofence.NEVER_EXPIRE)
                    .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER | Geofence.GEOFENCE_TRANSITION_EXIT)
                    .build();

            GeofencingRequest geofencingRequest = new GeofencingRequest.Builder()
                    .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
                    .addGeofence(geofence)
                    .build();

            Intent intent = new Intent(this, GeofenceReceiver.class);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    this, 0, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE
            );

            geofencingClient.addGeofences(geofencingRequest, pendingIntent)
                    .addOnSuccessListener(aVoid -> {
                        tvPlaces.setText("Geofence active at: " + currentAddressStr + "\nLat: " + latitude + ", Lng: " + longitude + "\nRadius: 100m");
                        Toast.makeText(this, "Geofence set successfully!", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Failed to add geofence: " + e.getMessage(), Toast.LENGTH_LONG).show());
        });
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "nearby_channel",
                    "Smart Alerts",
                    NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("General notifications for location app");

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private void sendTestNotification() {
        checkPermissionsAndRun(() -> {
            NotificationCompat.Builder builder =
                    new NotificationCompat.Builder(this, "nearby_channel")
                            .setSmallIcon(android.R.drawable.ic_dialog_info)
                            .setContentTitle("Smart Location & Maps")
                            .setContentText("Current location: " + currentAddressStr)
                            .setStyle(new NotificationCompat.BigTextStyle().bigText("Current location: " + currentAddressStr))
                            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                            .setAutoCancel(true);

            NotificationManager manager =
                    (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

            if (manager != null) {
                manager.notify(2, builder.build());
                Toast.makeText(this, "Test notification sent!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isTracking && locationCallback != null) {
            locationClient.removeLocationUpdates(locationCallback);
        }
    }
}
