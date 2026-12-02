package ar.uba.fi.cb100.tps.tp2.modelos.mundo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;
import ar.uba.fi.cb100.tps.tp2.modelos.cofres.Cofre;
import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.Monstruo;

public class Plano {
    private final Celda[][] grilla;
    private boolean salida;
    private Posicion posicionSalida;
    private Posicion posicionEntrada;
    private List<Monstruo> monstruos;



    public Plano(String[] plano, Supplier<Cofre> fabricaDeCofres, Function<Posicion, Monstruo> fabricaDeMonstruos) {
        if (plano == null || plano.length == 0 || plano[0] == null || plano[0].isBlank()) {
            throw new IllegalArgumentException("El plano no puede estar vacío.");
        }

        this.grilla = new Celda[plano.length][plano[0].length()];
        this.monstruos = new ArrayList<>();

        //se recorre caractero a caracter para llenar todos los datos en un recorrido solo
        for (int i = 0; i < plano.length; i++) {

            if (plano[i] == null || plano[i].length() != plano[0].length()) {
                throw new IllegalArgumentException("La fila " + i + " es nula o no coincide en columnas.");
            }


            for (int j = 0; j < plano[0].length(); j++) {
                char c = plano[i].charAt(j);

                Terreno terreno = Terreno.desdeSimbolo(c);

                Celda celda = new Celda(terreno == null ? Terreno.PISO : terreno);

                switch(c){
                    case Cofre.SIMBOLO-> celda.agregar(fabricaDeCofres.get());
                    
                    case Monstruo.SIMBOLO -> {
                        Monstruo monstruo = fabricaDeMonstruos.apply(new Posicion(i, j));
                        celda.agregar(monstruo);
                        this.monstruos.add(monstruo);
                    }
                    
                    case 'E' -> {
                        this.posicionEntrada = new Posicion(i, j);
                        celda = new Celda(Terreno.PISO);
                    }

                    case 'S' ->{
                        this.posicionSalida = new Posicion(i, j);
                        this.salida = true;
                    }

                    case '#', '.', '~', '^'-> { }  // terreno comun, no hay nada que hacer

                    default-> {
                        if (terreno == null) {                      //simbolo desconocido significa error
                            throw new IllegalArgumentException(
                                    "Simbolo invalido '" + c + "' en fila " + i + ", columna " + j);
                        }
                    }
                }

                this.grilla[i][j] = celda;
            }
        }

        if (this.posicionEntrada == null) {
            throw new IllegalArgumentException("El plano debe contener una celda de entrada ('E').");
        }
    }

    public Celda celda(Posicion posicion) {
        return grilla[posicion.fila()][posicion.columna()];
    }

    public Terreno terreno(Posicion posicion) {
        return grilla[posicion.fila()][posicion.columna()].terreno();
    }

    public int cantidadFilas() {
        return this.grilla.length;
    }

    public int cantidadColumna() {
        return this.grilla[0].length; //todas las columnas tienen la misma longitud
    }

    public Posicion posicionEntrada() { return posicionEntrada; }

    public boolean tieneSalida() { return salida; }

    public Posicion posicionSalida() {
        if (posicionSalida == null) {
            throw new IllegalStateException("Este plano no contiene una casilla de salida ('S').");
        }
        return posicionSalida;
    }

    public boolean esTransitable(Posicion posicion) { //para facilitar la llamada a esTransitable de terreno
        return this.grilla[posicion.fila()][posicion.columna()].esTransitable();
    }

    //Tiene en cuenta la celda, no solo tiene en cuenta el terreno sino tambíen lo que hay encima
    private boolean puedeAlojarConexion(Posicion posicion) {
        Celda celda = this.celda(posicion);
        return celda.terreno().esLibreParaConexion()
                && celda.estaVacia()
                && !posicion.equals(this.posicionEntrada);
    }

    /**
     * Busca una celda libre coincidente entre este plano y otro plano dado. Una celda libre coincidente es aquella que es transitable y está vacía en ambos planos.
     * Si no se encuentra ninguna celda libre coincidente, se intentará abrir una pared en uno de los planos para crear una celda libre coincidente.
     * @param otroPlano el otro plano con el cual buscar la celda libre coincidente
     */
    public List<Posicion> buscarCeldaLibreCoincidente(Plano otroPlano) {
        int filas = cantidadFilas();
        int columnas = cantidadColumna();

        Posicion posicionFallback = null;// Guarda la referencia del plano donde habrá que romper la pared

        List<Posicion> posiciones = new ArrayList<>();

        for (int f = 1; f < filas - 1; f++) {
            for (int c = 1; c < columnas - 1; c++) {
                Posicion posicion = new Posicion(f, c);

                Celda celdaOrigen = celda(posicion);
                Celda celdaDestino = otroPlano.celda(posicion);

                boolean origenLibre = celdaOrigen.terreno().esLibreParaConexion();
                boolean destinoLibre = celdaDestino.terreno().esLibreParaConexion();

                if (origenLibre && destinoLibre && celdaDestino.estaVacia() && celdaOrigen.estaVacia()) {
                    posiciones.add(posicion);  //si en ambos planos la posicion esta libre, lo devuelve
                }

                if (posicionFallback == null && (origenLibre && celdaDestino.terreno() == Terreno.PARED ||
                        destinoLibre && celdaOrigen.terreno() == Terreno.PARED)) {
                    posicionFallback = posicion;
                }
            }
        }

        if (!posiciones.isEmpty()) {
            return posiciones;
        } else if (posicionFallback != null) { //si se encontro una celda libre, se rompe pared del plano a abrir y se devuelve la posicion
            if (terreno(posicionFallback) == Terreno.PARED) {
                cambiarTerreno(posicionFallback, Terreno.PISO);
            }
            if (otroPlano.terreno(posicionFallback) == Terreno.PARED) {
                otroPlano.cambiarTerreno(posicionFallback, Terreno.PISO);
            }
            return List.of(posicionFallback);
        }

        throw new IllegalStateException("No fue posible encontrar ni abrir una celda coincidente entre los dos planos.");
    }


        public void cambiarTerreno(Posicion posicion, Terreno terreno) {
            if (terreno(posicion) == Terreno.PASILLO || terreno(posicion) == Terreno.ESCALERA ||
                    terreno(posicion) == Terreno.SALIDA) {
                throw new IllegalArgumentException("No se puede cambiar el tipo de terreno solicitado: " + terreno(posicion).simbolo());
            }
            this.grilla[posicion.fila()][posicion.columna()].cambiarTerreno(terreno);
        }

    /**
     * Obtiene las posiciones candidatas para colocar un pasillo en el borde izquierdo del plano.
     * @return una lista de posiciones candidatas en el borde izquierdo del plano
     */
        public List<Posicion> obtenerCandidatosBordeIzquierdo() {
            return obtenerCandidatosBorde(0, 1);
        }

    /**
     * Obtiene las posiciones candidatas para colocar un pasillo en el borde derecho del plano.
     * @return una lista de posiciones candidatas en el borde derecho del plano
     */
        public List<Posicion> obtenerCandidatosBordeDerecho() {
            return obtenerCandidatosBorde(cantidadColumna() - 1, cantidadColumna() - 2);
        }

    /**
     * Indica si la celda en la posición dada es una pared vacía (sin contenido).
     * @param posicion la posición a verificar
     * @return true si la celda es una pared vacía, false en caso contrario
     */
    private boolean esParedVacia(Posicion posicion) {
        Celda celda = this.celda(posicion);
        return celda.terreno() == Terreno.PARED && celda.estaVacia();
    }

    /**
     * Carga una posición candidata al borde del plano.
     * @param posicionBorde posición del borde
     * @param posicionInterior posición interior
     * @param candidatas lista de posiciones candidatas
     */
    private List<Posicion> obtenerCandidatosBorde(int colBorde, int colInterior) { //busca los candidatos que son aptos para el borde en el que se encuentra
        List<Posicion> candidatas = new ArrayList<>();
        int filas = cantidadFilas();
        Posicion fallback = null;

        for (int f = 1; f < filas - 1; f++) {
            Posicion posBorde = new Posicion(f, colBorde);
            Posicion posInterior = new Posicion(f, colInterior);

            if (esAptaParaPasillo(posBorde, posInterior)) {
                candidatas.add(posBorde);
            } else if (fallback == null && terreno(posInterior) == Terreno.PARED) {
                fallback = posBorde;
            }
        }

        if (candidatas.isEmpty() && fallback != null) {
            Posicion posInterior = new Posicion(fallback.fila(), colInterior);
            cambiarTerreno(posInterior, Terreno.PISO);

            candidatas = List.of(fallback);
        }

        return candidatas;
    }
    
    /** Indica si la posicion cae dentro de la grilla.
     *  @param posicion posicion a verificar
     * @return true si la posicion esta dentro de la grilla, false si esta
     *  fuera de los limites del plano
     */
    public boolean contiene(Posicion posicion) {
        return posicion.fila() >= 0 && posicion.fila() < this.cantidadFilas()
            && posicion.columna() >= 0 && posicion.columna() < this.cantidadColumna();
    }

    /**
     * Indica si la posicion es un borde del plano (fila 0, fila maxima, columna 0 o columna maxima).
     * @param posicion posicion a verificar
     * @return true si la posicion es un borde del plano, false si no lo es
     */
    public boolean esBorde(Posicion posicion) {
        return posicion.fila() == 0 || posicion.fila() == this.cantidadFilas() - 1
            || posicion.columna() == 0 || posicion.columna() == this.cantidadColumna() - 1;
    }

    private boolean esAptaParaPasillo(Posicion posBorde, Posicion posInterior) { //Verifica que el borde sea pared y el interior transitable.
        return terreno(posBorde) == Terreno.PARED && terreno(posInterior).esTransitable();
    }

    public List<Monstruo> monstruos() {
        return List.copyOf(this.monstruos);
    }

    /**
     * Pasa una entidad de una celda a otra.
     * @param entidad entidad a mover
     * @param desde   celda donde está ahora
     * @param hasta   celda a la que va
     */
    public void reubicar(Entidad entidad, Posicion desde, Posicion hasta) {
        if (desde.equals(hasta)) {
            return;
        }
        celda(desde).quitar(entidad);
        celda(hasta).agregar(entidad);
    }

    /**
     * Si algún monstruo guardado en esa celda cambió de posición
     * (por ejemplo, volvió a la inicial después de atacar), lo pasa a su celda nueva.
     * @param posicion celda a revisar
     */
    public void actualizarCelda(Posicion posicion) {
        Celda celda = celda(posicion);
        for (Monstruo monstruo : this.monstruos) {
            if (celda.contiene(monstruo) && !monstruo.getPosicionActual().equals(posicion)) {
                reubicar(monstruo, posicion, monstruo.getPosicionActual());
            }
        }
    }

    /**
     * Agrega un monstruo que ya existe en su posicion actual (al cargar una partida).
     * @throws IllegalArgumentException si el monstruo es nulo
     */
    public void agregarMonstruo(Monstruo monstruo) {
        if (monstruo == null) {
            throw new IllegalArgumentException("El monstruo no puede ser nulo.");
        }
        this.monstruos.add(monstruo);
        celda(monstruo.getPosicionActual()).agregar(monstruo);
    }
}   
