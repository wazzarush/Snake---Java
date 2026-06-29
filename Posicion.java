/**
 * Clase Posicion
 * Representa una coordenada (fila, columna) en el tablero del juego.
 * Almacena la posición de la serpiente y la comida.
 */
public class Posicion {                          // Clase pública llamada Posicion

    // Atributos de la posición
    private int fila;                            // Número de fila (eje Y) en el tablero
    private int columna;                         // Número de columna (eje X) en el tablero

    /**
     * Constructor de Posicion
     * @param fila    fila en el tablero
     * @param columna columna en el tablero
     */
    public Posicion(int fila, int columna) {     // Constructor que recibe fila y columna
        this.fila = fila;                        // Asigna el parámetro fila al atributo de la instancia
        this.columna = columna;                  // Asigna el parámetro columna al atributo de la instancia
    }

    // ── Getters ──────────────────────────────────────────────
    public int getFila()    { return fila; }     // Devuelve el valor de la fila
    public int getColumna() { return columna; }  // Devuelve el valor de la columna

    // ── Setters ──────────────────────────────────────────────
    public void setFila(int fila)       { this.fila = fila; }         // Actualiza la fila
    public void setColumna(int columna) { this.columna = columna; }   // Actualiza la columna

    /**
     * Compara si dos posiciones son iguales.
     */
    public boolean equals(Posicion otra) {       // Método personalizado de igualdad (recibe otra Posicion)
        return this.fila == otra.fila && this.columna == otra.columna; // True si fila y columna coinciden
    }

    @Override
    public String toString() {                   // Representación en texto de la posición
        return "(" + fila + ", " + columna + ")"; // Devuelve algo como "(5, 10)"
    }
}