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

    public static void main(String[] args) {

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("ServidorTCP escuchando en el puerto " + PUERTO + "...");
            System.out.println("El numero secreto ya esta pensado");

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

        try (
            BufferedReader entrada = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
            PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true)
        ) {
            System.out.println("Nuevo número secreto generado.");

            String mensaje;

            while ((mensaje = entrada.readLine()) != null) {

                System.out.println("Recibido: " + mensaje);

                String respuestaTexto;

                if (mensaje.equalsIgnoreCase("ADIOS")) {

                    respuestaTexto = "OK Hasta luego";

                    salida.println(respuestaTexto);

                    break;

                } else if (mensaje.matches("\\d+")) {

                    int numero;

                    try {

                        numero = Integer.parseInt(mensaje);

                    } catch (NumberFormatException e) {

                        salida.println("ERR Comando no válido");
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
                        }
                    }

                } else {

                    respuestaTexto = "ERR Comando no válido";
                }

                salida.println(respuestaTexto);

                System.out.println("Enviado: " + respuestaTexto);

                if (respuestaTexto.startsWith("ACIERTO")) {
                    break;
                }
            }

        } catch (IOException e) {

            // El cliente puede cerrar la conexión abruptamente.
            // No mostramos la traza de la excepción.
            System.out.println("Cliente desconectado.");

        } finally {

            try {

                cliente.close();

                System.out.println("Conexión cerrada.");

            } catch (IOException e) {
                // Ignoramos el error de cierre.
            }
        }
    }
}