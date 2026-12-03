import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

// Simula la red por la que viajan los mensajes y lleva el registro de todos ellos
public class Red {

    // Tiempo que tarda un mensaje en llegar a un proceso activo
    public static final int LATENCIA_MS = 20;
    // Tiempo que se espera una respuesta antes de dar por caído al destino
    public static final int TIMEOUT_MS = 100;

    private final List<String> registro = new ArrayList<>();
    private final Map<TipoMensaje, Integer> contadores = new EnumMap<>(TipoMensaje.class);
    private final boolean mostrarMensajes; // si es false, no imprime cada mensaje

    public Red(boolean mostrarMensajes) {
        this.mostrarMensajes = mostrarMensajes;
        for (TipoMensaje tipo : TipoMensaje.values()) {
            contadores.put(tipo, 0);
        }
    }

    // Envía un mensaje, lo registra y simula la demora de la red.
    // Devuelve true si el destino está activo.
    public boolean enviar(Proceso origen, Proceso destino, TipoMensaje tipo) {
        contadores.put(tipo, contadores.get(tipo) + 1);

        String linea = String.format("[%02d] %-12s P%d -> P%d",
                registro.size() + 1, tipo, origen.id, destino.id);

        boolean recibido = destino.activo;
        if (recibido) {
            esperar(LATENCIA_MS);              // el mensaje viaja por la red
            if (tipo == TipoMensaje.PING) {
                linea += "   (respondió)";
            }
        } else {
            esperar(TIMEOUT_MS);               // nadie responde: se agota la espera
            linea += "   (sin respuesta: P" + destino.id + " inactivo)";
        }

        registro.add(linea);
        if (mostrarMensajes) {
            System.out.println(linea);
        }
        return recibido;
    }

    // Cantidad de mensajes enviados de un tipo
    public int contar(TipoMensaje tipo) {
        return contadores.get(tipo);
    }

    // Muestra cuántos mensajes se enviaron en total y por tipo
    public void mostrarResumen() {
        int total = 0;
        System.out.println("Resumen de mensajes:");
        for (TipoMensaje tipo : TipoMensaje.values()) {
            System.out.printf("  %-12s %d%n", tipo, contar(tipo));
            total += contar(tipo);
        }
        System.out.println("  Total        " + total);
    }

    private void esperar(int milisegundos) {
        try {
            Thread.sleep(milisegundos);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
