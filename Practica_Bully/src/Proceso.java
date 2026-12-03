// Representa un proceso (nodo) del sistema distribuido
public class Proceso {

    int id;           // Identificador único del proceso
    boolean activo;   // true = funcionando, false = caído
    int coordinador;  // ID del coordinador que conoce este proceso

    public Proceso(int id) {
        this.id = id;
        this.activo = true;
        this.coordinador = 0; // 0 = todavía no conoce coordinador
    }

    // Envía un mensaje a otro proceso a través de la red.
    // Devuelve true si el destino está activo (recibió el mensaje)
    // o false si está inactivo (nadie responde).
    public boolean enviarMensaje(Proceso destino, TipoMensaje tipo, Red red) {
        return red.enviar(this, destino, tipo);
    }

    // Indica si este proceso es el coordinador (un proceso caído no puede serlo)
    public boolean esCoordinador() {
        return activo && coordinador == id;
    }

    @Override
    public String toString() {
        String texto = "P" + id + (activo ? " (activo)" : " (inactivo)");
        if (esCoordinador()) {
            texto += " [coordinador]";
        }
        return texto;
    }
}
