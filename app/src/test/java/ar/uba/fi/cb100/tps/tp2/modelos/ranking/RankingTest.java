package ar.uba.fi.cb100.tps.tp2.modelos.ranking;

import ar.uba.fi.cb100.tps.tp2.configuracion.Dificultad;
import ar.uba.fi.cb100.tps.tp2.ranking.EntradaDeRanking;
import ar.uba.fi.cb100.tps.tp2.ranking.Ranking;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RankingTest {

    private static final LocalDate HOY = LocalDate.of(2026, 11, 30);
    public static final int CANTIDAD_A_MOSTRAR = 10;

    private static EntradaDeRanking entrada(String nombre, int puntaje) {
        return new EntradaDeRanking(nombre, puntaje, Dificultad.MEDIO, HOY);
    }

    private static List<Integer> puntajes(List<EntradaDeRanking> entradas) {
        List<Integer> puntajes = new ArrayList<>();
        for (EntradaDeRanking entrada : entradas) {
            puntajes.add(entrada.puntaje());
        }
        return puntajes;
    }

    private static Ranking rankingConPuntajesDel10Al150() {
        Ranking ranking = new Ranking();
        for (int i = 1; i <= 15; i++) {
            ranking.agregar(entrada("jugador" + i, i * 10));
        }
        return ranking;
    }

    @Test
    @DisplayName("Un ranking nuevo esta vacio")
    void rankingNuevoEstaVacio() {
        Ranking ranking = new Ranking();
        assertTrue(ranking.todas().isEmpty());
        assertTrue(ranking.mejores(10).isEmpty());
    }

    @Test
    @DisplayName("Devuelve las entradas de mayor a menor puntaje")
    void ordenaDeMayorAMenor() {
        Ranking ranking = new Ranking();
        ranking.agregar(entrada("ana", 300));
        ranking.agregar(entrada("beto", 900));
        ranking.agregar(entrada("carla", 100));

        assertEquals(List.of(900, 300, 100), puntajes(ranking.todas()));
    }

    @Test
    @DisplayName("mejores(10) con 15 entradas devuelve solo las 10 mejores")
    void mejoresCortaEnLaCantidadPedida() {
        List<EntradaDeRanking> mejores = rankingConPuntajesDel10Al150().mejores(10);

        assertEquals(10, mejores.size());
        assertEquals(150, mejores.getFirst().puntaje());
        assertEquals(60, mejores.getLast().puntaje());
    }

    @Test
    @DisplayName("mejores(10) con menos de 10 entradas devuelve todas")
    void mejoresConMenosEntradasQueLaCantidad() {
        Ranking ranking = new Ranking();
        ranking.agregar(entrada("ana", 300));
        ranking.agregar(entrada("beto", 200));

        assertEquals(2, ranking.mejores(10).size());
    }

    @Test
    @DisplayName("Dos jugadores con el mismo puntaje permanecen")
    void losEmpatesNoSePierden() {
        Ranking ranking = new Ranking();
        ranking.agregar(entrada("ana", 500));
        ranking.agregar(entrada("beto", 500));

        assertEquals(2, ranking.todas().size());
    }

    @Test
    @DisplayName("La misma entrada exacta agregada dos veces cuenta una sola vez")
    void entradaIdenticaCuentaUnaVez() { //el AVL no guarda duplicados (compareTo == 0)
        Ranking ranking = new Ranking();
        ranking.agregar(entrada("ana", 500));
        ranking.agregar(entrada("ana", 500));

        assertEquals(1, ranking.todas().size());
    }

    @Test
    @DisplayName("Rechaza una entrada nula")
    void rechazaEntradaNula() {
        assertThrows(IllegalArgumentException.class, () -> new Ranking().agregar(null));
    }

    @Test
    @DisplayName("Rechaza una cantidad negativa en mejores")
    void rechazaCantidadNegativa() {
        assertThrows(IllegalArgumentException.class, () -> rankingConPuntajesDel10Al150().mejores(-1));
    }

}