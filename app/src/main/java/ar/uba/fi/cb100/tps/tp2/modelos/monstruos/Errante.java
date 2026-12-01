package ar.uba.fi.cb100.tps.tp2.modelos.monstruos;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.lectura.Direccion;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;

import java.util.List;
import java.util.ArrayList;
import java.util.Random;

/**
 * Monstruo que se desplaza por azar en el plano
 */
public class Errante extends Monstruo {

    private final Random azar;

    /**
     * Crea un monstruo errante en su posición inicial
     * 
     * @param posicionInicial posición inicial del monstruo
     * @param azar            generador de números aleatorios
     * @throws IllegalArgumentException si la posicion inicial
     *                                  o el generador son nulos
     */
    public Errante(Posicion posicionInicial, Random azar) {
        super(posicionInicial);
        if (azar == null) {
            throw new IllegalArgumentException("Azar nulo");
        }
        this.azar = azar;

    }

    /**
     * Quita 30 puntos de energía al héroe y regresa
     * a su posición inicial.
     * 
     * @param heroe  héroe alcanzado por el monstruo
     * @param agenda agenda de eventos de la partida
     */
    @Override
    protected void alAlcanzarAlHeroe(Heroe heroe, Agenda agenda) {
        atacarYVolver(heroe);
    }

    /**
     * Elige al azar una posición vecina transitable
     * si no hay destinos posibles, permanece en su posición actual
     * 
     * @param plano plano donde se encuentra el monstruo
     * @param heroe posición actual del héroe
     * @return posición de destino del monstruo
     */
    @Override
    protected Posicion decidirMovimiento(Plano plano, Posicion heroe) {

        Posicion actual = getPosicionActual();
        List<Posicion> posibles = new ArrayList<>();

        for (Direccion direccion : Direccion.values()) {
            int fila = actual.fila() + direccion.deltaFila();
            int columna = actual.columna() + direccion.deltaColumna();
            if (fila >= 0 && fila < plano.cantidadFilas() && columna >= 0 && columna < plano.cantidadColumna()) {
                Posicion destino = actual.desplazar(direccion);
                if (plano.esTransitable(destino)) {
                    posibles.add(destino);
                }
            }
        }
        if (posibles.isEmpty()) {
            return actual;
        }
        return posibles.get(azar.nextInt(posibles.size()));
    }

    /**
     * Devuelve el nombre del Monstruo
     * 
     * @return nombre del monstruo
     */
    @Override
    public String getNombre() {
        return "Errante";
    }

}
