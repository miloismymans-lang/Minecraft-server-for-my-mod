package com.facetime.client;

import com.facetime.FacetimeMod;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;

public class CallManager {
    private static WebSocketClient client;
    private static String currentCallNumber;
    private static boolean isInCall = false;
    private static final String SERVER_URL = "wss://YOUR-APP-NAME.up.railway.app";

    public static void connectToServer() {
        try {
            client = new WebSocketClient(new URI(SERVER_URL)) {
                @Override
                public void onOpen(ServerHandshake handshake) {
                    FacetimeMod.LOGGER.info("Connected to signaling server");
                }

                @Override
                public void onMessage(String message) {
                    handleServerMessage(message);
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    FacetimeMod.LOGGER.info("Disconnected from signaling server: " + reason);
                }

                @Override
                public void onError(Exception ex) {
                    FacetimeMod.LOGGER.error("WebSocket error", ex);
                }
            };
            client.connect();
        } catch (Exception e) {
            FacetimeMod.LOGGER.error("Failed to connect to signaling server", e);
        }
    }

    private static void handleServerMessage(String message) {
        try {
            JsonObject json = JsonParser.parseString(message).getAsJsonObject();
            String type = json.get("type").getAsString();

            switch (type) {
                case "incoming_call":
                    handleIncomingCall(json.get("from").getAsString());
                    break;
                case "call_accepted":
                    handleCallAccepted();
                    break;
                case "call_ended":
                    handleCallEnded();
                    break;
                case "video_frame":
                    String frameData = json.get("data").getAsString();
                    VideoRenderer.receiveFrame(java.util.Base64.getDecoder().decode(frameData), true);
                    break;
            }
        } catch (Exception e) {
            FacetimeMod.LOGGER.error("Error handling server message", e);
        }
    }

    public static void makeCall(String phoneNumber) {
        if (client != null && client.isOpen()) {
            JsonObject json = new JsonObject();
            json.addProperty("type", "call");
            json.addProperty("to", phoneNumber);
            json.addProperty("from", "minecraft_player");
            client.send(json.toString());
            currentCallNumber = phoneNumber;
        }
    }

    private static void handleIncomingCall(String from) {
        currentCallNumber = from;
        // Show incoming call UI
        FacetimeMod.LOGGER.info("Incoming call from: " + from);
    }

    public static void acceptCall() {
        if (client != null && client.isOpen() && currentCallNumber != null) {
            JsonObject json = new JsonObject();
            json.addProperty("type", "accept");
            json.addProperty("callId", currentCallNumber);
            client.send(json.toString());
            isInCall = true;
        }
    }

    public static void endCall() {
        if (client != null && client.isOpen()) {
            JsonObject json = new JsonObject();
            json.addProperty("type", "hangup");
            json.addProperty("callId", currentCallNumber);
            client.send(json.toString());
            isInCall = false;
            currentCallNumber = null;
        }
    }

    private static void handleCallAccepted() {
        isInCall = true;
        FacetimeMod.LOGGER.info("Call accepted!");
    }

    private static void handleCallEnded() {
        isInCall = false;
        currentCallNumber = null;
        FacetimeMod.LOGGER.info("Call ended");
    }

    public static void handleCall(String phoneNumber, boolean isIncoming, boolean isHangup) {
        if (isHangup) {
            endCall();
        } else if (isIncoming) {
            handleIncomingCall(phoneNumber);
        } else {
            makeCall(phoneNumber);
        }
    }

    public static boolean isInCall() {
        return isInCall;
    }

    public static void sendVideoFrame(byte[] frameData) {
        if (client != null && client.isOpen() && isInCall) {
            JsonObject json = new JsonObject();
            json.addProperty("type", "video_frame");
            json.addProperty("data", java.util.Base64.getEncoder().encodeToString(frameData));
            client.send(json.toString());
        }
    }

    public static void disconnect() {
        if (client != null) {
            client.close();
        }
    }
}
