package ar.uba.fi.cb100.tps.tp2.entrada;

public record Comando(Accion accion, Direccion direccion) {
    public static Comando mover(Direccion d) { return new Comando(Accion.MOVER, d); }
    public static Comando accion(Accion a)       { return new Comando(a, null); }
}