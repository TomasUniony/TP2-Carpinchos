package ar.uba.fi.cb100.tps.tp2.modelos;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ar.uba.fi.cb100.tps.tp2.ValidadorDePlano;
import ar.uba.fi.cb100.tps.tp2.configuracion.Dificultad;
import ar.uba.fi.cb100.tps.tp2.generador.GeneradorCarpincho;
import ar.uba.fi.cb100.tps.tp2.generador.GeneradorDeLaberinto;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

class GeneradorCarpinchoTest {

    private static final int SEMILLAS = 20;

    private final GeneradorDeLaberinto generador = new GeneradorCarpincho();

    // ---------- determinismo y semillas ----------

    @Test
    void conLaMismaEntradaDevuelveElMismoPlano() {
        String entrada = entrada(Dificultad.MEDIO, 42, true);

        assertEquals(generador.generar(entrada), generador.generar(entrada));
    }

    @Test
    void conSemillasDistintasDevuelvePlanosDistintos() {
        String unPlano = generador.generar(entrada(Dificultad.MEDIO, 1, true));
        String otroPlano = generador.generar(entrada(Dificultad.MEDIO, 2, true));

        assertNotEquals(unPlano, otroPlano);
    }

    // ---------- planos validos ----------

    @Test
    void generaPlanosValidosEnFacil() {
        assertPlanosValidos(Dificultad.FACIL);
    }

    @Test
    void generaPlanosValidosEnMedio() {
        assertPlanosValidos(Dificultad.MEDIO);
    }

    @Test
    void generaPlanosValidosEnDificil() {
        assertPlanosValidos(Dificultad.DIFICIL);
    }

    // ---------- entradas invalidas ----------

    @Test
    void rechazaUnaEntradaSinFilas() {
        JsonObject sinFilas = entradaComoJson(15, 20, 1, 1);
        sinFilas.remove("filas");

        assertThrows(IllegalArgumentException.class, () -> generador.generar(sinFilas.toString()));
    }

    @Test
    void rechazaFilasMenoresACinco() {
        String entrada = entradaComoJson(3, 20, 1, 1).toString();

        assertThrows(IllegalArgumentException.class, () -> generador.generar(entrada));
    }

    @Test
    void rechazaCofresNegativos() {
        String entrada = entradaComoJson(15, 20, -1, 1).toString();

        assertThrows(IllegalArgumentException.class, () -> generador.generar(entrada));
    }

    @Test
    void rechazaMasCofresYMonstruosQueCeldas() {
        String entrada = entradaComoJson(15, 20, 500, 500).toString();

        assertThrows(IllegalArgumentException.class, () -> generador.generar(entrada));
    }

    // ---------- auxiliares ----------

    /** Con los tamanos de la configuracion, 20 semillas, con y sin salida: todas pasan las once reglas. */
    private void assertPlanosValidos(Dificultad dificultad) {
        for (long semilla = 1; semilla <= SEMILLAS; semilla++) {
            boolean conSalida = semilla % 2 == 0;
            String salida = generador.generar(entrada(dificultad, semilla, conSalida));

            assertDoesNotThrow(() -> ValidadorDePlano.validar(salida),
                    dificultad + ", semilla " + semilla + ", conSalida " + conSalida);
        }
    }

    private static String entrada(Dificultad dificultad, long semilla, boolean conSalida) {
        JsonObject json = entradaComoJson(dificultad.filas(), dificultad.columnas(),
                dificultad.cantCofres(), dificultad.cantMonstruos());
        json.addProperty("dificultad", dificultad.nombreDificultad());
        json.addProperty("semilla", semilla);
        json.addProperty("conSalida", conSalida);
        return json.toString();
    }

    private static JsonObject entradaComoJson(int filas, int columnas, int cofres, int monstruos) {
        JsonObject json = new JsonObject();
        json.addProperty("version", 1);
        json.addProperty("dificultad", "MEDIO");
        json.addProperty("filas", filas);
        json.addProperty("columnas", columnas);
        json.addProperty("semilla", 1);
        json.addProperty("cofres", cofres);
        json.addProperty("monstruos", monstruos);
        json.addProperty("conSalida", false);
        return json;
    }
}