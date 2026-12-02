package ar.uba.fi.cb100.tps.tp2.modelos;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.Monstruo;
import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.EstadoMonstruo;
import ar.uba.fi.cb100.tps.tp2.modelos.cofres.CofreDePuntos;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class MonstruoTest {

    @Test
    void monstruoNuevoEstaActivoEnSuPosicionInicial() {
        Posicion inicial = new Posicion(1, 1);
        Monstruo monstruo = monstruoConPosicion(inicial);

        assertEquals(EstadoMonstruo.ACTIVO, monstruo.getEstado());
        assertEquals(inicial, monstruo.getPosicionInicial());
        assertEquals(inicial, monstruo.getPosicionActual());
    }

    @Test
    void representaAlMonstruoComoEntidad() {
        Monstruo monstruo = monstruoConPosicion(new Posicion(1, 1));

        assertEquals('M', monstruo.simbolo());
        assertEquals(1, monstruo.prioridadDeDibujado());
    }

    @Test
    void rechazaPosicionInicialNula() {
        assertThrows(IllegalArgumentException.class,
                () -> monstruoConPosicion(null));
    }

    @Test
    void monstruoPuedeDormir() {
        Monstruo monstruo = monstruoConPosicion(new Posicion(1, 1));
        monstruo.dormir();

        assertEquals(EstadoMonstruo.DORMIDO, monstruo.getEstado());
    }

    @Test
    void monstruoPuedeDespertar() {
        Monstruo monstruo = monstruoConPosicion(new Posicion(1, 1));
        monstruo.dormir();
        monstruo.despertar();

        assertEquals(EstadoMonstruo.ACTIVO, monstruo.getEstado());
    }

    @Test
    void monstruoDormidoNoSeMueve() {
        Posicion inicial = new Posicion(1, 1);
        Monstruo monstruo = monstruoConPosicion(inicial);

        monstruo.dormir();
        monstruo.mover(planoDePrueba(), new Posicion(1, 3));

        assertEquals(inicial, monstruo.getPosicionActual());
    }

    @Test
    void monstruoDormidoNoAtaca() {
        Monstruo monstruo = monstruoConPosicion(new Posicion(1, 1));
        Heroe heroe = new Heroe(new Posicion(1, 1), 100);

        monstruo.dormir();

        assertFalse(monstruo.interaccion(heroe, new Agenda()));
        assertEquals(100, heroe.energia());
    }

    @Test
    void monstruoActivoPuedeMoverse() {
        Posicion inicial = new Posicion(1, 1);
        Monstruo monstruo = monstruoConPosicion(inicial);

        Plano plano = planoDePrueba();
        plano.celda(inicial).agregar(monstruo);

        monstruo.mover(plano, new Posicion(1, 3));

        assertEquals(new Posicion(1, 2), monstruo.getPosicionActual());
        assertEquals(inicial, monstruo.getPosicionInicial());
    }

    @Test
    void rechazaPlanoNuloAlMoverse() {
        Monstruo monstruo = monstruoConPosicion(new Posicion(1, 1));

        assertThrows(IllegalArgumentException.class,
                () -> monstruo.mover(null, new Posicion(1, 2)));
    }

    @Test
    void rechazaPosicionDelHeroeNula() {
        Monstruo monstruo = monstruoConPosicion(new Posicion(1, 1));

        assertThrows(IllegalArgumentException.class,
                () -> monstruo.mover(planoDePrueba(), null));
    }

    @Test
    void atacarQuitaEnergiaYRegresaALaPosicionInicial() {
        Posicion inicial = new Posicion(1, 1);
        Monstruo monstruo = monstruoConPosicion(inicial);
        Heroe heroe = new Heroe(new Posicion(1, 2), 100);

        Plano plano = planoDePrueba();
        plano.celda(inicial).agregar(monstruo);


        monstruo.mover(planoDePrueba(), heroe.posicion());
        assertEquals(heroe.posicion(), monstruo.getPosicionActual());

        assertFalse(monstruo.interaccion(heroe, new Agenda()));

        assertEquals(70, heroe.energia());
        assertEquals(inicial, monstruo.getPosicionActual());
    }

    @Test
    void rechazaDestinoNulo() {
        Posicion inicial = new Posicion(1, 1);
        Monstruo monstruo = monstruoConPosicion(inicial, null);

        assertThrows(IllegalStateException.class,
                () -> monstruo.mover(planoDePrueba(), new Posicion(1, 3)));

        assertEquals(inicial, monstruo.getPosicionActual());
    }

    /** Crea un plano para las pruebas. */
    private static Plano planoDePrueba() {
        return new Plano(new String[] {
                "#####",
                "#E..#",
                "#####",
                "#####",
                "#####"

        }, CofreDePuntos::new, MonstruoTest::monstruoConPosicion);
    }

    /** Crea un monstruo con un destino fijo. */
    private static Monstruo monstruoConPosicion(Posicion posicion) {
        return monstruoConPosicion(posicion, new Posicion(1, 2));
    }

    /** Crea un monstruo con el destino indicado. */
    private static Monstruo monstruoConPosicion(Posicion posicion, Posicion destino) {
        return new Monstruo(posicion) {

            @Override
            protected Posicion decidirMovimiento(Plano plano, Posicion heroe) {
                return destino;
            }

            @Override
            protected void alAlcanzarAlHeroe(Heroe heroe, Agenda agenda) {
                atacarYVolver(heroe);
            }
        };
    }
}