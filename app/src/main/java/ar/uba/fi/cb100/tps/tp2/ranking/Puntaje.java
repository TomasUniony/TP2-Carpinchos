package ar.uba.fi.cb100.tps.tp2.ranking;

public record Puntaje(int puntosDeCofres, int energiaRestante, int pasos) {

    private static final int PUNTOS_POR_ENERGIA = 2;

    public Puntaje {
        if (puntosDeCofres < 0 || energiaRestante < 0 || pasos < 0) {
            throw new IllegalArgumentException("Los componentes del puntaje no pueden ser negativos.");
        }
    }

    public int valor() {
        return puntosDeCofres + energiaRestante * PUNTOS_POR_ENERGIA - pasos;
    }
}
