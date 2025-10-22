package org.algos.pspactividad1_4;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.concurrent.CopyOnWriteArrayList;

public class MainController implements Initializable {
    private List<Cliente> listaClientes = new CopyOnWriteArrayList<>();


    @Override
    public void initialize(URL url, ResourceBundle rb) {

        Camarero camarero1 = new Camarero(listaClientes, "Camarero 1");
        Camarero camarero2 = new Camarero(listaClientes, "Camarero 2");

        Thread thread = new Thread(() -> {
            try {
                camarero1.start();
                camarero2.start();

                camarero1.join();
                camarero2.join();

                Platform.runLater(() -> {
                    System.out.println("Se ha despachado a todos los clientes");
                });
            } catch (InterruptedException e) {
                Platform.runLater(() -> {
                    System.out.println("Error al abrir el bar, la persiana no subía, que se le va a hacer");
                });
            }
        });
        thread.start();
    }

}
