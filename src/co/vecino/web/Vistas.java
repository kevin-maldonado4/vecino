package co.vecino.web;

import co.vecino.modelo.Categoria;
import co.vecino.modelo.ConEtiqueta;
import co.vecino.modelo.Emprendimiento;
import co.vecino.modelo.Producto;
import co.vecino.modelo.Rol;
import co.vecino.modelo.Usuario;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Plantillas HTML compartidas: estructura de página, menú lateral, campos y tarjetas. */
public final class Vistas {
    private static final Locale ES = Locale.forLanguageTag("es-CO");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("d MMM yyyy", ES);
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", ES);

    /** Opción del menú lateral de los paneles. */
    public record ItemMenu(String clave, String icono, String etiqueta, String url, long contador) {
    }

    private Vistas() {
    }

    // ------------------------------------------------------------------ utilidades

    public static String esc(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder b = new StringBuilder(s.length() + 16);
        for (char c : s.toCharArray()) {
            switch (c) {
                case '<' -> b.append("&lt;");
                case '>' -> b.append("&gt;");
                case '&' -> b.append("&amp;");
                case '"' -> b.append("&quot;");
                case '\'' -> b.append("&#39;");
                default -> b.append(c);
            }
        }
        return b.toString();
    }

    public static String url(String s) {
        return URLEncoder.encode(s == null ? "" : s, StandardCharsets.UTF_8);
    }

    /** 68000 → "$68.000" (formato de pesos colombianos). */
    public static String pesos(long valor) {
        return "$" + String.format(Locale.US, "%,d", valor).replace(',', '.');
    }

    public static String fecha(LocalDateTime f) {
        return f == null ? "" : FECHA.format(f);
    }

    public static String fecha(LocalDate f) {
        return f == null ? "" : FECHA.format(f);
    }

    public static String fechaHora(LocalDateTime f) {
        return f == null ? "" : FECHA_HORA.format(f).replace("a. m.", "a. m.").replace("p. m.", "p. m.");
    }

    public static String insignia(ConEtiqueta e) {
        return "<span class=\"insignia insignia-" + e.clase() + "\">" + esc(e.etiqueta()) + "</span>";
    }

    public static String insignia(String texto, String clase) {
        return "<span class=\"insignia insignia-" + clase + "\">" + esc(texto) + "</span>";
    }

    public static String descuento(int pct) {
        return pct > 0 ? "<span class=\"insignia insignia-naranja\">" + pct + "% OFF</span>"
                : "<span class=\"insignia insignia-gris\">Sin promoción</span>";
    }

    /** Imagen del producto o, si no tiene, un mosaico con el ícono de su categoría. */
    public static String imagen(Producto p, String clase) {
        if (p.getImagenUrl() != null && !p.getImagenUrl().isBlank()) {
            return "<img class=\"" + clase + "\" src=\"" + esc(p.getImagenUrl()) + "\" alt=\"" + esc(p.getNombre()) + "\" loading=\"lazy\">";
        }
        return mosaico(p.getCategoria(), clase, p.getNombre());
    }

    public static String mosaico(Categoria c, String clase, String alt) {
        return "<div class=\"" + clase + " mosaico mosaico-" + c.name().toLowerCase() + "\" role=\"img\" aria-label=\""
                + esc(alt) + "\"><span>" + c.icono() + "</span></div>";
    }

    public static String precio(Producto p) {
        if (p.tienePromocion()) {
            return "<div class=\"precio\"><span class=\"precio-final\">" + pesos(p.precioFinal()) + "</span><s class=\"precio-antes\">"
                    + pesos(p.getPrecio()) + "</s></div>";
        }
        return "<div class=\"precio\"><span class=\"precio-final\">" + pesos(p.getPrecio()) + "</span></div>";
    }

    public static String tarjetaProducto(Producto p, Emprendimiento e) {
        return "<a class=\"tarjeta-producto\" href=\"/producto?id=" + p.getId() + "\">"
                + "<div class=\"tp-imagen\">" + imagen(p, "tp-img")
                + (p.tienePromocion() ? "<span class=\"tp-descuento\">-" + p.getDescuentoPct() + "%</span>" : "") + "</div>"
                + "<div class=\"tp-cuerpo\"><span class=\"tp-negocio\">" + esc(e.getNombre()) + " · " + esc(e.getLocalidad()) + "</span>"
                + "<h3>" + esc(p.getNombre()) + "</h3>" + precio(p) + "</div></a>";
    }

    public static String tarjetaNegocio(Emprendimiento e, int productos) {
        return "<a class=\"tarjeta-negocio\" href=\"/emprendimiento?id=" + e.getId() + "\">"
                + mosaico(e.getCategoria(), "tn-logo", e.getNombre())
                + "<div><h3>" + esc(e.getNombre()) + "</h3><p class=\"tenue\">" + esc(e.getCategoria().etiqueta()) + " · "
                + esc(e.getLocalidad()) + "</p><p class=\"tn-desc\">" + esc(e.getTipoProductos()) + "</p>"
                + "<span class=\"tn-meta\">" + productos + (productos == 1 ? " producto" : " productos") + "</span></div></a>";
    }

    // ------------------------------------------------------------------ campos de formulario

    public static String campo(Formulario f, String tipo, String nombre, String etiqueta, String placeholder, String extra) {
        String err = f.error(nombre);
        String valor = "password".equals(tipo) ? "" : f.v(nombre);
        String input = "<input id=\"f-" + nombre + "\" type=\"" + tipo + "\" name=\"" + nombre + "\" value=\"" + esc(valor)
                + "\" placeholder=\"" + esc(placeholder) + "\"" + (extra == null ? "" : " " + extra)
                + (err != null ? " aria-invalid=\"true\" aria-describedby=\"e-" + nombre + "\"" : "") + ">";
        if ("password".equals(tipo)) {
            input = "<div class=\"clave\">" + input + "<button type=\"button\" class=\"ojo\" data-ojo=\"f-" + nombre
                    + "\" aria-label=\"Mostrar contraseña\" title=\"Mostrar u ocultar\">" + ICONO_OJO + "</button></div>";
        }
        return envolver(nombre, etiqueta, err, input);
    }

    public static String areaTexto(Formulario f, String nombre, String etiqueta, String placeholder, int filas) {
        String err = f.error(nombre);
        String input = "<textarea id=\"f-" + nombre + "\" name=\"" + nombre + "\" rows=\"" + filas + "\" placeholder=\""
                + esc(placeholder) + "\"" + (err != null ? " aria-invalid=\"true\" aria-describedby=\"e-" + nombre + "\"" : "")
                + ">" + esc(f.v(nombre)) + "</textarea>";
        return envolver(nombre, etiqueta, err, input);
    }

    /** opciones: valor → texto visible. */
    public static String seleccion(Formulario f, String nombre, String etiqueta, Map<String, String> opciones, String vacio) {
        String err = f.error(nombre);
        StringBuilder b = new StringBuilder("<select id=\"f-" + nombre + "\" name=\"" + nombre + "\""
                + (err != null ? " aria-invalid=\"true\" aria-describedby=\"e-" + nombre + "\"" : "") + ">");
        if (vacio != null) {
            b.append("<option value=\"\">").append(esc(vacio)).append("</option>");
        }
        for (Map.Entry<String, String> o : opciones.entrySet()) {
            b.append("<option value=\"").append(esc(o.getKey())).append("\"")
                    .append(o.getKey().equals(f.v(nombre)) ? " selected" : "").append(">")
                    .append(esc(o.getValue())).append("</option>");
        }
        b.append("</select>");
        return envolver(nombre, etiqueta, err, b.toString());
    }

    private static String envolver(String nombre, String etiqueta, String err, String control) {
        return "<div class=\"campo" + (err != null ? " con-error" : "") + "\"><label for=\"f-" + nombre + "\">" + esc(etiqueta)
                + "</label>" + control + (err != null ? "<p class=\"error-campo\" id=\"e-" + nombre + "\">" + esc(err) + "</p>" : "")
                + "</div>";
    }

    /** Alerta general sobre el formulario (error global o resumen de errores). */
    public static String alertaFormulario(Formulario f) {
        if (!f.tieneErrores()) {
            return "";
        }
        String general = f.error("general");
        String msg = general != null ? general
                : "Revisa los campos marcados: " + (f.errores().size() == 1 ? "hay 1 dato" : "hay " + f.errores().size() + " datos")
                + " por corregir antes de continuar.";
        return "<div class=\"alerta alerta-error\" role=\"alert\">" + esc(msg) + "</div>";
    }

    public static Map<String, String> opcionesCategorias() {
        Map<String, String> m = new java.util.LinkedHashMap<>();
        for (Categoria c : Categoria.values()) {
            m.put(c.name(), c.etiqueta());
        }
        return m;
    }

    public static Map<String, String> opcionesLocalidades() {
        Map<String, String> m = new java.util.LinkedHashMap<>();
        for (String l : co.vecino.modelo.Bogota.LOCALIDADES) {
            m.put(l, l);
        }
        return m;
    }

    // ------------------------------------------------------------------ estructura

    public static String pagina(Solicitud s, String titulo, String contenido) {
        return documento(titulo, encabezado(s) + "<main class=\"contenedor\" id=\"contenido\">" + flash(s) + contenido + "</main>" + pie());
    }

    /** Página sin barra de navegación completa (inicio de sesión / registro). */
    public static String paginaSimple(Solicitud s, String titulo, String contenido) {
        return documento(titulo, "<main class=\"simple\" id=\"contenido\">" + contenido + "</main>");
    }

    /** Diseño de panel con menú lateral (emprendedor y administrador). */
    public static String panel(Solicitud s, String titulo, String activo, List<ItemMenu> menu, String contenido) {
        StringBuilder m = new StringBuilder("<aside class=\"lateral\"><nav aria-label=\"Menú del panel\">");
        for (ItemMenu i : menu) {
            m.append("<a href=\"").append(i.url()).append("\" class=\"").append(i.clave().equals(activo) ? "activo" : "")
                    .append("\"").append(i.clave().equals(activo) ? " aria-current=\"page\"" : "").append(">")
                    .append("<span class=\"lat-icono\" aria-hidden=\"true\">").append(i.icono()).append("</span>")
                    .append(esc(i.etiqueta()))
                    .append(i.contador() > 0 ? "<span class=\"lat-contador\">" + i.contador() + "</span>" : "")
                    .append("</a>");
        }
        m.append("</nav></aside>");
        return documento(titulo, encabezado(s) + "<div class=\"panel\">" + m + "<main class=\"panel-contenido\" id=\"contenido\">"
                + flash(s) + "<h1 class=\"panel-titulo\">" + esc(titulo) + "</h1>" + contenido + "</main></div>");
    }

    public static String error(Solicitud s, int codigo, String titulo, String mensaje) {
        String cuerpo = "<section class=\"vacio\"><div class=\"vacio-icono\">" + (codigo == 404 ? "🧭" : "⚠️") + "</div><h1>"
                + esc(titulo) + "</h1><p>" + esc(mensaje) + "</p><a class=\"btn btn-primario\" href=\"/\">Volver al inicio</a></section>";
        if (s == null) {
            return documento(titulo, "<main class=\"contenedor\">" + cuerpo + "</main>");
        }
        return pagina(s, titulo, cuerpo);
    }

    private static String documento(String titulo, String cuerpo) {
        return "<!doctype html><html lang=\"es\"><head><meta charset=\"utf-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
                + "<title>" + esc(titulo) + " · Vecino</title>"
                + "<link rel=\"icon\" href=\"data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 64 64'%3E%3Crect width='64' height='64' rx='16' fill='%231f6f4a'/%3E%3Ctext x='32' y='45' font-size='38' text-anchor='middle' fill='white' font-family='Arial' font-weight='bold'%3EV%3C/text%3E%3C/svg%3E\">"
                + "<link rel=\"stylesheet\" href=\"/estatico/estilos.css\"></head><body>"
                + "<a class=\"saltar\" href=\"#contenido\">Saltar al contenido</a>"
                + cuerpo + "<script src=\"/estatico/app.js\"></script></body></html>";
    }

    private static String encabezado(Solicitud s) {
        Usuario u = s.usuario();
        StringBuilder der = new StringBuilder();
        if (u == null) {
            der.append("<a class=\"btn btn-texto\" href=\"/login\">Iniciar sesión</a>")
                    .append("<a class=\"btn btn-primario\" href=\"/registro\">Crear cuenta</a>");
        } else {
            if (u.getRol() == Rol.CLIENTE) {
                der.append("<a class=\"nav-carrito\" href=\"/carrito\" aria-label=\"Carrito\">🛒<span class=\"nav-carrito-texto\">Carrito</span>")
                        .append(u.unidadesEnCarrito() > 0 ? "<span class=\"contador\">" + u.unidadesEnCarrito() + "</span>" : "")
                        .append("</a><a class=\"nav-enlace\" href=\"/mis-pedidos\">Mis pedidos</a>");
            } else if (u.getRol() == Rol.EMPRENDEDOR) {
                der.append("<a class=\"nav-enlace\" href=\"/panel\">Mi panel</a>");
            } else {
                der.append("<a class=\"nav-enlace\" href=\"/admin\">Administración</a>");
            }
            der.append("<span class=\"saludo\" title=\"").append(esc(u.getCorreo())).append("\"><span class=\"avatar\">")
                    .append(esc(u.getNombre().substring(0, 1))).append("</span><span class=\"saludo-texto\">")
                    .append(esc(u.primerNombre())).append("<small>").append(u.getRol().etiqueta()).append("</small></span></span>")
                    .append("<form method=\"post\" action=\"/logout\"><button class=\"btn btn-texto\" type=\"submit\">Salir</button></form>");
        }
        return "<header class=\"barra\"><div class=\"barra-interior\">" + marca()
                + "<nav class=\"nav-principal\" aria-label=\"Principal\"><a href=\"/buscar\">Explorar</a>"
                + "<a href=\"/buscar?promo=1\">Promociones</a><a href=\"/emprendimientos\">Emprendimientos</a>"
                + "<a href=\"/proyecto\">Proyecto</a></nav><div class=\"nav-usuario\">" + der + "</div></div></header>";
    }

    public static String marca() {
        return "<a class=\"marca\" href=\"/\" aria-label=\"Vecino, inicio\"><span class=\"marca-logo\">V</span>"
                + "<span class=\"marca-texto\"><strong>Vecino</strong><small>Hecho en Bogotá</small></span></a>";
    }

    private static String flash(Solicitud s) {
        String[] f = s.sesion() == null ? null : s.sesion().tomarFlash();
        if (f == null) {
            return "";
        }
        return "<div class=\"alerta alerta-" + f[0] + "\" role=\"status\">" + esc(f[1]) + "</div>";
    }

    private static String pie() {
        return "<footer class=\"pie\"><div class=\"contenedor pie-interior\"><div>" + marca()
                + "<p>Plataforma para impulsar a los nuevos emprendimientos de Bogotá con bonos y descuentos.</p></div>"
                + "<div><h4>Explora</h4><a href=\"/buscar\">Productos</a><a href=\"/buscar?promo=1\">Promociones</a>"
                + "<a href=\"/emprendimientos\">Emprendimientos</a></div>"
                + "<div><h4>Emprendedores</h4><a href=\"/registro?rol=EMPRENDEDOR\">Registra tu negocio</a><a href=\"/panel\">Mi panel</a></div>"
                + "<div><h4>Proyecto</h4><a href=\"/proyecto\">Documentación</a><p class=\"tenue\">Corporación Universitaria Iberoamericana · 2026</p></div>"
                + "</div></footer>";
    }

    static final String ICONO_OJO = "<svg viewBox=\"0 0 24 24\" width=\"20\" height=\"20\" aria-hidden=\"true\"><path fill=\"none\" "
            + "stroke=\"currentColor\" stroke-width=\"2\" d=\"M1 12s4-7 11-7 11 7 11 7-4 7-11 7S1 12 1 12z\"/><circle cx=\"12\" "
            + "cy=\"12\" r=\"3\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\"/></svg>";
}
