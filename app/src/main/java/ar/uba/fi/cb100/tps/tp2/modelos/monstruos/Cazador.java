package ar.uba.fi.cb100.tps.tp2.modelos.monstruos;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.GrafoDelPlano;

/**
 * Monstruo que se desplaza hacia el héroe
 * por el camino mínimo mediante Dijkstra
 */
public class Cazador extends Monstruo {

    /**
     * Crea un monstruo cazador en su posición inicial
     * 
     * @param posicionInicial posición inicial del monstruo
     * @throws IllegalArgumentException si la posición inicial es nula
     */
    public Cazador(Posicion posicionInicial) {
        super(posicionInicial);
    }

    /**
     * Quita 30 puntos de energía al heroe y regresa
     * a su posición inicial
     * 
     * @param heroe  héroe alcanzado por el monstruo
     * @param agenda agenda de eventos de la partida
     */
    @Override
    protected void alAlcanzarAlHeroe(Heroe heroe, Agenda agenda) {
        atacarYVolver(heroe);
    }

    /**
     * Determina la siguiente posición del camino mínimo
     * hacia el héroe mediante Dijkstra
     * 
     * @param plano plano donde se encuentra el monstruo
     * @param heroe posición actual del héroe
     * @return siguiente posición del camino mínimo
     */
    @Override
    protected Posicion decidirMovimiento(Plano plano, Posicion heroe) {
        GrafoDelPlano grafo = new GrafoDelPlano(plano);
        return grafo.siguientePosicion(getPosicionActual(), heroe);
    }

    /**
     * Devuelve el nombre del monstruo
     * 
     * @return nombre del monstruo
     */
    @Override
    public String getNombre() {
        return "Cazador";
    }

}
