package com.classroom;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket serveris klasės valdymui
 */
public class ClassroomServer extends WebSocketServer {
    private static final Logger logger = LoggerFactory.getLogger(ClassroomServer.class);

    private final Map<String, WebSocket> students = new ConcurrentHashMap<>();
    private WebSocket teacher;
    private final Map<WebSocket, String> connectionIds = new ConcurrentHashMap<>();

    public ClassroomServer(int port) {
        super(new InetSocketAddress(port));
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        logger.info("Naujas prisijungimas: {}", conn.getRemoteSocketAddress());
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        String clientId = connectionIds.remove(conn);
        if (clientId != null) {
            students.remove(clientId);
            logger.info("Atsijungė: {}", clientId);

            // Informuoti mokytoją apie atsijungimą
            if (teacher != null && teacher.isOpen()) {
                Message msg = new Message(Message.Type.DISCONNECT, clientId, null);
                teacher.send(msg.toJson());
            }
        }

        if (conn == teacher) {
            teacher = null;
            logger.info("Mokytojas atsijungė");
        }
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        try {
            Message msg = Message.fromJson(message);

            switch (msg.getType()) {
                case CONNECT:
                    handleConnect(conn, msg);
                    break;

                case SCREEN_UPDATE:
                    handleScreenUpdate(conn, msg);
                    break;

                case URL_CHANGE:
                    handleUrlChange(msg);
                    break;

                case REQUEST_SCREEN:
                    handleScreenRequest(msg);
                    break;

                case DRAWING_DATA:
                    handleDrawingData(msg);
                    break;

                case CONTROL_COMMAND:
                    handleControlCommand(msg);
                    break;

                default:
                    logger.warn("Nežinomas pranešimo tipas: {}", msg.getType());
            }
        } catch (Exception e) {
            logger.error("Klaida apdorojant pranešimą", e);
        }
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        logger.error("WebSocket klaida", ex);
    }

    @Override
    public void onStart() {
        logger.info("Serveris paleistas porte: {}", getPort());
    }

    private void handleConnect(WebSocket conn, Message msg) {
        String clientId = msg.getSenderId();
        String role = msg.getData(); // "teacher" arba "student"

        if ("teacher".equals(role)) {
            teacher = conn;
            connectionIds.put(conn, "teacher");
            logger.info("Mokytojas prisijungė");

            // Siųsti mokinių sąrašą
            Message response = new Message(Message.Type.STUDENT_LIST, "server",
                                          String.join(",", students.keySet()));
            conn.send(response.toJson());
        } else {
            students.put(clientId, conn);
            connectionIds.put(conn, clientId);
            logger.info("Mokinys prisijungė: {}", clientId);

            // Informuoti mokytoją
            if (teacher != null && teacher.isOpen()) {
                Message notification = new Message(Message.Type.CONNECT, clientId, null);
                teacher.send(notification.toJson());
            }
        }
    }

    private void handleScreenUpdate(WebSocket conn, Message msg) {
        // Persiųsti ekrano atnaujinimą mokytojui
        if (teacher != null && teacher.isOpen()) {
            teacher.send(msg.toJson());
        }
    }

    private void handleUrlChange(Message msg) {
        // Siųsti URL pakeitimą visiems mokiniams arba konkrečiam mokiniui
        if (msg.getRecipientId() != null) {
            WebSocket student = students.get(msg.getRecipientId());
            if (student != null && student.isOpen()) {
                student.send(msg.toJson());
            }
        } else {
            // Siųsti visiems mokiniams
            for (WebSocket student : students.values()) {
                if (student.isOpen()) {
                    student.send(msg.toJson());
                }
            }
        }
    }

    private void handleScreenRequest(Message msg) {
        // Mokytojas prašo mokinio ekrano
        String studentId = msg.getRecipientId();
        WebSocket student = students.get(studentId);
        if (student != null && student.isOpen()) {
            student.send(msg.toJson());
        }
    }

    private void handleDrawingData(Message msg) {
        // Siųsti piešimo duomenis konkrečiam mokiniui
        String recipientId = msg.getRecipientId();
        if (recipientId != null) {
            WebSocket student = students.get(recipientId);
            if (student != null && student.isOpen()) {
                student.send(msg.toJson());
            }
        }
    }

    private void handleControlCommand(Message msg) {
        // Valdymo komandos (URL keitimas, refresh, ir kt.)
        String recipientId = msg.getRecipientId();
        if (recipientId != null) {
            WebSocket student = students.get(recipientId);
            if (student != null && student.isOpen()) {
                student.send(msg.toJson());
            }
        } else {
            // Siųsti visiems
            for (WebSocket student : students.values()) {
                if (student.isOpen()) {
                    student.send(msg.toJson());
                }
            }
        }
    }

    public static void main(String[] args) {
        int port = 8887;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                logger.error("Neteisingas porto numeris, naudojamas 8887");
            }
        }

        ClassroomServer server = new ClassroomServer(port);
        server.start();
        logger.info("Serveris veikia porte: {}", port);
    }
}
