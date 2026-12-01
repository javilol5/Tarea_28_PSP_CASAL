package javier.casal;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Random;

public class Servidor {

    public static final int PUERTO = 5555;

    public static int record = Integer.MAX_VALUE;
    public static String nombreRecord = "";

    public static void main(String[] args) {

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {

            System.out.println("ServidorTCP escuchando en el puerto " + PUERTO + "...");

            while (true) {

                Socket cliente = servidor.accept();

                System.out.println("Cliente conectado: " + cliente.getInetAddress());

                Thread hilo = new Thread(() -> atenderCliente(cliente));

                hilo.start();
            }

        } catch (IOException e) {

            System.err.println("Error en el servidorTCP: " + e.getMessage());
        }
    }

    private static void atenderCliente(Socket cliente) {

        Random random = new Random();

        int numeroSecreto = random.nextInt(100) + 1;
        int intentos = 0;

        String nombre = "";
        boolean identificado = false;

        try (
                BufferedReader entrada = new BufferedReader(
                        new InputStreamReader(cliente.getInputStream()));

                PrintWriter salida = new PrintWriter(
                        cliente.getOutputStream(), true)
        ) {

            System.out.println("Nueva partida iniciada.");

            String mensaje;

            while ((mensaje = entrada.readLine()) != null) {

                System.out.println("Recibido: " + mensaje);

                String respuestaTexto;

                if (!identificado) { // Se repite para cada persona jugando

                    if (mensaje.startsWith("HOLA ")) {

                        nombre = mensaje.substring(5).trim();

                        if (!nombre.isEmpty()) {

                            identificado = true;

                            respuestaTexto = "OK Hola, " + nombre;

                        } else {

                            respuestaTexto = "ERR Identifícate con HOLA";
                        }

                    } else {

                        respuestaTexto = "ERR Identifícate con HOLA";
                    }

                    salida.println(respuestaTexto);

                    System.out.println("Enviado: " + respuestaTexto);

                    continue;
                }

                // ADIOS
                if (mensaje.equalsIgnoreCase("ADIOS")) {

                    respuestaTexto = "OK Hasta luego";

                    salida.println(respuestaTexto);

                    System.out.println("Enviado: " + respuestaTexto);

                    break;

                    // RECORD
                } else if (mensaje.equalsIgnoreCase("RECORD")) {

                    respuestaTexto = obtenerRecord();

                    // NUMERO
                } else if (mensaje.matches("\\d+")) {

                    int numero;

                    try {

                        numero = Integer.parseInt(mensaje);

                    } catch (NumberFormatException e) {

                        respuestaTexto = "ERR Comando no válido";

                        salida.println(respuestaTexto);
                        continue;
                    }

                    if (numero < 1 || numero > 100) {

                        respuestaTexto = "ERR Comando no válido";

                    } else {

                        intentos++;

                        if (numero < numeroSecreto) {

                            respuestaTexto = "MAYOR";

                        } else if (numero > numeroSecreto) {

                            respuestaTexto = "MENOR";

                        } else {

                            respuestaTexto = "ACIERTO en " + intentos + " intentos";

                            // Nuevo record
                            actualizarRecord(intentos, nombre);
                        }
                    }

                    // ERR
                } else {

                    respuestaTexto = "ERR Comando no válido";
                }

                salida.println(respuestaTexto);

                System.out.println("Enviado a " + nombre + ": " + respuestaTexto);

                if (respuestaTexto.startsWith("ACIERTO")) {
                    break;
                }
            }

        } catch (IOException e) {

            System.out.println("Jugador desconectado: " + nombre);

        } finally {

            try {

                cliente.close();

                System.out.println("Conexión cerrada: " + nombre);

            } catch (IOException e) {
                // Ignoramos el error de cierre.
            }
        }
    }

    // Nuevo record
    private static synchronized void actualizarRecord(int intentos, String nombre) {

        if (intentos < record) {

            record = intentos;
            nombreRecord = nombre;

            System.out.println("Nuevo récord: " + record
                    + " intentos (" + nombreRecord + ")");
        }
    }

    // Ver record
    private static synchronized String obtenerRecord() {

        if (record == Integer.MAX_VALUE) {

            return "OK Todavía no hay récord";
        }

        return "OK Récord: " + record + " intentos (" + nombreRecord + ")";
    }
}