package ar.uba.fi.cb100.tps.tp2.modelos.cofres;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;
import ar.uba.fi.cb100.tps.tp2.modelos.items.Item;

/**
 * Cofre de item: al abrirlo, el heroe recibe un item.
 * @param item item que recibe el heroe
 * @throws IllegalArgumentException si el item es nulo
 */
public class CofreDeItem extends Cofre {

    private final Item item;

    /**
     * @param item item que recibe el heroe
     * @throws IllegalArgumentException si el item es nulo
     */
    public CofreDeItem(Item item) {
        super();
        if (item == null) {
            throw new IllegalArgumentException("El item no puede ser nulo");
        }
        this.item = item;
    }

    // El efecto es sumar el item al inventario del héroe.
    @Override
    public boolean interaccion(Heroe heroe, Agenda agenda) {
        this.abrir(heroe, agenda);
        heroe.getInventario().agregar(this.item);
        return true;
    }

    @Override
    protected String descripcionDelContenido() {
        return "Se obtuvo 1x " + this.item.getNombre();
    }

    @Override
    public String getNombre() {
        return "Cofre de " + this.item.getNombre();
    }
}