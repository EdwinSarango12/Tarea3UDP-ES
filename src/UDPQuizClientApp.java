import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class UDPQuizClientApp extends Application {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 1234;
    private static final int CLIENT_PORT = 5678;

    private DatagramSocket socket;
    private final Label questionLabel = new Label("Presiona 'Iniciar' para comenzar el quiz.");
    private final Label resultLabel = new Label("");
    private final ToggleGroup optionsGroup = new ToggleGroup();
    private final RadioButton[] optionButtons = new RadioButton[4];
    private final Button startButton = new Button("Iniciar");
    private final Button answerButton = new Button("Enviar respuesta");

    private int currentQuestionIndex = -1;

    @Override
    public void start(Stage stage) throws Exception {
        socket = new DatagramSocket(CLIENT_PORT);

        VBox root = new VBox(10);
        root.setPadding(new Insets(16));
        questionLabel.setWrapText(true);

        for (int i = 0; i < optionButtons.length; i++) {
            optionButtons[i] = new RadioButton("-");
            optionButtons[i].setToggleGroup(optionsGroup);
            optionButtons[i].setDisable(true);
        }

        startButton.setOnAction(e -> runInBackground(this::startQuiz));
        answerButton.setOnAction(e -> runInBackground(this::sendAnswer));
        answerButton.setDisable(true);

        root.getChildren().addAll(
                questionLabel,
                optionButtons[0],
                optionButtons[1],
                optionButtons[2],
                optionButtons[3],
                answerButton,
                startButton,
                resultLabel
        );

        stage.setTitle("Cliente UDP - Cuestionario");
        stage.setScene(new Scene(root, 560, 320));
        stage.show();
    }

    private void startQuiz() {
        try {
            String response = sendAndReceive("START");
            handleServerResponse(response);
            Platform.runLater(() -> {
                startButton.setDisable(true);
                answerButton.setDisable(false);
            });
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void sendAnswer() {
        try {
            int selected = getSelectedOptionIndex();
            if (selected == -1) {
                Platform.runLater(() -> resultLabel.setText("Selecciona una opcion antes de enviar."));
                return;
            }

            String optionLetter = String.valueOf((char) ('A' + selected));
            String response = sendAndReceive("ANSWER|" + currentQuestionIndex + "|" + optionLetter);
            handleServerResponse(response);
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private String sendAndReceive(String message) throws Exception {
        byte[] out = message.getBytes(StandardCharsets.UTF_8);
        InetAddress serverAddress = InetAddress.getByName(SERVER_HOST);
        DatagramPacket packet = new DatagramPacket(out, out.length, serverAddress, SERVER_PORT);
        socket.send(packet);

        byte[] in = new byte[4096];
        DatagramPacket response = new DatagramPacket(in, in.length);
        socket.receive(response);
        return new String(response.getData(), 0, response.getLength(), StandardCharsets.UTF_8);
    }

    private void handleServerResponse(String response) {
        String[] parts = response.split("\\|");
        int idx = 0;

        if ("RESULT".equals(parts[0])) {
            String resultText = parts.length > 1 ? parts[1] : "SIN_RESULTADO";
            String correct = parts.length > 2 ? parts[2] : "";
            Platform.runLater(() -> resultLabel.setText("Resultado: " + resultText + " (" + correct + ")"));
            idx = 3;
        }

        if (idx < parts.length && "QUESTION".equals(parts[idx])) {
            int qIndex = Integer.parseInt(parts[idx + 1]);
            String statement = parts[idx + 2];
            String[] options = new String[]{
                    parts[idx + 3],
                    parts[idx + 4],
                    parts[idx + 5],
                    parts[idx + 6]
            };
            updateQuestionUI(qIndex, statement, options);
            return;
        }

        if (idx < parts.length && "END".equals(parts[idx])) {
            String score = parts.length > idx + 1 ? parts[idx + 1] : "PUNTAJE_DESCONOCIDO";
            Platform.runLater(() -> {
                questionLabel.setText("Quiz finalizado.");
                disableOptions(true);
                answerButton.setDisable(true);
                startButton.setDisable(false);
                resultLabel.setText(resultLabel.getText() + " | " + score);
            });
            return;
        }

        if (response.startsWith("ERROR|")) {
            Platform.runLater(() -> resultLabel.setText(response));
        }
    }

    private void updateQuestionUI(int qIndex, String statement, String[] options) {
        currentQuestionIndex = qIndex;
        Platform.runLater(() -> {
            questionLabel.setText(statement);
            optionsGroup.selectToggle(null);
            for (int i = 0; i < optionButtons.length; i++) {
                optionButtons[i].setText(options[i]);
                optionButtons[i].setDisable(false);
            }
        });
    }

    private int getSelectedOptionIndex() {
        for (int i = 0; i < optionButtons.length; i++) {
            if (optionButtons[i].isSelected()) {
                return i;
            }
        }
        return -1;
    }

    private void disableOptions(boolean disabled) {
        for (RadioButton optionButton : optionButtons) {
            optionButton.setDisable(disabled);
        }
    }

    private void runInBackground(Runnable action) {
        Thread thread = new Thread(action);
        thread.setDaemon(true);
        thread.start();
    }

    private void showError(Exception ex) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Error de comunicacion UDP");
            alert.setContentText(ex.getMessage());
            alert.showAndWait();
        });
    }

    @Override
    public void stop() {
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
