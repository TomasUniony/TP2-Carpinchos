package ar.uba.fi.cb100.tps.tp2.modelos;

import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.Veloz;
import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.EstadoMonstruo;
import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.modelos.cofres.CofreDePuntos;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Terreno;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class VelozTest {

    @Test
    void rechazaPosicionInicialNula() {
        assertThrows(IllegalArgumentException.class, () -> new Veloz(null, new Random(1)));

    }

    @Test
    void rechazaGeneradorDeAzarNulo() {
        assertThrows(IllegalArgumentException.class, () -> new Veloz(new Posicion(1, 1), null));
    }

    @Test
    void avanzaDosCeldas() {
        Plano plano = planoDePrueba("#...E##");
        Veloz veloz = velozConPosicion(new Posicion(1, 1));
        plano.celda(veloz.getPosicionActual()).agregar(veloz);

        veloz.mover(plano, plano.posicionEntrada());
        assertEquals(new Posicion(1, 3), veloz.getPosicionActual());
    }

    @Test
    void avanzaUnaCeldaSiEncuentraUnaPared() {
        Plano plano = planoDePrueba("#..#E##");
        Veloz veloz = velozConPosicion(new Posicion(1, 1));
        plano.celda(veloz.getPosicionActual()).agregar(veloz);

        veloz.mover(plano, plano.posicionEntrada());
        assertEquals(new Posicion(1, 2), veloz.getPosicionActual());

    }

    @Test
    void seDetieneAlEncontrarAlHeroe() {
        Plano plano = planoDePrueba("#.E..##");
        Veloz veloz = velozConPosicion(new Posicion(1, 1));
        plano.celda(veloz.getPosicionActual()).agregar(veloz);

        veloz.mover(plano, plano.posicionEntrada());
        assertEquals(plano.posicionEntrada(), veloz.getPosicionActual());
    }

    @Test
    void permaneceInmovilSiEstaRodeadoDeParedes() {
        Plano plano = planoDePrueba("#.#E###");
        Veloz veloz = velozConPosicion(new Posicion(1, 1));
        plano.celda(veloz.getPosicionActual()).agregar(veloz);

        veloz.mover(plano, plano.posicionEntrada());
        assertEquals(new Posicion(1, 1), veloz.getPosicionActual());
    }

    @Test
    void noAvanzarSobreUnaEscalera() {
        Plano plano = planoDePrueba("#...E##");
        plano.cambiarTerreno(new Posicion(1, 3), Terreno.ESCALERA);
        Veloz veloz = velozConPosicion(new Posicion(1, 1));
        plano.celda(veloz.getPosicionActual()).agregar(veloz);

        veloz.mover(plano, plano.posicionEntrada());
        assertEquals(new Posicion(1, 2), veloz.getPosicionActual());

    }

    @Test
    void quitaQuincePuntosDeEnergiaYSeDuerme() {
        Heroe heroe = new Heroe(new Posicion(1, 1), 100);
        Veloz veloz = velozConPosicion(heroe.posicion());
        Agenda agenda = new Agenda();

        assertFalse(veloz.interaccion(heroe, agenda));

        assertEquals(85, heroe.energia());
        assertEquals(EstadoMonstruo.DORMIDO, veloz.getEstado());

    }

    @Test
    void permaneceDormidoUnTurnoYLuegoDespierta() {
        Plano plano = planoDePrueba("#E...##");
        Heroe heroe = new Heroe(plano.posicionEntrada(), 100);
        Veloz veloz = velozConPosicion(heroe.posicion());
        plano.celda(veloz.getPosicionActual()).agregar(veloz);
        Agenda agenda = new Agenda();

        agenda.ejecutarHasta(10);
        veloz.interaccion(heroe, agenda);

        agenda.ejecutarHasta(11);

        assertEquals(EstadoMonstruo.DORMIDO, veloz.getEstado());

        veloz.mover(plano, new Posicion(1, 4));
        assertEquals(new Posicion(1, 1), veloz.getPosicionActual());

        veloz.interaccion(heroe, agenda);
        assertEquals(85, heroe.energia());

        agenda.ejecutarHasta(12);

        assertEquals(EstadoMonstruo.ACTIVO, veloz.getEstado());
        assertTrue(agenda.estaVacia());
    }

    @Test
    void devuelveElNombreDelMonstruo() {
        Veloz veloz = velozConPosicion(new Posicion(1, 1));

        assertEquals("Veloz", veloz.getNombre());
    }

    @Test
    void noAvanzaSobreUnPasillo() {
        Plano plano = planoDePrueba("#...E##");
        plano.cambiarTerreno(new Posicion(1, 2), Terreno.PASILLO);
        Veloz veloz = velozConPosicion(new Posicion(1, 1));
        plano.celda(veloz.getPosicionActual()).agregar(veloz);

        veloz.mover(plano, plano.posicionEntrada());

        assertEquals(new Posicion(1, 1), veloz.getPosicionActual());
    }

    /**
     * Crea un Veloz con un generador de azar reproducible
     */
    private static Veloz velozConPosicion(Posicion posicion) {
        return new Veloz(posicion, new Random(1));
    }

    /** Crea un plano para las pruebas de movimiento. */
    private static Plano planoDePrueba(String fila) {
        return new Plano(new String[] {
                "#######",
                fila,
                "#######",
                "#######",
                "#######"
        }, CofreDePuntos::new, VelozTest::velozConPosicion);
    }
}
