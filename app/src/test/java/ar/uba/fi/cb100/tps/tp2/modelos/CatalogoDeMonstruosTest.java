package ar.uba.fi.cb100.tps.tp2.modelos;

import java.util.Random;

import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.CatalogoDeMonstruos;
import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.Monstruo;
import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.Errante;
import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.EstadoMonstruo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class CatalogoDeMonstruosTest {

    @Test
    void creaUnMonstruoEnLaPosicionIndicada() {
        CatalogoDeMonstruos catalogo = new CatalogoDeMonstruos();
        Posicion posicion = new Posicion(1, 1);

        Monstruo monstruo = catalogo.crearAlAzar(new Random(1), posicion);

        assertEquals(posicion, monstruo.getPosicionInicial());
        assertEquals(posicion, monstruo.getPosicionActual());
        assertEquals(EstadoMonstruo.ACTIVO, monstruo.getEstado());
        assertEquals('M', monstruo.simbolo());
    }

    @Test
    void conLaMismaSemillaCreaElMismoTipo() {
        CatalogoDeMonstruos catalogo = new CatalogoDeMonstruos();
        Posicion posicion = new Posicion(1, 1);

        Monstruo a = catalogo.crearAlAzar(new Random(5), posicion);
        Monstruo b = catalogo.crearAlAzar(new Random(5), posicion);

        assertEquals(a.getClass(), b.getClass());
    }

    @Test
    void creaPorIdElTipoPedido() {
        CatalogoDeMonstruos catalogo = new CatalogoDeMonstruos();

        Monstruo monstruo = catalogo.crear("ERRANTE", new Posicion(1, 1), new Random(1));

        assertTrue(monstruo instanceof Errante);
    }

    @Test
    void rechazaUnIdDesconocido() {
        CatalogoDeMonstruos catalogo = new CatalogoDeMonstruos();

        assertThrows(IllegalArgumentException.class,
                () -> catalogo.crear("DRAGON", new Posicion(1, 1), new Random(1)));
    }

    @Test
    void creaPorNombreElMonstruoCorrespondiente() {
        CatalogoDeMonstruos catalogo = new CatalogoDeMonstruos();

        Monstruo monstruo = catalogo.crearPorNombre("Errante", new Posicion(1, 1), new Random(1));

        assertTrue(monstruo instanceof Errante);
    }

    @Test
    void rechazaUnNombreDesconocido() {
        CatalogoDeMonstruos catalogo = new CatalogoDeMonstruos();

        assertThrows(IllegalArgumentException.class,
                () -> catalogo.crearPorNombre("Dragon", new Posicion(1, 1), new Random(1)));
    }

    @Test
    void rechazaPosicionInicialNula() {
        CatalogoDeMonstruos catalogo = new CatalogoDeMonstruos();

        assertThrows(IllegalArgumentException.class,
                () -> catalogo.crearAlAzar(new Random(1), null));
    }

    @Test
    void rechazaGeneradorDeAzarNulo() {
        CatalogoDeMonstruos catalogo = new CatalogoDeMonstruos();

        assertThrows(IllegalArgumentException.class,
                () -> catalogo.crearAlAzar(null, new Posicion(1, 1)));
    }
}