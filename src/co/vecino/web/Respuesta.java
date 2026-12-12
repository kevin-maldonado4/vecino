package co.vecino.web;

import java.nio.charset.StandardCharsets;

/** Respuesta HTTP: una página HTML, una redirección o un archivo estático. */
public record Respuesta(int estado, String tipo, byte[] cuerpo, String ubicacion) {

    public static Respuesta html(String html) {
        return html(200, html);
    }

    public static Respuesta html(int estado, String html) {
        return new Respuesta(estado, "text/html; charset=utf-8", html.getBytes(StandardCharsets.UTF_8), null);
    }

    /** 303 See Other: patrón POST → redirección → GET, evita reenviar formularios al recargar. */
    public static Respuesta redirigir(String url) {
        return new Respuesta(303, "text/plain; charset=utf-8", new byte[0], url);
    }

    public static Respuesta texto(String tipo, String contenido) {
        return new Respuesta(200, tipo, contenido.getBytes(StandardCharsets.UTF_8), null);
    }
}
