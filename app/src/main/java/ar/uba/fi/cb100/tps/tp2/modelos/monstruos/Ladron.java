package ar.uba.fi.cb100.tps.tp2.modelos.monstruos;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;
import ar.uba.fi.cb100.tps.tp2.modelos.Inventario;
import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;
import ar.uba.fi.cb100.tps.tp2.modelos.items.Item;

import java.util.Random;

/**
 * Monstruo que se desplaza por azar y roba un objeto
 * del inventario del héroe cuando lo alcanza.
 * Si el inventario está vacío, no roba ningún objeto.
 * Luego regresa a su posición inicial sin quitarle energía al héroe.
 */
public class Ladron extends Errante {
    private String robo;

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

        this.robo = this.getNombre() + " no encontro ningun objeto a robar.";
        if (!inventario.estaVacio()) {
            Item robado = inventario.getItemsOrdenados().get(0);
            inventario.quitar(robado);
            this.robo = "Te robó 1x " + robado.getNombre() + ".";
        }

        volverAPosicionInicial();
    }

    @Override
    protected String descripcionDelAtaque() {
        return getNombre() + " te alcanzó. " + this.robo + " Volvió a su posición inicial.";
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