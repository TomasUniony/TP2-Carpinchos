package ar.uba.fi.cb100.tps.tp2.persistencia.records;

import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;

public record ConexionGuardada(int planoA, Posicion posA, int planoB, Posicion posB, String tipo) {
}
