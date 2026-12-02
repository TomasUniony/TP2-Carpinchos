package ar.uba.fi.cb100.tps.tp2.modelos.mundo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import ar.uba.fi.cb100.tps.tp2.ValidadorDePlano;
import ar.uba.fi.cb100.tps.tp2.estructuras.Conexion;
import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.CatalogoDeMonstruos;
import org.jgrapht.Graph;
import org.jgrapht.alg.connectivity.ConnectivityInspector;
import org.jgrapht.graph.SimpleWeightedGraph;

import ar.uba.fi.cb100.tps.tp2.configuracion.Configuracion;
import ar.uba.fi.cb100.tps.tp2.configuracion.Dificultad;
import ar.uba.fi.cb100.tps.tp2.generador.GeneradorDeLaberinto;
import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;
import ar.uba.fi.cb100.tps.tp2.modelos.cofres.CatalogoDeCofres;
import ar.uba.fi.cb100.tps.tp2.persistencia.GestorJson;

public class Mazmorra {
    private final List<Plano> planos;
    private final Graph<Plano, Conexion> grafoMazmorra;
    private final List<Conexion> conexiones; //facilita buscar que conexion corresponde a una determinada posicion
    private final Plano planoSalida;
    private final Posicion posSalida;
    private final CatalogoDeCofres catalogoDeCofres;
    private final CatalogoDeMonstruos catalogoDeMonstruos;
    private Random azar;


    public Mazmorra(GeneradorDeLaberinto generador, Configuracion configuracion) {
        this.catalogoDeCofres = new CatalogoDeCofres();
        this.catalogoDeMonstruos = new CatalogoDeMonstruos();

        this.planos = generarPlanos(generador, configuracion); //genera los planos

        this.grafoMazmorra = new SimpleWeightedGraph<>(Conexion.class);  //grafo con peso y sin direcciones.
        for (Plano p : planos) {
            this.grafoMazmorra.addVertex(p); //añade los planos como vertices
        }

        this.conexiones = new ArrayList<>();
        construirConexiones(configuracion.dificultad());

        Plano planoSalidaAux = null;
        Posicion posSalidaAux = null;
        for (Plano p : planos) {
            if (p.tieneSalida()) {  //busca el plano con salida y su posicion
                planoSalidaAux = p;
                posSalidaAux = p.posicionSalida();
                break;
            }
        }

        if (planoSalidaAux == null) {
            throw new IllegalStateException("La mazmorra debe contener al menos un plano con casilla de salida.");
        }

        this.planoSalida = planoSalidaAux;
        this.posSalida = posSalidaAux;

        validarAlcanzabilidadGlobal();
    }

    /**
     * Arma la mazmorra con planos y conexiones que ya existen (por ejemplo, al cargar una partida).
     * @throws IllegalArgumentException si no hay planos o las conexiones son nulas
     * @throws IllegalStateException si ningun plano tiene salida o la salida no es alcanzable
     */
    public Mazmorra(List<Plano> planos, List<Conexion> conexiones) {
        if (planos == null || planos.isEmpty() || conexiones == null) {
            throw new IllegalArgumentException("La mazmorra necesita planos y conexiones.");
        }
        this.catalogoDeCofres = new CatalogoDeCofres();
        this.catalogoDeMonstruos = new CatalogoDeMonstruos();
        this.azar = new Random();
        this.planos = new ArrayList<>(planos);
        this.conexiones = new ArrayList<>(conexiones);
        this.grafoMazmorra = new SimpleWeightedGraph<>(Conexion.class);
        for (Plano plano : this.planos) {
            this.grafoMazmorra.addVertex(plano);
        }
        for (Conexion conexion : this.conexiones) {
            this.grafoMazmorra.addEdge(conexion.planoA(), conexion.planoB(), conexion);
        }
        this.planoSalida = buscarPlanoConSalida();
        this.posSalida = this.planoSalida.posicionSalida();
        validarAlcanzabilidadGlobal();
    }

    private Plano buscarPlanoConSalida() {
        for (Plano plano : this.planos) {
            if (plano.tieneSalida()) {
                return plano;
            }
        }
        throw new IllegalStateException("La mazmorra debe contener al menos un plano con casilla de salida.");
    }

    public List<Plano> planos() {
        return List.copyOf(this.planos);
    }

    public List<Conexion> conexiones() {
        return List.copyOf(this.conexiones);
    }

    //genera los planos con el generador, en nuestro caso el GeneradorCarpincho
    private List<Plano> generarPlanos(GeneradorDeLaberinto generador, Configuracion configuracion) {

        int cantidadPlanos = configuracion.dificultad().cantPlanos();
        if (cantidadPlanos <= 0) {
            throw new IllegalArgumentException("La cantidad de planos debe ser un entero positivo.");
        }

        List<Plano> planos = new ArrayList<>();

        //orquestador de semillas, se encarga de crear las semillas aleatorias y reproducir las partidas (si se inroduce una semilla)

        if (configuracion.semilla() != null) {
            this.azar = new Random(configuracion.semilla());
        } else {
            this.azar = new Random();
        }

        int totalCofres = configuracion.dificultad().cantCofres(); //Repartir cofres y monstruos totales
        int totalMonstruos = configuracion.dificultad().cantMonstruos(); // entre la cantidad de planos
        int indicePlanoSalida = elegirPlanoSalida(configuracion.dificultad(), cantidadPlanos);

        for (int i = 0; i < cantidadPlanos; i++) {
            long semillaEstePlano = azar.nextLong(); //esto es lo que hace posible reproducir las partidas
            boolean conSalida = (i == indicePlanoSalida);

            int cofresEstePlano = repartir(totalCofres, cantidadPlanos, i);
            int monstruosEstePlano = repartir(totalMonstruos, cantidadPlanos, i);

                    //arma el json de entrada especifico para este plano
            String entradaPlano = GestorJson.armarJsonEntradaPlano(configuracion.dificultad(), semillaEstePlano, conSalida, cofresEstePlano, monstruosEstePlano);

            String stringPlanoSalida = generador.generar(entradaPlano); //genera el plano
            ValidadorDePlano.validar(stringPlanoSalida);

            GestorJson.guardarJson(stringPlanoSalida, i + 1); //guarda el plano

            String[] arregloPlano = GestorJson.extraerPlano(stringPlanoSalida); //parsea la respuesta
            planos.add(new Plano(arregloPlano,
                    () -> this.catalogoDeCofres.crearAlAzar(this.azar),
                    pos -> this.catalogoDeMonstruos.crearAlAzar(this.azar, pos)));
        }

        return planos;
    }

    private int elegirPlanoSalida(Dificultad dificultad, int cantidadPlanos) { //en caso de que haya mas de 1 tablero
        if (dificultad.cantTableros() > 1) {                                   //pone la salida enun plano random
            return this.azar.nextInt(cantidadPlanos);
        }
        return cantidadPlanos - 1;
    }

    private static int repartir(int total, int cantidadPlanos, int indicePlano) {
        int cantidad = total / cantidadPlanos;
        if (indicePlano < total % cantidadPlanos) {
            cantidad++;
        }
        return cantidad;
    }


    //se encarga de crear las conexiones entre planos
    private void construirConexiones(Dificultad dificultad) {
        int tableros = dificultad.cantTableros();
        int pisos = dificultad.pisosPorTablero();

        int pisoMedio = pisos / 2;
        int totalPlanos = this.planos.size();

        for (int i = 0; i < totalPlanos; i++) { //recorre todos los planos
            int t = i / pisos; //indice del tablero actual
            int p = i % pisos; //indice del piso actual

            if (p < pisos - 1) { //conecta con el piso superior del mismo tablero y creaa ESCALERAS
                crearConexion(this.planos.get(i), this.planos.get(i + 1), Terreno.ESCALERA);
            }

            if (tableros > 1 && p == pisoMedio) { //si es un piso medio, y hay mas de 1 tablero, crea el PASILLO
                int tableroSiguiente = (t + 1) % tableros;
                int planoDestino = (tableroSiguiente * pisos) + pisoMedio;

                if (tableroSiguiente != 0) {  //para evitar que el primero y el ultimo se conecten.
                    crearConexion(this.planos.get(i), this.planos.get(planoDestino), Terreno.PASILLO);
                }
            }
        }
    }

    private void crearConexion(Plano planoA, Plano planoB, Terreno tipo) {
        Posicion posicionA;
        Posicion posicionB;

        if (tipo == Terreno.ESCALERA) {
            List<Posicion> candidatos = planoA.buscarCeldaLibreCoincidente(planoB);
            posicionA = posicionB = elegirCandidatoAlAzar(candidatos); //misma posicion para ambos
        } else if (tipo == Terreno.PASILLO) {

            List<Posicion> candidatosA = planoA.obtenerCandidatosBordeDerecho(); //se buscan todas las posibilidades de pasillos, para elegir uno al azar
            List<Posicion> candidatosB = planoB.obtenerCandidatosBordeIzquierdo();

            posicionA = elegirCandidatoAlAzar(candidatosA);
            posicionB = elegirCandidatoAlAzar(candidatosB);
        } else {
            throw new IllegalArgumentException("Tipo de conexión no válido: " + tipo);
        }

        planoA.cambiarTerreno(posicionA, tipo);
        planoB.cambiarTerreno(posicionB, tipo);

        Conexion conexion = new Conexion(planoA, posicionA, planoB, posicionB, tipo);
        this.conexiones.add(conexion);
        this.grafoMazmorra.addEdge(planoA, planoB, conexion);
    }

    private Posicion elegirCandidatoAlAzar(List<Posicion> candidatos) { //elige un indice al azar
        if (candidatos == null || candidatos.isEmpty()) {
            throw new IllegalStateException("No hay posiciones candidatas para realizar la conexión.");
        }
        //nextInt(size) abarca todos los indices validos usando la semilla global, para poder reproducir la partida
        return candidatos.get(this.azar.nextInt(candidatos.size()));

    }

    //Verifica mediante el grafo del mundo que exista al menos una ruta transitable
    // (pasillos y escaleras) desde el plano inicial hasta el plano que contiene la salida.
    private void validarAlcanzabilidadGlobal() {
        Plano planoInicial = this.planos.getFirst(); // lo mismo que get(0)
        ConnectivityInspector<Plano, Conexion> inspector = new ConnectivityInspector<>(this.grafoMazmorra);

        if (!inspector.pathExists(planoInicial, this.planoSalida)) {
            throw new IllegalStateException("La mazmorra generada no posee un camino válido desde el plano inicial hasta la salida.");
        }
    }

    public Plano planoInicial() {
        return planos.getFirst();
    }

    public Conexion buscarConexion(Plano plano, Posicion posicion) {
        for (Conexion c : this.conexiones) {
            if (c.conectaEn(plano, posicion)) {
                return c;
            }
        }
        return null;
    }

    public Plano obtenerPlanoDestino(Plano planoActual, Posicion posicionActual) {
        for (Conexion conexion : this.conexiones) {
            if (conexion.conectaEn(planoActual, posicionActual)) {
                return conexion.obtenerPlanoDestinoDesde(planoActual);
            }
        }
        return null;
    }

    public Posicion obtenerPosicionDestino(Plano planoActual, Posicion posicionActual) {
        for (Conexion conexion : this.conexiones) {
            if (conexion.conectaEn(planoActual, posicionActual)) {
                return conexion.obtenerPosicionDestinoDesde(planoActual);
            }
        }
        return null;
    }


}

