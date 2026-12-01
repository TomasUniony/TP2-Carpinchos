package ar.uba.fi.cb100.tps.tp2.modelos.monstruos;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;
import ar.uba.fi.cb100.tps.tp2.modelos.Inventario;
import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;
import ar.uba.fi.cb100.tps.tp2.modelos.items.Item;

import java.util.List;
import java.util.Random;

/**
 * Monstruo que se desplaza por azar y roba un objeto
 * del inventario del héroe cuando lo alcanza.
 * Si el inventario está vacío, no roba ningún objeto.
 * Luego regresa a su posición inicial sin quitarle energía al héroe.
 */
public class Ladron extends Errante {

    /**
     * Crea un monstruo Ladrón en su posición inicial.
     *
     * @param posicionInicial posición inicial del monstruo
     * @param azar generador de números aleatorios
     * @throws IllegalArgumentException si la posición inicial
     * o el generador son nulos
     */
    public Ladron(Posicion posicionInicial, Random azar) {
        super(posicionInicial, azar);
    }

    /**
     * Roba una unidad de un objeto del inventario del héroe,
     * si tiene alguno, y regresa a su posición inicial.
     *
     * @param heroe héroe alcanzado por el monstruo
     * @param agenda agenda de eventos de la partida
     */
    @Override
    protected void alAlcanzarAlHeroe(Heroe heroe, Agenda agenda) {
        Inventario inventario = heroe.getInventario();

        if (!inventario.estaVacio()) {
            List<Item> items = inventario.getItemsOrdenados();
            inventario.quitar(items.get(0));
        }

        volverAPosicionInicial();
    }

    /**
     * Devuelve el nombre del monstruo.
     *
     * @return nombre del monstruo
     */
    @Override
    public String getNombre() {
        return "Ladrón";
    }
}