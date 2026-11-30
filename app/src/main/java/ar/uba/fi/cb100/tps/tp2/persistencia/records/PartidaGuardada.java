package ar.uba.fi.cb100.tps.tp2.persistencia.records;

import java.util.List;

public record PartidaGuardada(int version, String dificultad, Long semilla, int indicePlanoActual, boolean victoria,
                              HeroeGuardado heroe, List<PlanoGuardado> planos, List<ConexionGuardada> conexiones) {
}
