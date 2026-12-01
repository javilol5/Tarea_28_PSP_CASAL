package javier.casal;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class Cliente {

    public static final String HOST = "localhost";
    public static final int PUERTO_SERVIDOR = 5555;

    public static final String RESET = "\u001B[0m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        try (
                Socket socket = new Socket(HOST, PUERTO_SERVIDOR);

                BufferedReader entrada = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));

                PrintWriter salida = new PrintWriter(
                        socket.getOutputStream(), true)
        ) {

            System.out.println("Conectado al servidor TCP.");

            // Identificación obligatoria
            System.out.print("Introduce tu nombre: ");
            String nombre = scanner.nextLine().trim();

            salida.println("HOLA " + nombre);

            String respuesta = entrada.readLine();

            System.out.println("Servidor: " + respuesta);

            if (!respuesta.startsWith("OK Hola")) {

                System.out.println("No se pudo identificar al jugador.");
                return;
            }

            boolean continuar = true;

            while (continuar) {

                System.out.println();
                System.out.println("1. Adivinar número");
                System.out.println("2. Consultar récord");
                System.out.println("3. Salir");

                System.out.print("Selecciona una opción: ");

                String opcion = scanner.nextLine().trim();

                String mensaje;

                if (opcion.equals("1")) {

                    System.out.print("Adivina el numero del 1 al 100: ");
                    mensaje = scanner.nextLine().trim();

                } else if (opcion.equals("2")) {

                    mensaje = "RECORD";

                } else if (opcion.equals("3")) {

                    mensaje = "ADIOS";

                } else {

                    mensaje = opcion;
                }

                salida.println(mensaje);

                respuesta = entrada.readLine();

                if (respuesta == null) {

                    System.out.println("El servidor ha cerrado la conexión.");
                    break;
                }

                System.out.println("Servidor: " + respuesta);

                if (mensaje.equalsIgnoreCase("ADIOS")
                        || respuesta.startsWith("ACIERTO")
                        || respuesta.startsWith("OK Hasta luego")) {

                    continuar = false;
                }
            }

            System.out.println("Conexión cerrada.");

        } catch (IOException e) {

            System.err.println(RED + "Error de conexión: "
                    + e.getMessage() + RESET);
        }
    }
}