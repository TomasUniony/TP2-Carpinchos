package ar.uba.fi.cb100.tps.tp2.ranking;

import ar.uba.fi.cb100.tps.tp2.estructuras.ArbolAVL;

import java.util.List;

public class Ranking {
    public static final int CANTIDAD_A_MOSTRAR = 10;
    private final ArbolAVL<EntradaDeRanking> entradas = new ArbolAVL<>();

    public void agregar(EntradaDeRanking entrada) {
        if (entrada == null) {
            throw new IllegalArgumentException("La entrada no puede ser nula.");
        }
        entradas.insertar(entrada);
    }

    public List<EntradaDeRanking> mejores(int cantidad) {
        List<EntradaDeRanking> enOrden = entradas.enOrden();
        return List.copyOf(enOrden.subList(0, Math.min(cantidad, enOrden.size())));//devuelve los mejores dentro del rango de cantidad
    }

    public List<EntradaDeRanking> todas() {
        return List.copyOf(entradas.enOrden());//devuelve las entradas de ranking en orden, de mayor a menor
    }
}
