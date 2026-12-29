package com.example.mobileechoserver;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import java.net.URI;

public class EchoWebSocketClient extends WebSocketClient {

    public interface ClientListener {
        void onMessage(String message);
    }

    private final ClientListener listener;

    public EchoWebSocketClient(ClientListener listener)
            throws Exception {
        super(new URI("ws://127.0.0.1:8080"));
        this.listener = listener;
    }

    @Override
    public void onOpen(ServerHandshake handshake) {
        listener.onMessage("Client connected to server");
    }

    @Override
    public void onMessage(String message) {
        listener.onMessage("Echo received: " + message);
    }

    @Override
    public void onClose(int code, String reason,
                        boolean remote) {
        listener.onMessage("Connection closed");
    }

    @Override
    public void onError(Exception ex) {
        listener.onMessage("Client error: " + ex.getMessage());
    }
}