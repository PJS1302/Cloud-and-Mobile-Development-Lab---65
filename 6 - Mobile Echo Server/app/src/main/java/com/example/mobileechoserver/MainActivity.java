package com.example.mobileechoserver;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    TextView tvStatus, tvMessages;
    EditText etMessage;
    ScrollView scrollViewMessages;

    EchoWebSocketServer server;
    EchoWebSocketClient client;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvStatus = findViewById(R.id.tvStatus);
        tvMessages = findViewById(R.id.tvMessages);
        etMessage = findViewById(R.id.etMessage);
        scrollViewMessages = findViewById(R.id.scrollViewMessages);

        findViewById(R.id.btnStartServer).setOnClickListener(v -> startServer());
        findViewById(R.id.btnConnect).setOnClickListener(v -> connectClient());
        findViewById(R.id.btnSend).setOnClickListener(v -> sendMessage());
        findViewById(R.id.btnStop).setOnClickListener(v -> stopConnection());

        // Quick message buttons
        findViewById(R.id.btnQuickHello).setOnClickListener(v -> sendPreset("Hello WebSocket Server!"));
        findViewById(R.id.btnQuickPing).setOnClickListener(v -> sendPreset("PING - Echo Test"));
        findViewById(R.id.btnQuickFeedback).setOnClickListener(v -> sendPreset("Live Feedback: Application works smoothly!"));
    }

    void log(String message) {
        String timeStamp = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        runOnUiThread(() -> {
            tvMessages.append("\n[" + timeStamp + "] " + message);
            tvStatus.setText("Status: " + message);
            // Auto scroll to bottom
            scrollViewMessages.post(() -> scrollViewMessages.fullScroll(ScrollView.FOCUS_DOWN));
        });
    }

    void startServer() {
        if (server != null) {
            log("Server already started");
            return;
        }

        try {
            server = new EchoWebSocketServer(this::log);
            server.start();
        } catch (Exception e) {
            log("Server start error: " + e.getMessage());
        }
    }

    void connectClient() {
        if (server == null) {
            log("Start server first before connecting client");
            return;
        }

        try {
            if (client != null && client.isOpen()) {
                log("Client already connected");
                return;
            }
            client = new EchoWebSocketClient(this::log);
            client.connect();
        } catch (Exception e) {
            log("Connection error: " + e.getMessage());
        }
    }

    void sendPreset(String presetText) {
        etMessage.setText(presetText);
        sendMessage();
    }

    void sendMessage() {
        String message = etMessage.getText().toString().trim();

        if (client != null && client.isOpen() && !message.isEmpty()) {
            client.send(message);
            log("You sent: " + message);
            etMessage.setText("");
        } else {
            log("Please connect client first or enter a message");
        }
    }

    void stopConnection() {
        if (client != null) {
            client.close();
            client = null;
        }

        if (server != null) {
            EchoWebSocketServer oldServer = server;
            server = null;

            new Thread(() -> {
                try {
                    oldServer.stop();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }

        log("All connections stopped");
    }

    @Override
    protected void onDestroy() {
        stopConnection();
        super.onDestroy();
    }
}
