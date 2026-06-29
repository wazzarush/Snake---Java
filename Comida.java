import java.util.LinkedList;    // Importa LinkedList para recibir el cuerpo de la serpiente
import java.util.Random;        // Importa Random para generar posiciones aleatorias

public class Comida {

    private Posicion posicion;   // Guarda la posición actual de la comida en el tablero
    private Random   random;     // Objeto para generar números aleatorios

    /**
     * Constructor: genera la primera posición de la comida al crear la instancia.
     */
    public Comida(int alto, int ancho, LinkedList<Posicion> cuerpoSerpiente) {
        this.random = new Random();              // Inicializa el generador de números aleatorios
        generar(alto, ancho, cuerpoSerpiente);   // Llama a generar() para colocar la comida en el tablero
    }

    public Posicion getPosicion() { return posicion; } // Devuelve la posición actual de la comida

    /**
     * Genera una nueva posición aleatoria que NO esté encima de la serpiente.
     */
    public void generar(int alto, int ancho, LinkedList<Posicion> cuerpoSerpiente) {
        Posicion nueva;           // Variable temporal para la posición candidata
        boolean solapada;         // Bandera: true si la posición cae sobre la serpiente

        do {                      // Repite hasta encontrar una posición válida
            int fila    = random.nextInt(alto  - 2) + 1;  // Fila aleatoria entre 1 y alto-2 (evita bordes)
            int columna = random.nextInt(ancho - 2) + 1;  // Columna aleatoria entre 1 y ancho-2 (evita bordes)
            nueva = new Posicion(fila, columna);           // Crea la posición candidata

            solapada = false;                              // Asume que no hay solapamiento
            for (Posicion seg : cuerpoSerpiente) {         // Recorre cada segmento del cuerpo de la serpiente
                if (nueva.equals(seg)) {                   // Si la posición candidata coincide con un segmento
                    solapada = true;                       // Marca como solapada
                    break;                                 // Sale del for, ya no hace falta seguir revisando
                }
            }
        } while (solapada);      // Si hubo solapamiento, vuelve a intentar con otra posición

        this.posicion = nueva;   // Asigna la posición válida encontrada como posición de la comida
    }
}