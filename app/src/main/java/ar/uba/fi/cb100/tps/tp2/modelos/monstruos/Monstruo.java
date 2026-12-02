package ar.uba.fi.cb100.tps.tp2.modelos.monstruos;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;
import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Entidad;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;

/**
 * Representa un monstruo de la mazmorra
 * 
 */
public abstract class Monstruo implements Entidad {

    private final Posicion posicionInicial;
    private Posicion posicionActual;
    private EstadoMonstruo estado;
    private static final int DANIO_ATAQUE = 30;
    public static final char SIMBOLO = 'M';
    public static final int PRIORIDAD_DE_DIBUJADO = 1;
    private static final String NOMBRE_POR_DEFECTO = "Monstruo";
    private final String nombre;
    private String mensaje;

    /**
     * Crea un monstruo activo en su posición inicial
     * 
     * @param posicionInicial posición donde aparece el monstruo
     * @throws IllegalArgumentException si la posición inicial es nula
     */
    protected Monstruo(Posicion posicionInicial) {
        if (posicionInicial == null) {
            throw new IllegalArgumentException("Posición inicial nula");
        }
        this.posicionInicial = posicionInicial;
        this.posicionActual = posicionInicial;
        this.estado = EstadoMonstruo.ACTIVO;
        this.nombre = NOMBRE_POR_DEFECTO;
    }

    /**
     * Deja al monstruo en la posicion y el estado de una partida guardada.
     * @throws IllegalArgumentException si la posicion o el estado son nulos
     */
    public void restaurar(Posicion actual, EstadoMonstruo estado) {
        if (actual == null || estado == null) {
            throw new IllegalArgumentException("Posicion o estado nulo");
        }
        this.posicionActual = actual;
        this.estado = estado;
    }

    /**
     * Devuelve la posición actual del monstruo
     * 
     * @return posición actual del monstruo
     */
    public Posicion getPosicionActual() {
        return posicionActual;
    }

    /**
     * Devuelve la posición inicial del monstruo
     * 
     * @return posición inicial del monstruo
     */
    public Posicion getPosicionInicial() {
        return posicionInicial;
    }

    /**
     * Mueve al monstruo si está activo
     * 
     * @param plano en el que se encuentra el monstruo
     * @param heroe posición actual de héroe
     */
    public void mover(Plano plano, Posicion heroe) {
        if (plano == null || heroe == null) {
            throw new IllegalArgumentException("Plano o héroe nulo");
        }

        if (estado == EstadoMonstruo.ACTIVO) {
            Posicion destino = decidirMovimiento(plano, heroe);
            if (destino == null) {
                throw new IllegalStateException("Destino nulo");
            }
            this.posicionActual = destino;

        }

    }

    /**
     * Determina el destino según el tipo de monstruo
     * 
     * @param plano plano en el que se encuentra el monstruo
     * @param heroe posición actual de héroe
     * @return posición de destino del monstruo
     */
    protected abstract Posicion decidirMovimiento(Plano plano, Posicion heroe);

    /**
     * Ejecuta el efecto propio del monstruo en el héroe
     * 
     * @param heroe  héroe alcanzado por el monstruo
     * @param agenda agenda de eventos de la partida
     */
    protected abstract void alAlcanzarAlHeroe(Heroe heroe, Agenda agenda);

    /**
     * Cambia el estado del monstruo a dormido
     */
    public void dormir() {
        this.estado = EstadoMonstruo.DORMIDO;
    }

    /**
     * Cambia el estado del monstruo a Activo
     */
    public void despertar() {
        this.estado = EstadoMonstruo.ACTIVO;
    }

    /**
     * Devuelve el estado actual del monstruo
     * 
     * @return estado actual del monstruo
     */
    public EstadoMonstruo getEstado() {
        return estado;
    }

    /**
     * Quita 30 puntos de energía al héroe y regresa
     * al monstruo a su posición inicial.
     *
     * @param heroe héroe que recibe el ataque
     */
    protected void atacarYVolver(Heroe heroe) {
        heroe.quitarEnergia(DANIO_ATAQUE);
        volverAPosicionInicial();
    }

    /**
     * Regresa al monstruo a su posición inicial.
     */
    protected void volverAPosicionInicial() {
        this.posicionActual = this.posicionInicial;
    }

    /**
     * Devuelve el caracter que representa al monstruo
     */
    @Override
    public char simbolo() {
        return SIMBOLO;
    }

    /**
     * Ataca al héroe si el monstruo está activo
     */
    @Override
    public boolean interaccion(Heroe heroe, Agenda agenda) {
        this.mensaje = null; //evita que un monstruo dormido repita el mensaje de su ataque anterior
        if (estado == EstadoMonstruo.ACTIVO) {
            alAlcanzarAlHeroe(heroe, agenda);
            this.mensaje = descripcionDelAtaque();
        }

        return false;
    }

    /**
     * Describe lo que pasó al alcanzar al héroe. Por defecto, el ataque básico.
     * Los tipos con otro efecto la redefinen.
     *
     * @return descripción para mostrarle al jugador
     */
    protected String descripcionDelAtaque() {
        return getNombre() + " te alcanzó: -" + DANIO_ATAQUE + " de energía. Volvió a su posición inicial.";
    }

    /**
     * @return qué pasó en la última interacción, o null si el monstruo estaba dormido
     */
    @Override
    public String mensajeDeInteraccion() {
        return this.mensaje;
    }


    /**
     * Devuelve la prioridad del monstruo al mostrar el plano
     */
    @Override
    public int prioridadDeDibujado() {
        return PRIORIDAD_DE_DIBUJADO;
    }
    
    /**Devuelve el nombre del monstruo*/
    @Override
    public String getNombre() {
        return this.nombre;
    }
}
