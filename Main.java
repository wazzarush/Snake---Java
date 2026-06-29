import javax.swing.SwingUtilities; // Permite ejecutar código en el hilo de eventos de Swing

public class Main {

    public static void main(String[] args) {
        // invokeLater garantiza que la ventana se cree en el Event Dispatch Thread (EDT),
        // que es el hilo correcto para todo lo relacionado con la interfaz gráfica en Swing.
        SwingUtilities.invokeLater(() -> new SnakeFrame()); // Crea e inicia la ventana del juego
    }
}