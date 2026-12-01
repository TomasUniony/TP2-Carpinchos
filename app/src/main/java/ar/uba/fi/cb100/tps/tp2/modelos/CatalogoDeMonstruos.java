package ar.uba.fi.cb100.tps.tp2.modelos.monstruos;

import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;

import java.util.Random;

/**
 * Catálogo encargado de crear los monstruos de la mazmorra.
 */
public class CatalogoDeMonstruos {

    /**
     * Crea un monstruo en la posición indicada.
     * Por el momento crea un errante por defecto.
     *
     * @param posicionInicial posición inicial del monstruo
     * @param azar generador de números aleatorios
     * @return monstruo creado
     * @throws IllegalArgumentException si la posición inicial
     * o el generador son nulos
     */
    public  Monstruo crearAlAzar(Posicion posicionInicial, Random azar) {
        return new Errante(posicionInicial, azar);
    }
}