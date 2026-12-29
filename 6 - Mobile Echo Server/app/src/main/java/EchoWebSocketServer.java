package com.example.mobileechoserver;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;
import java.net.InetSocketAddress;

public class EchoWebSocketServer extends WebSocketServer {

    public interface ServerListener {
        void onMessage(String message);
    }

    private final ServerListener listener;

    public EchoWebSocketServer(ServerListener listener) {
        super(new InetSocketAddress("127.0.0.1", 8080));
        this.listener = listener;
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        listener.onMessage("Client connected");
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        listener.onMessage("Server received: " + message);
        conn.send(message);
    }

    @Override
    public void onClose(WebSocket conn, int code,
                        String reason, boolean remote) {
        listener.onMessage("Client disconnected");
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        listener.onMessage("Server error: " + ex.getMessage());
    }

    @Override
    public void onStart() {
        listener.onMessage("Server started on port 8080");
    }
}