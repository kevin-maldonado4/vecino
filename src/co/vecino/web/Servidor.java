package co.vecino.web;

import co.vecino.modelo.Usuario;
import co.vecino.servicio.ErrorValidacion;
import co.vecino.servicio.Plataforma;
import co.vecino.web.paginas.PaginaProyecto;
import co.vecino.web.paginas.PaginasAdmin;
import co.vecino.web.paginas.PaginasCliente;
import co.vecino.web.paginas.PaginasCuenta;
import co.vecino.web.paginas.PaginasEmprendedor;
import co.vecino.web.paginas.PaginasPublicas;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Servidor web de Vecino, construido sobre el servidor HTTP incluido en el JDK.
 * Atiende las peticiones en un solo hilo, así el estado en memoria no necesita bloqueos.
 */
public class Servidor {
    private static final int MAX_CUERPO = 64 * 1024;

    private final Plataforma plataforma;
    private final Router router = new Router();
    private final GestorSesiones sesiones = new GestorSesiones();
    private HttpServer http;

    public Servidor(Plataforma plataforma) {
        this.plataforma = plataforma;
        new PaginasPublicas(plataforma).registrar(router);
        new PaginasCuenta(plataforma).registrar(router);
        new PaginasCliente(plataforma).registrar(router);
        new PaginasEmprendedor(plataforma).registrar(router);
        new PaginasAdmin(plataforma).registrar(router);
        new PaginaProyecto().registrar(router);
        router.get("/estatico/estilos.css", s -> Respuesta.texto("text/css; charset=utf-8", Estilos.CSS));
        router.get("/estatico/app.js", s -> Respuesta.texto("text/javascript; charset=utf-8", Estilos.JS));
    }

    /** Inicia en el puerto indicado (0 = cualquier puerto libre) y devuelve el puerto real. */
    public int iniciar(String host, int puerto) throws IOException {
        http = HttpServer.create(new InetSocketAddress(host, puerto), 0);
        http.createContext("/", this::atender);
        http.setExecutor(null); // un solo hilo despachador
        http.start();
        return http.getAddress().getPort();
    }

    public void detener() {
        if (http != null) {
            http.stop(0);
        }
    }

    private void atender(HttpExchange ex) throws IOException {
        Solicitud s = null;
        Respuesta r;
        try {
            s = crearSolicitud(ex);
            r = despachar(s);
        } catch (Exception e) {
            System.err.println("Error atendiendo " + ex.getRequestMethod() + " " + ex.getRequestURI() + ": " + e);
            e.printStackTrace();
            r = Respuesta.html(500, Vistas.error(s, 500, "Algo salió mal",
                    "Ocurrió un error inesperado. Intenta de nuevo en unos segundos."));
        }
        enviar(ex, s, r);
    }

    private Respuesta despachar(Solicitud s) throws Exception {
        Router.Manejador m = router.buscar(s.metodo(), s.ruta());
        if (m == null) {
            return Respuesta.html(404, Vistas.error(s, 404, "Página no encontrada",
                    "La dirección que buscas no existe o fue movida."));
        }
        try {
            Respuesta r = m.manejar(s);
            if (s.esPost()) {
                plataforma.repo().guardar();
            }
            return r;
        } catch (AccesoDenegado a) {
            s.sesion().flash("error", a.getMessage());
            if (a.sinSesion()) {
                String volver = s.esPost() ? s.volver("/") : s.rutaCompleta();
                return Respuesta.redirigir("/login?siguiente=" + URLEncoder.encode(volver, StandardCharsets.UTF_8));
            }
            return Respuesta.redirigir("/");
        } catch (NoEncontrado n) {
            return Respuesta.html(404, Vistas.error(s, 404, "No encontrado", n.getMessage()));
        } catch (ErrorValidacion e) {
            // Acciones sin formulario propio: se muestra el error en la página anterior.
            s.sesion().flash("error", e.getMessage());
            String volver = s.volver("/");
            if (!s.esPost() && volver.equals(s.rutaCompleta())) {
                volver = "/"; // evita un ciclo de redirecciones sobre la misma página
            }
            return Respuesta.redirigir(volver);
        }
    }

    private Solicitud crearSolicitud(HttpExchange ex) throws IOException {
        String cuerpo = "";
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            try (InputStream in = ex.getRequestBody()) {
                byte[] b = in.readNBytes(MAX_CUERPO);
                cuerpo = new String(b, StandardCharsets.UTF_8);
            }
        }
        Sesion sesion = sesiones.buscar(GestorSesiones.leerCookie(ex.getRequestHeaders().getFirst("Cookie")));
        boolean nueva = sesion == null;
        if (nueva) {
            sesion = sesiones.crear();
        }
        Usuario u = plataforma.auth().porId(sesion.usuarioId()).orElse(null);
        return new Solicitud(ex, cuerpo, sesiones, sesion, nueva, u);
    }

    private void enviar(HttpExchange ex, Solicitud s, Respuesta r) throws IOException {
        Headers h = ex.getResponseHeaders();
        if (s != null && s.cookie() != null) {
            h.add("Set-Cookie", s.cookie());
        }
        if (r.ubicacion() != null) {
            h.set("Location", r.ubicacion());
        }
        h.set("Content-Type", r.tipo());
        h.set("X-Content-Type-Options", "nosniff");
        h.set("X-Frame-Options", "SAMEORIGIN");
        h.set("Cache-Control", r.tipo().startsWith("text/html") ? "no-store" : "no-cache");
        boolean head = "HEAD".equalsIgnoreCase(ex.getRequestMethod());
        byte[] b = r.cuerpo();
        ex.sendResponseHeaders(r.estado(), head || b.length == 0 ? -1 : b.length);
        if (!head && b.length > 0) {
            try (OutputStream os = ex.getResponseBody()) {
                os.write(b);
            }
        }
        ex.close();
    }
}
