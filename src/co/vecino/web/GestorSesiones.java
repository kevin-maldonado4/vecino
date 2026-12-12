package co.vecino.web;

import co.vecino.servicio.Seguridad;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Sesiones en memoria identificadas por una cookie HttpOnly. */
public class GestorSesiones {
    static final String COOKIE = "VECINO_SESION";

    private final Map<String, Sesion> sesiones = new ConcurrentHashMap<>();

    public Sesion crear() {
        Sesion s = new Sesion(Seguridad.token());
        sesiones.put(s.id(), s);
        return s;
    }

    public Sesion buscar(String id) {
        return id == null ? null : sesiones.get(id);
    }

    public void eliminar(Sesion s) {
        if (s != null) {
            sesiones.remove(s.id());
        }
    }

    /** maxAge &lt; 0 = cookie de sesión (se borra al cerrar el navegador). */
    String cookie(Sesion s, int maxAge) {
        return COOKIE + "=" + s.id() + "; Path=/; HttpOnly; SameSite=Lax" + (maxAge >= 0 ? "; Max-Age=" + maxAge : "");
    }

    static String leerCookie(String encabezado) {
        if (encabezado == null) {
            return null;
        }
        for (String parte : encabezado.split(";")) {
            String p = parte.trim();
            if (p.startsWith(COOKIE + "=")) {
                return p.substring(COOKIE.length() + 1);
            }
        }
        return null;
    }
}
