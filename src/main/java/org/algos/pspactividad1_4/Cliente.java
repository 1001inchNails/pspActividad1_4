package org.algos.pspactividad1_4;

public class Cliente extends Thread{
    private String nombre;
    private int tiempoEspera;
    private boolean atendido;

    public Cliente(String nombreCliente, int tiempoEsperaCliente) {
        this.nombre = nombreCliente;
        this.tiempoEspera = tiempoEsperaCliente;
        this.atendido = false;
    }

    @Override
    public void run() {
            System.out.println(nombre + " está esperando su café...");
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
