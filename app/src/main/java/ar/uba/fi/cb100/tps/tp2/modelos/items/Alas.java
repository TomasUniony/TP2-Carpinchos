package ar.uba.fi.cb100.tps.tp2.modelos.items;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;
import ar.uba.fi.cb100.tps.tp2.modelos.efectos.Vuelo;

/**
 * Alas: al usarlos, tanto el agua como la lava, y cualquier futuro terreno o efecto en el suelo
 * cuesta como piso durante DURACION_EN_PASOS pasos.
 * @param id identificador del tipo de item (por ejemplo "ZAPATOS_DE_AGUA")
 * @throws IllegalArgumentException si el id es nulo o esta vacio
 */
public class Alas extends Item {

    private static final String ID = "ALAS";
    private static final String NOMBRE = "Alas";
    public static final int DURACION_EN_PASOS = 10;

    /// Constructor
    public Alas() {
        super(ID, NOMBRE);
    }

    //El agua y lava cuesta como piso durante DURACION_EN_PASOS pasos.
    @Override
    public void usar(Heroe heroe, Agenda agenda) {
        heroe.efectos().activar(new Vuelo(), DURACION_EN_PASOS, agenda);
    }
}