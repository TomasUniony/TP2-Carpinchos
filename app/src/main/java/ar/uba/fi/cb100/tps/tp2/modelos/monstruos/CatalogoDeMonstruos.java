package ar.uba.fi.cb100.tps.tp2.modelos.monstruos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.BiFunction;

import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;


/**
 * Catalogo de tipos de monstruos: tabla hash nombre -> tipoDeMonstruo.
 * Permite crear un monstruo por id o sortear uno al azar.
 */
public class CatalogoDeMonstruos {

    private final Map<String, BiFunction<Posicion, Random, Monstruo>> catalogo = new HashMap<>();

    //Catalogo con todos los tipos de monstruos del juego.
    public CatalogoDeMonstruos() {
        // (id, constructor)
        this.catalogo.put("ERRANTE", (pos, azar) -> new Errante(pos, azar));
        this.catalogo.put("CAZADOR", (pos, azar) -> new Cazador(pos));
        this.catalogo.put("LADRON", (pos, azar) -> new Ladron(pos, azar));
        this.catalogo.put("DUENDE_DE_BOTIN", (pos, azar) -> new DuendeDeBotin(pos, azar));
        this.catalogo.put("VELOZ", (pos,azar) -> new Veloz (pos, azar));
    }

    /**
     * Crea un monstruo del tipo indicado en la posición indicada.
     * @param id  del tipo de monstruo
     * @param posicion  donde se crea el monstruo
     * @return un monstruo del tipo indicado en la posición indicada
     * @throws IllegalArgumentException si el id no corresponde a un tipo de monstruo conocido
     */
    public Monstruo crear(String id, Posicion posicion, Random azar) {
        BiFunction<Posicion, Random, Monstruo> tipoDeMonstruo = this.catalogo.get(id);
        if (tipoDeMonstruo == null) {
            throw new IllegalArgumentException("Tipo de monstruo desconocido: " + id);
        }

        if (azar == null) {
            throw new IllegalArgumentException("Azar nulo");
        }
        
        return tipoDeMonstruo.apply(posicion, azar);
   
    }

    public Monstruo crearAlAzar(Random azar, Posicion posicion) {
        if (azar == null) {
            throw new IllegalArgumentException("Azar nulo");

        }
        List<String> ids = new ArrayList<>(this.catalogo.keySet());
        Collections.sort(ids);
        return this.crear(ids.get(azar.nextInt(ids.size())), posicion, azar);
    }

    /**
     * Crea el monstruo cuyo nombre es el indicado (por ejemplo, al cargar una partida).
     * @throws IllegalArgumentException si ningun monstruo del catalogo tiene ese nombre
     */
    public Monstruo crearPorNombre(String nombre, Posicion posicion, Random azar) {
        for (String id : this.catalogo.keySet()) {
            Monstruo monstruo = this.crear(id, posicion, azar);
            if (monstruo.getNombre().equals(nombre)) {
                return monstruo;
            }
        }
        throw new IllegalArgumentException("Monstruo desconocido: " + nombre);
    }
}