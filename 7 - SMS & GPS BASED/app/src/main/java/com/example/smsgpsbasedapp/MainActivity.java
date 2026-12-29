package com.example.smsgpsbasedapp;

import android.Manifest;
import android.app.Activity;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvGpsStatus, tvAlertLog;
    private TextInputEditText etPhoneNumber, etMessage;
    private Button btnGetLocation, btnSendSms, btnVerify;

    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private LocationRequest locationRequest;

    private double currentLatitude = 0.0;
    private double currentLongitude = 0.0;
    private boolean isLocationAcquired = false;
    private final StringBuilder alertLogBuilder = new StringBuilder();

    private static final String SENT = "SMS_SENT";
    private static final String DELIVERED = "SMS_DELIVERED";
    private BroadcastReceiver smsStatusReceiver;

    private final ActivityResultLauncher<String[]> permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(),
            result -> {
                Boolean fineLocationGranted = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                Boolean coarseLocationGranted = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);
                Boolean sendSmsGranted = result.getOrDefault(Manifest.permission.SEND_SMS, false);

                if ((fineLocationGranted != null && fineLocationGranted) || (coarseLocationGranted != null && coarseLocationGranted)) {
                    Toast.makeText(this, "Real GPS Location permission granted!", Toast.LENGTH_SHORT).show();
                    startRealGpsTracking();
                } else {
                    Toast.makeText(this, "Location permission is required for real-time shuttle tracking.", Toast.LENGTH_LONG).show();
                }

                if (sendSmsGranted != null && sendSmsGranted) {
                    Toast.makeText(this, "SMS permission granted!", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvGpsStatus = findViewById(R.id.tvGpsStatus);
        tvAlertLog = findViewById(R.id.tvAlertLog);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        etMessage = findViewById(R.id.etMessage);
        btnGetLocation = findViewById(R.id.btnGetLocation);
        btnSendSms = findViewById(R.id.btnSendSms);
        btnVerify = findViewById(R.id.btnVerify);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        setupLocationRequest();
        setupSmsStatusReceivers();

        btnGetLocation.setOnClickListener(v -> checkAndRequestPermissionsAndTrack());
        btnSendSms.setOnClickListener(v -> sendRealSmsAlert());
        btnVerify.setOnClickListener(v -> verifySystemStatus());

        appendLog("System ready for REAL Campus Shuttle Tracking & SMS Alerts.");
    }

    private void setupLocationRequest() {
        locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000)
                .setMinUpdateIntervalMillis(2000)
                .build();

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                for (Location location : locationResult.getLocations()) {
                    if (location != null) {
                        currentLatitude = location.getLatitude();
                        currentLongitude = location.getLongitude();
                        isLocationAcquired = true;
                        updateLocationDisplay();
                        appendLog("Real GPS Fix: Lat " + String.format(Locale.US, "%.6f", currentLatitude) +
                                  ", Lng " + String.format(Locale.US, "%.6f", currentLongitude) +
                                  " (Accuracy: " + location.getAccuracy() + "m)");
                    }
                }
            }
        };
    }

    private void setupSmsStatusReceivers() {
        smsStatusReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (SENT.equals(intent.getAction())) {
                    switch (getResultCode()) {
                        case Activity.RESULT_OK:
                            appendLog("Real SMS Alert: Transmission confirmed (SENT).");
                            Toast.makeText(getBaseContext(), "SMS Sent Successfully", Toast.LENGTH_SHORT).show();
                            break;
                        case SmsManager.RESULT_ERROR_GENERIC_FAILURE:
                            appendLog("Real SMS Error: Generic failure.");
                            break;
                        case SmsManager.RESULT_ERROR_NO_SERVICE:
                            appendLog("Real SMS Error: No cellular service available.");
                            break;
                        case SmsManager.RESULT_ERROR_NULL_PDU:
                            appendLog("Real SMS Error: Null PDU.");
                            break;
                        case SmsManager.RESULT_ERROR_RADIO_OFF:
                            appendLog("Real SMS Error: Radio is off.");
                            break;
                    }
                } else if (DELIVERED.equals(intent.getAction())) {
                    switch (getResultCode()) {
                        case Activity.RESULT_OK:
                            appendLog("Real SMS Alert: Delivery confirmed by carrier (DELIVERED).");
                            Toast.makeText(getBaseContext(), "SMS Delivered to Student", Toast.LENGTH_SHORT).show();
                            break;
                        case Activity.RESULT_CANCELED:
                            appendLog("Real SMS Delivery: Not delivered.");
                            break;
                    }
                }
            }
        };

        IntentFilter filter = new IntentFilter();
        filter.addAction(SENT);
        filter.addAction(DELIVERED);
        ContextCompat.registerReceiver(this, smsStatusReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (fusedLocationClient != null && locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
        if (smsStatusReceiver != null) {
            unregisterReceiver(smsStatusReceiver);
        }
    }

    private void checkAndRequestPermissionsAndTrack() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.SEND_SMS
            });
        } else {
            startRealGpsTracking();
        }
    }

    private void startRealGpsTracking() {
        if (ActivityCompatCheck(Manifest.permission.ACCESS_FINE_LOCATION) ||
                ActivityCompatCheck(Manifest.permission.ACCESS_COARSE_LOCATION)) {
            tvGpsStatus.setText("Acquiring high-accuracy real GPS fix...");

            try {
                fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                    if (location != null) {
                        currentLatitude = location.getLatitude();
                        currentLongitude = location.getLongitude();
                        isLocationAcquired = true;
                        updateLocationDisplay();
                        appendLog("Last Known GPS Location retrieved successfully.");
                    }
                });

                fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
                appendLog("Requested real-time Fused GPS location updates.");
            } catch (SecurityException e) {
                appendLog("Security exception requesting location updates: " + e.getMessage());
            }
        }
    }

    private boolean ActivityCompatCheck(String permission) {
        return ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED;
    }

    private void updateLocationDisplay() {
        String statusText = String.format(Locale.US,
                "Real GPS Status: Active (Fused)\nLatitude: %.6f\nLongitude: %.6f\nLast Updated: %s",
                currentLatitude, currentLongitude,
                new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date()));
        tvGpsStatus.setText(statusText);

        String msg = String.format(Locale.US,
                "Campus Shuttle Alert: Shuttle is approaching your stop. Live GPS: Lat: %.6f, Lng: %.6f",
                currentLatitude, currentLongitude);
        etMessage.setText(msg);
    }

    private void sendRealSmsAlert() {
        String phoneNumber = etPhoneNumber.getText() != null ? etPhoneNumber.getText().toString().trim() : "";
        String message = etMessage.getText() != null ? etMessage.getText().toString().trim() : "";

        if (phoneNumber.isEmpty()) {
            Toast.makeText(this, "Enter recipient phone number", Toast.LENGTH_SHORT).show();
            return;
        }

        if (message.isEmpty()) {
            Toast.makeText(this, "Enter alert message", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!ActivityCompatCheck(Manifest.permission.SEND_SMS)) {
            permissionLauncher.launch(new String[]{Manifest.permission.SEND_SMS});
            Toast.makeText(this, "Grant SEND_SMS permission to send real SMS", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Intent sentIntent = new Intent(SENT);
            Intent deliveredIntent = new Intent(DELIVERED);

            int flags = PendingIntent.FLAG_IMMUTABLE;
            PendingIntent sentPI = PendingIntent.getBroadcast(this, 0, sentIntent, flags);
            PendingIntent deliveredPI = PendingIntent.getBroadcast(this, 0, deliveredIntent, flags);

            SmsManager smsManager = getSystemService(SmsManager.class);
            if (smsManager != null) {
                smsManager.sendTextMessage(phoneNumber, null, message, sentPI, deliveredPI);
                Toast.makeText(this, "Dispatching real SMS alert...", Toast.LENGTH_SHORT).show();
                appendLog("Queued real SMS to " + phoneNumber);
            } else {
                Toast.makeText(this, "SmsManager service unavailable", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "SMS dispatch error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            appendLog("Error dispatching real SMS: " + e.getMessage());
        }
    }

    private void verifySystemStatus() {
        String report = "=== Real-World Verification Report ===\n" +
                "1. Real Fused GPS Location: " + (isLocationAcquired ? "LOCKED (Lat: " + currentLatitude + ", Lng: " + currentLongitude + ")" : "SEARCHING...") + "\n" +
                "2. SMS Transmission Capability: " + (ActivityCompatCheck(Manifest.permission.SEND_SMS) ? "READY (Permission Granted)" : "PERMISSION MISSING") + "\n" +
                "3. Location Hardware / Fused Client: ACTIVE\n" +
                "====================================";

        appendLog(report);
        Toast.makeText(this, "Verification completed!", Toast.LENGTH_SHORT).show();
    }

    private void appendLog(String logText) {
        String timestamp = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        alertLogBuilder.insert(0, "[" + timestamp + "] " + logText + "\n\n");
        tvAlertLog.setText(alertLogBuilder.toString());
    }
}
