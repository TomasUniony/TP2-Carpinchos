package ar.uba.fi.cb100.tps.tp2.modelos.efectos;

import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Terreno;

/**
 * Efecto temporal que hace que el agua y la lava cueste como piso.
 * @param id identificador del tipo de efecto (por ejemplo "AGUA_COMO_PISO")
 * @throws IllegalArgumentException si el id es nulo o esta vacio
 */
public class Vuelo extends Efecto {

    private static final String ID = "VUELO";

    public Vuelo() {
        super(ID);
    }

    public String getNombre(){
        return "Volar";
    }

    // Entrar al agua y lava cuesta como entrar al piso.
    @Override
    public int costoDe(Terreno terreno, int costoActual) {
        return terreno == Terreno.AGUA  || terreno == Terreno.LAVA? Terreno.PISO.costoEnergia() : costoActual;
    }
    @Override 
    public String descripcion(){
        return "Puedes volar sobre el agua o la lava";
    }
}