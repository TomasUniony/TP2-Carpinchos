package ar.uba.fi.cb100.tps.tp2.modelos;

/**
 * Representa un monstruo de la mazmorra
 * 
 */
public abstract class Monstruo {

    private final Posicion posicionInicial;
    private Posicion posicionActual;
    private EstadoMonstruo estado;
    private static final int DANIO_ATAQUE = 30;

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
                throw new IllegalStateException("Destino");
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
     * @param heroe  heroe héroe alcanzado por el monstruo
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
     * Quita 30 puntos de energía al héroe y regresa al
     * monstruo a su posición inicial
     * 
     * @param heroe héroe que recibe el ataque
     */
    protected void atacarYVolver(Heroe heroe) {
        heroe.quitarEnergia(DANIO_ATAQUE);
        this.posicionActual = this.posicionInicial;
    }

}
