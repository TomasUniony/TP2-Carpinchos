package ar.uba.fi.cb100.tps.tp2.modelos;

import ar.uba.fi.cb100.tps.tp2.lectura.Direccion;

public record Posicion(int fila, int columna) {

    public Posicion {
        if (fila < 0 || columna < 0) {
            throw new IllegalArgumentException("Coordenadas negativas invalidas: (" + fila + ", " + columna + ")");
        }
    }

    public Posicion desplazar(Direccion d) {
        if (this.fila + d.deltaFila() < 0 || this.columna + d.deltaColumna() < 0) { //no devuelve una nueva posicion si esta es negativa
            return this;
        }

        return new Posicion(
                this.fila + d.deltaFila(),
                this.columna + d.deltaColumna()
        );
    }

}
