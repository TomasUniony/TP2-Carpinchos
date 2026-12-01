package ar.uba.fi.cb100.tps.tp2.modelos.mundo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.Monstruo;

public class Celda {
    private Terreno terreno; // PISO, PARED, ESCALERA, PASILLO
    private final List<Entidad> entidades;     // Cofre, Monstruo, Jugador (puede ser null o un Optional)

    public Celda(Terreno terreno) {
        this.terreno = terreno;
        this.entidades = new ArrayList<>(); 
    }

    public boolean estaVacia() {
        return entidades.isEmpty();
    }

    public boolean esTransitable() {
        return terreno.esTransitable();
    }

    public void agregar(Entidad entidad) {
        if (entidad == null) {
            throw new IllegalArgumentException("No se puede cargar una entidad nula");
        }
        this.entidades.add(entidad);
    }


    public boolean quitar(Entidad entidad) { 
    
        return this.entidades.remove(entidad); 
    }

    public Terreno terreno() {
        return this.terreno;
    }

    public List<Entidad> contenido() { 
        return new ArrayList<>(this.entidades); 
    }

    public void cambiarTerreno(Terreno terreno) {
        this.terreno = terreno;
    }

    //Entidades ordenadas de mayor a menor prioridad: la primera es la que queda arriba
    public List<Entidad> entidadesParaDibujar() {
        List<Entidad> ordenadas = new ArrayList<>(this.entidades);
        ordenadas.sort(Comparator.comparingInt(Entidad::prioridadDeDibujado));
        return ordenadas;
    }

    /**
     * Simbolo de la celda, opcionalmente sin mostrar a los monstruos.
     * @param ocultarMonstruos true para dibujar lo que haya debajo de los monstruos
     */
    public char simbolo(boolean ocultarMonstruos) {
        for (Entidad entidad : this.entidadesParaDibujar()) {
            if (!(ocultarMonstruos && entidad instanceof Monstruo)) {
                return entidad.simbolo();
            }
        }
        return this.terreno.simbolo();
    }

    public boolean contiene(Entidad entidad) {
        return this.entidades.contains(entidad);
    }
}
