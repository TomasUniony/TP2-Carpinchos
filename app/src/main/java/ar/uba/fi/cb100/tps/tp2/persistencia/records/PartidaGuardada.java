package ar.uba.fi.cb100.tps.tp2.persistencia.records;

import java.util.List;
import java.util.Map;

import ar.uba.fi.cb100.tps.tp2.configuracion.Dificultad;
import ar.uba.fi.cb100.tps.tp2.lectura.Direccion;
import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;
import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.EstadoMonstruo;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Terreno;

/** Todo el estado de una partida, como se escribe en partida.json. */
public record PartidaGuardada(int version, Dificultad dificultad, long pasos, int planoActual,
                              HeroeGuardado heroe, List<PlanoGuardado> planos, List<ConexionGuardada> conexiones) {

    /** inventario: id del item -> cantidad. efectos: id del efecto -> paso en que vence. */
    public record HeroeGuardado(int energia, int puntos, Posicion posicion,
                                Map<String, Integer> inventario, Map<String, Long> efectos) { }

    /** filas: el terreno de cada celda, con E en la entrada. */
    public record PlanoGuardado(String[] filas, List<CofreGuardado> cofres, List<MonstruoGuardado> monstruos) { }

    public record CofreGuardado(Posicion posicion, String nombre) { }

    /** despiertaEn: solo para el Veloz dormido. direccion: solo para el Duende de botin. */
    public record MonstruoGuardado(String nombre, Posicion inicial, Posicion actual, EstadoMonstruo estado,
                                   Long despiertaEn, Direccion direccion) { }

    /** indice del plano en la lista de planos. */
    public record ConexionGuardada(int planoA, Posicion posA, int planoB, Posicion posB, Terreno tipo) { }
}