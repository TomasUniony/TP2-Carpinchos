package ar.uba.fi.cb100.tps.tp2.ranking;

public record Puntaje(int cofresAbiertos, int energiaRestante, int pasos) {

    private static final int PUNTOS_POR_COFRE = 100;
    private static final int PUNTOS_POR_ENERGIA = 2;

    public Puntaje {
        if (cofresAbiertos < 0 || energiaRestante < 0 || pasos < 0) {
            throw new IllegalArgumentException("Los componentes del puntaje no pueden ser negativos.");
        }
    }

    public int valor() {
        return cofresAbiertos * PUNTOS_POR_COFRE + energiaRestante * PUNTOS_POR_ENERGIA - pasos;
    }
}
