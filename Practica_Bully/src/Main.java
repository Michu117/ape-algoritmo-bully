import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        String modo = args.length > 0 ? args[0] : "simulacion";

        switch (modo) {
            case "parte2" -> parte2();
            case "simulacion" -> simulacion();
            default -> {
                System.out.println("Modo desconocido: " + modo);
                System.out.println("Modos disponibles: parte2, simulacion");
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
        List<Proceso> procesos = crearProcesos(5);
        asignarCoordinador(procesos, 5);
        mostrarParte2(procesos);
    }

    static void mostrarParte2(List<Proceso> procesos) {
        System.out.println("=== Parte 2: Implementación básica ===");
        mostrarProcesos(procesos);

        System.out.println();
        System.out.println("Coordinador inicial: P5");
        System.out.println();

        Red red = new Red(true);
        System.out.println("Prueba de envío de mensajes:");
        procesos.get(0).enviarMensaje(procesos.get(4), TipoMensaje.PING, red);
    }

    // Parte 3: falla del coordinador P5, detección por P2 y elección con Bully
    static void simulacion() {
        List<Proceso> procesos = crearProcesos(5);
        asignarCoordinador(procesos, 5);
        mostrarParte2(procesos);

        Proceso p2 = procesos.get(1);
        Proceso p5 = procesos.get(4);

        System.out.println();
        System.out.println("=== Parte 3: Simulación de falla del coordinador ===");

        // 1. Se desactiva el coordinador
        p5.activo = false;
        System.out.println("P5 (coordinador) falla y queda inactivo.");
        mostrarProcesos(procesos);

        // 2. P2 intenta comunicarse con el coordinador y detecta la falla.
        //    Este PING va en su propia red para no mezclarlo con los mensajes de la elección.
        System.out.println();
        System.out.println("Detección de la falla:");
        Red redDeteccion = new Red(true);
        boolean respondio = p2.enviarMensaje(p5, TipoMensaje.PING, redDeteccion);
        if (!respondio) {
            System.out.println("P2 no recibió respuesta de P5: detecta la falla del coordinador.");
        }

        // 3. P2 inicia la elección
        System.out.println();
        System.out.println("Registro de mensajes de la elección:");
        Red red = new Red(true);
        Proceso nuevo = Bully.eleccion(procesos, p2, red, true);

        // 4. Estado final
        System.out.println();
        System.out.println("Nuevo coordinador: P" + nuevo.id);
        mostrarProcesos(procesos);
    }
}
