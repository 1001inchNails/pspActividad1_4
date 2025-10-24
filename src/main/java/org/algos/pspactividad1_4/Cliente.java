package org.algos.pspactividad1_4;

public class Cliente extends Thread{
    private String nombre;
    private int tiempoEspera;
    private boolean atendido;
    private MainController controller;

    public Cliente(String nombreCliente, int tiempoEsperaCliente, MainController controller) {
        this.nombre = nombreCliente;
        this.tiempoEspera = tiempoEsperaCliente;
        this.atendido = false;
        this.controller = controller;
    }


    @Override
    public void run() {
        controller.addLog(nombre + " está esperando su café...");
        controller.updateCurrentActivity(nombre + " está esperando su café...");

        try {
            Thread.sleep(tiempoEspera);
        } catch (InterruptedException e) {
            controller.addLog("ERROR: " + nombre + " fallo en espera");
        }
    }

    public int getTiempo() {
        return tiempoEspera;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean getAtendido(){
        return atendido;
    }

    public void setAtendidoTrue(){
        this.atendido = true;
    }

}
