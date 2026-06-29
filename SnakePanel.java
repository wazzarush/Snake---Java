import javax.swing.*;              // Componentes Swing (JPanel, Timer, etc.)
import java.awt.*;                 // Clases gráficas (Graphics, Color, Font, etc.)
import java.awt.event.KeyEvent;    // Códigos de teclas
import java.util.LinkedList;       // Para iterar el cuerpo de la serpiente al dibujarlo

public class SnakePanel extends JPanel implements Runnable { // Panel que además corre en un hilo propio

    // ── Constantes del tablero ─────────────────────────────
    private static final int ALTO = 20;       // Número de filas del tablero
    private static final int ANCHO = 40;      // Número de columnas del tablero
    private static final int CELL_SIZE = 25;  // Tamaño en píxeles de cada celda
    private static final int PADDING = 10;    // Margen en píxeles alrededor del tablero

    // ── Estado del juego ───────────────────────────────────
    private Serpiente serpiente;              // Instancia de la serpiente
    private Comida comida;                    // Instancia de la comida
    private int puntaje = 0;                  // Puntaje actual de la partida
    private int record = 0;                   // Puntaje más alto registrado en la sesión
    private int nivel = 1;                    // Nivel actual (aumenta con el puntaje)
    private long velocidad = 150;             // Milisegundos entre cada movimiento de la serpiente
    private boolean pausa = false;            // True si el juego está pausado
    private boolean enCurso = false;          // True si una partida está activa
    private boolean juegoIniciado = false;    // True si se inició al menos una partida
    private String estadoPantalla = "inicio"; // Estado visual: "inicio", "jugando" o "gameover"

    private String proximaDireccion = "right"; // Dirección que se aplicará en el próximo tick

    // ── Control del hilo ───────────────────────────────────
    private Thread gameThread;                          // Hilo principal del bucle de juego
    private boolean corriendo = true;                   // False para detener el hilo
    private long tiempoUltimaActualizacion = 0;         // Marca de tiempo del último movimiento

    // ── Colores de la interfaz ─────────────────────────────
    private static final Color COLOR_FONDO            = new Color(40, 44, 52);   // Fondo oscuro
    private static final Color COLOR_SERPIENTE_CABEZA = new Color(76, 175, 80);  // Verde claro (cabeza)
    private static final Color COLOR_SERPIENTE_CUERPO = new Color(56, 142, 60);  // Verde oscuro (cuerpo)
    private static final Color COLOR_COMIDA           = new Color(244, 67, 54);  // Rojo (comida)
    private static final Color COLOR_BORDE            = new Color(144, 202, 249);// Azul claro (borde tablero)
    private static final Color COLOR_TEXTO            = new Color(255, 255, 255);// Blanco (texto)

    public SnakePanel() {
        // Define el tamaño preferido del panel: ancho y alto del tablero + márgenes + 60px para el HUD
        setPreferredSize(new Dimension(
            ANCHO * CELL_SIZE + PADDING * 2,
            ALTO * CELL_SIZE + PADDING * 2 + 60
        ));
        setBackground(COLOR_FONDO); // Color de fondo del panel
        setFocusable(true);         // Necesario para recibir foco (aunque el foco principal está en JFrame)

        gameThread = new Thread(this); // Crea el hilo pasando este objeto (implementa Runnable)
        gameThread.start();            // Inicia el hilo → llama a run()
    }

    @Override
    public void run() {                                        // Método ejecutado por el hilo del juego
        while (corriendo) {                                    // Bucle infinito mientras el juego corra
            if (enCurso) {                                     // Solo actualiza lógica si hay partida activa
                long ahora = System.currentTimeMillis();       // Obtiene el tiempo actual en ms
                if (ahora - tiempoUltimaActualizacion >= velocidad) { // Si pasó suficiente tiempo...
                    actualizar();                              // ...ejecuta un tick de lógica del juego
                    tiempoUltimaActualizacion = ahora;         // Guarda el momento del último tick
                }
            }
            repaint();               // Solicita redibujar el panel (~60 veces por segundo)
            try {
                Thread.sleep(16);    // Pausa ~16ms para lograr ~60 FPS en el renderizado
            } catch (InterruptedException e) {
                e.printStackTrace(); // Imprime error si el hilo es interrumpido inesperadamente
            }
        }
    }

    private void actualizar() {
        if (pausa) return; // Si está pausado, no hace nada

        serpiente.cambiarDireccion(proximaDireccion); // Aplica la dirección solicitada por el usuario

        // Calcula si la próxima posición de la cabeza coincide con la comida (anticipación)
        boolean comiendo = serpiente.getCabeza() != null &&
            new Posicion(
                serpiente.getCabeza().getFila()    + desplazamientoFila(),    // Fila futura de la cabeza
                serpiente.getCabeza().getColumna() + desplazamientoColumna()  // Columna futura de la cabeza
            ).equals(comida.getPosicion()); // True si la próxima celda es la comida

        serpiente.mover(comiendo); // Mueve la serpiente; si 'comiendo' es true, crece

        // Verifica colisión con borde o consigo misma → fin de partida
        if (serpiente.colisionaConBorde(ALTO, ANCHO) ||
            serpiente.colisionaConsigoMisma()) {
            enCurso = false;               // Detiene la partida
            estadoPantalla = "gameover";   // Cambia a pantalla de game over
            if (puntaje > record) record = puntaje; // Actualiza el récord si corresponde
            return;                        // Sale del método sin seguir procesando
        }

        // Verifica si la cabeza está sobre la comida (después de moverse)
        if (serpiente.colisionaCon(comida.getPosicion())) {
            puntaje += 10 * nivel;                              // Suma puntos según nivel actual
            comida.generar(ALTO, ANCHO, serpiente.getCuerpo()); // Genera nueva comida en posición aleatoria
            verificarNivel();                                   // Comprueba si subir de nivel
        }
    }

    private void verificarNivel() {
        if (puntaje >= nivel * 50) {                         // Si el puntaje supera el umbral del nivel actual
            nivel++;                                          // Sube al siguiente nivel
            velocidad = Math.max(80, velocidad - 40);        // Aumenta la velocidad (mínimo 80ms entre ticks)
        }
    }

    // Devuelve el desplazamiento de fila según la dirección actual de la serpiente
    private int desplazamientoFila() {
        switch (serpiente.getDireccion()) {
            case "up":   return -1; // Arriba: fila disminuye
            case "down": return  1; // Abajo: fila aumenta
            default:     return  0; // Izquierda/Derecha: sin cambio en fila
        }
    }

    // Devuelve el desplazamiento de columna según la dirección actual de la serpiente
    private int desplazamientoColumna() {
        switch (serpiente.getDireccion()) {
            case "left":  return -1; // Izquierda: columna disminuye
            case "right":  return 1; // Derecha: columna aumenta
            default:       return 0; // Arriba/Abajo: sin cambio en columna
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);                    // Llama al método padre para limpiar el fondo
        Graphics2D g2d = (Graphics2D) g;            // Convierte a Graphics2D para más funcionalidades
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                             RenderingHints.VALUE_ANTIALIAS_ON); // Activa antialiasing (bordes suaves)

        // Delega el dibujo según el estado actual de la pantalla
        if      (estadoPantalla.equals("inicio"))   dibujarPantallaInicio(g2d);
        else if (estadoPantalla.equals("jugando"))  dibujarJuego(g2d);
        else if (estadoPantalla.equals("gameover")) dibujarGameOver(g2d);
    }

    private void dibujarPantallaInicio(Graphics2D g2d) {
        g2d.setColor(COLOR_TEXTO);                            // Color blanco para el título
        g2d.setFont(new Font("Arial", Font.BOLD, 40));        // Fuente grande y negrita
        String titulo = "SNAKE";
        FontMetrics fm = g2d.getFontMetrics();                // Mide el texto para centrarlo
        int x = (getWidth() - fm.stringWidth(titulo)) / 2;   // Calcula X para centrar horizontalmente
        g2d.drawString(titulo, x, 80);                        // Dibuja el título en Y=80

        g2d.setFont(new Font("Arial", Font.PLAIN, 16));       // Fuente más pequeña para instrucciones
        g2d.setColor(new Color(200, 200, 200));               // Gris claro
        String[] lineas = {                                   // Textos de instrucciones
            "Usa W, A, S, D o FLECHAS para moverte",
            "Come la comida (puntos rojos) para crecer",
            "Evita las paredes y tu propio cuerpo",
            "",
            "Presiona ENTER para comenzar"
        };
        int y = 150;                                          // Posición Y inicial de las instrucciones
        for (String linea : lineas) {                         // Recorre cada línea de instrucción
            fm = g2d.getFontMetrics();
            x = (getWidth() - fm.stringWidth(linea)) / 2;    // Centra cada línea individualmente
            g2d.drawString(linea, x, y);                      // Dibuja la línea
            y += 30;                                          // Baja 30px para la siguiente línea
        }
    }

    private void dibujarJuego(Graphics2D g2d) {
        // HUD (encabezado con información)
        g2d.setColor(COLOR_TEXTO);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        g2d.drawString("Puntaje: " + puntaje + " | Nivel: " + nivel + " | Récord: " + record,
            PADDING, PADDING + 20);                           // Dibuja el HUD en la parte superior

        if (pausa) {                                          // Si está pausado, muestra indicador
            g2d.setColor(new Color(255, 193, 7));             // Color amarillo para "PAUSA"
            g2d.setFont(new Font("Arial", Font.BOLD, 16));
            g2d.drawString("[ PAUSA ]", getWidth() - 150, PADDING + 20); // Esquina superior derecha
        }

        int offsetX = PADDING;           // Desplazamiento horizontal del tablero
        int offsetY = PADDING + 40;      // Desplazamiento vertical del tablero (deja espacio para HUD)

        // Dibuja el borde del tablero
        g2d.setColor(COLOR_BORDE);
        g2d.setStroke(new BasicStroke(3));                    // Grosor del borde: 3px
        g2d.drawRect(offsetX, offsetY, ANCHO * CELL_SIZE, ALTO * CELL_SIZE); // Rectángulo del tablero

        // Dibuja la comida como un óvalo rojo
        Posicion posComida = comida.getPosicion();
        g2d.setColor(COLOR_COMIDA);
        g2d.fillOval(
            offsetX + posComida.getColumna() * CELL_SIZE + 2, // X: columna * tamaño + offset + margen interno
            offsetY + posComida.getFila()    * CELL_SIZE + 2, // Y: fila * tamaño + offset + margen interno
            CELL_SIZE - 4, CELL_SIZE - 4                      // Tamaño: celda menos 4px de margen
        );

        // Dibuja cada segmento de la serpiente
        LinkedList<Posicion> cuerpo = serpiente.getCuerpo();
        for (int i = 0; i < cuerpo.size(); i++) {
            Posicion seg = cuerpo.get(i);
            if (i == 0) {                                     // Segmento 0 = cabeza
                g2d.setColor(COLOR_SERPIENTE_CABEZA);         // Verde claro
                g2d.fillRect(                                 // Rectángulo completo (sin margen interno)
                    offsetX + seg.getColumna() * CELL_SIZE,
                    offsetY + seg.getFila()    * CELL_SIZE,
                    CELL_SIZE, CELL_SIZE
                );
            } else {                                          // Segmentos 1..n = cuerpo
                g2d.setColor(COLOR_SERPIENTE_CUERPO);         // Verde oscuro
                g2d.fillRect(                                 // Rectángulo con 1px de margen (efecto cuadrícula)
                    offsetX + seg.getColumna() * CELL_SIZE + 1,
                    offsetY + seg.getFila()    * CELL_SIZE + 1,
                    CELL_SIZE - 2, CELL_SIZE - 2
                );
            }
        }
    }

    private void dibujarGameOver(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 150));               // Negro semitransparente
        g2d.fillRect(0, 0, getWidth(), getHeight());          // Cubre toda la pantalla como overlay

        // Texto "GAME OVER" en rojo grande
        g2d.setColor(COLOR_COMIDA);
        g2d.setFont(new Font("Arial", Font.BOLD, 50));
        String gameOver = "GAME OVER";
        FontMetrics fm = g2d.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(gameOver)) / 2; // Centra horizontalmente
        g2d.drawString(gameOver, x, 150);                    // Dibuja en Y=150

        // Puntaje y récord
        g2d.setColor(COLOR_TEXTO);
        g2d.setFont(new Font("Arial", Font.PLAIN, 24));
        String puntajeStr = "Puntaje: " + puntaje;
        String recordStr  = "Récord: " + record;
        fm = g2d.getFontMetrics();
        x = (getWidth() - fm.stringWidth(puntajeStr)) / 2;
        g2d.drawString(puntajeStr, x, 250);                  // Dibuja puntaje en Y=250
        x = (getWidth() - fm.stringWidth(recordStr)) / 2;
        g2d.drawString(recordStr, x, 300);                   // Dibuja récord en Y=300

        // Instrucciones finales
        g2d.setColor(new Color(200, 200, 200));
        g2d.setFont(new Font("Arial", Font.PLAIN, 18));
        String[] lineas = { "Presiona R para reiniciar", "Presiona Q para salir" };
        int y = 380;
        for (String linea : lineas) {
            fm = g2d.getFontMetrics();
            x = (getWidth() - fm.stringWidth(linea)) / 2;    // Centra cada línea
            g2d.drawString(linea, x, y);
            y += 30;                                          // Siguiente línea 30px abajo
        }
    }

    public void procesarTecla(int keyCode) {                  // Procesa la tecla presionada
        switch (keyCode) {
            case KeyEvent.VK_W:
            case KeyEvent.VK_UP:    proximaDireccion = "up";    break; // W o ↑ → arriba
            case KeyEvent.VK_S:
            case KeyEvent.VK_DOWN:  proximaDireccion = "down";  break; // S o ↓ → abajo
            case KeyEvent.VK_A:
            case KeyEvent.VK_LEFT:  proximaDireccion = "left";  break; // A o ← → izquierda
            case KeyEvent.VK_D:
            case KeyEvent.VK_RIGHT: proximaDireccion = "right"; break; // D o → → derecha
            case KeyEvent.VK_P:
                if (enCurso) pausa = !pausa; break;                    // P → alterna pausa
            case KeyEvent.VK_ENTER:
                if (estadoPantalla.equals("inicio")) iniciarJuego(); break; // ENTER en menú → iniciar
            case KeyEvent.VK_R:
                if (estadoPantalla.equals("gameover")) iniciarJuego(); break; // R en gameover → reiniciar
            case KeyEvent.VK_Q:
                if (estadoPantalla.equals("gameover")) {
                    corriendo = false; // Detiene el hilo del juego
                    System.exit(0);    // Cierra la aplicación
                }
                break;
        }
    }

    private void iniciarJuego() {
        serpiente  = new Serpiente(ALTO / 2, ANCHO / 2);           // Crea serpiente en el centro del tablero
        comida     = new Comida(ALTO, ANCHO, serpiente.getCuerpo()); // Genera comida en posición aleatoria válida
        puntaje    = 0;                                             // Reinicia puntaje
        nivel      = 1;                                             // Reinicia nivel
        velocidad  = 400;            // Velocidad inicial lenta: 400ms entre movimientos
        tiempoUltimaActualizacion = System.currentTimeMillis();     // Marca el inicio del primer tick
        pausa      = false;          // Sin pausa al iniciar
        enCurso    = true;           // Activa la partida
        juegoIniciado = true;        // Marca que ya se inició al menos una vez
        estadoPantalla = "jugando";  // Cambia la pantalla al estado de juego
        proximaDireccion = "right";  // Dirección inicial: derecha
    }

    public void detener() {
        corriendo = false; // Pone corriendo en false para que el bucle de run() termine
    }
}