package ar.uba.fi.cb100.tps.tp2.ranking;


import ar.uba.fi.cb100.tps.tp2.configuracion.Dificultad;

import java.time.LocalDate;

public record EntradaDeRanking(String nombre, int puntaje, Dificultad dificultad, LocalDate fecha)
        implements Comparable<EntradaDeRanking> {

    public EntradaDeRanking {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("Nombre en la entrada de ranking invalido.");
        }
        if (dificultad == null) {
            throw new IllegalArgumentException("Dificultad en la entrada de ranking invalido.");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("fecha en la entrada de ranking invalido.");
        }
    }

    @Override
    public int compareTo(EntradaDeRanking otra) {
        int porPuntaje = Integer.compare(otra.puntaje, this.puntaje); //mayor puntaje primero
        if (porPuntaje != 0) {
            return porPuntaje;
        }
        int porFecha = this.fecha.compareTo(otra.fecha); // empate -> el más antiguo primero
        if (porFecha != 0) {
            return porFecha;
        }
        return this.nombre.compareTo(otra.nombre);
    }
}
