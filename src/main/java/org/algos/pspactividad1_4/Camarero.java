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
    private MainController controller;
    private int camareroNumber;

    private static int clientesServidos = 0;
    private static int clientesLargados = 0;
    private static int clientesTotales = 0;

    public Camarero(List<Cliente> clientes, String nombre, MainController controller) {
        this.clientes = clientes;
        this.nombreCamarero = nombre;
        this.controller = controller;
        this.camareroNumber = nombre.contains("1") ? 1 : 2;
    }

    @Override
    public void run() {
        controller.addLog("*** Se ha iniciado el servicio de " + nombreCamarero + " ***");
        controller.updateCamareroStatus(camareroNumber, "Activo");
        controller.updateActividad(nombreCamarero + " ");

        // clientes
        controller.addLog(nombreCamarero + " esta esperando por clientes...");
        controller.updateCamareroStatus(camareroNumber, "Esperando por clientes");

        // limite
        while (numClientes <= 9) {
            int tiempoRandom = randomTiempo();
            try {
                Thread.sleep(tiempoRandom); // tiempo random de espera entre "entrada" de clientes
            } catch (InterruptedException e) {
                controller.addLog("ERROR: " + nombreCamarero + " interrupcion");
                controller.updateCamareroStatus(camareroNumber, "Interrumpido");
            }

            int nuevoI = numClientes;
            String nuevoN = "Cliente " + nuevoI;

            controller.addLog(nuevoN + " ha llegado a la cafeteria (atendido por " + nombreCamarero + ")");
            controller.updateActividad(nuevoN + " llegó a la cafeteria");

            Cliente newCliente = new Cliente(nuevoN, 5500, controller);
            clientes.add(newCliente);

            updateClienteDatos();

            numClientes++;
        }

        // servicio
        controller.addLog(nombreCamarero + " está sirviendo " + clientes.size() + " clientes");
        controller.updateCamareroStatus(camareroNumber, "Sirviendo clientes");

        clientesTotales = clientes.size();

        for (Cliente clienteActual : clientes) {
            if (clienteActual.getAtendido()) {
                continue;
            }
            clienteActual.setAtendidoTrue();

            controller.addLog(YELLOW + nombreCamarero + ": Se va a atender a " + clienteActual.getNombre() + RESET);
            controller.updateActividad(nombreCamarero + " está sirviendo " + clienteActual.getNombre());
            controller.updateCamareroStatus(camareroNumber, "Sirviendo " + clienteActual.getNombre());

            int tiempoPreparacion = (int)(Math.random() * 2000) + 4000;

            clienteActual.start();

            try {
                Thread.sleep(tiempoPreparacion);

                if (tiempoPreparacion < clienteActual.getTiempo()) {
                    String successMessage = String.format(GREEN + "¡Listo! El café de %s está listo después de %.2f segundos" + RESET,
                            clienteActual.getNombre(),
                            (tiempoPreparacion/1000.0));
                    controller.addLog(successMessage);
                    controller.updateActividad("Café listo para " + clienteActual.getNombre());

                    clientesServidos++;
                } else {
                    String leftMessage = String.format(RED + "%s se fue hace %.2f segundos porque el café tardó demasiado" + RESET,
                            clienteActual.getNombre(),
                            (tiempoPreparacion - clienteActual.getTiempo())/1000.0);
                    controller.addLog(leftMessage);
                    controller.updateActividad(clienteActual.getNombre() + "Se ha ido porque el café tardó demasiado");

                    clientesLargados++;
                }

                clientesTotales++;
                updateClienteDatos();

                clienteActual.join(100);

            } catch (InterruptedException e) {
                controller.addLog("ERROR: " + nombreCamarero + " interrupcion al servir " + clienteActual.getNombre());
                controller.updateCamareroStatus(camareroNumber, "Interrumpido");
                return;
            }
        }

        controller.addLog(BLUE + "*** Ha completado el servicio de " + nombreCamarero + " ***" + RESET);
        controller.updateCamareroStatus(camareroNumber, "Completado");
        controller.updateActividad(nombreCamarero + " a completado el servicio");
    }

    private int randomTiempo(){
        return (int)(Math.random() * 7000) + 1000;
    }

    private void updateClienteDatos() {
        controller.updateEstadisticasCliente(
                numClientes - 1,
                clientesServidos,
                clientesLargados,
                clientes.size() - clientesServidos - clientesLargados
        );
    }

}