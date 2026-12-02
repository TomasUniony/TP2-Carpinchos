package ar.uba.fi.cb100.tps.tp2;

import ar.uba.fi.cb100.tps.tp2.configuracion.Configuracion;
import ar.uba.fi.cb100.tps.tp2.configuracion.Dificultad;
import ar.uba.fi.cb100.tps.tp2.lectura.Comando;
import ar.uba.fi.cb100.tps.tp2.lectura.EntradaDeJuego;
import ar.uba.fi.cb100.tps.tp2.persistencia.GestorJson;
import ar.uba.fi.cb100.tps.tp2.ranking.Ranking;
import ar.uba.fi.cb100.tps.tp2.ventana.VistaDeJuego;


public class MenuDeInicio {

    public static Configuracion mostrarMenu(Configuracion configuracionInicial,
                                            Ranking ranking, EntradaDeJuego entrada, VistaDeJuego vista) {

        Configuracion configuracionFinal = configuracionInicial;

        while (true) {
            vista.imprimirMenuPrincipal(entrada);
            
            Comando comando = entrada.leerComando();

            switch (comando.accion()) {
                case ITEM1 -> {
                    vista.imprimirMensaje("\n¡Cargando la mazmorra...");
                    if (!configuracionFinal.equals(configuracionInicial)) {
                        GestorJson.modificarJson(configuracionFinal);
                    }
                    return configuracionFinal;
                }
                case ITEM2 -> configuracionFinal = new Configuracion(
                        menuDificultades(configuracionFinal, vista, entrada), configuracionFinal.semilla());
                case ITEM3 -> configuracionFinal = new Configuracion(
                        configuracionFinal.dificultad(), menuSemilla(configuracionFinal, vista, entrada));
                case ITEM4 -> mostrarRanking(ranking, vista, entrada);
                case SALIR -> {
                    vista.imprimirMensaje("\nSaliendo...");
                    return null;
                }
                default -> vista.imprimirMensaje("\nOpción inválida.");
            }
        }
    }

    private static Long menuSemilla(Configuracion configuracion, VistaDeJuego vista, EntradaDeJuego entrada) {
        vista.imprimirMenuSemilla(configuracion.semilla(), entrada);
        Comando comando = entrada.leerComando();

        switch (comando.accion()) {
            case ITEM1 -> {
                vista.imprimirPedidoDeSemilla();
                try {
                    return entrada.leerSemilla();
                } catch (NumberFormatException e) {
                    vista.imprimirMensaje("Semilla inválida.");
                    return configuracion.semilla();
                }
            }
            case ITEM2 -> {
                return configuracion.semilla();
            }
            case ITEM3 -> {
                return null;
            }
            case SALIR -> {
                return configuracion.semilla();
            }
            default -> {
                vista.imprimirMensaje("Opción inválida.");
                return configuracion.semilla();
            }
        }
    }

    private static Dificultad menuDificultades(Configuracion configuracion, VistaDeJuego vista, EntradaDeJuego entrada) {
        vista.imprimirMenuDificultades(configuracion.dificultad(), entrada);
        Comando comando = entrada.leerComando();

        switch (comando.accion()) {
            case ITEM1 -> {
                return Dificultad.FACIL;
            }
            case ITEM2 -> {
                return Dificultad.MEDIO;
            }
            case ITEM3 -> {
                return Dificultad.DIFICIL;
            }
            case SALIR -> {
                return configuracion.dificultad();
            }
            
            default -> vista.imprimirMensaje("Opción inválida.");
        }
        return configuracion.dificultad();
    }

    private static void mostrarRanking(Ranking ranking, VistaDeJuego vista, EntradaDeJuego entrada) {
        vista.imprimirRanking(ranking.mejores(Ranking.CANTIDAD_A_MOSTRAR));
        entrada.leerComando();
    }
}