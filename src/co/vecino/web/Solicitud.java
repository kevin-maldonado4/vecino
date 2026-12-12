package co.vecino.web;

import co.vecino.modelo.Rol;
import co.vecino.modelo.Usuario;
import co.vecino.servicio.Texto;
import com.sun.net.httpserver.HttpExchange;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Datos de una petición: ruta, parámetros, sesión y usuario conectado. */
public class Solicitud {
    private final String metodo;
    private final String ruta;
    private final String rutaCompleta;
    private final Map<String, String> query;
    private final Map<String, String> form;
    private final String referer;
    private final GestorSesiones sesiones;
    private Sesion sesion;
    private Usuario usuario;
    private String cookie;

    Solicitud(HttpExchange ex, String cuerpo, GestorSesiones sesiones, Sesion sesion, boolean sesionNueva, Usuario usuario) {
        this.metodo = ex.getRequestMethod().toUpperCase();
        this.ruta = ex.getRequestURI().getPath();
        String rq = ex.getRequestURI().getRawQuery();
        this.rutaCompleta = rq == null ? ruta : ruta + "?" + rq;
        this.query = parsear(rq);
        String tipo = ex.getRequestHeaders().getFirst("Content-Type");
        this.form = tipo != null && tipo.startsWith("application/x-www-form-urlencoded") ? parsear(cuerpo) : Map.of();
        this.referer = ex.getRequestHeaders().getFirst("Referer");
        this.sesiones = sesiones;
        this.sesion = sesion;
        this.usuario = usuario;
        if (sesionNueva) {
            this.cookie = sesiones.cookie(sesion, -1);
        }
    }

    static Map<String, String> parsear(String raw) {
        Map<String, String> m = new LinkedHashMap<>();
        if (raw == null || raw.isEmpty()) {
            return m;
        }
        for (String par : raw.split("&")) {
            if (par.isEmpty()) {
                continue;
            }
            int i = par.indexOf('=');
            try {
                String k = URLDecoder.decode(i < 0 ? par : par.substring(0, i), StandardCharsets.UTF_8);
                String v = i < 0 ? "" : URLDecoder.decode(par.substring(i + 1), StandardCharsets.UTF_8);
                m.putIfAbsent(k, v);
            } catch (IllegalArgumentException ignorada) {
                // parámetro mal codificado: se ignora
            }
        }
        return m;
    }

    public String metodo() { return metodo; }
    public String ruta() { return ruta; }
    public String rutaCompleta() { return rutaCompleta; }
    public Sesion sesion() { return sesion; }
    public Usuario usuario() { return usuario; }
    String cookie() { return cookie; }

    public boolean esPost() {
        return "POST".equals(metodo);
    }

    public boolean tieneRol(Rol rol) {
        return usuario != null && usuario.getRol() == rol;
    }

    /** Parámetro del formulario o de la URL, sin espacios sobrantes ("" si no viene). */
    public String p(String clave) {
        String v = form.get(clave);
        if (v == null) {
            v = query.get(clave);
        }
        return v == null ? "" : v.trim();
    }

    /** Parámetro tal cual llegó (para contraseñas, que pueden tener espacios). */
    public String crudo(String clave) {
        String v = form.get(clave);
        return v == null ? "" : v;
    }

    public int entero(String clave, int porDefecto) {
        return Texto.entero(p(clave), porDefecto);
    }

    public Map<String, String> valores() {
        Map<String, String> m = new HashMap<>(query);
        m.putAll(form);
        return m;
    }

    /** Página desde la que se envió el formulario, para volver a ella tras una acción. */
    public String volver(String porDefecto) {
        if (referer != null) {
            int i = referer.indexOf("://");
            int barra = i < 0 ? -1 : referer.indexOf('/', i + 3);
            if (barra > 0) {
                return referer.substring(barra);
            }
        }
        return porDefecto;
    }

    /** Inicia sesión con un id nuevo (evita fijación de sesión). */
    public void iniciarSesion(Usuario u, boolean recordar) {
        sesiones.eliminar(sesion);
        sesion = sesiones.crear();
        sesion.setUsuarioId(u.getId());
        usuario = u;
        cookie = sesiones.cookie(sesion, recordar ? 60 * 60 * 24 * 30 : -1);
    }

    public void cerrarSesion() {
        sesiones.eliminar(sesion);
        sesion = sesiones.crear();
        usuario = null;
        cookie = sesiones.cookie(sesion, -1);
    }

    public Usuario requerir(Rol rol) {
        if (usuario == null) {
            throw new AccesoDenegado("Inicia sesión para continuar.", true);
        }
        if (usuario.getRol() != rol) {
            throw new AccesoDenegado("Esa sección es solo para el perfil " + rol.etiqueta() + ".", false);
        }
        return usuario;
    }
}
