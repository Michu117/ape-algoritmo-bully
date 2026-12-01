import java.util.ArrayList;
import java.util.List;

public class Main {

    // Representación básica de un proceso del sistema distribuido
    static class Proceso {
        int id;
        boolean activo;

        Proceso(int id) {
            this.id = id;
            this.activo = true;
        }

        @Override
        public String toString() {
            return "P" + id + (activo ? " (activo)" : " (inactivo)");
        }
    }

    public static void main(String[] args) {
        List<Proceso> procesos = new ArrayList<>();

        for (int i = 1; i <= 5; i++) {
            procesos.add(new Proceso(i));
        }

        System.out.println("Procesos del sistema distribuido:");
        for (Proceso p : procesos) {
            System.out.println("  " + p);
        }
    }
}
