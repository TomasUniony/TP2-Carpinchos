package ar.uba.fi.cb100.tps.tp2.persistencia;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

import ar.uba.fi.cb100.tps.tp2.modelos.cofres.CofreDeEfecto;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import ar.uba.fi.cb100.tps.tp2.estructuras.Conexion;
import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.lectura.Direccion;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;
import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;
import ar.uba.fi.cb100.tps.tp2.modelos.cofres.CatalogoDeCofres;
import ar.uba.fi.cb100.tps.tp2.modelos.cofres.Cofre;
import ar.uba.fi.cb100.tps.tp2.modelos.efectos.*;
import ar.uba.fi.cb100.tps.tp2.modelos.items.*;
import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.CatalogoDeMonstruos;
import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.DuendeDeBotin;
import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.Monstruo;
import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.Veloz;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Entidad;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Mazmorra;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Terreno;
import ar.uba.fi.cb100.tps.tp2.partida.Partida;
import ar.uba.fi.cb100.tps.tp2.persistencia.records.PartidaGuardada;
import ar.uba.fi.cb100.tps.tp2.persistencia.records.PartidaGuardada.CofreGuardado;
import ar.uba.fi.cb100.tps.tp2.persistencia.records.PartidaGuardada.ConexionGuardada;
import ar.uba.fi.cb100.tps.tp2.persistencia.records.PartidaGuardada.HeroeGuardado;
import ar.uba.fi.cb100.tps.tp2.persistencia.records.PartidaGuardada.MonstruoGuardado;
import ar.uba.fi.cb100.tps.tp2.persistencia.records.PartidaGuardada.PlanoGuardado;

public class GestorPartida {

    private static final Path RUTA_PARTIDA = Path.of("partidas", "partida.json");
    private static final int VERSION = 1;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final CatalogoDeCofres COFRES = new CatalogoDeCofres();
    private static final CatalogoDeMonstruos MONSTRUOS = new CatalogoDeMonstruos();

    //constructor privado para evitar que se instancie una clase utilitaria
    private GestorPartida() {
        throw new UnsupportedOperationException("Clase utilitaria de persistencia");
    }

    public static boolean existe() {
        return Files.exists(RUTA_PARTIDA);
    }

    public static void guardar(Partida partida) {
        guardar(partida, RUTA_PARTIDA);
    }

    public static void guardar(Partida partida, Path destino) { //se le pasa el path para facilitar el testeo
        if (partida == null || destino == null) {
            throw new IllegalArgumentException("La partida y la ruta no pueden ser nulas.");
        }
        if (partida.finalizada()) {
            throw new IllegalArgumentException("Una partida terminada no se puede guardar.");
        }
        escribirTexto(destino, GSON.toJson(PartidaARegistro(partida)));
    }

    public static Partida cargar() {
        return cargar(RUTA_PARTIDA);
    }

    public static Partida cargar(Path origen) {
        if (origen == null || !Files.exists(origen)) {
            throw new IllegalArgumentException("No hay una partida guardada en: " + origen);
        }
        return aPartida(leerRegistro(origen));
    }

    // ---------------------------- Partida -> records ----------------------------

    private static PartidaGuardada PartidaARegistro(Partida partida) {
        List<Plano> planos = partida.mazmorra().planos();
        List<PlanoGuardado> planosGuardados = new ArrayList<>();
        for (Plano plano : planos) {
            planosGuardados.add(PlanoARegistro(plano));
        }
        List<ConexionGuardada> conexiones = new ArrayList<>();
        for (Conexion conexion : partida.mazmorra().conexiones()) {
            conexiones.add(new ConexionGuardada(planos.indexOf(conexion.planoA()), conexion.posA(),
                    planos.indexOf(conexion.planoB()), conexion.posB(), conexion.tipo()));
        }
        return new PartidaGuardada(VERSION, partida.dificultad(), partida.pasos(),
                planos.indexOf(partida.planoActual()), aRegistro(partida.heroe()), planosGuardados, conexiones);
    }

    private static HeroeGuardado aRegistro(Heroe heroe) {
        Map<String, Integer> inventario = new TreeMap<>();
        for (Item item : heroe.getInventario().getItemsOrdenados()) {
            inventario.put(item.getId(), heroe.getInventario().cantidad(item));
        }
        Map<String, Long> efectos = new TreeMap<>();
        for (Map.Entry<Efecto, Long> efecto : heroe.efectos().comoMapa().entrySet()) {
            efectos.put(efecto.getKey().id(), efecto.getValue());
        }
        return new HeroeGuardado(heroe.energia(), heroe.getPuntos(), heroe.posicion(), inventario, efectos);
    }

    private static PlanoGuardado PlanoARegistro(Plano plano) {
        String[] filas = new String[plano.cantidadFilas()];
        List<CofreGuardado> cofres = new ArrayList<>();
        for (int f = 0; f < filas.length; f++) {
            StringBuilder fila = new StringBuilder();
            for (int c = 0; c < plano.cantidadColumna(); c++) {
                Posicion posicion = new Posicion(f, c);
                fila.append(posicion.equals(plano.posicionEntrada()) ? 'E' : plano.terreno(posicion).simbolo());

                if (!plano.celda(posicion).estaVacia()) {
                    agregarCofres(plano, posicion, cofres);
                }
            }
            filas[f] = fila.toString();
        }
        List<MonstruoGuardado> monstruos = new ArrayList<>();

        agregarMonstruos(plano, monstruos);

        return new PlanoGuardado(filas, cofres, monstruos);
    }

    private static void agregarCofres(Plano plano, Posicion posicion, List<CofreGuardado> cofres) {
        for (Entidad entidad : plano.celda(posicion).contenido()) {
            if (entidad.simbolo() == Cofre.SIMBOLO) {
                cofres.add(new CofreGuardado(posicion, entidad.getNombre()));
            }
        }
    }

    private static void agregarMonstruos(Plano plano, List<MonstruoGuardado> monstruos) {
        for (Monstruo monstruo : plano.monstruos()) {
            if (plano.celda(monstruo.getPosicionActual()).contiene(monstruo)) { //un duende atrapado ya no esta en el plano
                monstruos.add(aRegistro(monstruo));
            }
        }
    }

    private static MonstruoGuardado aRegistro(Monstruo monstruo) {
        Long despiertaEn = (monstruo instanceof Veloz veloz) ? veloz.despiertaEn() : null;
        Direccion direccion = (monstruo instanceof DuendeDeBotin duende) ? duende.direccionActual() : null;
        return new MonstruoGuardado(monstruo.getNombre(), monstruo.getPosicionInicial(), monstruo.getPosicionActual(),
                monstruo.getEstado(), despiertaEn, direccion);
    }

    private static Partida aPartida(PartidaGuardada guardada) {
        Agenda agenda = new Agenda();
        agenda.ejecutarHasta(guardada.pasos()); //la agenda esta vacia: solo queda parada en el paso guardado
        Random azar = new Random();             //para los monstruos que se mueven al azar
        List<Plano> planos = new ArrayList<>();
        for (PlanoGuardado plano : guardada.planos()) {
            planos.add(aPlano(plano, agenda, azar));
        }
        List<Conexion> conexiones = new ArrayList<>();
        for (ConexionGuardada conexion : guardada.conexiones()) {
            conexiones.add(aConexion(conexion, planos));
        }
        return new Partida(new Mazmorra(planos, conexiones), planos.get(guardada.planoActual()),
                aHeroe(guardada.heroe(), agenda), agenda, guardada.pasos(), guardada.dificultad());
    }

    private static Conexion aConexion(ConexionGuardada guardada, List<Plano> planos) {
        Plano planoA = planos.get(guardada.planoA());
        Plano planoB = planos.get(guardada.planoB());
        ponerTerreno(planoA, guardada.posA(), guardada.tipo());
        ponerTerreno(planoB, guardada.posB(), guardada.tipo());
        return new Conexion(planoA, guardada.posA(), planoB, guardada.posB(), guardada.tipo());
    }

    //Una escalera puede haber caido sobre la entrada de otro piso, que en las filas se guarda como E
    private static void ponerTerreno(Plano plano, Posicion posicion, Terreno tipo) {
        if (plano.terreno(posicion) != tipo) {
            plano.cambiarTerreno(posicion, tipo);
        }
    }

    private static Heroe aHeroe(HeroeGuardado guardado, Agenda agenda) {
        Heroe heroe = new Heroe(guardado.posicion(), guardado.energia());
        heroe.sumarPuntos(guardado.puntos());
        for (Map.Entry<String, Integer> item : guardado.inventario().entrySet()) {
            heroe.getInventario().agregar(crearItem(item.getKey()), item.getValue());
        }
        for (Map.Entry<String, Long> efecto : guardado.efectos().entrySet()) {
            int pasosQueFaltan = Math.toIntExact(efecto.getValue() - agenda.getPasoActual());
            heroe.efectos().activar(crearEfecto(efecto.getKey()), pasosQueFaltan, agenda);
        }
        return heroe;
    }

    private static Plano aPlano(PlanoGuardado guardado, Agenda agenda, Random azar) {
        //las filas guardadas son solo terreno: los cofres y monstruos se agregan despues
        Plano plano = new Plano(guardado.filas(),
                () -> { throw new IllegalArgumentException("El terreno guardado no lleva cofres."); },
                posicion -> { throw new IllegalArgumentException("El terreno guardado no lleva monstruos."); });
        for (CofreGuardado cofre : guardado.cofres()) {
            plano.celda(cofre.posicion()).agregar(COFRES.crearPorNombre(cofre.nombre()));
        }
        for (MonstruoGuardado monstruo : guardado.monstruos()) {
            plano.agregarMonstruo(aMonstruo(monstruo, agenda, azar));
        }
        return plano;
    }

    private static Monstruo aMonstruo(MonstruoGuardado guardado, Agenda agenda, Random azar) {
        Monstruo monstruo = MONSTRUOS.crearPorNombre(guardado.nombre(), guardado.inicial(), azar);
        monstruo.restaurar(guardado.actual(), guardado.estado());
        if (monstruo instanceof Veloz veloz && guardado.despiertaEn() != null) {
            veloz.programarDespertar(guardado.despiertaEn(), agenda);
        }
        if (monstruo instanceof DuendeDeBotin duende) {
            duende.restaurarDireccion(guardado.direccion());
        }
        return monstruo;
    }

    private static Item crearItem(String id) {
        for (Item item : List.of(new ZapatosDeAgua(), new ZapatosDeLava(), new Alas(),
                new PlumaDeFenix(), new PocionDeEnergia(), new CapaDeIntangibilidad())) {
            if (item.getId().equals(id)) {
                return item;
            }
        }
        throw new IllegalArgumentException("Item desconocido en la partida guardada: " + id);
    }

    private static Efecto crearEfecto(String id) {
        for (Efecto efecto : List.of(new AguaComoPiso(), new LavaComoPiso(), new AtravesarParedes(),
                new DormirMonstruos(), new EnemigosOcultos(), new Vuelo())) {
            if (efecto.id().equals(id)) {
                return efecto;
            }
        }
        throw new IllegalArgumentException("Efecto desconocido en la partida guardada: " + id);
    }

    private static PartidaGuardada leerRegistro(Path origen) {
        PartidaGuardada guardada;
        try {
            guardada = GSON.fromJson(leerTexto(origen), PartidaGuardada.class);
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("La partida guardada esta corrupta: " + origen.toAbsolutePath(), e);
        }
        //Gson deja en null o 0 los campos que faltan, por eso se valida
        if (guardada == null || guardada.version() != VERSION || guardada.dificultad() == null
                || guardada.heroe() == null || guardada.planos() == null || guardada.conexiones() == null
                || guardada.planoActual() < 0 || guardada.planoActual() >= guardada.planos().size()) {
            throw new IllegalArgumentException("La partida guardada esta incompleta: " + origen.toAbsolutePath());
        }
        return guardada;
    }

    private static String leerTexto(Path origen) {
        try {
            return Files.readString(origen, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer la partida en: " + origen.toAbsolutePath(), e);
        }
    }

    private static void escribirTexto(Path destino, String texto) {
        try {
            Path carpeta = destino.getParent();
            if (carpeta != null) {
                Files.createDirectories(carpeta); //createDirectories crea solo las carpetas que faltan
            }
            Files.writeString(destino, texto, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar la partida en: " + destino.toAbsolutePath(), e);
        }
    }
}