package ar.uba.fi.cb100.tps.tp2.modelos;

import ar.uba.fi.cb100.tps.tp2.estructuras.Conexion;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Mazmorra;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Terreno;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MazmorraTest {

    private static final String[] PLANO_SIN_SALIDA = {
            "######",
            "#E...#",
            "#....#",
            "#....#",
            "######"
    };

    private static final String[] PLANO_CON_SALIDA = {
            "######",
            "#E...#",
            "#....#",
            "#...S#",
            "######"
    };

    // ---------- constructor con planos y conexiones ----------

    @Test
    void armaLaMazmorraConPlanosYConexionesExistentes() {
        Plano inicio = plano(PLANO_SIN_SALIDA);
        Plano fin = plano(PLANO_CON_SALIDA);
        Conexion escalera = new Conexion(inicio, new Posicion(2, 2), fin, new Posicion(2, 2), Terreno.ESCALERA);

        Mazmorra mazmorra = new Mazmorra(List.of(inicio, fin), List.of(escalera));

        assertSame(inicio, mazmorra.planoInicial());
        assertEquals(2, mazmorra.planos().size());
        assertSame(fin, mazmorra.obtenerPlanoDestino(inicio, new Posicion(2, 2)));
    }

    @Test
    void rechazaPlanosOConexionesInvalidos() {
        Plano plano = plano(PLANO_CON_SALIDA);

        assertThrows(IllegalArgumentException.class, () -> new Mazmorra(null, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Mazmorra(List.of(), List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Mazmorra(List.of(plano), null));
    }

    @Test
    void rechazaPlanosSinSalida() {
        Plano plano = plano(PLANO_SIN_SALIDA);

        assertThrows(IllegalStateException.class, () -> new Mazmorra(List.of(plano), List.of()));
    }

    @Test
    void rechazaUnaSalidaInalcanzable() {
        Plano inicio = plano(PLANO_SIN_SALIDA);
        Plano fin = plano(PLANO_CON_SALIDA);

        assertThrows(IllegalStateException.class, () -> new Mazmorra(List.of(inicio, fin), List.of()));
    }

    @Test
    void planosYConexionesDevueltosSonCopias() {
        Plano inicio = plano(PLANO_SIN_SALIDA);
        Plano fin = plano(PLANO_CON_SALIDA);
        Conexion escalera = new Conexion(inicio, new Posicion(2, 2), fin, new Posicion(2, 2), Terreno.ESCALERA);
        Mazmorra mazmorra = new Mazmorra(List.of(inicio, fin), List.of(escalera));

        assertThrows(UnsupportedOperationException.class, () -> mazmorra.planos().clear());
        assertThrows(UnsupportedOperationException.class, () -> mazmorra.conexiones().clear());
    }

    // ---------- auxiliares ----------

    private static Plano plano(String[] filas) {
        return new Plano(filas, () -> null, posicion -> null);
    }
}