package ar.uba.fi.cb100.tps.tp2.modelos;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.uba.fi.cb100.tps.tp2.ValidadorDePlano;
import com.google.gson.JsonArray;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

class ValidadorDePlanoTest {

    /** El plano de ejemplo del Anexo B.5: pasa las once reglas. */
    private static final String[] BASE = {
            "############",
            "#E..#......#",
            "#.#.#.##.#.#",
            "#.#...#..~.#",
            "#.###.#.##.#",
            "#...#...C..#",
            "#.#.#.#.##.#",
            "#.M.....#S.#",
            "############"
    };
    private static final int[] ENTRADA = {2, 2};
    private static final int[] SALIDA = {8, 10};

    @Test
    void aceptaElPlanoDeEjemploDelAnexo() {
        assertDoesNotThrow(() -> ValidadorDePlano.validar(jsonBase(BASE)));
    }

    // ---------- una regla por test: el plano viola esa y solo esa ----------

    @Test
    void r1RechazaUnaFilaConOtroLargo() {
        String[] plano = BASE.clone();
        plano[3] = "#.#...#..~.";           // una columna menos

        assertRechazaPor("R1", jsonBase(plano));
    }

    @Test
    void r2RechazaUnSimboloInvalido() {
        String[] plano = BASE.clone();
        plano[2] = "#X#.#.##.#.#";

        assertRechazaPor("R2", jsonBase(plano));
    }

    @Test
    void r3RechazaUnBordeQueNoEsTodoPared() {
        String[] plano = BASE.clone();
        plano[0] = "#.##########";          // abre el borde justo arriba de la E

        assertRechazaPor("R3", jsonBase(plano));
    }

    @Test
    void r4RechazaUnaEntradaDeclaradaEnOtroLugar() {
        assertRechazaPor("R4", json(9, 12, 1, 1, true, new int[] {3, 2}, SALIDA, BASE));
    }

    @Test
    void r5RechazaUnPlanoNoConexo() {
        String[] plano = BASE.clone();
        plano[6] = "#.#.#.#.####";          // cierra el paso hacia la salida

        assertRechazaPor("R5", jsonBase(plano));
    }

    @Test
    void r6RechazaUnPlanoSinBifurcaciones() {
        String[] serpiente = {
                "############",
                "#E.........#",
                "##########.#",
                "#..........#",
                "#.##########",
                "#..........#",
                "##########.#",
                "#..........#",
                "############"
        };

        assertRechazaPor("R6", json(9, 12, 0, 0, false, new int[] {2, 2}, null, serpiente));
    }

    @Test
    void r7RechazaDemasiadasCeldasTransitables() {
        String[] sala = {
                "############",
                "#E.........#",
                "#..........#",
                "#..........#",
                "#..........#",
                "#..........#",
                "#..........#",
                "#..........#",
                "############"
        };

        assertRechazaPor("R7", json(9, 12, 0, 0, false, new int[] {2, 2}, null, sala));
    }

    @Test
    void r7RechazaPocasCeldasTransitables() {
        String[] peine = {
                "############",
                "############",
                "##.##.##.###",
                "##.##.##.###",
                "#E.........#",
                "##.##.##.###",
                "##.##.##.###",
                "############",
                "############"
        };

        assertRechazaPor("R7", json(9, 12, 0, 0, false, new int[] {5, 2}, null, peine));
    }

    @Test
    void r8RechazaUnaCantidadDeCofresDistintaDeLaPedida() {
        assertRechazaPor("R8", json(9, 12, 2, 1, true, ENTRADA, SALIDA, BASE));
    }

    @Test
    void r9RechazaUnaSalidaQueNoEsLaMasLejana() {
        String[] plano = BASE.clone();
        plano[7] = "#.M.....#.S#";           // S a distancia 15 y la maxima es 16

        assertRechazaPor("R9", json(9, 12, 1, 1, true, ENTRADA, new int[] {8, 11}, plano));
    }

    @Test
    void r10RechazaDemasiadaAguaYLava() {
        String[] plano = BASE.clone();
        plano[1] = "#E~~#~~~~~~#";
        plano[2] = "#.#~#~##~#~#";

        assertRechazaPor("R10", jsonBase(plano));
    }

    @Test
    void r11RechazaUnMonstruoPegadoALaEntrada() {
        String[] plano = BASE.clone();
        plano[1] = "#EM.#......#";
        plano[7] = "#.......#S.#";

        assertRechazaPor("R11", jsonBase(plano));
    }

    // ---------- formato ----------

    @Test
    void rechazaUnJsonSinElCampoPlano() {
        assertThrows(IllegalArgumentException.class, () -> ValidadorDePlano.validar("{\"parametros\":{}}"));
    }

    @Test
    void rechazaTextoQueNoEsJson() {
        assertThrows(IllegalArgumentException.class, () -> ValidadorDePlano.validar("esto no es json"));
    }

    // ---------- auxiliares ----------

    private static void assertRechazaPor(String regla, String json) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> ValidadorDePlano.validar(json));
        assertTrue(error.getMessage().startsWith(regla),
                "Se esperaba un rechazo por " + regla + " pero fue: " + error.getMessage());
    }

    private static String jsonBase(String[] plano) {
        return json(9, 12, 1, 1, true, ENTRADA, SALIDA, plano);
    }

    private static String json(int filas, int columnas, int cofres, int monstruos, boolean conSalida,
                               int[] entrada, int[] salida, String[] plano) {
        JsonObject parametros = new JsonObject();
        parametros.addProperty("version", 1);
        parametros.addProperty("dificultad", "MEDIO");
        parametros.addProperty("filas", filas);
        parametros.addProperty("columnas", columnas);
        parametros.addProperty("semilla", 7);
        parametros.addProperty("cofres", cofres);
        parametros.addProperty("monstruos", monstruos);
        parametros.addProperty("conSalida", conSalida);

        JsonArray filasDelPlano = new JsonArray();
        for (String fila : plano) {
            filasDelPlano.add(fila);
        }

        JsonObject raiz = new JsonObject();
        raiz.addProperty("version", 1);
        raiz.addProperty("generador", "Test");
        raiz.add("parametros", parametros);
        raiz.add("entrada", posicion(entrada));
        raiz.add("salida", salida == null ? JsonNull.INSTANCE : posicion(salida));
        raiz.add("plano", filasDelPlano);
        return raiz.toString();
    }

    private static JsonObject posicion(int[] filaColumna) {
        JsonObject posicion = new JsonObject();
        posicion.addProperty("fila", filaColumna[0]);
        posicion.addProperty("columna", filaColumna[1]);
        return posicion;
    }
}