package ar.uba.fi.cb100.tps.tp2.modelos.items;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;

/** 
 * Representa un item que puede ser usado por el heroe.
 * @param id identificador del tipo de item (por ejemplo "ZAPATOS_DE_AGUA")
 * @throws IllegalArgumentException si el id es nulo o esta vacio
*/
public abstract class Item {

    private final String id;
    private final String nombre;

    /**
     * @param id identificador del tipo de item (por ejemplo "ZAPATOS_DE_AGUA")
     * @throws IllegalArgumentException si el id es nulo o esta vacio
     */
    protected Item(String id, String nombre) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El id del item no puede ser nulo ni vacio");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del item no puede ser nulo ni vacio");
        }
        this.id = id;
        this.nombre = nombre;
    }

    /// Getters
    public final String getId() {
        return this.id;
    }

    public final String getNombre(){
        return this.nombre;
    }

    /**
     * Efecto del item al usarlo. El inventario ya lo descuenta antes
     * (ver Heroe.usarItem), aca solo se aplica el efecto.
     * El efecto es responsabilidad de la subclase, que puede ser instantaneo o programar efectos que vencen en el futuro.
     *
     * @param heroe  heroe que usa el item
     * @param agenda agenda donde se programan los efectos que vencen
     */
    public abstract void usar(Heroe heroe, Agenda agenda);

    /**
     * Indica si el item es pasivo (no se usa, solo se activa al recogerlo) o activo (se usa con un comando).
     * @return true si el item es pasivo, false si es activo
     */
    public boolean esPasivo() {
        return false;
    }

    /**
     * Se llama cuando la energia del heroe llega a 0.
     * @return true si el item funciono. 
     * Se verifican todos items en resurrección por lo que si algún devuelve true revive
     * (Aunque seguiria teniendo 0 energia a menos que le agregue energia).
     */
    public boolean resurreccion(Heroe heroe, Agenda agenda) {
        return false;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Item)) {
            return false;
        }
        return this.id.equals(((Item) otro).id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    @Override
    public String toString() {
        return this.id;
    }
}