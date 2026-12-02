package ar.uba.fi.cb100.tps.tp2.modelos.cofres;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;

import ar.uba.fi.cb100.tps.tp2.modelos.efectos.DormirMonstruos;
import ar.uba.fi.cb100.tps.tp2.modelos.efectos.EnemigosOcultos;
import ar.uba.fi.cb100.tps.tp2.modelos.items.Alas;
import ar.uba.fi.cb100.tps.tp2.modelos.items.CapaDeIntangibilidad;
import ar.uba.fi.cb100.tps.tp2.modelos.items.PlumaDeFenix;
import ar.uba.fi.cb100.tps.tp2.modelos.items.PocionDeEnergia;
import ar.uba.fi.cb100.tps.tp2.modelos.items.ZapatosDeAgua;
import ar.uba.fi.cb100.tps.tp2.modelos.items.ZapatosDeLava;

/**
 * Catalogo de tipos de cofre: tabla hash nombre -> tipoDeCofre.
 * Permite crear un cofre por nombre o sortear uno al azar.
 */
public class CatalogoDeCofres {
    /** Nombres de los cofres que activan un efecto temporal sobre el heroe. 
     *  Para Debugear principalmente
    */
    private static final List<String> NOMBRES_DE_EFECTO = List.of("ENEMIGOS_OCULTOS", "DORMIR_MONSTRUOS");
    private static final List<String> NOMBRES_DE_ITEMS = List.of("ZAPATOS_DE_AGUA", "ZAPATOS_DE_LAVA", "ALAS", "PLUMA_DE_FENIX", "POCION_DE_ENERGIA", "CAPA_DE_INTANGIBILIDAD");
    private static final List<String> NOMBRES_DE_TRAMPAS = List.of("TRAMPA");

    private final Map<String, Supplier<Cofre>> catalogo = new HashMap<>();

    //Catalogo con todos los tipos de cofre del juego.
    public CatalogoDeCofres() {
        // (id, constructor)
        this.catalogo.put("COFRE_DE_PUNTOS", CofreDePuntos::new);
        this.catalogo.put("ZAPATOS_DE_AGUA", () -> new CofreDeItem(new ZapatosDeAgua()));
        this.catalogo.put("ZAPATOS_DE_LAVA", () -> new CofreDeItem(new ZapatosDeLava()));
        this.catalogo.put("ALAS", () -> new CofreDeItem(new Alas()));
        this.catalogo.put("PLUMA_DE_FENIX", () -> new CofreDeItem(new PlumaDeFenix()));
        this.catalogo.put("POCION_DE_ENERGIA", () -> new CofreDeItem(new PocionDeEnergia()));
        this.catalogo.put("CAPA_DE_INTANGIBILIDAD", () -> new CofreDeItem(new CapaDeIntangibilidad()));
        this.catalogo.put("ENEMIGOS_OCULTOS", () -> new CofreDeEfecto(new EnemigosOcultos(), 20));
        this.catalogo.put("MONSTRUOS_DUERMEN", () -> new CofreDeEfecto(new DormirMonstruos(), 20));
        this.catalogo.put("TRAMPA", () -> new CofreTrampa(20));
    }

    /**
     * Crea un cofre nuevo del tipo indicado.
     *
     * @param nombre nombre del tipo (por ejemplo "TRAMPA")
     * @return un cofre nuevo
     * @throws IllegalArgumentException si el nombre no esta en el catalogo
     */
    public Cofre crear(String id) {
        //busco el tipo de cofre en el catalogo y devuelva la receta para crear uno nuevo. Si no existe, lanzo una excepcion.
        Supplier<Cofre> tipoDeCofre = this.catalogo.get(id);
        if (tipoDeCofre == null) {
            throw new IllegalArgumentException("Tipo de cofre desconocido: " + id);
        }
        //recién acá se crea el nuevo cofre, usando la receta obtenida del catalogo.
        return tipoDeCofre.get();
    }

    /**
     * Sortea un tipo al azar y crea un cofre nuevo de ese tipo.
     *
     * @param azar generador de numeros aleatorios (con semilla, para que sea reproducible)
     * @return un cofre nuevo de tipo sorteado
     */
    public Cofre crearAlAzar(Random azar) {
        //tomo las claves del catalogo, las ordeno y elijo una al azar. 
        //Esto asegura que con la misma semilla se obtenga siempre el mismo resultado.
        List<String> nombres = new ArrayList<>(this.catalogo.keySet());
        Collections.sort(nombres); // orden fijo: un HashMap no garantiza orden y la semilla dejaria de reproducir
        return this.crear(nombres.get(azar.nextInt(nombres.size())));
    }

    public Cofre crearCofreDeEfectoAlAzar(Random azar) {
        List<String> nombres = new ArrayList<>(NOMBRES_DE_EFECTO);
        Collections.sort(nombres); // orden fijo: un HashMap no garantiza orden y la semilla dejaria de reproducir
        return this.crear(nombres.get(azar.nextInt(nombres.size())));
    }

    public Cofre crearCofreDeItemAlAzar(Random azar) {
        List<String> nombres = new ArrayList<>(NOMBRES_DE_ITEMS);
        Collections.sort(nombres); // orden fijo: un HashMap no garantiza orden y la semilla dejaria de reproducir
        return this.crear(nombres.get(azar.nextInt(nombres.size())));
    }

    public Cofre crearCofreTrampaAlAzar(Random azar) {
        List<String> nombres = new ArrayList<>(NOMBRES_DE_TRAMPAS);
        Collections.sort(nombres); // orden fijo: un HashMap no garantiza orden y la semilla dejaria de reproducir
        return this.crear(nombres.get(azar.nextInt(nombres.size())));
    }

    /**
     * Crea el cofre cuyo nombre es el indicado (por ejemplo, al cargar una partida).
     * @throws IllegalArgumentException si ningun cofre del catalogo tiene ese nombre
     */
    public Cofre crearPorNombre(String nombre) {
        for (String id : this.catalogo.keySet()) {
            Cofre cofre = this.crear(id);
            if (cofre.getNombre().equals(nombre)) {
                return cofre;
            }
        }
        throw new IllegalArgumentException("Cofre desconocido: " + nombre);
    }
}