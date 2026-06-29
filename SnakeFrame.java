import javax.swing.*;                    // Importa componentes Swing (JFrame, etc.)
import java.awt.event.KeyEvent;          // Importa eventos de teclado
import java.awt.event.KeyListener;       // Importa la interfaz para escuchar el teclado
import java.awt.event.WindowAdapter;     // Clase adaptadora para eventos de ventana
import java.awt.event.WindowEvent;       // Importa eventos de ventana (cierre, etc.)

public class SnakeFrame extends JFrame implements KeyListener { // Extiende JFrame e implementa KeyListener

    private SnakePanel gamePanel;        // Panel donde se dibuja y ejecuta el juego

    public SnakeFrame() {
        setTitle("Snake - GUI");                         // Título de la ventana
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Cierra la app al cerrar la ventana
        setResizable(false);                             // La ventana no puede redimensionarse
        setLocationRelativeTo(null);                     // Centra la ventana en pantalla

        gamePanel = new SnakePanel();   // Crea el panel del juego
        add(gamePanel);                 // Agrega el panel al JFrame

        addKeyListener(this);           // Registra este JFrame como receptor de eventos de teclado
        setFocusable(true);             // Permite que la ventana reciba el foco (necesario para teclas)

        addWindowListener(new WindowAdapter() {          // Listener para el evento de cierre
            @Override
            public void windowClosing(WindowEvent e) {
                gamePanel.detener();    // Detiene el hilo del juego al cerrar la ventana
                System.exit(0);        // Termina el programa
            }
        });

        pack();          // Ajusta el tamaño de la ventana al contenido (gamePanel)
        setVisible(true); // Hace visible la ventana
    }

    @Override
    public void keyPressed(KeyEvent e) {           // Se llama cuando el usuario presiona una tecla
        gamePanel.procesarTecla(e.getKeyCode());   // Pasa el código de tecla al panel para procesarlo
        requestFocus();                            // Devuelve el foco a esta ventana tras la pulsación
    }

    @Override
    public void keyReleased(KeyEvent e) { }        // No se usa, pero requerido por KeyListener

    @Override
    public void keyTyped(KeyEvent e) { }           // No se usa, pero requerido por KeyListener

    public static void main(String[] args) {       // Método main alternativo (también existe en Main.java)
        SwingUtilities.invokeLater(() -> new SnakeFrame()); // Crea la ventana en el hilo de eventos de Swing
    }
}