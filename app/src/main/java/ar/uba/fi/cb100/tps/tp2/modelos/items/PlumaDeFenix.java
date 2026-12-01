package ar.uba.fi.cb100.tps.tp2.modelos.items;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;

/** Pluma de fenix: si la energia del heroe llega a 0, lo revive con ENERGIA_AL_REVIVIR. */
public class PlumaDeFenix extends Item {

    private static final String ID = "PLUMA_DE_FENIX";
    private static final String NOMBRE = "Pluma de Fenix";
    public static final int ENERGIA_AL_REVIVIR = 50;

    public PlumaDeFenix() {
        super(ID, NOMBRE);
    }

    // No tiene efecto al usarla: actua sola al morir.
    @Override
    public void usar(Heroe heroe, Agenda agenda) { }

    @Override
    public boolean esPasivo() {
        return true;
    }

    @Override
    public boolean resurreccion(Heroe heroe, Agenda agenda) {
        heroe.agregarEnergia(ENERGIA_AL_REVIVIR);
        return true;
    }
}