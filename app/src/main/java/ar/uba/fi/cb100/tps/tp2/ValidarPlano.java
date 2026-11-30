package ar.uba.fi.cb100.tps.tp2;

import java.io.UncheckedIOException;
import java.nio.file.Path;

import ar.uba.fi.cb100.tps.tp2.persistencia.GestorJson;

public class ValidarPlano {

    private static final String RUTA = "src/main/java/ar/uba/fi/cb100/tps/tp2/";

    private static final String CARPINCHO_SALIDA_FACIL = "carpincho/salida_facil_semilla-1-.json";
    private static final String CARPINCHO_SALIDA_MEDIO = "carpincho/salida_medio_semilla-1-.json";
    private static final String CARPINCHO_SALIDA_DIFICIL = "carpincho/salida_dificil_semilla-1-.Sjson";

    private static final String JAVALOVER_SALIDA_FACIL = "javalovers/facil-semilla-1.json";
    private static final String JAVALOVER_SALIDA_MEDIO = "javalovers/medio-semilla-1.json";
    private static final String JAVALOVER_SALIDA_DIFICIL = "javalovers/dificil-semilla-1.json";

    public static void main(String[] args) {
        String[] archivos = {CARPINCHO_SALIDA_FACIL, CARPINCHO_SALIDA_MEDIO, CARPINCHO_SALIDA_DIFICIL,
                JAVALOVER_SALIDA_FACIL, JAVALOVER_SALIDA_MEDIO, JAVALOVER_SALIDA_DIFICIL};

        for (String actual : archivos) {
            try {
                String salida = GestorJson.leerTextoConfiguracion(Path.of(RUTA + actual));
                if (!salida.isEmpty() && salida.charAt(0) == '\uFEFF') {
                    salida = salida.substring(1);
                }
                ValidadorDePlano.validar(salida);
                System.out.println(actual + " -> OK");
            } catch (UncheckedIOException e) {
                System.out.println(actual + " -> NO SE PUDO LEER: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println(actual + " -> RECHAZADO: " + e.getMessage());
            }
        }
    }
}