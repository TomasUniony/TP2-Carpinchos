package ar.uba.fi.cb100.tps.tp2.modelos.efectos;

/**
 * Efecto temporal que hace que los enemigos se durman
 * @param id identificador del tipo de efecto (por ejemplo "ENEMIGOS_OCULTOS")
 * @throws IllegalArgumentException si el id es nulo o esta vacio
 */
public class DormirMonstruos extends Efecto {

    private static final String ID = "DORMIR_MONSTRUOS";

    public DormirMonstruos() {
        super(ID);
    }

    @Override
    public boolean monstruosDuermen() {
        return true;
    }

    @Override
    public String getNombre() {
        return "Monstruos duermen";
    }
    
    @Override 
    public String descripcion(){
        return "Los monstruos de la zona duermen profundamente";
    }
}