import java.util.ArrayList;
import java.util.List;

public class Main {

    // Resultado de una elección: la red con sus contadores, el ganador y el tiempo
    record Resultado(Red red, Proceso coordinador, long tiempoMs) {}

    public static void main(String[] args) {
        String modo = args.length > 0 ? args[0] : "simulacion";

        switch (modo) {
            case "parte2" -> parte2();
            case "simulacion" -> simulacion();
            case "comparar" -> comparar();
            default -> {
                System.out.println("Modo desconocido: " + modo);
                System.out.println("Modos disponibles: parte2, simulacion, comparar");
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

    // Simula la falla del coordinador (el proceso de mayor ID), la detección por P2
    // y la elección. Si 'narrar' es true, imprime cada paso y cada mensaje.
    static Resultado fallaYEleccion(List<Proceso> procesos, boolean narrar) {
        Proceso p2 = procesos.get(1);
        Proceso coordinador = procesos.get(procesos.size() - 1);

        // 1. Se desactiva el coordinador
        coordinador.activo = false;
        if (narrar) {
            System.out.println("P" + coordinador.id + " (coordinador) falla y queda inactivo.");
            mostrarProcesos(procesos);
            System.out.println();
            System.out.println("Detección de la falla:");
        }

        // 2. P2 intenta comunicarse con el coordinador y detecta la falla.
        //    Este PING va en su propia red para no mezclarlo con los mensajes de la elección.
        Red redDeteccion = new Red(narrar);
        boolean respondio = p2.enviarMensaje(coordinador, TipoMensaje.PING, redDeteccion);
        if (!respondio && narrar) {
            System.out.println("P2 no recibió respuesta de P" + coordinador.id + ": detecta la falla del coordinador.");
            System.out.println();
            System.out.println("Registro de mensajes de la elección:");
        }

        // 3. P2 inicia la elección. El tiempo de convergencia va desde que P2
        //    detecta la falla hasta que se envía el último COORDINATOR.
        Red red = new Red(narrar);
        long inicio = System.nanoTime();
        Proceso nuevo = Bully.eleccion(procesos, p2, red, narrar);
        long tiempoMs = (System.nanoTime() - inicio) / 1_000_000;

        return new Resultado(red, nuevo, tiempoMs);
    }

    // Partes 2, 3 y 4 con 5 procesos
    static void simulacion() {
        List<Proceso> procesos = crearProcesos(5);
        asignarCoordinador(procesos, 5);
        mostrarParte2(procesos);

        System.out.println();
        System.out.println("=== Parte 3: Simulación de falla del coordinador ===");
        Resultado r = fallaYEleccion(procesos, true);

        // Estado final
        System.out.println();
        System.out.println("Nuevo coordinador: P" + r.coordinador().id);
        mostrarProcesos(procesos);

        // Parte 4: resumen
        System.out.println();
        System.out.println("=== Parte 4: Análisis de resultados ===");
        r.red().mostrarResumen();
        System.out.println("Nuevo coordinador:     P" + r.coordinador().id);
        System.out.println("Tiempo de convergencia: " + r.tiempoMs() + " ms");
    }

    // Parte 4: la misma simulación con 5, 10, 15 y 20 procesos
    static void comparar() {
        System.out.println("=== Parte 4: Comparación con distintos números de procesos ===");
        System.out.println("(falla el proceso de mayor ID y P2 detecta la falla; latencia "
                + Red.LATENCIA_MS + " ms, timeout " + Red.TIMEOUT_MS + " ms)");
        System.out.println();
        System.out.println("Procesos | ELECTION | OK  | COORDINATOR | Total | Coordinador | Tiempo (ms)");

        int[] cantidades = {5, 10, 15, 20};
        for (int n : cantidades) {
            List<Proceso> procesos = crearProcesos(n);
            asignarCoordinador(procesos, n);
            Resultado r = fallaYEleccion(procesos, false);
            Red red = r.red();

            System.out.printf("%8d | %8d | %3d | %11d | %5d | %-11s | %d%n",
                    n,
                    red.contar(TipoMensaje.ELECTION),
                    red.contar(TipoMensaje.OK),
                    red.contar(TipoMensaje.COORDINATOR),
                    red.totalEleccion(),
                    "P" + r.coordinador().id,
                    r.tiempoMs());
        }
    }
}
