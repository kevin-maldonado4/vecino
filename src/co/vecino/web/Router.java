package co.vecino.web;

import java.util.HashMap;
import java.util.Map;

/** Tabla de rutas: "MÉTODO /ruta" → manejador. */
public class Router {

    @FunctionalInterface
    public interface Manejador {
        Respuesta manejar(Solicitud s) throws Exception;
    }

    private final Map<String, Manejador> rutas = new HashMap<>();

    public void get(String ruta, Manejador m) {
        rutas.put("GET " + ruta, m);
    }

    public void post(String ruta, Manejador m) {
        rutas.put("POST " + ruta, m);
    }

    Manejador buscar(String metodo, String ruta) {
        String m = "HEAD".equals(metodo) ? "GET" : metodo;
        String limpia = ruta.length() > 1 && ruta.endsWith("/") ? ruta.substring(0, ruta.length() - 1) : ruta;
        return rutas.get(m + " " + limpia);
    }
}
