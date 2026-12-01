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
    void creaUnMonstruoPorDefecto() {
        CatalogoDeMonstruos catalogo = new CatalogoDeMonstruos();
        Posicion posicion = new Posicion(1, 1);

        Monstruo monstruo = catalogo.crearAlAzar(posicion, new Random(1));

        assertTrue(monstruo instanceof Errante);
        assertEquals(posicion, monstruo.getPosicionInicial());
        assertEquals(posicion, monstruo.getPosicionActual());
        assertEquals(EstadoMonstruo.ACTIVO, monstruo.getEstado());
        assertEquals('M', monstruo.simbolo());
    }

    @Test
    void rechazaPosicionInicialNula() {
        CatalogoDeMonstruos catalogo = new CatalogoDeMonstruos();

        assertThrows(IllegalArgumentException.class,
                () -> catalogo.crearAlAzar(null, new Random(1)));
    }

    @Test
    void rechazaGeneradorDeAzarNulo() {
        CatalogoDeMonstruos catalogo = new CatalogoDeMonstruos();

        assertThrows(IllegalArgumentException.class,
                () -> catalogo.crearAlAzar(new Posicion(1, 1), null));
    }
}