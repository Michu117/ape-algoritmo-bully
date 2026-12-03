import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        String modo = args.length > 0 ? args[0] : "parte2";

        switch (modo) {
            case "parte2" -> parte2();
            default -> {
                System.out.println("Modo desconocido: " + modo);
                System.out.println("Modos disponibles: parte2");
            }
        }
    }

    // Crea los procesos P1..Pn, todos activos
    static List<Proceso> crearProcesos(int cantidad) {
        List<Proceso> procesos = new ArrayList<>();
        for (int i = 1; i <= cantidad; i++) {
            procesos.add(new Proceso(i));
        }
        return procesos;
    }

    // Todos los procesos reconocen al mismo coordinador
    static void asignarCoordinador(List<Proceso> procesos, int idCoordinador) {
        for (Proceso p : procesos) {
            p.coordinador = idCoordinador;
        }
    }

    static void mostrarProcesos(List<Proceso> procesos) {
        System.out.println("Procesos del sistema distribuido:");
        for (Proceso p : procesos) {
            System.out.println("  " + p);
        }
    }

    // Parte 2: lista de procesos, P5 como coordinador y prueba de envío de mensajes
    static void parte2() {
        System.out.println("=== Parte 2: Implementación básica ===");

        List<Proceso> procesos = crearProcesos(5);
        asignarCoordinador(procesos, 5);
        mostrarProcesos(procesos);

        System.out.println();
        System.out.println("Coordinador inicial: P5");
        System.out.println();

        Red red = new Red(true);
        System.out.println("Prueba de envío de mensajes:");
        procesos.get(0).enviarMensaje(procesos.get(4), TipoMensaje.PING, red);
    }
}
