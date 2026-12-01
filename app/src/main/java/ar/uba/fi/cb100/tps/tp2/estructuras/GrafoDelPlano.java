package ar.uba.fi.cb100.tps.tp2.estructuras;

import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import org.jgrapht.Graph;
import org.jgrapht.GraphPath;
import org.jgrapht.alg.shortestpath.DijkstraShortestPath;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.jgrapht.graph.SimpleWeightedGraph;

import ar.uba.fi.cb100.tps.tp2.lectura.Direccion;
import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;

/**
 * Representa el plano como un grafo no dirigido con pesos
 * Cada posición transitable es un vértice y cada movimiento
 * entre posiciones vecinas es una arista con peso
 */
public class GrafoDelPlano {

    private final Graph<Posicion, DefaultWeightedEdge> grafo;

    /**
     * Construye el grafo con los vértices y las aristas
     * del plano
     * 
     * @param plano plano que se quiere representar
     * @throws IllegalArgumentException si el plano es nulo
     */
    public GrafoDelPlano(Plano plano) {
        if (plano == null) {
            throw new IllegalArgumentException("Plano nulo");
        }
        this.grafo = new SimpleWeightedGraph<>(DefaultWeightedEdge.class);
        agregarVertices(plano);
        agregarAristas(plano);
    }

    /**
     * Agrega las posiciones transitables del plano como vértices
     * 
     * @param plano plano que se quiere representar
     */
    private void agregarVertices(Plano plano) {
        for (int fila = 0; fila < plano.cantidadFilas(); fila++) {
            for (int columna = 0; columna < plano.cantidadColumna(); columna++) {
                Posicion posicion = new Posicion(fila, columna);
                if (plano.esTransitable(posicion)) {
                    grafo.addVertex(posicion);
                }
            }

        }
    }

    /**
     * Conecta los vértices vecinos hacia la derecha y hacia abajo,
     * para no agregar dos veces la misma arista
     * 
     * @param plano plano que se quiere representar
     */
    private void agregarAristas(Plano plano) {
        for (Posicion origen : grafo.vertexSet()) {
            conectarVecino(plano, origen, Direccion.DERECHA);
            conectarVecino(plano, origen, Direccion.ABAJO);
        }
    }

    /**
     * Conecta dos posiciones adyacentes del grafo y asigna como peso
     * el mayor de los valores de ambos terrenos
     * 
     * @param plano     plano que se quiere representar
     * @param origen    posición de origen
     * @param direccion dirección del movimiento
     */
    private void conectarVecino(Plano plano, Posicion origen, Direccion direccion) {
        Posicion destino = origen.desplazar(direccion);
        if (grafo.containsVertex(destino)) {
            DefaultWeightedEdge arista = grafo.addEdge(origen, destino);

            int pesoOrigen = plano.terreno(origen).costoEnergia();
            int pesoDestino = plano.terreno(destino).costoEnergia();
            grafo.setEdgeWeight(arista, Math.max(pesoOrigen, pesoDestino));
        }
    }

    /**
     * Devuelve la siguiente posición del camino mínimo
     * entre el origen y el destino mediante Dijkstra
     * Si no puede avanzar, devuelve la posición de origen
     * 
     * @param origen  posición de partida
     * @param destino posición que se quiere alcanzar
     * @return siguiente posición del camino mínimo o el origen
     * @throws IllegalArgumentException si alguna posición es nula
     */
    public Posicion siguientePosicion(Posicion origen, Posicion destino) {
        if (origen == null || destino == null) {
            throw new IllegalArgumentException("Origen o destino nulo");
        }

        if (!grafo.containsVertex(origen) || !grafo.containsVertex(destino) || origen.equals(destino)) {
            return origen;
        }

        GraphPath<Posicion, DefaultWeightedEdge> camino = DijkstraShortestPath.findPathBetween(grafo, origen, destino);
        if (camino == null) {
            return origen;
        }

        return camino.getVertexList().get(1);
    }

}
