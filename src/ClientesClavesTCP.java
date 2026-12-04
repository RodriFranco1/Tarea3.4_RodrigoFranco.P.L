import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ConnectException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

//Cliente TCP con menú por consola para probar el servicio de contraseñas.

public class ClientesClavesTCP {

    private static final String HOST = "127.0.0.1";
    private static final int PUERTO = 5100;

    public static void main(String[] args) {
        try (Socket socket = new Socket(HOST, PUERTO);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             Scanner teclado = new Scanner(System.in)) {

            System.out.println("Conectado al servicio de contraseñas.\n");

            boolean salir = false;
            while (!salir && teclado.hasNextLine()) {
                mostrarMenu();
                String opcion = teclado.nextLine().trim();

                switch (opcion) {
                    case "1":
                        evaluar(teclado, in, out);
                        break;
                    case "2":
                        generar(teclado, in, out);
                        break;
                    case "3":
                        salir(in, out);
                        salir = true;
                        break;
                    default:
                        System.out.println("Opción no válida.\n");
                }
            }
        } catch (ConnectException e) {
            System.out.println("Error: no hay ningún servidor escuchando en " + HOST + ":" + PUERTO);
        } catch (IOException e) {
            System.out.println("Error de comunicación: " + e.getMessage());
        }
    }

    private static void mostrarMenu() {
        System.out.println("1. Evaluar contraseña");
        System.out.println("2. Generar contraseña");
        System.out.println("3. Salir");
        System.out.print("Elige una opción: ");
    }

    private static void evaluar(Scanner teclado, BufferedReader in, PrintWriter out) throws IOException {
        System.out.print("Introduce la contraseña a evaluar: ");
        String password = teclado.nextLine();

        out.println("EVALUAR " + password);
        System.out.println("Fortaleza: " + leerRespuesta(in) + "\n");
    }

    private static void generar(Scanner teclado, BufferedReader in, PrintWriter out) throws IOException {
        System.out.print("Introduce la longitud (8-32): ");
        String longitud = teclado.nextLine().trim();

        out.println("GENERAR " + longitud);
        System.out.println("Respuesta: " + leerRespuesta(in) + "\n");
    }

    private static void salir(BufferedReader in, PrintWriter out) throws IOException {
        out.println("FIN");
        System.out.println("Servidor: " + leerRespuesta(in));
    }

    // Lee una línea del servidor; si la conexión lanza error
    private static String leerRespuesta(BufferedReader in) throws IOException {
        String respuesta = in.readLine();
        if (respuesta == null) {
            throw new IOException("el servidor cerró la conexión");
        }
        return respuesta;
    }
}
