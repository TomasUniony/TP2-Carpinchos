package ar.uba.fi.cb100.tps.tp2.modelos.cofres;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import  ar.uba.fi.cb100.tps.tp2.modelos.Heroe;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Entidad;

public abstract class Cofre implements Entidad{

    public static final char SIMBOLO = 'C';
    public static final int PRIORIDAD_DE_DIBUJADO = 2;

    //dejo un ppor defecto por sí en algún momento quiero agregar un cofre que de más o menos puntos
    public static final int PUNTOS_POR_DEFECTO = 100;

    private final int puntos;

    //Cofre que suma los puntos por defecto
    protected Cofre() {
        this.puntos= PUNTOS_POR_DEFECTO;
    }

    /** 
     * Cofre que suma una cantidad propia de puntos.
     * @param puntos cantidad de puntos que suma el cofre
     * @throws IllegalArgumentException si los puntos son negativos
     */
    protected Cofre(int puntos) {
        if (puntos < 0) {
            throw new IllegalArgumentException("Puntos invalidos: " + puntos);
        }
        this.puntos = puntos;
    }

    /**
     * Abre el cofre, sumando los puntos al heroe y aplicando el efecto del cofre.
     * @param heroe el heroe que abre el cofre
     * @param agenda la agenda del juego
     */
    public final void abrir(Heroe heroe, Agenda agenda) {
        heroe.sumarPuntos(this.puntos);
    }

    //El símbolo por defecto del cofre es 'C'
    @Override
    public char simbolo() { return SIMBOLO; }

    @Override
    public int prioridadDeDibujado(){
        return PRIORIDAD_DE_DIBUJADO;
    }
}