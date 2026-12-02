package ar.uba.fi.cb100.tps.tp2.modelos.cofres;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;

/**
 * Cofre trampa: al abrirlo, el heroe pierde energia.
 * @param danio energia que pierde el heroe (mayor a 0)
 * @throws IllegalArgumentException si el danio no es positivo
 */
public class CofreTrampa extends Cofre {

    private final int danio;

    /**
     * @param danio energia que pierde el heroe (mayor a 0)
     * @throws IllegalArgumentException si el danio no es positivo
     */
    public CofreTrampa(int danio) {
        super();
        if (danio <= 0) {
            throw new IllegalArgumentException("Danio invalido: " + danio);
        }
        this.danio = danio;
    }

    @Override
    public boolean interaccion(Heroe heroe, Agenda agenda) {
        this.abrir(heroe, agenda);
        heroe.quitarEnergia(this.danio);
        return true;
    }

    @Override
    protected String descripcionDelContenido() {
        return "BOOOM... Recibiste " + this.danio + " de daño";
    }

    @Override
    public String getNombre() {
        return "Cofre trampa";
    }
}