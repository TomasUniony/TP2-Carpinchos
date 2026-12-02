package ar.uba.fi.cb100.tps.tp2.lectura;

import java.awt.event.KeyEvent;

/**
 * Las teclas que entiende {@link JuegoVisual}. Las flechas y las letras
 * W, A, S, D son lo mismo: un juego de grilla se maneja con cualquiera de las
 * dos. Todo lo que no esté acá llega como {@link #OTRA}.
 *
 * <p>{@link #CERRAR} no es una tecla: es lo que devuelve
 * {@link JuegoVisual#esperarTecla()} cuando el usuario cerró la ventana, para
 * que el ciclo del juego pueda terminar sin quedarse esperando para siempre.
 */
public enum Tecla {

    ARRIBA(-1, 0, "↑"),
    ABAJO(1, 0, "↓"),
    IZQUIERDA(0, -1, "←"),
    DERECHA(0, 1, "→"),
    ESPACIO(0, 0, "espacio"),
    ENTER(0, 0, "enter"),
    ESCAPE(0, 0, "esc"),
    RETROCESO(0, 0, "retroceso"),
    E(0, 0, "e"),
    I(0, 0, "i"),
    G(0, 0, "g"),
    Q(0, 0, "q"),
    NUMERO_1(0, 0, "1"), NUMERO_2(0, 0, "2"), NUMERO_3(0, 0, "3"),
    NUMERO_4(0, 0, "4"), NUMERO_5(0, 0, "5"), NUMERO_6(0, 0, "6"),
    NUMERO_7(0, 0, "7"), NUMERO_8(0, 0, "8"), NUMERO_9(0, 0, "9"),
    OTRA(0, 0, "?"),
    CERRAR(0, 0, "");

    private final int deltaFila;
    private final int deltaColumna;
    private final String texto;

    Tecla(int deltaFila, int deltaColumna, String texto) {
        this.deltaFila = deltaFila;
        this.deltaColumna = deltaColumna;
        this.texto = texto;
    }

    /** true para las cuatro flechas. */
    public boolean esDireccion() {
        return deltaFila != 0 || deltaColumna != 0;
    }

    /** Devuelve el texto que representa esta tecla. */
    public String texto() {
        return this.texto;
    }

    /** Cuánto cambia la fila al moverse en esta dirección: -1, 0 o 1. */
    public int deltaFila() {
        return deltaFila;
    }

    /** Cuánto cambia la columna al moverse en esta dirección: -1, 0 o 1. */
    public int deltaColumna() {
        return deltaColumna;
    }

    /**
     * Traduce el código de tecla de Swing ({@code KeyEvent.VK_...}) a una
     * {@code Tecla}. Es lo único de esta clase que sabe de Swing.
     */
    public static Tecla desdeCodigo(int codigoDeTecla) {
        return switch (codigoDeTecla) {
            case KeyEvent.VK_UP, KeyEvent.VK_W -> ARRIBA;
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> ABAJO;
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> IZQUIERDA;
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> DERECHA;
            case KeyEvent.VK_SPACE -> ESPACIO;
            case KeyEvent.VK_ENTER -> ENTER;
            case KeyEvent.VK_ESCAPE -> ESCAPE;
            case KeyEvent.VK_BACK_SPACE, KeyEvent.VK_Z -> RETROCESO;
            case KeyEvent.VK_E -> E;
            case KeyEvent.VK_I -> I;
            case KeyEvent.VK_G -> G;
            case KeyEvent.VK_Q -> Q;
            case KeyEvent.VK_1, KeyEvent.VK_NUMPAD1 -> NUMERO_1;
            case KeyEvent.VK_2, KeyEvent.VK_NUMPAD2 -> NUMERO_2;
            case KeyEvent.VK_3, KeyEvent.VK_NUMPAD3 -> NUMERO_3;
            case KeyEvent.VK_4, KeyEvent.VK_NUMPAD4 -> NUMERO_4;
            case KeyEvent.VK_5, KeyEvent.VK_NUMPAD5 -> NUMERO_5;
            case KeyEvent.VK_6, KeyEvent.VK_NUMPAD6 -> NUMERO_6;
            case KeyEvent.VK_7, KeyEvent.VK_NUMPAD7 -> NUMERO_7;
            case KeyEvent.VK_8, KeyEvent.VK_NUMPAD8 -> NUMERO_8;
            case KeyEvent.VK_9, KeyEvent.VK_NUMPAD9 -> NUMERO_9;
            default -> OTRA;
        };
    }
}
