package ar.uba.fi.cb100.tps.tp2.juego_visual;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.HeadlessException;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import ar.uba.fi.cb100.tps.tp2.lectura.Tecla;

/**
 * Ventana con un tablero de celdas, personajes encima y el teclado listo para leer.
 * Version recortada de JuegoVisual de la catedra: solo lo que usa VistaGrafica y EntradaTeclado.
 * Filas y columnas van de 1 a n. Un simbolo sin apariencia definida se dibuja en magenta.
 */
public final class JuegoVisual {

    private static final Color COLOR_LINEA_DE_GRILLA = new Color(0, 0, 0, 28);
    private static final Color COLOR_FONDO_DE_TEXTO = new Color(30, 25, 45);
    private static final String FUENTE_DE_TEXTO = Font.SERIF;
    private static final Color COLOR_TITULO = new Color(242, 193, 78);
    private static final Color COLOR_TEXTO = new Color(243, 234, 215);
    private static final Color COLOR_SOMBRA = new Color(20, 14, 10);
    private static final Color COLOR_CAJA = new Color(20, 14, 10, 190);
    private static final Color COLOR_DESCONOCIDO = Color.MAGENTA;
    private static final int TAMANIO_MINIMO_DE_CELDA = 8;

    //Con que se dibuja un simbolo o un personaje: un color liso o una imagen (uno de los dos es null).
    private record Apariencia(Color color, BufferedImage imagen) { }

    //Un sprite con nombre, parado en una celda.
    private record Personaje(String nombre, Apariencia apariencia, int fila, int columna) { }

    private final Object candado = new Object(); // protege el estado: lo tocan el hilo del juego y el de Swing
    private int filas;
    private int columnas;
    private int tamanioDeCelda;
    private char[][] celdas;
    private String[] texto;   // null: se dibuja el tablero
    private BufferedImage fondoDeTexto;   // null: color liso
    private final Map<Character, Apariencia> apariencias = new HashMap<>();
    private final Map<String, Personaje> personajes = new LinkedHashMap<>(); // conserva el orden de dibujo
    private final BlockingQueue<Tecla> teclas = new LinkedBlockingQueue<>();
    private JPanel panel;
    private JFrame ventana;
    private JLabel barraDeMensaje;
    private volatile boolean abierta = false;

    /**
     * Crea la ventana (todavia oculta) con un tablero vacio.
     * @param titulo titulo de la ventana
     * @param filas cantidad de filas del tablero
     * @param columnas cantidad de columnas del tablero
     * @param tamanioDeCelda lado de cada celda en pixeles (al menos 8)
     * @throws IllegalArgumentException si alguna medida es invalida
     * @throws IllegalStateException si la maquina no tiene entorno grafico
     */
    public JuegoVisual(String titulo, int filas, int columnas, int tamanioDeCelda) {
        if (filas <= 0 || columnas <= 0) {
            throw new IllegalArgumentException("El tablero necesita al menos 1 fila y 1 columna: " + filas + "x" + columnas);
        }
        if (tamanioDeCelda < TAMANIO_MINIMO_DE_CELDA) {
            throw new IllegalArgumentException("La celda tiene que medir al menos " + TAMANIO_MINIMO_DE_CELDA + " pixeles");
        }
        this.filas = filas;
        this.columnas = columnas;
        this.tamanioDeCelda = tamanioDeCelda;
        this.celdas = new char[filas][columnas];
        for (char[] fila : this.celdas) {
            Arrays.fill(fila, ' ');
        }
        this.apariencias.put(' ', new Apariencia(Color.WHITE, null));
        construirVentana(titulo == null ? "Juego" : titulo);
    }

    /**
     * Redimensiona el tablero.
     * @param filas cantidad de filas del tablero
     * @param columnas cantidad de columnas del tablero
     * @param tamanioDeCelda lado de cada celda en pixeles (al menos 8)
     * @throws IllegalArgumentException si alguna medida es invalida
     */
    public void redimensionar(int filas, int columnas, int tamanioDeCelda) {
        if (filas <= 0 || columnas <= 0) {
            throw new IllegalArgumentException("El tablero necesita al menos 1 fila y 1 columna: " + filas + "x" + columnas);
        }
        if (tamanioDeCelda < TAMANIO_MINIMO_DE_CELDA) {
            throw new IllegalArgumentException("La celda tiene que medir al menos " + TAMANIO_MINIMO_DE_CELDA + " pixeles");
        }
        synchronized (this.candado) {
            this.filas = filas;
            this.columnas = columnas;
            this.tamanioDeCelda = tamanioDeCelda;
            this.celdas = new char[filas][columnas];
            for (char[] fila : this.celdas) {
                Arrays.fill(fila, ' ');
            }
        }
        enElHiloDeSwing(() -> {
            this.panel.setPreferredSize(new Dimension(columnas * tamanioDeCelda, filas * tamanioDeCelda));
            this.ventana.pack();
            this.ventana.setLocationRelativeTo(null);
        });
        redibujar();
    }

    /**
     * Muestra la ventana y le da el foco al panel para que las teclas lleguen ahi.
     */
    public void mostrar() {
        this.abierta = true;
        enElHiloDeSwing(() -> {
            this.ventana.setVisible(true);
            this.panel.requestFocusInWindow();
        });
    }

    /**
     * Cierra la ventana y despierta a quien este esperando una tecla.
     */
    public void cerrar() {
        enElHiloDeSwing(this.ventana::dispose); // dispara windowClosed
        this.abierta = false;
    }

    /**
     * Se queda esperando hasta que el usuario apriete una tecla y la devuelve.
     * Si la ventana se cerro, devuelve Tecla.CERRAR de inmediato.
     */
    public Tecla esperarTecla() {
        if (!this.abierta && this.teclas.isEmpty()) {
            return Tecla.CERRAR;
        }
        try {
            return this.teclas.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Tecla.CERRAR;
        }
    }


    /**
     * Reemplaza la grilla entera.
     * @param grilla una cadena por fila, con el tamanio del tablero
     * @throws IllegalArgumentException si la grilla no tiene el tamanio del tablero
     */
    public void cargar(String[] grilla) {
        if (grilla == null || grilla.length != this.filas) {
            throw new IllegalArgumentException("La grilla tiene que tener " + this.filas + " filas");
        }
        for (int f = 0; f < this.filas; f++) {
            if (grilla[f] == null || grilla[f].length() != this.columnas) {
                throw new IllegalArgumentException("La fila " + (f + 1) + " tiene que tener " + this.columnas + " columnas");
            }
        }
        synchronized (this.candado) {
            this.texto = null;
            for (int f = 0; f < this.filas; f++) {
                this.celdas[f] = grilla[f].toCharArray();
            }
        }
        redibujar();
    }

    /** Define con que imagen se dibuja un simbolo. */
    public void definirCelda(char simbolo, Path imagen) {
        BufferedImage cargada = cargarImagen(imagen);
        synchronized (this.candado) {
            this.apariencias.put(simbolo, new Apariencia(null, cargada));
        }
        redibujar();
    }

    /** Define con que color se dibuja un simbolo. */
    public void definirCelda(char simbolo, Color color) {
        synchronized (this.candado) {
            this.apariencias.put(simbolo, new Apariencia(color, null));
        }
        redibujar();
    }

    //Personajes

    /** Agrega un personaje dibujado con una imagen, parado en (fila, columna). */
    public void agregarPersonaje(String nombre, Path imagen, int fila, int columna) {
        agregar(nombre, new Apariencia(null, cargarImagen(imagen)), fila, columna);
    }

    /** Agrega un personaje dibujado como un circulo de ese color con la inicial del nombre. */
    public void agregarPersonaje(String nombre, Color color, int fila, int columna) {
        agregar(nombre, new Apariencia(color, null), fila, columna);
    }

    /**
     * Quita un personaje.
     * @throws IllegalArgumentException si no existe
     */
    public void quitarPersonaje(String nombre) {
        synchronized (this.candado) {
            if (this.personajes.remove(nombre) == null) {
                throw new IllegalArgumentException("No hay ningun personaje llamado \"" + nombre + "\"");
            }
        }
        redibujar();
    }

    private void agregar(String nombre, Apariencia apariencia, int fila, int columna) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del personaje no puede estar vacio");
        }
        if (fila < 1 || fila > this.filas || columna < 1 || columna > this.columnas) {
            throw new IllegalArgumentException("La posicion (" + fila + ", " + columna + ") esta fuera del tablero");
        }
        synchronized (this.candado) {
            if (this.personajes.containsKey(nombre)) {
                throw new IllegalArgumentException("Ya hay un personaje llamado \"" + nombre + "\"");
            }
            this.personajes.put(nombre, new Personaje(nombre, apariencia, fila, columna));
        }
        redibujar();
    }

    /** Texto de la barra de abajo. */
    public void mostrarMensaje(String texto) {
        String mensaje = (texto == null || texto.isBlank()) ? " " : texto;
        SwingUtilities.invokeLater(() -> this.barraDeMensaje.setText(mensaje));
    }

    //Construccion y dibujo

    private void construirVentana(String titulo) {
        try {
            enElHiloDeSwing(() -> {
                this.panel = new PanelDelTablero();
                this.barraDeMensaje = new JLabel(" ");
                this.barraDeMensaje.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
                this.barraDeMensaje.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

                this.ventana = new JFrame(titulo);
                this.ventana.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                this.ventana.setLayout(new BorderLayout());
                this.ventana.add(this.panel, BorderLayout.CENTER);
                this.ventana.add(this.barraDeMensaje, BorderLayout.SOUTH);
                this.ventana.setResizable(false);
                this.ventana.pack();
                this.ventana.setLocationRelativeTo(null); // centrada en la pantalla

                this.panel.addKeyListener(new KeyAdapter() {
                    @Override
                    public void keyPressed(KeyEvent evento) {
                        teclas.offer(Tecla.desdeCodigo(evento.getKeyCode()));
                    }
                });
                this.ventana.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosed(WindowEvent evento) {
                        abierta = false;
                        teclas.offer(Tecla.CERRAR); // despierta a quien este esperando
                    }

                    @Override
                    public void windowActivated(WindowEvent evento) {
                        panel.requestFocusInWindow(); // que las teclas lleguen al panel
                    }
                });
            });
        } catch (HeadlessException e) {
            throw new IllegalStateException("Esta maquina no tiene entorno grafico: no se puede abrir una ventana", e);
        }
    }

    //Panel de Swing que dibuja el tablero. Swing llama a paintComponent cuando hace falta.
    private final class PanelDelTablero extends JPanel {

        PanelDelTablero() {
            setPreferredSize(new Dimension(columnas * tamanioDeCelda, filas * tamanioDeCelda));
            setBackground(Color.WHITE);
            setFocusable(true);
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            super.paintComponent(graficos);
            Graphics2D g = (Graphics2D) graficos;
            // Pixel-art: al agrandar una imagen chica no se suaviza.
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            synchronized (candado) {
                //si hay texto escribe texto
                if (texto != null) {
                        dibujarTexto(g);
                        //si no hay texto dibuja celdas y personajes
                    } else {
                        dibujarCeldas(g);
                        dibujarPersonajes(g);
                    }
            }
        }
    }

    private void dibujarCeldas(Graphics2D g) {
        for (int f = 0; f < this.filas; f++) {
            for (int c = 0; c < this.columnas; c++) {
                int x = c * this.tamanioDeCelda;
                int y = f * this.tamanioDeCelda;
                char simbolo = this.celdas[f][c];
                Apariencia apariencia = this.apariencias.get(simbolo);
                if (apariencia == null) { // simbolo sin definir: que se note
                    g.setColor(COLOR_DESCONOCIDO);
                    g.fillRect(x, y, this.tamanioDeCelda, this.tamanioDeCelda);
                    dibujarLetra(g, String.valueOf(simbolo), x, y, Color.BLACK);
                } else if (apariencia.imagen() != null) {
                    g.drawImage(apariencia.imagen(), x, y, this.tamanioDeCelda, this.tamanioDeCelda, null);
                } else {
                    g.setColor(apariencia.color());
                    g.fillRect(x, y, this.tamanioDeCelda, this.tamanioDeCelda);
                }
                g.setColor(COLOR_LINEA_DE_GRILLA);
                g.drawRect(x, y, this.tamanioDeCelda - 1, this.tamanioDeCelda - 1);
            }
        }
    }

    //Los personajes se dibujan en el orden en que se agregaron: el ultimo queda arriba.
    private void dibujarPersonajes(Graphics2D g) {
        int margen = Math.max(2, this.tamanioDeCelda / 8);
        int lado = this.tamanioDeCelda - 2 * margen;
        for (Personaje personaje : this.personajes.values()) {
            int x = (personaje.columna() - 1) * this.tamanioDeCelda + margen;
            int y = (personaje.fila() - 1) * this.tamanioDeCelda + margen;
            if (personaje.apariencia().imagen() != null) {
                g.drawImage(personaje.apariencia().imagen(), x, y, lado, lado, null);
            } else {
                g.setColor(personaje.apariencia().color());
                g.fillOval(x, y, lado, lado);
                g.setColor(Color.BLACK);
                g.drawOval(x, y, lado, lado);
                dibujarLetra(g, personaje.nombre().substring(0, 1).toUpperCase(), x - margen, y - margen, Color.WHITE);
            }
        }
    }

    //Una letra centrada en la celda cuya esquina es (x, y).
    private void dibujarLetra(Graphics2D g, String letra, int x, int y, Color color) {
        g.setColor(color);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(10, this.tamanioDeCelda / 2)));
        FontMetrics metricas = g.getFontMetrics();
        int ancho = metricas.stringWidth(letra);
        int alto = metricas.getAscent();
        g.drawString(letra, x + (this.tamanioDeCelda - ancho) / 2, y + (this.tamanioDeCelda + alto) / 2 - 2);
    }

    private void redibujar() {
        if (this.panel != null) {
            this.panel.repaint(); // repaint se puede llamar desde cualquier hilo
        }
    }

    //Swing exige que su interfaz se toque solo desde su hilo.
    private static void enElHiloDeSwing(Runnable accion) {
        if (SwingUtilities.isEventDispatchThread()) {
            accion.run();
            return;
        }
        try {
            SwingUtilities.invokeAndWait(accion);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof HeadlessException headless) {
                throw headless;
            }
            throw new IllegalStateException("Fallo la interfaz grafica", e.getCause());
        }
    }

    private static BufferedImage cargarImagen(Path archivo) {
        if (archivo == null || !Files.isRegularFile(archivo)) {
            throw new IllegalArgumentException("No existe la imagen: " + (archivo == null ? "null" : archivo.toAbsolutePath()));
        }
        try {
            BufferedImage imagen = ImageIO.read(archivo.toFile());
            if (imagen == null) {
                throw new IllegalArgumentException("El archivo no es una imagen que Java entienda: " + archivo.getFileName());
            }
            return imagen;
        } catch (IOException e) {
            throw new IllegalArgumentException("No se pudo leer la imagen " + archivo.getFileName(), e);
        }
    }

    /** Muestra estas líneas centradas en lugar del tablero, hasta el próximo cargar(...). */
    public void mostrarTexto(String... lineas) {
        synchronized (this.candado) {
            this.texto = lineas.clone();
        }
        redibujar();
    }

    private void dibujarTexto(Graphics2D g) {
        int ancho = this.columnas * this.tamanioDeCelda;
        int alto = this.filas * this.tamanioDeCelda;
        g.setColor(COLOR_FONDO_DE_TEXTO);
        g.fillRect(0, 0, ancho, alto);
        if (this.fondoDeTexto != null) {
            g.drawImage(this.fondoDeTexto, 0, 0, ancho, alto, null);
        }
        if (this.texto.length == 0) {
            return;
        }

        // La primera línea es el título (más grande). Si el bloque no entra, se achica todo.
        int tamanio = 26;
        FontMetrics mTexto;
        FontMetrics mTitulo;
        int masAncha;
        int altoBloque;
        while (true) {
            mTexto = g.getFontMetrics(new Font(FUENTE_DE_TEXTO, Font.BOLD, tamanio));
            mTitulo = g.getFontMetrics(new Font(FUENTE_DE_TEXTO, Font.BOLD, tamanio + 10));
            masAncha = mTitulo.stringWidth(this.texto[0]);
            for (int i = 1; i < this.texto.length; i++) {
                masAncha = Math.max(masAncha, mTexto.stringWidth(this.texto[i]));
            }
            altoBloque = mTitulo.getHeight() + mTexto.getHeight() * (this.texto.length - 1);
            if (tamanio <= 8 || (masAncha <= ancho - 80 && altoBloque <= alto - 60)) {
                break;
            }
            tamanio--;
        }

        // Recuadro oscuro con borde dorado
        int cajaAncho = masAncha + 60;
        int cajaAlto = altoBloque + 40;
        int cajaX = (ancho - cajaAncho) / 2;
        int cajaY = (alto - cajaAlto) / 2;
        g.setColor(COLOR_CAJA);
        g.fillRoundRect(cajaX, cajaY, cajaAncho, cajaAlto, 18, 18);
        g.setColor(COLOR_TITULO);
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(cajaX, cajaY, cajaAncho, cajaAlto, 18, 18);

        // Texto centrado, con sombra
        int y = cajaY + 20;
        for (int i = 0; i < this.texto.length; i++) {
            boolean esTitulo = (i == 0);
            FontMetrics metricas = esTitulo ? mTitulo : mTexto;
            g.setFont(new Font(FUENTE_DE_TEXTO, Font.BOLD, esTitulo ? tamanio + 10 : tamanio));
            int x = (ancho - metricas.stringWidth(this.texto[i])) / 2;
            y += metricas.getAscent();
            g.setColor(COLOR_SOMBRA);
            g.drawString(this.texto[i], x + 2, y + 2);
            g.setColor(esTitulo ? COLOR_TITULO : COLOR_TEXTO);
            g.drawString(this.texto[i], x, y);
            y += metricas.getDescent() + metricas.getLeading();
        }
    }

    /** Imagen que se dibuja detrás del texto de mostrarTexto. */
    public void definirFondoDeTexto(Path imagen) {
        BufferedImage cargada = cargarImagen(imagen);
        synchronized (this.candado) {
            this.fondoDeTexto = cargada;
        }
        redibujar();
    }
}