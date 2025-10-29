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
    @FXML private Label clientesTotalLabel;
    @FXML private Label clientesServidosLabel;
    @FXML private Label clientesLargadosLabel;
    @FXML private Label clientesActivosLabel;
    @FXML private Label actividadActualLabel;
    @FXML private TextArea eventLogTextArea;
    @FXML private Button startButton;

    private int clientesTotales = 0;
    private int clientesServidos = 0;
    private int clientesLargados = 0;
    private int clientesActivos = 0;

    private volatile Thread mainThread;
    private volatile Camarero camarero1;
    private volatile Camarero camarero2;

    private DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupHandlers();
    }

    private void setupHandlers() {
        startButton.setOnAction(e -> startApp());
    }

    private void startApp() {
        startButton.setDisable(true);

        clearLog();
        addLog("=== INICIO ===");

        camarero1 = new Camarero(listaClientes, "Camarero 1", this);
        camarero2 = new Camarero(listaClientes, "Camarero 2", this);

        mainThread = new Thread(() -> {
            try {
                updateCamareroStatus(1, "Empezando...");
                updateCamareroStatus(2, "Empezando...");

                camarero1.start();
                camarero2.start();

                camarero1.join();
                camarero2.join();

                Platform.runLater(() -> {
                    addLog("=== FIN ===");
                    actividadActualLabel.setText("Todos los clientes se han ido");
                });
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                Platform.runLater(() -> {
                    addLog("ERROR EN MATRIX");
                    actividadActualLabel.setText("Despierta, Neo");
                });
            }
        });
        mainThread.start();
    }

    public void addLog(String message) {
        Platform.runLater(() -> {
            String timestamp = LocalTime.now().format(timeFormatter);
            eventLogTextArea.appendText("[" + timestamp + "] " + message + "\n");

            // auto scroll
            eventLogTextArea.setScrollTop(Double.MAX_VALUE);
        });
    }

    public void updateActividad(String activity) {
        Platform.runLater(() -> {
            actividadActualLabel.setText(activity);
        });
    }

    public void updateCamareroStatus(int camareroNum, String status) {
        Platform.runLater(() -> {
            switch (camareroNum) {
                case 1:
                    camarero1Status.setText("Camarero 1: " + status);
                    break;
                case 2:
                    camarero2Status.setText("Camarero 2: " + status);
                    break;
            }
        });
    }

    public void updateEstadisticasCliente(int total, int servidos, int largados, int activo) {
        Platform.runLater(() -> {
            clientesTotales = total;
            clientesServidos = servidos;
            clientesLargados = largados;
            clientesActivos = activo;
            updateEstadisticas();
        });
    }

    private void updateEstadisticas() {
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