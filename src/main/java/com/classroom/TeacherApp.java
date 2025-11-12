package com.classroom;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Mokytojo aplikacija
 */
public class TeacherApp extends Application {
    private static final Logger logger = LoggerFactory.getLogger(TeacherApp.class);

    private WebSocketClient client;
    private Label statusLabel;
    private FlowPane thumbnailPane;
    private Map<String, StudentView> studentViews = new HashMap<>();

    private Stage fullScreenStage;
    private ImageView fullScreenImageView;
    private Canvas drawingCanvas;
    private String selectedStudentId;
    private boolean isDrawingMode = false;
    private Color drawingColor = Color.RED;
    private double lineWidth = 3.0;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Mokytojas - Kontrolės Pultas");

        BorderPane root = new BorderPane();

        // Viršutinė juosta
        VBox topBox = createConnectionPanel();
        root.setTop(topBox);

        // Centras - mokinių thumbnail'ai
        ScrollPane scrollPane = new ScrollPane();
        thumbnailPane = new FlowPane();
        thumbnailPane.setHgap(10);
        thumbnailPane.setVgap(10);
        thumbnailPane.setPadding(new Insets(10));
        scrollPane.setContent(thumbnailPane);
        scrollPane.setFitToWidth(true);
        root.setCenter(scrollPane);

        // Apatinė juosta - valdymo mygtukai
        HBox bottomBox = createControlPanel();
        root.setBottom(bottomBox);

        Scene scene = new Scene(root, 1200, 800);
        primaryStage.setScene(scene);
        primaryStage.show();

        primaryStage.setOnCloseRequest(event -> {
            disconnect();
            Platform.exit();
        });

        // Pilno ekrano stage
        createFullScreenStage();
    }

    private VBox createConnectionPanel() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));
        vbox.setStyle("-fx-background-color: #f0f0f0;");

        HBox hbox = new HBox(10);
        hbox.setAlignment(Pos.CENTER_LEFT);

        Label serverLabel = new Label("Serverio adresas:");
        TextField serverField = new TextField("localhost:8887");
        serverField.setPrefWidth(150);

        Button connectBtn = new Button("Prisijungti");
        Button disconnectBtn = new Button("Atsijungti");
        disconnectBtn.setDisable(true);

        statusLabel = new Label("Neprisijungęs");
        statusLabel.setStyle("-fx-text-fill: red;");

        connectBtn.setOnAction(e -> {
            String serverAddr = serverField.getText().trim();
            connect(serverAddr);
            connectBtn.setDisable(true);
            disconnectBtn.setDisable(false);
            serverField.setDisable(true);
        });

        disconnectBtn.setOnAction(e -> {
            disconnect();
            connectBtn.setDisable(false);
            disconnectBtn.setDisable(true);
            serverField.setDisable(false);
        });

        hbox.getChildren().addAll(serverLabel, serverField, connectBtn, disconnectBtn, statusLabel);
        vbox.getChildren().add(hbox);

        return vbox;
    }

    private HBox createControlPanel() {
        HBox hbox = new HBox(10);
        hbox.setPadding(new Insets(10));
        hbox.setAlignment(Pos.CENTER_LEFT);
        hbox.setStyle("-fx-background-color: #e0e0e0;");

        Label urlLabel = new Label("URL:");
        TextField urlField = new TextField();
        urlField.setPromptText("Įveskite URL adresą");
        urlField.setPrefWidth(300);

        Button sendUrlBtn = new Button("Siųsti URL visiems");
        sendUrlBtn.setOnAction(e -> {
            String url = urlField.getText().trim();
            if (!url.isEmpty()) {
                sendUrlToAll(url);
            }
        });

        Button refreshBtn = new Button("⟳ Atnaujinti visus");
        refreshBtn.setOnAction(e -> sendControlCommand("refresh", null));

        Label infoLabel = new Label("  |  Spauskite ant mokinio ekrano norėdami pamatyti per visą langą");
        infoLabel.setStyle("-fx-text-fill: #666;");

        hbox.getChildren().addAll(urlLabel, urlField, sendUrlBtn, refreshBtn, infoLabel);

        return hbox;
    }

    private void createFullScreenStage() {
        fullScreenStage = new Stage();
        fullScreenStage.setTitle("Mokinio Ekranas");

        BorderPane root = new BorderPane();

        // Centras - pilnas ekranas
        StackPane centerPane = new StackPane();
        fullScreenImageView = new ImageView();
        fullScreenImageView.setPreserveRatio(true);
        fullScreenImageView.setSmooth(true);

        drawingCanvas = new Canvas();
        drawingCanvas.setMouseTransparent(false);

        centerPane.getChildren().addAll(fullScreenImageView, drawingCanvas);
        root.setCenter(centerPane);

        // Viršutinė juosta su mygtukai
        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #f0f0f0;");

        Button closeBtn = new Button("✕ Uždaryti");
        closeBtn.setOnAction(e -> fullScreenStage.hide());

        ToggleButton drawBtn = new ToggleButton("✎ Piešti");
        drawBtn.setOnAction(e -> {
            isDrawingMode = drawBtn.isSelected();
            drawingCanvas.setMouseTransparent(!isDrawingMode);
        });

        ColorPicker colorPicker = new ColorPicker(Color.RED);
        colorPicker.setOnAction(e -> drawingColor = colorPicker.getValue());

        Slider widthSlider = new Slider(1, 10, 3);
        widthSlider.setShowTickLabels(true);
        widthSlider.setShowTickMarks(true);
        widthSlider.setPrefWidth(150);
        widthSlider.valueProperty().addListener((obs, old, newVal) -> lineWidth = newVal.doubleValue());

        Button clearBtn = new Button("🗑 Išvalyti piešinį");
        clearBtn.setOnAction(e -> clearDrawing());

        Label studentLabel = new Label();
        studentLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        Button sendUrlBtn = new Button("📤 Siųsti URL");
        TextField urlField = new TextField();
        urlField.setPromptText("URL adresas");
        urlField.setPrefWidth(200);
        sendUrlBtn.setOnAction(e -> {
            if (selectedStudentId != null && !urlField.getText().isEmpty()) {
                sendUrlToStudent(selectedStudentId, urlField.getText());
            }
        });

        topBar.getChildren().addAll(closeBtn, new Separator(), studentLabel, new Separator(),
                                     drawBtn, colorPicker, new Label("Linijos storis:"), widthSlider,
                                     clearBtn, new Separator(), urlField, sendUrlBtn);

        root.setTop(topBar);

        // Piešimo funkcionalumas
        setupDrawing();

        Scene scene = new Scene(root, 1024, 768);
        fullScreenStage.setScene(scene);

        // Atnaujinti canvas dydį kai keičiasi stage dydis
        scene.widthProperty().addListener((obs, old, newVal) -> {
            drawingCanvas.setWidth(newVal.doubleValue());
        });

        scene.heightProperty().addListener((obs, old, newVal) -> {
            drawingCanvas.setHeight(newVal.doubleValue() - 50); // Atimti top bar aukštį
        });

        fullScreenStage.setOnShown(e -> {
            studentLabel.setText("Mokinys: " + selectedStudentId);
        });
    }

    private void setupDrawing() {
        GraphicsContext gc = drawingCanvas.getGraphicsContext2D();

        drawingCanvas.setOnMousePressed(e -> {
            if (isDrawingMode && e.getButton() == MouseButton.PRIMARY) {
                gc.setStroke(drawingColor);
                gc.setLineWidth(lineWidth);
                gc.beginPath();
                gc.moveTo(e.getX(), e.getY());
            }
        });

        drawingCanvas.setOnMouseDragged(e -> {
            if (isDrawingMode && e.getButton() == MouseButton.PRIMARY) {
                gc.lineTo(e.getX(), e.getY());
                gc.stroke();
            }
        });

        drawingCanvas.setOnMouseReleased(e -> {
            if (isDrawingMode && e.getButton() == MouseButton.PRIMARY) {
                gc.closePath();
            }
        });
    }

    private void clearDrawing() {
        GraphicsContext gc = drawingCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, drawingCanvas.getWidth(), drawingCanvas.getHeight());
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
                    Message msg = new Message(Message.Type.CONNECT, "teacher", "teacher");
                    send(msg.toJson());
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
        if (client != null && client.isOpen()) {
            client.close();
        }
    }

    private void handleServerMessage(String message) {
        try {
            Message msg = Message.fromJson(message);

            switch (msg.getType()) {
                case CONNECT:
                    addStudent(msg.getSenderId());
                    break;

                case DISCONNECT:
                    removeStudent(msg.getSenderId());
                    break;

                case SCREEN_UPDATE:
                    updateStudentScreen(msg.getSenderId(), msg.getData());
                    break;

                case STUDENT_LIST:
                    // Gauti esamų mokinių sąrašą
                    String[] students = msg.getData().split(",");
                    for (String studentId : students) {
                        if (!studentId.isEmpty()) {
                            addStudent(studentId);
                        }
                    }
                    break;

                default:
                    logger.debug("Gautas pranešimas: {}", msg.getType());
            }
        } catch (Exception e) {
            logger.error("Klaida apdorojant pranešimą", e);
        }
    }

    private void addStudent(String studentId) {
        Platform.runLater(() -> {
            if (!studentViews.containsKey(studentId)) {
                StudentView view = new StudentView(studentId);
                studentViews.put(studentId, view);
                thumbnailPane.getChildren().add(view.getContainer());
                logger.info("Pridėtas mokinys: {}", studentId);
            }
        });
    }

    private void removeStudent(String studentId) {
        Platform.runLater(() -> {
            StudentView view = studentViews.remove(studentId);
            if (view != null) {
                thumbnailPane.getChildren().remove(view.getContainer());
                logger.info("Pašalintas mokinys: {}", studentId);
            }
        });
    }

    private void updateStudentScreen(String studentId, String base64Image) {
        Platform.runLater(() -> {
            try {
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                Image image = new Image(new ByteArrayInputStream(imageBytes));

                StudentView view = studentViews.get(studentId);
                if (view != null) {
                    view.updateImage(image);
                }

                // Jei pilnas ekranas rodomas šiam mokiniui
                if (fullScreenStage.isShowing() && studentId.equals(selectedStudentId)) {
                    fullScreenImageView.setImage(image);
                }

            } catch (Exception e) {
                logger.error("Klaida atnaujinant ekraną mokiniui: {}", studentId, e);
            }
        });
    }

    private void sendUrlToAll(String url) {
        if (client != null && client.isOpen()) {
            Message msg = new Message(Message.Type.URL_CHANGE, "teacher", url);
            client.send(msg.toJson());
            logger.info("URL išsiųstas visiems: {}", url);
        }
    }

    private void sendUrlToStudent(String studentId, String url) {
        if (client != null && client.isOpen()) {
            Message msg = new Message(Message.Type.URL_CHANGE, "teacher", studentId, url);
            client.send(msg.toJson());
            logger.info("URL išsiųstas mokiniui {}: {}", studentId, url);
        }
    }

    private void sendControlCommand(String command, String studentId) {
        if (client != null && client.isOpen()) {
            Message msg = new Message(Message.Type.CONTROL_COMMAND, "teacher", studentId, command);
            client.send(msg.toJson());
        }
    }

    private void showFullScreen(String studentId) {
        selectedStudentId = studentId;
        clearDrawing();

        StudentView view = studentViews.get(studentId);
        if (view != null && view.getCurrentImage() != null) {
            fullScreenImageView.setImage(view.getCurrentImage());
        }

        fullScreenStage.show();
        fullScreenStage.toFront();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    /**
     * Vidinė klasė mokinio thumbnail vaizdui
     */
    private class StudentView {
        private String studentId;
        private ImageView imageView;
        private VBox container;
        private Image currentImage;

        public StudentView(String studentId) {
            this.studentId = studentId;

            container = new VBox(5);
            container.setAlignment(Pos.CENTER);
            container.setStyle("-fx-border-color: #ccc; -fx-border-width: 2; " +
                             "-fx-background-color: white; -fx-padding: 5;");
            container.setPrefSize(250, 200);

            Label nameLabel = new Label(studentId);
            nameLabel.setStyle("-fx-font-weight: bold;");

            imageView = new ImageView();
            imageView.setFitWidth(240);
            imageView.setFitHeight(150);
            imageView.setPreserveRatio(true);
            imageView.setSmooth(true);

            // Placeholder
            imageView.setStyle("-fx-background-color: #f0f0f0;");

            container.getChildren().addAll(nameLabel, imageView);

            // Click handler - rodyti pilną ekraną
            container.setOnMouseClicked(e -> {
                showFullScreen(studentId);
            });

            // Hover efektas
            container.setOnMouseEntered(e -> {
                container.setStyle("-fx-border-color: #4CAF50; -fx-border-width: 3; " +
                                 "-fx-background-color: white; -fx-padding: 5; -fx-cursor: hand;");
            });

            container.setOnMouseExited(e -> {
                container.setStyle("-fx-border-color: #ccc; -fx-border-width: 2; " +
                                 "-fx-background-color: white; -fx-padding: 5;");
            });
        }

        public void updateImage(Image image) {
            this.currentImage = image;
            imageView.setImage(image);
        }

        public VBox getContainer() {
            return container;
        }

        public Image getCurrentImage() {
            return currentImage;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
