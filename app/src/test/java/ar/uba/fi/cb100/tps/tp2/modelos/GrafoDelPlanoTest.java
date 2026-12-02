package ar.uba.fi.cb100.tps.tp2.modelos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.GrafoDelPlano;
import ar.uba.fi.cb100.tps.tp2.modelos.cofres.CofreDePuntos;
import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.Errante;

import java.util.Random;

class GrafoDelPlanoTest {

    @Test
    void rechazaPlanoNulo() {
        assertThrows(IllegalArgumentException.class, () -> new GrafoDelPlano(null));

    }

    @Test
    void rechazaOrigenODestinoNulo() {
        GrafoDelPlano grafo = grafoDePrueba();
        Posicion posicion = new Posicion(1, 1);

        assertThrows(IllegalArgumentException.class, () -> grafo.siguientePosicion(null, posicion));
        assertThrows(IllegalArgumentException.class, () -> grafo.siguientePosicion(posicion, null));

    }

    @Test
    void permaneceEnElOrigenSiCoincideConElDestino() {
        GrafoDelPlano grafo = grafoDePrueba();
        Posicion origen = new Posicion(1, 1);
        assertEquals(origen, grafo.siguientePosicion(origen, origen));
    }

    @Test
    void noPermiteAvanzarHaciaUnaPared() {
        GrafoDelPlano grafo = grafoDePrueba();
        Posicion origen = new Posicion(1, 1);
        Posicion pared = new Posicion(0, 0);
        assertEquals(origen, grafo.siguientePosicion(origen, pared));
        assertEquals(pared, grafo.siguientePosicion(pared, origen));
    }

    @Test
    void permanecenElOrigenSiNoExisteCamino() {
        Plano plano = new Plano(new String[] {
                "#####",
                "#E#.#",
                "#####",
                "#####",
                "#####"

        }, CofreDePuntos::new, pos -> new Errante(pos, new Random(1)));

        GrafoDelPlano grafo = new GrafoDelPlano(plano);
        Posicion origen = new Posicion(1, 1);
        Posicion destino = new Posicion(1, 3);

        assertEquals(origen, grafo.siguientePosicion(origen, destino));
    }

    @Test
    void permiteRecorrerAristasEnAmbosSentidos() {
        GrafoDelPlano grafo = grafoDePrueba();
        Posicion origen = new Posicion(1, 1);
        Posicion destino = new Posicion(1, 3);
        Posicion intermedia = new Posicion(1, 2);

        assertEquals(intermedia, grafo.siguientePosicion(origen, destino));
        assertEquals(intermedia, grafo.siguientePosicion(destino, origen));

    }

    @Test
    void noPermiteMovientoDiagonal() {
        Plano plano = new Plano(new String[] {
                "#####",
                "#E###",
                "##.##",
                "#####",
                "#####"
        }, CofreDePuntos::new, pos -> new Errante(pos, new Random(1)));

        GrafoDelPlano grafo = new GrafoDelPlano(plano);
        Posicion origen = new Posicion(1, 1);
        Posicion destino = new Posicion(2, 2);
        assertEquals(origen, grafo.siguientePosicion(origen, destino));
    }

    @Test
    void eligeElCaminoDeMenorPesoEvitandoElAgua() {
        GrafoDelPlano grafo = grafoConTerreno('~');
        Posicion origen = new Posicion(1, 1);
        Posicion destino = new Posicion(1, 3);
        assertEquals(new Posicion(2, 1), grafo.siguientePosicion(origen, destino));

    }

    @Test
    void elijeElCaminoDeMenorPesoEvitandoLaLava() {
        GrafoDelPlano grafo = grafoConTerreno('^');
        Posicion origen = new Posicion(1, 1);
        Posicion destino = new Posicion(1, 3);
        assertEquals(new Posicion(2, 1), grafo.siguientePosicion(origen, destino));

    }

    /**
     * Crea un grafo con un camino de piso
     */
    private static GrafoDelPlano grafoDePrueba() {
        Plano plano = new Plano(new String[] {
                "#####",
                "#E..#",
                "#####",
                "#####",
                "#####"

        }, CofreDePuntos::new, pos -> new Errante(pos, new Random(1)));

        return new GrafoDelPlano(plano);
    }

    /**
     * Crea un grafo con dos caminos de distintos peso
     */
    private static GrafoDelPlano grafoConTerreno(char terreno) {
        Plano plano = new Plano(new String[] {
                "#####",
                "#E" + terreno + ".#",
                "#...#",
                "#####",
                "#####"
        }, CofreDePuntos::new, pos -> new Errante(pos, new Random(1)));

        return new GrafoDelPlano(plano);

    }

}
