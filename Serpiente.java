import java.util.LinkedList;    // Importa LinkedList para almacenar los segmentos del cuerpo

public class Serpiente {

    private LinkedList<Posicion> cuerpo;   // Lista de posiciones; el índice 0 es la cabeza
    private String direccion;              // Dirección actual: "up", "down", "left" o "right"

    /**
     * Constructor: crea la serpiente con 3 segmentos en posición inicial.
     */
    public Serpiente(int filaInicio, int columnaInicio) {
        this.cuerpo = new LinkedList<>();      // Inicializa la lista vacía
        this.direccion = "right";              // Dirección inicial: hacia la derecha

        // Segmento 0 (cabeza): en la posición indicada
        cuerpo.add(new Posicion(filaInicio, columnaInicio));
        // Segmento 1: una columna a la izquierda de la cabeza
        cuerpo.add(new Posicion(filaInicio, columnaInicio - 1));
        // Segmento 2 (cola): dos columnas a la izquierda de la cabeza
        cuerpo.add(new Posicion(filaInicio, columnaInicio - 2));
    }

    // ── Getters ──────────────────────────────────────────────
    public LinkedList<Posicion> getCuerpo() { return cuerpo; }          // Devuelve toda la lista de segmentos
    public Posicion getCabeza()             { return cuerpo.getFirst(); }// Devuelve el primer elemento (cabeza)
    public String getDireccion()            { return direccion; }        // Devuelve la dirección actual
    public int getLongitud()                { return cuerpo.size(); }    // Devuelve cuántos segmentos tiene

    /**
     * Cambia la dirección si no es la opuesta a la actual (no permite giro de 180°).
     */
    public void cambiarDireccion(String nuevaDireccion) {
        boolean opuesto =
            (nuevaDireccion.equals("up")    && direccion.equals("down"))  || // Arriba ↔ Abajo
            (nuevaDireccion.equals("down")  && direccion.equals("up"))    || // Abajo ↔ Arriba
            (nuevaDireccion.equals("left")  && direccion.equals("right")) || // Izquierda ↔ Derecha
            (nuevaDireccion.equals("right") && direccion.equals("left"));    // Derecha ↔ Izquierda

        if (!opuesto) {               // Solo cambia si NO es la dirección opuesta
            this.direccion = nuevaDireccion;
        }
    }

    /**
     * Mueve la serpiente un paso. Si crece, no elimina la cola.
     */
    public void mover(boolean crecer) {
        Posicion cabeza = getCabeza();           // Obtiene la posición actual de la cabeza
        int nuevaFila    = cabeza.getFila();     // Copia la fila actual
        int nuevaColumna = cabeza.getColumna();  // Copia la columna actual

        switch (direccion) {                     // Calcula la nueva posición según la dirección
            case "up":    nuevaFila--;    break; // Sube: resta 1 a la fila
            case "down":  nuevaFila++;    break; // Baja: suma 1 a la fila
            case "left":  nuevaColumna--; break; // Izquierda: resta 1 a la columna
            case "right": nuevaColumna++; break; // Derecha: suma 1 a la columna
        }

        cuerpo.addFirst(new Posicion(nuevaFila, nuevaColumna)); // Inserta la nueva cabeza al frente de la lista

        if (!crecer) {          // Si la serpiente NO debe crecer...
            cuerpo.removeLast(); // ...elimina el último segmento (cola) para mantener el tamaño
        }
        // Si crecer == true, la cola no se elimina → la serpiente crece en 1
    }

    /**
     * Verifica si la cabeza colisiona con una posición dada (ej. comida o borde).
     */
    public boolean colisionaCon(Posicion pos) {
        return getCabeza().equals(pos); // True si la cabeza está en la misma posición que 'pos'
    }

    /**
     * Verifica si la cabeza choca con cualquier parte del cuerpo (excepto ella misma).
     */
    public boolean colisionaConsigoMisma() {
        Posicion cabeza = getCabeza();           // Obtiene la posición de la cabeza
        for (int i = 1; i < cuerpo.size(); i++) { // Recorre desde el segmento 1 (no incluye cabeza)
            if (cabeza.equals(cuerpo.get(i))) return true; // Si coincide con algún segmento → colisión
        }
        return false; // No hubo colisión con el cuerpo
    }

    /**
     * Verifica si la cabeza choca con los bordes del tablero.
     */
    public boolean colisionaConBorde(int alto, int ancho) {
        Posicion cabeza = getCabeza();
        return cabeza.getFila() <= 0 || cabeza.getFila() >= alto - 1 ||    // Borde superior o inferior
               cabeza.getColumna() <= 0 || cabeza.getColumna() >= ancho - 1; // Borde izquierdo o derecho
    }
}