package ar.uba.fi.cb100.tps.tp2.modelos.mundo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;
import ar.uba.fi.cb100.tps.tp2.modelos.cofres.Cofre;

public class Plano {
    private final Celda[][] grilla;
    private boolean salida;
    private Posicion posicionSalida;
    private Posicion posicionEntrada;

    public Plano(String[] plano, Supplier<Cofre> fabricaDeCofres) {
        if (plano == null || plano.length == 0 || plano[0] == null || plano[0].isBlank()) {
            throw new IllegalArgumentException("El plano no puede estar vacío.");
        }

        this.grilla = new Celda[plano.length][plano[0].length()];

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
                    case Cofre.SIMBOLO-> celda.cargarContenido(fabricaDeCofres.get());
                    
                    // case Monstruo.SIMBOLO -> celda.cargarContenido(fabricaDeMonstruos.get())
                    //IMPORTANTE: cuando pongan Montruos, quita 'M' del anteultimo case
                    case 'E' -> {
                        this.posicionEntrada = new Posicion(i, j);
                        celda = new Celda(Terreno.PISO);
                    }

                    case 'S' ->{
                        this.posicionSalida = new Posicion(i, j);
                        this.salida = true;
                    }

                    //IMPORTANTE: Cuando se pongan los montruos quitar 'M' de este case
                    case '#', '.', '~', '^', 'M' -> { }  // terreno comun, no hay nada que hacer

                    default->{                      //simbolo desconocido significa error
                        throw new IllegalArgumentException(
                            "Simbolo invalido '" + c + "' en fila " + i + ", columna " + j);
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

        Posicion posicionFallback = null;
        Plano planoAAbrir = null; // Guarda la referencia del plano donde habrá que romper la pared

        List<Posicion> posiciones = new ArrayList<>();

       for (int f = 1; f < filas - 1; f++) {
            for (int c = 1; c < columnas - 1; c++) {
                Posicion posicion = new Posicion(f, c);

                boolean libreAqui = this.puedeAlojarConexion(posicion);
                boolean libreAlla = otroPlano.puedeAlojarConexion(posicion);

                if (libreAqui && libreAlla) {
                    posiciones.add(posicion);
                }

                if (libreAqui && otroPlano.esParedVacia(posicion)) {
                    posicionFallback = posicion;
                    planoAAbrir = otroPlano;
                } else if (libreAlla && this.esParedVacia(posicion)) {
                    posicionFallback = posicion;
                    planoAAbrir = this;
                }
            }
        }

        if (!posiciones.isEmpty()) {
            return posiciones;
        } else if (posicionFallback != null) { //si se encontro una celda libre, se rompe pared del plano a abrir y se devuelve la posicion
            planoAAbrir.cambiarTerreno(posicionFallback, Terreno.PISO); //la lista tiene una sola posicion.
            posiciones.add(posicionFallback);

            return posiciones;
        }

        throw new IllegalStateException("No fue posible encontrar ni abrir una celda coincidente entre los dos planos.");
    }

    public void cambiarTerreno(Posicion posicion, Terreno terreno) {
        this.grilla[posicion.fila()][posicion.columna()].cambiarTerreno(terreno);
    }

    /**
     * Obtiene las posiciones candidatas para colocar un pasillo en el borde izquierdo del plano.
     * @return una lista de posiciones candidatas en el borde izquierdo del plano
     */
    public List<Posicion> obtenerCandidatoBordeIzquierdo() {
        List<Posicion> candidatas = new ArrayList<>(); //se utiliza una lista para elegir una al azar y que no sea siempre la superior izquierda/derecha
        int filas = cantidadFilas();

        for (int f = 1; f < filas - 1; f++) {
            cargarCandidataBorde(new Posicion(f, 0), new Posicion(f, 1), candidatas);
        }

        return candidatas;
    }

    /**
     * Obtiene las posiciones candidatas para colocar un pasillo en el borde derecho del plano.
     * @return una lista de posiciones candidatas en el borde derecho del plano
     */
    public List<Posicion> obtenerCandidatoBordeDerecho() {
        List<Posicion> candidatas = new ArrayList<>();
        int filas = cantidadFilas();
        int colDerecha = cantidadColumna() - 1;

        for (int f = 1; f < filas - 1; f++) {
            cargarCandidataBorde(new Posicion(f, colDerecha), new Posicion(f, colDerecha - 1), candidatas);
        }

        if (candidatas.isEmpty()) {
            for (int f = 1; f < filas - 1; f++) {
                Posicion posBorde = new Posicion(f, colDerecha);
                Posicion posInterior = new Posicion(f, colDerecha - 1);
                if (terreno(posBorde) != Terreno.PASILLO && terreno(posBorde) != Terreno.ESCALERA
                        && esParedVacia(posInterior)) {
                    cambiarTerreno(posInterior, Terreno.PISO);
                    candidatas.add(posBorde);
                }
            }
        }

        return candidatas;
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
    private void cargarCandidataBorde(Posicion posicionBorde, Posicion posicionInterior, List<Posicion> candidatas) {
        Celda interior = celda(posicionInterior);
        Terreno terrenoBorde = terreno(posicionBorde);

        boolean bordeDisponible = terrenoBorde != Terreno.PASILLO && terrenoBorde != Terreno.ESCALERA;
        boolean interiorLibre = interior.terreno().esTransitable() && interior.estaVacia();

        if (bordeDisponible && interiorLibre) {
            candidatas.add(posicionBorde);
        }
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

}
