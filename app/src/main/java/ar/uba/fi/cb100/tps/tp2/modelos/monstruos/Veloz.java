package ar.uba.fi.cb100.tps.tp2.modelos.monstruos;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.lectura.Direccion;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;
import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Terreno;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Monstruo que se desplaza por azar hasta dos celdas en la misma dirección
 * Cuando alcanza al héroe, le quita 15 puntos de energía
 * y permanece dormido durante un turno
 */
public class Veloz extends Monstruo {
    private static final int DANIO_ATAQUE = 15;
    private static final int TURNOS_DORMIDO = 1;
    private final Random azar;
    private Long despiertaEn;

    /**
     * Crea un monstruo veloz en su posición inicial
     * 
     * @param posicionInicial posición inicial del monstruo
     * @param azar            generador de números aleatorios
     * @throws IllegalArgumentException si la posición inicial
     *                                  o el generador son nulos
     */
    public Veloz(Posicion posicionInicial, Random azar) {
        super(posicionInicial);
        if (azar == null) {
            throw new IllegalArgumentException("Azar nulo");
        }
        this.azar = azar;
    }

    /**
     * Quita energía al heroe y programa el despertar del monstruo
     * 
     * @param heroe  héroe alcanzado por el monstruo
     * @param agenda agenda de eventos de la partida
     */
    @Override
    protected void alAlcanzarAlHeroe(Heroe heroe, Agenda agenda) {
        heroe.quitarEnergia(DANIO_ATAQUE);
        dormir();
        programarDespertar(agenda.getPasoActual() + TURNOS_DORMIDO + 1, agenda);
    }


    /** Programa en la agenda el paso en que se despierta (tambien al cargar una partida). */
    public void programarDespertar(long paso, Agenda agenda) {
        this.despiertaEn = paso;
        agenda.programar(paso, this::despertar);
    }

    @Override
    public void despertar() {
        super.despertar();
        this.despiertaEn = null;
    }

    public Long despiertaEn() {
        return this.despiertaEn;
    }

    /**
     * Elige una dirección al azar y avanza hasta dos celdas.
     * 
     * @param plano plano en el que se encuentra el monstruo
     * @param heroe posición del héroe
     * @return posición de destino
     * 
     */
    @Override
    protected Posicion decidirMovimiento(Plano plano, Posicion heroe) {
        Posicion actual = getPosicionActual();
        List<Direccion> posibles = new ArrayList<>();

        for (Direccion direccion : Direccion.values()) {
            if (puedeAvanzar(plano, actual, direccion)) {
                posibles.add(direccion);
            }
        }

        if (posibles.isEmpty() || actual.equals(heroe)) {
            return actual;
        }

        Direccion direccion = posibles.get(azar.nextInt(posibles.size()));
        Posicion destino = actual.desplazar(direccion);

        if (!destino.equals(heroe) && puedeAvanzar(plano, destino, direccion)) {
            destino = destino.desplazar(direccion);
        }
        return destino;
    }

    /**
     * Verifica si el monstruo puede avanzar hacia una celda vecina
     * 
     * @param plano     plano en el que se encuentra el monstruo
     * @param origen    posición desde la que se desplaza
     * @param direccion dirección en la que intenta avanzar
     * @return true si la celda de destino es transitable y no es una escalera
     *         ni un pasillo; false en caso contrario
     */
    private boolean puedeAvanzar(Plano plano, Posicion origen, Direccion direccion) {
        Posicion destino = origen.desplazar(direccion);
        return !destino.equals(origen) && plano.contiene(destino) && plano.esTransitable(destino)
                && plano.terreno(destino) != Terreno.ESCALERA && plano.terreno(destino) != Terreno.PASILLO;

    }

    /**
     * Devuelve el nombre del monstruo
     * 
     * @return nombre del monstruo
     */
    public String getNombre() {
        return "Veloz";
    }

    @Override
    protected String descripcionDelAtaque() {
        return getNombre() + " te alcanzó: -" + DANIO_ATAQUE + " de energía. Se quedó dormido.";
    }

}

