import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

// Servidor TCP de contraseñas. Escucha en el puerto 5100 y atiende a un cliente por turno hasta que envíe "FIN" en donde
// se evalua la password en 3 segun su tamaño y da contraseñas aleatorias
public class ServidorClavesTCP {

    private static final int PUERTO = 5100;
    private static final int LONG_MIN = 8;
    private static final int LONG_MAX = 32;

    private static final String MAYUSCULAS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String MINUSCULAS = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITOS = "0123456789";
    private static final String SIMBOLOS = "!@#$%&*?+-_=";

    private static final SecureRandom RANDOM = new SecureRandom();

    public static void main(String[] args) {
        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("ServidorClavesTCP escuchando en el puerto " + PUERTO + "...");

            // Un cliente por turno: se acepta, se atiende hasta FIN y se cierra
            while (true) {
                try (Socket cliente = servidor.accept()) {
                    System.out.println("Cliente conectado desde " + cliente.getInetAddress().getHostAddress());
                    atenderCliente(cliente);
                    System.out.println("Cliente desconectado.");
                } catch (IOException e) {
                    System.err.println("Error con el cliente: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("No se pudo iniciar el servidor: " + e.getMessage());
        }
    }

    private static void atenderCliente(Socket cliente) throws IOException {
        BufferedReader in = new BufferedReader(
                new InputStreamReader(cliente.getInputStream(), StandardCharsets.UTF_8));
        PrintWriter out = new PrintWriter(
                new OutputStreamWriter(cliente.getOutputStream(), StandardCharsets.UTF_8), true);

        String linea;
        while ((linea = in.readLine()) != null) {
            linea = linea.trim();

            if (linea.equalsIgnoreCase("FIN")) {
                out.println("ADIOS");
                break;
            }
            out.println(procesarComando(linea));
        }
    }

    // Separa el comando de su argumento y delega en la función correspondiente
    private static String procesarComando(String linea) {
        String[] partes = linea.split(" ", 2);
        String comando = partes[0].toUpperCase();
        String argumento = partes.length > 1 ? partes[1] : "";

        switch (comando) {
            case "EVALUAR":
                return evaluar(argumento);
            case "GENERAR":
                return generar(argumento.trim());
            default:
                return "ERROR_COMANDO";
        }
    }

    //FUERTE: 8+ caracteres con mayúscula, minúscula, símbolo y dígito.
    // MEDIA:  6+ caracteres (y no cumple lo anterior).
    // DEBIL:  el resto.
    private static String evaluar(String password) {
        boolean tieneMayuscula = false;
        boolean tieneMinuscula = false;
        boolean tieneDigito = false;
        boolean tieneSimbolo = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                tieneMayuscula = true;
            } else if (Character.isLowerCase(c)) {
                tieneMinuscula = true;
            } else if (Character.isDigit(c)) {
                tieneDigito = true;
            } else {
                tieneSimbolo = true;
            }
        }

        boolean fuerte = password.length() >= LONG_MIN
                && tieneMayuscula && tieneMinuscula && tieneDigito && tieneSimbolo;

        if (fuerte) {
            return "FUERTE";
        } else if (password.length() >= 6) {
            return "MEDIA";
        } else {
            return "DEBIL";
        }
    }

    //Genera una contraseña aleatoria que incluye al menos una mayúscula,
    //una minúscula, un dígito y un símbolo, de modo que siempre sea FUERTE.

    private static String generar(String textoLongitud) {
        int longitud;
        try {
            longitud = Integer.parseInt(textoLongitud);
        } catch (NumberFormatException e) {
            return "ERROR_PARAMETRO";
        }
        if (longitud < LONG_MIN || longitud > LONG_MAX) {
            return "ERROR_PARAMETRO";
        }

        String todos = MAYUSCULAS + MINUSCULAS + DIGITOS + SIMBOLOS;
        char[] clave = new char[longitud];

        // Una posición por cada clase obligatoria
        clave[0] = aleatorio(MAYUSCULAS);
        clave[1] = aleatorio(MINUSCULAS);
        clave[2] = aleatorio(DIGITOS);
        clave[3] = aleatorio(SIMBOLOS);

        for (int i = 4; i < longitud; i++) {
            clave[i] = aleatorio(todos);
        }

        // Mezclar para que las clases obligatorias no ocupen siempre las mismas posiciones
        for (int i = longitud - 1; i > 0; i--) {
            int j = RANDOM.nextInt(i + 1);
            char tmp = clave[i];
            clave[i] = clave[j];
            clave[j] = tmp;
        }

        return new String(clave);
    }

    private static char aleatorio(String conjunto) {
        return conjunto.charAt(RANDOM.nextInt(conjunto.length()));
    }
}