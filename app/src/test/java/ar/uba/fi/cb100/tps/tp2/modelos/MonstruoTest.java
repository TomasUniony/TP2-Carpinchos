package ar.uba.fi.cb100.tps.tp2.modelos;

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
    void monstruoActivoPuedeMoverse() {
        Posicion inicial = new Posicion(1, 1);
        Monstruo monstruo = monstruoConPosicion(inicial);

        monstruo.mover(planoDePrueba(), new Posicion(1, 3));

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

        monstruo.mover(planoDePrueba(), heroe.posicion());
        assertEquals(heroe.posicion(), monstruo.getPosicionActual());

        monstruo.atacarYVolver(heroe);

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
        return new Plano(new String[]{
                "#####",
                "#E..#",
                "#####",
                "#####",
                "#####"
        });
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
                // No se utiliza en estas pruebas.
            }
        };
    }
}