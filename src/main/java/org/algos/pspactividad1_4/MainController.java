package org.algos.pspactividad1_4;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.concurrent.CopyOnWriteArrayList;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class MainController implements Initializable {
    private List<Cliente> listaClientes = new CopyOnWriteArrayList<>();

    @FXML private Label camarero1Status;
    @FXML private Label camarero2Status;
    @FXML private ProgressBar camarero1Progreso;
    @FXML private ProgressBar camarero2Progreso;
    @FXML private Label clientesTotalLabel;
    @FXML private Label clientesServidosLabel;
    @FXML private Label clientesLargadosLabel;
    @FXML private Label clientesActivosLabel;
    @FXML private Label actividadActualLabel;
    @FXML private TextArea eventLogTextArea;
    @FXML private Button startButton;
    @FXML private Button pauseButton;
    @FXML private Button resetButton;

    private int clientesTotales = 0;
    private int clientesServidos = 0;
    private int clientesLargados = 0;
    private int clientesActivos = 0;

    private DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupEventHandlers();
    }

    private void setupEventHandlers() {
        startButton.setOnAction(e -> startSimulation());
        resetButton.setOnAction(e -> resetSimulation());
    }

    private void startSimulation() {
        startButton.setDisable(true);
        pauseButton.setDisable(false);

        clearLog();
        addLog("=== INICIO ===");

        Camarero camarero1 = new Camarero(listaClientes, "Camarero 1", this);
        Camarero camarero2 = new Camarero(listaClientes, "Camarero 2", this);

        Thread thread = new Thread(() -> {
            try {
                updateCamareroStatus(1, "Starting...", 0.1);
                updateCamareroStatus(2, "Starting...", 0.1);

                camarero1.start();
                camarero2.start();

                camarero1.join();
                camarero2.join();

                Platform.runLater(() -> {
                    addLog("=== FIN ===");
                    actividadActualLabel.setText("Todos los clientes se han ido");
                    startButton.setDisable(false);
                    pauseButton.setDisable(true);
                });
            } catch (InterruptedException e) {
                Platform.runLater(() -> {
                    addLog("ERROR EN MATRIX");
                    actividadActualLabel.setText("Despierta, Neo");
                });
            }
        });
        thread.start();
    }

    private void resetSimulation() {
        listaClientes.clear();
        resetCounters();
        clearLog();
        actividadActualLabel.setText("Preparado para iniciar");
        startButton.setDisable(false);
        pauseButton.setDisable(true);
    }

    private void resetCounters() {
        clientesTotales = 0;
        clientesServidos = 0;
        clientesLargados = 0;
        clientesActivos = 0;
        updateStatistics();
    }

    public void addLog(String message) {
        Platform.runLater(() -> {
            String timestamp = LocalTime.now().format(timeFormatter);
            eventLogTextArea.appendText("[" + timestamp + "] " + message + "\n");

            // auto scroll
            eventLogTextArea.setScrollTop(Double.MAX_VALUE);
        });
    }

    public void updateCurrentActivity(String activity) {
        Platform.runLater(() -> {
            actividadActualLabel.setText(activity);
        });
    }

    public void updateCamareroStatus(int camareroNum, String status, double progress) {
        Platform.runLater(() -> {
            switch (camareroNum) {
                case 1:
                    camarero1Status.setText("Camarero 1: " + status);
                    camarero1Progreso.setProgress(progress);
                    break;
                case 2:
                    camarero2Status.setText("Camarero 2: " + status);
                    camarero2Progreso.setProgress(progress);
                    break;
            }
        });
    }

    public void updateClientStatistics(int total, int servidos, int largados, int activo) {
        Platform.runLater(() -> {
            clientesTotales = total;
            clientesServidos = servidos;
            clientesLargados = largados;
            clientesActivos = activo;
            updateStatistics();
        });
    }

    private void updateStatistics() {
        clientesTotalLabel.setText(String.valueOf(clientesTotales));
        clientesServidosLabel.setText(String.valueOf(clientesServidos));
        clientesLargadosLabel.setText(String.valueOf(clientesLargados));
        clientesActivosLabel.setText(String.valueOf(clientesActivos));
    }

    private void clearLog() {
        Platform.runLater(() -> {
            eventLogTextArea.clear();
        });
    }
}