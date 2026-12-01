package ar.uba.fi.cb100.tps.tp2.modelos.items;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;


/**
 * Pocion de energia: al usarla, el heroe gana ENERGIA_QUE_DA de energia.
 * @param id identificador del tipo de item (por ejemplo "POCION_DE_ENERGIA")
 * @throws IllegalArgumentException si el id es nulo o esta vacio
 */
public class PocionDeEnergia extends Item {

    private static final String ID = "POCION_DE_ENERGIA";
    private static final String NOMBRE = "Poción de Energía";
    public static final int ENERGIA = 25;

    /** Crea una pocion de energia. */
    public PocionDeEnergia() {
        super(ID, NOMBRE);
    }

    // Al usarla, el heroe gana ENERGIA de energia.
    @Override
    public void usar(Heroe heroe, Agenda agenda) {
        heroe.agregarEnergia(ENERGIA);
    }
}