package ar.uba.fi.cb100.tps.tp2.modelos.cofres;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;

/**
 * Cofre de puntos: al abrirlo, el heroe recibe Energia.
 */
public class CofreDePuntos extends Cofre {

    //constructor
    public CofreDePuntos() {
        super();
    }

    // No hace nada mas, se suman en abrir.
    @Override
    public boolean interaccion(Heroe heroe, Agenda agenda) {
        this.abrir(heroe, agenda);
        return true;
    }

    @Override
    protected String descripcionDelContenido() {
        return "El cofre está vacío...";
    }

    @Override
    public String getNombre() {
        return "Cofre de puntos";
    }
}