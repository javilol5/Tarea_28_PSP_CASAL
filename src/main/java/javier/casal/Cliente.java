package javier.casal;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Cliente {

    public static final String HOST = "localhost";
    public static final int PUERTO_SERVIDOR = 5555;
    public static final int TIMEOUT_MS = 5000;  //5 segundo de espera entre timeout
    public static final int BUFFER_SIZE = 1024;

    public static final String RESET = "\u001B[0m";
    public static final String BLACK = "\u001B[30m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String ORANGE = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);


        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(TIMEOUT_MS);
            InetAddress direccionServidor = InetAddress.getByName(HOST);

            boolean continuar = true;

            while (continuar) {

                System.out.print("Adivina el numero del 1 al 100: ");
                String entrada = scanner.nextLine().trim();

                byte[] datos = entrada.getBytes(StandardCharsets.UTF_8);

                DatagramPacket envio = new DatagramPacket(
                        datos,
                        datos.length,
                        direccionServidor,
                        PUERTO_SERVIDOR
                );

                socket.send(envio);

                byte[] buffer = new byte[BUFFER_SIZE];

                DatagramPacket respuesta = new DatagramPacket(
                        buffer,
                        buffer.length
                );

                socket.receive(respuesta);

                String textoRespuesta = new String(
                        respuesta.getData(),
                        0,
                        respuesta.getLength(),
                        StandardCharsets.UTF_8
                );

                System.out.println("Servidor: " + textoRespuesta);

                if (entrada.equalsIgnoreCase("ADIOS")
                        || textoRespuesta.startsWith("ACIERTO")
                        || textoRespuesta.startsWith("OK")) {

                    continuar = false;
                }
            }
        } catch (IOException e) {

            System.err.println(RED + "Error" + RESET
                    + " de red en clienteUDP: " + e.getMessage());
        }


    }
}