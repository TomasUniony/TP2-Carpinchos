package ar.uba.fi.cb100.tps.tp2.lectura;

public enum Direccion {
    ARRIBA(-1, 0),
    ABAJO(1, 0),
    DERECHA(0, 1),
    IZQUIERDA(0, -1);

    private final int deltaFila;
    private final int deltaColumna;

    Direccion(int deltaFila, int deltaColumna) {
        this.deltaFila = deltaFila;
        this.deltaColumna = deltaColumna;
    }

    public int deltaFila() { return this.deltaFila; }

    public int deltaColumna() { return this.deltaColumna; }

}
