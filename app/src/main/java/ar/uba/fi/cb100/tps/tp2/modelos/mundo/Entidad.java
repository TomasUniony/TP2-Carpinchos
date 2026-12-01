package ar.uba.fi.cb100.tps.tp2.modelos.mundo;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;

public interface Entidad {
    //Cambiar a <T> para que pueda ser un sprite, char, etc
    char simbolo();

    String getNombre();

    //si es true la entidad se consume al interactuar
    boolean interaccion(Heroe heroe, Agenda agenda);
    
    //dice qué hace al interactuar: (ejm: Se obtienen BOTAS_DE_AGUA) 
    default String mensajeDeInteraccion() {
        return null;
    }
    //menor num, mayor prioridad
    int prioridadDeDibujado();
}