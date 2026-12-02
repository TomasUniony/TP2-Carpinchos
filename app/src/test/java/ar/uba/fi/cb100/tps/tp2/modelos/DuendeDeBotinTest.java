package ar.uba.fi.cb100.tps.tp2.modelos;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.modelos.cofres.CofreDePuntos;
import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.DuendeDeBotin;
import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.EstadoMonstruo;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Terreno;
import ar.uba.fi.cb100.tps.tp2.modelos.items.Item;
import ar.uba.fi.cb100.tps.tp2.modelos.items.ZapatosDeAgua;
import ar.uba.fi.cb100.tps.tp2.modelos.items.PocionDeEnergia;
import ar.uba.fi.cb100.tps.tp2.modelos.items.CapaDeIntangibilidad;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class DuendeDeBotinTest {
    @Test
    void rechazaPosicionInicialNula() {
        assertThrows(IllegalArgumentException.class, () -> new DuendeDeBotin(null,

                new Random(1)));
    }

    @Test
    void rechazaGeneradorDeAzarNulo() {
        assertThrows(IllegalArgumentException.class, () -> new DuendeDeBotin(new Posicion(1, 1), null));

    }

    @Test
    void seAlejaUnaCeldaDelHeroe() {
        Plano plano = planoDePrueba("#E....#");
        DuendeDeBotin duende = duendeConPosicion(new Posicion(1, 2));
        plano.celda(duende.getPosicionActual()).agregar(duende);

        duende.mover(plano, plano.posicionEntrada());

        assertEquals(new Posicion(1, 3), duende.getPosicionActual());
    }

    @Test
    void mantieneLaDireccionMientrasPuedeAvanzar() {
        Plano plano = planoDePrueba("#E....#");
        DuendeDeBotin duende = duendeConPosicion(new Posicion(1, 2));
        plano.celda(duende.getPosicionActual()).agregar(duende);

        duende.mover(plano, plano.posicionEntrada());
        duende.mover(plano, new Posicion(1, 5));

        assertEquals(new Posicion(1, 4), duende.getPosicionActual());
    }

    @Test
    void cambiaDeDireccionSiEncuentraUnaPared() {
        Plano plano = planoDePrueba("#E..###");
        DuendeDeBotin duende = duendeConPosicion(new Posicion(1, 2));
        plano.celda(duende.getPosicionActual()).agregar(duende);

        duende.mover(plano, plano.posicionEntrada());

        assertEquals(new Posicion(1, 3), duende.getPosicionActual());

        duende.mover(plano, plano.posicionEntrada());

        assertEquals(new Posicion(1, 2), duende.getPosicionActual());
    }

    @Test
    void permaneceInmovilSiEstaRodeadoDeParedes() {
        Plano plano = planoDePrueba("#E#.###");
        Posicion inicial = new Posicion(1, 3);
        DuendeDeBotin duende = duendeConPosicion(inicial);
        plano.celda(inicial).agregar(duende);

        duende.mover(plano, plano.posicionEntrada());

        assertEquals(inicial, duende.getPosicionActual());
    }

    @Test
    void noAvanzaSobreUnaEscalera() {
        Plano plano = planoDePrueba("#..E###");
        plano.cambiarTerreno(new Posicion(1, 2), Terreno.ESCALERA);

        DuendeDeBotin duende = duendeConPosicion(new Posicion(1, 1));
        plano.celda(duende.getPosicionActual()).agregar(duende);

        duende.mover(plano, plano.posicionEntrada());

        assertEquals(new Posicion(1, 1), duende.getPosicionActual());
    }

    @Test
    void noAvanzaSobreUnPasillo() {
        Plano plano = planoDePrueba("#..E###");
        plano.cambiarTerreno(new Posicion(1, 2), Terreno.PASILLO);

        DuendeDeBotin duende = duendeConPosicion(new Posicion(1, 1));
        plano.celda(duende.getPosicionActual()).agregar(duende);

        duende.mover(plano, plano.posicionEntrada());

        assertEquals(new Posicion(1, 1), duende.getPosicionActual());
    }

    @Test
    void entregaPuntosYNoVuelveAEntregarRecompensa() {
        Heroe heroe = new Heroe(new Posicion(1, 1), 100);
        DuendeDeBotin duende = new DuendeDeBotin(
                heroe.posicion(), new Random(4096));
        Agenda agenda = new Agenda();

        assertTrue(duende.interaccion(heroe, agenda));

        assertEquals(100, heroe.getPuntos());
        assertEquals(100, heroe.energia());
        assertEquals(EstadoMonstruo.DORMIDO, duende.getEstado());

        assertFalse(duende.interaccion(heroe, agenda));
        assertEquals(100, heroe.getPuntos());
    }

    @Test
    void entregaZapatosDeAgua() {
        verificarRecompensa(6144, new ZapatosDeAgua());
    }

    @Test
    void entregaPocionDeEnergia() {
        verificarRecompensa(0, new PocionDeEnergia());
    }

    @Test
    void entregaCapaDeIntangibilidad() {
        verificarRecompensa(256, new CapaDeIntangibilidad());
    }

    @Test
    void devuelveElNombreDelMonstruo() {
        DuendeDeBotin duende = duendeConPosicion(new Posicion(1, 1));

        assertEquals("Duende de botín", duende.getNombre());
    }

    /** Comprueba que el héroe recibe el objeto correspondiente. */
    private static void verificarRecompensa(long semilla, Item item) {
        Heroe heroe = new Heroe(new Posicion(1, 1), 100);
        DuendeDeBotin duende = new DuendeDeBotin(
                heroe.posicion(), new Random(semilla));

        assertTrue(duende.interaccion(heroe, new Agenda()));

        assertEquals(1, heroe.getInventario().cantidad(item));
        assertEquals(100, heroe.energia());
    }

    /** Crea un duende con un generador de azar reproducible. */
    private static DuendeDeBotin duendeConPosicion(Posicion posicion) {
        return new DuendeDeBotin(posicion, new Random(1));
    }

    /** Crea un plano para las pruebas de movimiento. */
    private static Plano planoDePrueba(String fila) {
        return new Plano(new String[] {
                "#######",
                fila,
                "#######",
                "#######",
                "#######"
        }, CofreDePuntos::new, DuendeDeBotinTest::duendeConPosicion);
    }

}
