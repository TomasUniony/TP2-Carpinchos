package ar.uba.fi.cb100.tps.tp2.modelos;

import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.Ladron;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import ar.uba.fi.cb100.tps.tp2.modelos.cofres.CofreDePuntos;
import ar.uba.fi.cb100.tps.tp2.modelos.items.Item;
import ar.uba.fi.cb100.tps.tp2.modelos.items.ZapatosDeAgua;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class LadronTest {

    @Test
    void rechazaPosicionInicialNula() {
        assertThrows(IllegalArgumentException.class, () -> new Ladron(null, new Random(1)));
    }

    @Test
    void rechazaGeneradorDeAzarNulo() {
        assertThrows(IllegalArgumentException.class, () -> new Ladron(new Posicion(1, 1), null));

    }

    @Test
    void seMueveHaciaUnaCeldaTransitable() {
        Plano plano = planoDePrueba();
        Ladron ladron = ladronConPosicion(new Posicion(1, 2));
        plano.celda(ladron.getPosicionActual()).agregar(ladron);

        ladron.mover(plano, plano.posicionEntrada());

        assertEquals(new Posicion(1, 1), ladron.getPosicionActual());
    }

    @Test
    void robarUnaUnidadDelInventario() {
        Heroe heroe = new Heroe(new Posicion(1, 1), 100);
        Ladron ladron = ladronConPosicion(heroe.posicion());
        Agenda agenda = new Agenda();

        Item zapatos = new ZapatosDeAgua();
        heroe.getInventario().agregar(zapatos, 2);

        assertFalse(ladron.interaccion(heroe, agenda));

        assertEquals(1, heroe.getInventario().cantidad(zapatos));

    }

    @Test
    void noRobaSiElInventarioEstaVacio() {
        Heroe heroe = new Heroe(new Posicion(1, 1), 100);
        Ladron ladron = ladronConPosicion(heroe.posicion());
        Agenda agenda = new Agenda();

        assertFalse(ladron.interaccion(heroe, agenda));

        assertTrue(heroe.getInventario().estaVacio());
        assertEquals(100, heroe.energia());
    }

    @Test
    void noQuitaEnergiaAlHeroe() {
        Heroe heroe = new Heroe(new Posicion(1, 1), 100);
        Ladron ladron = ladronConPosicion(heroe.posicion());
        Agenda agenda = new Agenda();

        heroe.getInventario().agregar(new ZapatosDeAgua());

        ladron.interaccion(heroe, agenda);

        assertEquals(100, heroe.energia());
    }

    @Test
    void devuelveElNombreDelMonstruo() {
        Ladron ladron = ladronConPosicion(new Posicion(1, 1));

        assertEquals("Ladrón", ladron.getNombre());
    }

    /** Crea un ladrón con un generador de azar reproducible. */
    private static Ladron ladronConPosicion(Posicion posicion) {
        return new Ladron(posicion, new Random(1));
    }

    /** Crea un plano para las pruebas. */
    private static Plano planoDePrueba() {
        return new Plano(new String[] {
                "#####",
                "#E.##",
                "#####",
                "#####",
                "#####"
        }, CofreDePuntos::new, LadronTest::ladronConPosicion);
    }

}
