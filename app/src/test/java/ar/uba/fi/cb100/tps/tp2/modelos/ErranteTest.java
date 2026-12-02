package ar.uba.fi.cb100.tps.tp2.modelos;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import ar.uba.fi.cb100.tps.tp2.modelos.cofres.CofreDePuntos;

import java.util.List;
import java.util.Random;

import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.Errante;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.junit.jupiter.api.Test;

class ErranteTest {

    @Test
    void rechazaGeneradorDeAzarNulo() {
        assertThrows(IllegalArgumentException.class, () -> new Errante(new Posicion(1, 1), null));

    }

    @Test
    void seMueveSiTieneUnUnicoVecinoTransitable() {
        Posicion inicial = new Posicion(1, 1);
        Errante errante = erranteConPosicion(inicial);

        Plano plano = planoDePrueba();
        plano.celda(inicial).agregar(errante);

        errante.mover(plano, new Posicion(1, 2));

        assertEquals(new Posicion(1, 2), errante.getPosicionActual());
    }

    @Test
    void eligeUnaPosicionVecinaTransitable() {
        Plano plano = new Plano(new String[] {
                "#####",
                "#E..#",
                "#..##",
                "#...#",
                "#####"
        }, CofreDePuntos::new, ErranteTest::erranteConPosicion);

        Errante errante = erranteConPosicion(new Posicion(2, 2));
        plano.celda(errante.getPosicionActual()).agregar(errante);

        List<Posicion> posibles = List.of(
                new Posicion(1, 2),
                new Posicion(3, 2),
                new Posicion(2, 1));

        errante.mover(plano, plano.posicionEntrada());

        assertTrue(posibles.contains(errante.getPosicionActual()));
    }

    @Test
    void permaneceInmovilSiNoPuedeAvanzar() {
        Plano plano = new Plano(new String[] {
                "#####",
                "#E###",
                "#####",
                "#####",
                "#####"

        }, CofreDePuntos::new, ErranteTest::erranteConPosicion);

        Posicion inicial = new Posicion(1, 1);
        Errante errante = erranteConPosicion(inicial);
        plano.celda(inicial).agregar(errante);

        errante.mover(plano, plano.posicionEntrada());

        assertEquals(inicial, errante.getPosicionActual());
    }

    @Test
    void respetaLosLimitesDelPlano() {
        Plano plano = new Plano(new String[] {
                "E.###",
                "#####",
                "#####",
                "#####",
                "#####"
        }, CofreDePuntos::new, ErranteTest::erranteConPosicion);

        Errante errante = erranteConPosicion(new Posicion(0, 0));
        plano.celda(errante.getPosicionActual()).agregar(errante);

        errante.mover(plano, plano.posicionEntrada());

        assertEquals(new Posicion(0, 1), errante.getPosicionActual());

    }

    @Test
    void atacaAlHeroeYRegresaASuPosicionInicial() {
        Posicion inicial = new Posicion(1, 2);
        Errante errante = erranteConPosicion(inicial);
        Heroe heroe = new Heroe(new Posicion(1, 1), 100);
        Agenda agenda = new Agenda();

        Plano plano = planoDePrueba();
        plano.celda(inicial).agregar(errante);

        errante.mover(plano, heroe.posicion());

        assertEquals(heroe.posicion(), errante.getPosicionActual());
        assertFalse(errante.interaccion(heroe, agenda));
        assertEquals(70, heroe.energia());
        assertEquals(inicial, errante.getPosicionActual());
    }

    /** Crea un errante con un generador de azar reproducible. */
    private static Errante erranteConPosicion(Posicion posicion) {
        return new Errante(posicion, new Random(1));
    }

    /** Crea un plano para las pruebas */
    private static Plano planoDePrueba() {
        return new Plano(new String[] {
                "#####",
                "#E.##",
                "#####",
                "#####",
                "#####"
        }, CofreDePuntos::new, ErranteTest::erranteConPosicion);

    }

}
