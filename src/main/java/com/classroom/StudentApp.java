package com.classroom;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.*;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.*;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.util.Base64;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Mokinio aplikacija
 */
public class StudentApp extends Application {
    private static final Logger logger = LoggerFactory.getLogger(StudentApp.class);

    private WebView webView;
    private TextField urlField;
    private Label statusLabel;
    private WebSocketClient client;
    private String studentId;
    private Timer screenCaptureTimer;
    private boolean isCapturing = false;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Mokinys - Naršyklė");

        // Pagrindinis layout
        BorderPane root = new BorderPane();

        // Viršutinė juosta - prisijungimo forma
        VBox topBox = createConnectionPanel();
        root.setTop(topBox);

        // Centras - WebView
        webView = new WebView();
        webView.getEngine().load("https://www.google.com");
        root.setCenter(webView);

        // Apatinė juosta - navigacija
        HBox bottomBox = createNavigationPanel();
        root.setBottom(bottomBox);

        // Scena
        Scene scene = new Scene(root, 1024, 768);
        primaryStage.setScene(scene);
        primaryStage.show();

        // Uždarymo handler'is
        primaryStage.setOnCloseRequest(event -> {
            disconnect();
            Platform.exit();
        });
    }

    private VBox createConnectionPanel() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));
        vbox.setStyle("-fx-background-color: #f0f0f0;");

        HBox hbox = new HBox(10);
        hbox.setAlignment(Pos.CENTER_LEFT);

        Label idLabel = new Label("Mokinio vardas:");
        TextField idField = new TextField();
        idField.setPromptText("Įveskite savo vardą");
        idField.setPrefWidth(150);

        Label serverLabel = new Label("Serverio adresas:");
        TextField serverField = new TextField("localhost:8887");
        serverField.setPrefWidth(150);

        Button connectBtn = new Button("Prisijungti");
        Button disconnectBtn = new Button("Atsijungti");
        disconnectBtn.setDisable(true);

        statusLabel = new Label("Neprisijungęs");
        statusLabel.setStyle("-fx-text-fill: red;");

        connectBtn.setOnAction(e -> {
            studentId = idField.getText().trim();
            String serverAddr = serverField.getText().trim();

            if (studentId.isEmpty()) {
                showAlert("Klaida", "Prašome įvesti savo vardą");
                return;
            }

            connect(serverAddr);
            connectBtn.setDisable(true);
            disconnectBtn.setDisable(false);
            idField.setDisable(true);
            serverField.setDisable(true);
        });

        disconnectBtn.setOnAction(e -> {
            disconnect();
            connectBtn.setDisable(false);
            disconnectBtn.setDisable(true);
            idField.setDisable(false);
            serverField.setDisable(false);
        });

        hbox.getChildren().addAll(idLabel, idField, serverLabel, serverField,
                                   connectBtn, disconnectBtn, statusLabel);
        vbox.getChildren().add(hbox);

        return vbox;
    }

    private HBox createNavigationPanel() {
        HBox hbox = new HBox(10);
        hbox.setPadding(new Insets(10));
        hbox.setAlignment(Pos.CENTER_LEFT);
        hbox.setStyle("-fx-background-color: #e0e0e0;");

        Button backBtn = new Button("◄ Atgal");
        Button forwardBtn = new Button("Pirmyn ►");
        Button refreshBtn = new Button("⟳ Atnaujinti");

        urlField = new TextField();
        urlField.setPromptText("Įveskite URL adresą");
        HBox.setHgrow(urlField, Priority.ALWAYS);

        Button goBtn = new Button("Eiti");

        backBtn.setOnAction(e -> {
            if (webView.getEngine().getHistory().getCurrentIndex() > 0) {
                webView.getEngine().getHistory().go(-1);
            }
        });

        forwardBtn.setOnAction(e -> {
            if (webView.getEngine().getHistory().getCurrentIndex() <
                webView.getEngine().getHistory().getEntries().size() - 1) {
                webView.getEngine().getHistory().go(1);
            }
        });

        refreshBtn.setOnAction(e -> webView.getEngine().reload());

        goBtn.setOnAction(e -> navigateToUrl(urlField.getText()));
        urlField.setOnAction(e -> navigateToUrl(urlField.getText()));

        // Atnaujinti URL lauką kai keičiasi puslapis
        webView.getEngine().locationProperty().addListener((obs, oldVal, newVal) -> {
            urlField.setText(newVal);
        });

        hbox.getChildren().addAll(backBtn, forwardBtn, refreshBtn, urlField, goBtn);

        return hbox;
    }

    private void navigateToUrl(String url) {
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }
        webView.getEngine().load(url);
    }

    private void connect(String serverAddr) {
        try {
            String uri = "ws://" + serverAddr;
            client = new WebSocketClient(new URI(uri)) {
                @Override
                public void onOpen(ServerHandshake handshake) {
                    logger.info("Prisijungta prie serverio");
                    Platform.runLater(() -> {
                        statusLabel.setText("Prisijungęs");
                        statusLabel.setStyle("-fx-text-fill: green;");
                    });

                    // Siųsti prisijungimo pranešimą
                    Message msg = new Message(Message.Type.CONNECT, studentId, "student");
                    send(msg.toJson());

                    // Pradėti ekrano siuntimą
                    startScreenCapture();
                }

                @Override
                public void onMessage(String message) {
                    handleServerMessage(message);
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    logger.info("Atsijungta nuo serverio");
                    Platform.runLater(() -> {
                        statusLabel.setText("Atsijungęs");
                        statusLabel.setStyle("-fx-text-fill: red;");
                    });
                    stopScreenCapture();
                }

                @Override
                public void onError(Exception ex) {
                    logger.error("Klaida", ex);
                    Platform.runLater(() -> {
                        statusLabel.setText("Klaida: " + ex.getMessage());
                        statusLabel.setStyle("-fx-text-fill: red;");
                    });
                }
            };

            client.connect();

        } catch (Exception e) {
            logger.error("Nepavyko prisijungti", e);
            showAlert("Klaida", "Nepavyko prisijungti prie serverio: " + e.getMessage());
        }
    }

    private void disconnect() {
        stopScreenCapture();
        if (client != null && client.isOpen()) {
            Message msg = new Message(Message.Type.DISCONNECT, studentId, null);
            client.send(msg.toJson());
            client.close();
        }
    }

    private void handleServerMessage(String message) {
        try {
            Message msg = Message.fromJson(message);

            switch (msg.getType()) {
                case URL_CHANGE:
                    Platform.runLater(() -> navigateToUrl(msg.getData()));
                    break;

                case REQUEST_SCREEN:
                    // Siųsti ekrano nuotrauką
                    captureAndSendScreen();
                    break;

                case CONTROL_COMMAND:
                    handleControlCommand(msg.getData());
                    break;

                default:
                    logger.debug("Gautas pranešimas: {}", msg.getType());
            }
        } catch (Exception e) {
            logger.error("Klaida apdorojant pranešimą", e);
        }
    }

    private void handleControlCommand(String command) {
        Platform.runLater(() -> {
            switch (command) {
                case "refresh":
                    webView.getEngine().reload();
                    break;
                case "back":
                    if (webView.getEngine().getHistory().getCurrentIndex() > 0) {
                        webView.getEngine().getHistory().go(-1);
                    }
                    break;
                case "forward":
                    if (webView.getEngine().getHistory().getCurrentIndex() <
                        webView.getEngine().getHistory().getEntries().size() - 1) {
                        webView.getEngine().getHistory().go(1);
                    }
                    break;
            }
        });
    }

    private void startScreenCapture() {
        if (screenCaptureTimer != null) {
            screenCaptureTimer.cancel();
        }

        screenCaptureTimer = new Timer(true);
        screenCaptureTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (!isCapturing) {
                    captureAndSendScreen();
                }
            }
        }, 1000, 2000); // Kas 2 sekundes
    }

    private void stopScreenCapture() {
        if (screenCaptureTimer != null) {
            screenCaptureTimer.cancel();
            screenCaptureTimer = null;
        }
    }

    private void captureAndSendScreen() {
        if (isCapturing || client == null || !client.isOpen()) {
            return;
        }

        isCapturing = true;
        Platform.runLater(() -> {
            try {
                // Sukurti ekrano nuotrauką
                WritableImage snapshot = webView.snapshot(new SnapshotParameters(), null);
                BufferedImage bufferedImage = SwingFXUtils.fromFXImage(snapshot, null);

                // Konvertuoti į JPEG ir sumažinti kokybę
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(bufferedImage, "jpg", baos);
                byte[] imageBytes = baos.toByteArray();

                // Konvertuoti į Base64
                String base64Image = Base64.getEncoder().encodeToString(imageBytes);

                // Siųsti per WebSocket
                Message msg = new Message(Message.Type.SCREEN_UPDATE, studentId, base64Image);
                client.send(msg.toJson());

            } catch (Exception e) {
                logger.error("Klaida siunčiant ekraną", e);
            } finally {
                isCapturing = false;
            }
        });
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
