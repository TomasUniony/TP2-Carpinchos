package ar.uba.fi.cb100.tps.tp2.modelos.ranking;

import ar.uba.fi.cb100.tps.tp2.ranking.Puntaje;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PuntajeTest {

    @Test
    @DisplayName("Calcula cofres x 100 + energia x 2 - pasos")
    void calculaElValor() {
            assertEquals(3 * 100 + 40 * 2 - 25, new Puntaje(300, 40, 25).valor());
    }

    @Test
    @DisplayName("Sin cofres ni energia, el puntaje puede ser negativo")
    void puedeSerNegativo() {
        assertEquals(-30, new Puntaje(0, 0, 30).valor());
    }

    @Test
    @DisplayName("Rechaza cofres abiertos negativos")
    void rechazaCofresNegativos() {
        assertThrows(IllegalArgumentException.class, () -> new Puntaje(-1, 10, 10));
    }

    @Test
    @DisplayName("Rechaza energia negativa")
    void rechazaEnergiaNegativa() {
        assertThrows(IllegalArgumentException.class, () -> new Puntaje(1, -10, 10));
    }

    @Test
    @DisplayName("Rechaza pasos negativos")
    void rechazaPasosNegativos() {
        assertThrows(IllegalArgumentException.class, () -> new Puntaje(1, 10, -10));
    }
}