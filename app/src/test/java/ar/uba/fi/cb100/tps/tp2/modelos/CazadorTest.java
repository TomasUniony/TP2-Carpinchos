package ar.uba.fi.cb100.tps.tp2.modelos;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import ar.uba.fi.cb100.tps.tp2.modelos.cofres.CofreDePuntos;
import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.Cazador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.junit.jupiter.api.Test;

class CazadorTest {

    @Test
    void rechazaPosicionInicialNula() {
        assertThrows(IllegalArgumentException.class, () -> new Cazador(null));
    }

    @Test
    void avanzarUnaSolaCeldaHaciaElHeroe() {
        Plano plano = planoDePrueba();
        Cazador cazador = new Cazador(new Posicion(1, 3));
        plano.celda(cazador.getPosicionActual()).agregar(cazador);

        cazador.mover(plano, plano.posicionEntrada());

        assertEquals(new Posicion(1, 2), cazador.getPosicionActual());
    }

    @Test
    void avanzarPorElCaminoDeMenorPeso() {
        Plano plano = new Plano(new String[] {
                "#####",
                "#E~.#",
                "#...#",
                "#####",
                "#####"

        }, CofreDePuntos::new, Cazador::new);

        Cazador cazador = new Cazador(new Posicion(1, 3));
        plano.celda(cazador.getPosicionActual()).agregar(cazador);

        cazador.mover(plano, plano.posicionEntrada());

        assertEquals(new Posicion(2, 3), cazador.getPosicionActual());
    }

    @Test
    void permaneceInmovilSiNoPuedeAlcanzarAlHeroe() {
        Plano plano = new Plano(new String[] {
                "#####",
                "#E#.#",
                "#####",
                "#####",
                "#####"

        }, CofreDePuntos::new, Cazador::new);

        Posicion inicial = new Posicion(1, 3);
        Cazador cazador = new Cazador(inicial);
        plano.celda(cazador.getPosicionActual()).agregar(cazador);

        cazador.mover(plano, plano.posicionEntrada());

        assertEquals(inicial, cazador.getPosicionActual());
    }

    @Test
    void permaneceInmovilSiElHeroeEstaEnUnaPared() {
        Plano plano = planoDePrueba();
        Posicion inicial = new Posicion(1, 3);
        Cazador cazador = new Cazador(inicial);
        plano.celda(cazador.getPosicionActual()).agregar(cazador);

        Posicion heroe = new Posicion(2, 3);

        cazador.mover(plano, heroe);

        assertEquals(inicial, cazador.getPosicionActual());
    }

    @Test
    void atacaAlHeroeYRegresaASuPosicionInicial() {
        Plano plano = planoDePrueba();
        Posicion inicial = new Posicion(1, 3);
        Cazador cazador = new Cazador(inicial);
        plano.celda(cazador.getPosicionActual()).agregar(cazador);

        Heroe heroe = new Heroe(plano.posicionEntrada(), 100);
        Agenda agenda = new Agenda();

        cazador.mover(plano, heroe.posicion());
        cazador.mover(plano, heroe.posicion());

        assertEquals(heroe.posicion(), cazador.getPosicionActual());
        assertFalse(cazador.interaccion(heroe, agenda));
        assertEquals(70, heroe.energia());
        assertEquals(inicial, cazador.getPosicionActual());
    }

    /**
     * Crea un plano con un camino de piso
     */
    private static Plano planoDePrueba() {
        return new Plano(new String[] {
                "#####",
                "#E..#",
                "#####",
                "#####",
                "#####"
        }, CofreDePuntos::new, Cazador::new);
    }

}
