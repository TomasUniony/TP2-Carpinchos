package ar.uba.fi.cb100.tps.tp2.persistencia;

import ar.uba.fi.cb100.tps.tp2.modelos.Dificultad;
import ar.uba.fi.cb100.tps.tp2.ranking.EntradaDeRanking;
import ar.uba.fi.cb100.tps.tp2.ranking.Ranking;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class GestorRanking {

    private static final Path RUTA_RANKING = Path.of("ranking");

    // Constructor privado para evitar que se instancie una clase utilitaria
    private GestorRanking() {
        throw new UnsupportedOperationException("Clase utilitaria de persistencia");
    }

    public static Ranking cargar() {
        return cargar(RUTA_RANKING);
    }

    public static Ranking cargar(Path origen) { //se le pasa el path para facilitar el testeo
        Ranking ranking = new Ranking();
        if (!Files.exists(origen)) {
            return ranking;
        }
        for (JsonElement elemento : leerArreglo(origen)) {
            ranking.agregar(aEntrada(elemento.getAsJsonObject()));
        }
        return ranking;
    }

    public static void guardar(Ranking ranking) { //guarda las entradas del ranking, de mayor a menor puntaje
        guardar(ranking, RUTA_RANKING);
    }

    public static void guardar(Ranking ranking, Path destino) {
        if (ranking == null) {
            throw new IllegalArgumentException("El ranking a guardar no puede ser nulo.");
        }
        JsonArray arreglo = new JsonArray();
        for (EntradaDeRanking entrada : ranking.todas()) {
            arreglo.add(aJson(entrada));
        }
        escribirTexto(destino, new GsonBuilder().setPrettyPrinting().create().toJson(arreglo));
    }

    private static JsonObject aJson(EntradaDeRanking entrada) {
        JsonObject json = new JsonObject();
        json.addProperty("nombre", entrada.nombre());
        json.addProperty("puntaje", entrada.puntaje());
        json.addProperty("dificultad", entrada.dificultad().name());
        json.addProperty("fecha", entrada.fecha().toString());
        return json;
    }

    private static EntradaDeRanking aEntrada(JsonObject json) {
        return new EntradaDeRanking(
                campo(json, "nombre").getAsString(),
                campo(json, "puntaje").getAsInt(),
                Dificultad.desdeNombre(campo(json, "dificultad").getAsString()),
                LocalDate.parse(campo(json, "fecha").getAsString()));
    }

    private static JsonElement campo(JsonObject json, String nombre) { //evita un NullPointerException si falta el campo
        if (!json.has(nombre) || json.get(nombre).isJsonNull()) {
            throw new IllegalArgumentException("Falta el campo '" + nombre + "' en una entrada del ranking.");
        }
        return json.get(nombre);
    }

    private static JsonArray leerArreglo(Path origen) {  //devuelve el contenido del archivo como un JsonArray
        try {
            return JsonParser.parseString(leerTexto(origen)).getAsJsonArray();
        } catch (JsonParseException | IllegalStateException e) { //IllegalState: el archivo no es un arreglo
            throw new IllegalArgumentException("El archivo de ranking esta corrupto: " + origen.toAbsolutePath(), e);
        }
    }

    private static String leerTexto(Path origen) { //Lee el archivo del path y lo devuelve como String
        try {
            return Files.readString(origen, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el ranking en: " + origen.toAbsolutePath(), e);
        }
    }

    private static void escribirTexto(Path destino, String texto) {
        try {
            Path carpeta = destino.getParent();
            if (carpeta != null) {
                Files.createDirectories(carpeta); //createDirectories crea solo las carpetas que faltan
            }
            Files.writeString(destino, texto, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar el ranking en: " + destino.toAbsolutePath(), e);
        }
    }
}