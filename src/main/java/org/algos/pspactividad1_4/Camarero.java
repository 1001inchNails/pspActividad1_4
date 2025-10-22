package org.algos.pspactividad1_4;

import java.util.List;

public class Camarero extends Thread {
    public static final String RESET = "\u001B[0m";
    public static final String YELLOW = "\u001B[33m";
    public static final String GREEN = "\u001B[32m";
    public static final String RED = "\u001B[31m";
    public static final String BLUE = "\u001B[34m";

    private static int numClientes = 1;
    private List<Cliente> clientes;
    private String nombreCamarero;

    public Camarero(List<Cliente> clientes, String nombre) {
        this.clientes = clientes;
        this.nombreCamarero = nombre;
    }

    @Override
    public void run() {
        System.out.println(BLUE + "*** Se ha iniciado el servicio de " + nombreCamarero + " ***" + RESET);

        while (numClientes<=9){
            int tiempoRandom = randomTiempo();
            try {
                Thread.sleep(tiempoRandom);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            int nuevoI = numClientes;
            String nuevoN = "Cliente " + nuevoI;
            clientes.add(new Cliente(nuevoN, 5500));
            numClientes++;
        }

        for (Cliente clienteActual : clientes) {
            if (clienteActual.getAtendido()) {
                continue;
            }
            clienteActual.setAtendidoTrue();

            System.out.println(YELLOW + nombreCamarero + ": Se va a atender a " +
                    clienteActual.getNombre() + RESET);

            int tiempoPreparacion = (int)(Math.random() * 2000) + 4000;
            clienteActual.start();

            try {
                Thread.sleep(tiempoPreparacion);

                if (tiempoPreparacion < clienteActual.getTiempo()) {
                    System.out.printf(GREEN + "¡Listo! El café de %s está listo después de %.2f segundos%n" + RESET,
                            clienteActual.getNombre(),
                            (tiempoPreparacion/1000.0));
                } else {
                    System.out.printf(RED + "%s se fue hace %.2f segundos porque el café tardó demasiado%n" + RESET,
                            clienteActual.getNombre(),
                            (tiempoPreparacion - clienteActual.getTiempo())/1000.0);
                }

                clienteActual.join(100);

            } catch (InterruptedException e) {
                System.out.println("Error en Matrix, despierta, Neo");
            }
        }

        System.out.println(BLUE + "*** Ha finalizado el servicio de " + nombreCamarero + " ***" + RESET);
    }

    private int randomTiempo(){
        int tiempoRandom = (int)(Math.random() * 4000) + 1000;
        return tiempoRandom;
    }
}
