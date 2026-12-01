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

            boolean continuar = true;

            while (continuar) {

                System.out.print("Adivina el numero del 1 al 100: ");

                String mensaje = scanner.nextLine().trim();

                salida.println(mensaje);

                String respuesta = entrada.readLine();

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

            System.err.println("Error de conexión: " + e.getMessage());
        }
    }
}