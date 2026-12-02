package ar.uba.fi.cb100.tps.tp2.modelos;

import ar.uba.fi.cb100.tps.tp2.configuracion.Configuracion;
import ar.uba.fi.cb100.tps.tp2.configuracion.Dificultad;
import ar.uba.fi.cb100.tps.tp2.estructuras.Conexion;
import ar.uba.fi.cb100.tps.tp2.generador.GeneradorDeLaberinto;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Mazmorra;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Terreno;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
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

    /** Generador falso: devuelve siempre el mismo plano, con salida solo si se la piden. */
    private final GeneradorDeLaberinto generadorFalso = entradaJson -> {
        JsonObject entrada = JsonParser.parseString(entradaJson).getAsJsonObject();
        boolean conSalida = entrada.get("conSalida").getAsBoolean();
        return jsonDePlano(conSalida ? PLANO_CON_SALIDA : PLANO_SIN_SALIDA);
    };

    // ---------- generación ----------

    @Test
    void generaLaCantidadDePlanosDeLaDificultad() {
        Mazmorra mazmorra = new Mazmorra(generadorFalso, new Configuracion(Dificultad.MEDIO, 1L));

        assertEquals(Dificultad.MEDIO.cantPlanos(), mazmorra.planos().size());
    }

    @Test
    void conUnSoloTableroLaSalidaEstaEnElUltimoPlano() {
        Mazmorra mazmorra = new Mazmorra(generadorFalso, new Configuracion(Dificultad.MEDIO, 1L));
        List<Plano> planos = mazmorra.planos();

        for (int i = 0; i < planos.size() - 1; i++) {
            assertFalse(planos.get(i).tieneSalida(), "El plano " + i + " no debe tener salida.");
        }
        assertTrue(planos.getLast().tieneSalida());
    }

    @Test
    void conVariosTablerosHayExactamenteUnPlanoConSalida() {
        Mazmorra mazmorra = new Mazmorra(generadorFalso, new Configuracion(Dificultad.DIFICIL, 7L));

        long conSalida = mazmorra.planos().stream().filter(Plano::tieneSalida).count();

        assertEquals(1, conSalida);
    }

    @Test
    void siNingunPlanoTieneSalidaLanzaExcepcion() {
        GeneradorDeLaberinto sinSalida = entrada -> jsonDePlano(PLANO_SIN_SALIDA);

        assertThrows(IllegalStateException.class,
                () -> new Mazmorra(sinSalida, new Configuracion(Dificultad.MEDIO, 1L)));
    }

    @Test
    void conLaMismaSemillaLasConexionesSonLasMismas() {
        Mazmorra a = new Mazmorra(generadorFalso, new Configuracion(Dificultad.DIFICIL, 99L));
        Mazmorra b = new Mazmorra(generadorFalso, new Configuracion(Dificultad.DIFICIL, 99L));

        assertEquals(posicionesDeConexiones(a), posicionesDeConexiones(b));
    }

    // ---------- escaleras ----------

    @Test
    void conectaLosPisosConescalerasEnLaMismaPosicion() {
        Mazmorra mazmorra = new Mazmorra(generadorFalso, new Configuracion(Dificultad.MEDIO, 1L));

        List<Conexion> escaleras = conexionesDeTipo(mazmorra, Terreno.ESCALERA);

        assertEquals(Dificultad.MEDIO.cantPlanos() - 1, escaleras.size());
        for (Conexion escalera : escaleras) {
            assertEquals(escalera.posA(), escalera.posB());
            assertEquals(Terreno.ESCALERA, escalera.planoA().terreno(escalera.posA()));
            assertEquals(Terreno.ESCALERA, escalera.planoB().terreno(escalera.posB()));
            assertNotSame(escalera.planoA(), escalera.planoB());
        }
    }

    @Test
    void conUnSoloTableroNoHayPasillos() {
        Mazmorra mazmorra = new Mazmorra(generadorFalso, new Configuracion(Dificultad.MEDIO, 1L));

        assertTrue(conexionesDeTipo(mazmorra, Terreno.PASILLO).isEmpty());
    }

    // ---------- pasillos ----------

    @Test
    void conVariosTablerosLosUneConPasillosEntreTableros() {
        Mazmorra mazmorra = new Mazmorra(generadorFalso, new Configuracion(Dificultad.DIFICIL, 7L));

        List<Conexion> pasillos = conexionesDeTipo(mazmorra, Terreno.PASILLO);

        assertEquals(Dificultad.DIFICIL.cantTableros() - 1, pasillos.size());
    }

    @Test
    void losPasillosSalenDelBordeDerechoYLlegananBordeIzquierdoTransitable() {
        Mazmorra mazmorra = new Mazmorra(generadorFalso, new Configuracion(Dificultad.DIFICIL, 7L));

        for (Conexion pasillo : conexionesDeTipo(mazmorra, Terreno.PASILLO)) {
            Plano origen = pasillo.planoA();
            Plano destino = pasillo.planoB();

            assertEquals(origen.cantidadColumna() - 1, pasillo.posA().columna());
            assertEquals(0, pasillo.posB().columna());
            assertEquals(Terreno.PASILLO, origen.terreno(pasillo.posA()));
            assertEquals(Terreno.PASILLO, destino.terreno(pasillo.posB()));

            Posicion interiorOrigen = new Posicion(pasillo.posA().fila(), pasillo.posA().columna() - 1);
            Posicion interiorDestino = new Posicion(pasillo.posB().fila(), 1);
            assertTrue(origen.esTransitable(interiorOrigen));
            assertTrue(destino.esTransitable(interiorDestino));
        }
    }

    // ---------- navegación ----------

    @Test
    void cadaConexionSePuedeRecorrerDeIdaYVuelta() {
        Mazmorra mazmorra = new Mazmorra(generadorFalso, new Configuracion(Dificultad.DIFICIL, 7L));

        for (Conexion c : mazmorra.conexiones()) {
            assertSame(c.planoB(), mazmorra.obtenerPlanoDestino(c.planoA(), c.posA()));
            assertEquals(c.posB(), mazmorra.obtenerPosicionDestino(c.planoA(), c.posA()));
            assertSame(c.planoA(), mazmorra.obtenerPlanoDestino(c.planoB(), c.posB()));
            assertEquals(c.posA(), mazmorra.obtenerPosicionDestino(c.planoB(), c.posB()));
        }
    }

    @Test
    void buscarConexionDevuelveLaConexionEnSuPosicion() {
        Mazmorra mazmorra = new Mazmorra(generadorFalso, new Configuracion(Dificultad.MEDIO, 1L));
        Conexion esperada = mazmorra.conexiones().getFirst();

        assertSame(esperada, mazmorra.buscarConexion(esperada.planoA(), esperada.posA()));
    }

    @Test
    void sinConexionEnLaPosicionDevuelveNull() {
        Mazmorra mazmorra = new Mazmorra(generadorFalso, new Configuracion(Dificultad.MEDIO, 1L));
        Plano plano = mazmorra.planoInicial();
        Posicion pared = new Posicion(0, 0);

        assertNull(mazmorra.buscarConexion(plano, pared));
        assertNull(mazmorra.obtenerPlanoDestino(plano, pared));
        assertNull(mazmorra.obtenerPosicionDestino(plano, pared));
    }

    @Test
    void elPlanoInicialEsElPrimero() {
        Mazmorra mazmorra = new Mazmorra(generadorFalso, new Configuracion(Dificultad.MEDIO, 1L));

        assertSame(mazmorra.planos().getFirst(), mazmorra.planoInicial());
    }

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

    private static String jsonDePlano(String[] filas) {
        JsonObject json = new JsonObject();
        com.google.gson.JsonArray arreglo = new com.google.gson.JsonArray();
        for (String fila : filas) {
            arreglo.add(fila);
        }
        json.add("plano", arreglo);
        return json.toString();
    }

    private static List<Conexion> conexionesDeTipo(Mazmorra mazmorra, Terreno tipo) {
        List<Conexion> resultado = new ArrayList<>();
        for (Conexion c : mazmorra.conexiones()) {
            if (c.tipo() == tipo) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    private static List<String> posicionesDeConexiones(Mazmorra mazmorra) {
        List<String> resultado = new ArrayList<>();
        for (Conexion c : mazmorra.conexiones()) {
            resultado.add(c.tipo() + " " + c.posA() + " " + c.posB());
        }
        return resultado;
    }
}