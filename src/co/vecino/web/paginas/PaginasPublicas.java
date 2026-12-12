package co.vecino.web.paginas;

import co.vecino.modelo.Bogota;
import co.vecino.modelo.Categoria;
import co.vecino.modelo.Cupon;
import co.vecino.modelo.Emprendimiento;
import co.vecino.modelo.Producto;
import co.vecino.modelo.Rol;
import co.vecino.modelo.Usuario;
import co.vecino.servicio.ErrorValidacion;
import co.vecino.servicio.Plataforma;
import co.vecino.servicio.ProductoServicio;
import co.vecino.web.NoEncontrado;
import co.vecino.web.Respuesta;
import co.vecino.web.Router;
import co.vecino.web.Solicitud;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static co.vecino.web.Vistas.esc;
import static co.vecino.web.Vistas.pagina;
import static co.vecino.web.Vistas.pesos;
import static co.vecino.web.Vistas.url;

/** Portada, búsqueda de productos (HU-07), detalle de producto y perfil público del negocio. */
public class PaginasPublicas {
    private final Plataforma p;

    public PaginasPublicas(Plataforma p) {
        this.p = p;
    }

    public void registrar(Router r) {
        r.get("/", this::inicio);
        r.get("/buscar", this::buscar);
        r.get("/producto", this::producto);
        r.get("/emprendimiento", this::emprendimiento);
        r.get("/emprendimientos", this::emprendimientos);
        r.post("/reportar", this::reportar);
    }

    private Respuesta inicio(Solicitud s) {
        List<Producto> promos = p.productos().destacadosEnPromocion(8);
        List<Emprendimiento> negocios = p.emprendimientos().aprobados(null, null);
        int totalProductos = p.productos().buscar(new ProductoServicio.Filtro("", null, null, false, "")).size();
        long totalPromos = p.productos().buscar(new ProductoServicio.Filtro("", null, null, true, "")).size();

        StringBuilder c = new StringBuilder();
        c.append("<section class=\"hero\"><div><span class=\"etiqueta-hero\">Hecho en Bogotá</span>")
                .append("<h1>Descubre los emprendimientos de tu ciudad y compra con descuento</h1>")
                .append("<p>Productos, servicios, bonos y cupones de negocios locales en un solo lugar. Tú ahorras y ellos crecen.</p>")
                .append("<form class=\"buscador\" action=\"/buscar\" method=\"get\" role=\"search\">")
                .append("<input type=\"search\" name=\"q\" placeholder=\"Busca ajiaco, cerámica, snacks para mascotas…\" aria-label=\"Buscar productos\">")
                .append("<button class=\"btn btn-primario\" type=\"submit\">Buscar</button></form></div>")
                .append("<div class=\"hero-datos\">")
                .append(dato(negocios.size(), "emprendimientos aprobados"))
                .append(dato(totalProductos, "productos publicados"))
                .append(dato(totalPromos, "productos en promoción"))
                .append(dato(Bogota.LOCALIDADES.size(), "localidades de Bogotá"))
                .append("</div></section>");

        c.append("<section class=\"seccion\"><div class=\"seccion-titulo\"><h2>Explora por categoría</h2></div><div class=\"categorias\">");
        for (Categoria cat : Categoria.values()) {
            c.append("<a class=\"chip-cat\" href=\"/buscar?cat=").append(cat.name()).append("\"><span aria-hidden=\"true\">")
                    .append(cat.icono()).append("</span>").append(esc(cat.etiqueta())).append("</a>");
        }
        c.append("</div></section>");

        c.append("<section class=\"seccion\"><div class=\"seccion-titulo\"><div><h2>Promociones destacadas</h2>")
                .append("<p class=\"tenue\">Los mejores descuentos de los emprendimientos de la ciudad.</p></div>")
                .append("<a class=\"btn btn-secundario\" href=\"/buscar?promo=1\">Ver todas</a></div><div class=\"rejilla\">");
        for (Producto pr : promos) {
            c.append(co.vecino.web.Vistas.tarjetaProducto(pr, p.productos().negocio(pr)));
        }
        c.append("</div></section>");

        c.append("<section class=\"seccion\"><div class=\"seccion-titulo\"><h2>Emprendimientos de tu ciudad</h2>")
                .append("<a class=\"btn btn-secundario\" href=\"/emprendimientos\">Ver todos</a></div><div class=\"rejilla-negocios\">");
        for (Emprendimiento e : negocios.stream().limit(6).toList()) {
            c.append(co.vecino.web.Vistas.tarjetaNegocio(e, p.productos().visiblesDe(e.getId()).size()));
        }
        c.append("</div></section>");

        c.append("<section class=\"cta\"><div><h2>¿Tienes un emprendimiento?</h2>")
                .append("<p class=\"tenue\" style=\"margin:0\">Regístralo gratis, publica tus productos y crea bonos para atraer nuevos clientes.</p></div>")
                .append("<a class=\"btn btn-primario\" href=\"/registro?rol=EMPRENDEDOR\">Registrar mi negocio</a></section>");
        return Respuesta.html(pagina(s, "Inicio", c.toString()));
    }

    private static String dato(long n, String texto) {
        return "<div class=\"hero-dato\"><strong>" + n + "</strong><span>" + esc(texto) + "</span></div>";
    }

    /** HU-07: barra de búsqueda, filtros y aviso cuando no hay resultados. */
    private Respuesta buscar(Solicitud s) {
        String q = s.p("q");
        Categoria cat = Categoria.desde(s.p("cat"));
        String loc = Bogota.esLocalidad(s.p("loc")) ? s.p("loc") : "";
        boolean promo = !s.p("promo").isEmpty();
        String orden = s.p("orden");
        List<Producto> res = p.productos().buscar(new ProductoServicio.Filtro(q, cat, loc, promo, orden));
        List<Emprendimiento> negocios = p.emprendimientos().buscar(q);

        StringBuilder c = new StringBuilder();
        c.append("<h1>").append(promo && q.isEmpty() && cat == null ? "Promociones con bono y descuento" : "Explorar productos").append("</h1>");
        c.append("<form class=\"busqueda\" method=\"get\" action=\"/buscar\">");
        c.append("<aside class=\"filtros tarjeta\"><h2>Filtros</h2>");
        c.append(selectFiltro("cat", "Categoría", opcionesCat(), cat == null ? "" : cat.name(), "Todas las categorías"));
        c.append(selectFiltro("loc", "Localidad", opcionesLoc(), loc, "Toda Bogotá"));
        Map<String, String> ordenes = new LinkedHashMap<>();
        ordenes.put("", "Relevancia");
        ordenes.put("descuento", "Mayor descuento");
        ordenes.put("precio_asc", "Menor precio");
        ordenes.put("precio_desc", "Mayor precio");
        ordenes.put("recientes", "Más recientes");
        c.append(selectFiltro("orden", "Ordenar por", ordenes, orden, null));
        c.append("<label class=\"check\"><input type=\"checkbox\" name=\"promo\" value=\"1\"").append(promo ? " checked" : "")
                .append("> Solo con promoción</label>");
        c.append("<button class=\"btn btn-verde btn-bloque\" type=\"submit\">Aplicar filtros</button>");
        c.append("<a class=\"btn btn-texto btn-bloque\" href=\"/buscar\" style=\"margin-top:6px\">Limpiar</a></aside>");

        c.append("<div><div class=\"buscador-grande\"><input type=\"search\" name=\"q\" value=\"").append(esc(q))
                .append("\" placeholder=\"¿Qué estás buscando?\" aria-label=\"Buscar productos\">")
                .append("<button class=\"btn btn-primario\" type=\"submit\">Buscar</button></div>");

        if (!negocios.isEmpty()) {
            c.append("<h2>Emprendimientos que coinciden</h2><div class=\"rejilla-negocios\" style=\"margin-bottom:28px\">");
            for (Emprendimiento e : negocios) {
                c.append(co.vecino.web.Vistas.tarjetaNegocio(e, p.productos().visiblesDe(e.getId()).size()));
            }
            c.append("</div>");
        }

        if (res.isEmpty()) {
            c.append("<section class=\"vacio tarjeta\"><div class=\"vacio-icono\">🔍</div><h2>");
            if (!q.isEmpty()) {
                c.append("No encontramos productos para «").append(esc(q)).append("»");
            } else {
                c.append("No hay productos con esos filtros");
            }
            c.append("</h2><p>Prueba con otra palabra, revisa la ortografía o quita algunos filtros.</p>")
                    .append("<a class=\"btn btn-secundario\" href=\"/buscar\">Ver todos los productos</a></section>");
        } else {
            c.append("<div class=\"resultados-cabecera\"><p class=\"tenue\" style=\"margin:0\">").append(res.size())
                    .append(res.size() == 1 ? " producto encontrado" : " productos encontrados");
            if (!q.isEmpty()) {
                c.append(" para «").append(esc(q)).append("»");
            }
            c.append("</p></div><div class=\"rejilla\">");
            for (Producto pr : res) {
                c.append(co.vecino.web.Vistas.tarjetaProducto(pr, p.productos().negocio(pr)));
            }
            c.append("</div>");
        }
        c.append("</div></form>");
        return Respuesta.html(pagina(s, q.isEmpty() ? "Explorar" : "Buscar «" + q + "»", c.toString()));
    }

    private static String selectFiltro(String nombre, String etiqueta, Map<String, String> ops, String actual, String vacio) {
        StringBuilder b = new StringBuilder("<div class=\"campo\"><label for=\"f-" + nombre + "\">" + esc(etiqueta) + "</label><select id=\"f-"
                + nombre + "\" name=\"" + nombre + "\">");
        if (vacio != null) {
            b.append("<option value=\"\">").append(esc(vacio)).append("</option>");
        }
        for (Map.Entry<String, String> o : ops.entrySet()) {
            b.append("<option value=\"").append(esc(o.getKey())).append("\"").append(o.getKey().equals(actual) ? " selected" : "")
                    .append(">").append(esc(o.getValue())).append("</option>");
        }
        return b.append("</select></div>").toString();
    }

    private static Map<String, String> opcionesCat() {
        return co.vecino.web.Vistas.opcionesCategorias();
    }

    private static Map<String, String> opcionesLoc() {
        return co.vecino.web.Vistas.opcionesLocalidades();
    }

    /** HU-07 criterio 3: al dar clic en un producto se muestra su información. */
    private Respuesta producto(Solicitud s) {
        Producto pr = p.productos().porId(s.entero("id", -1)).orElseThrow(() -> new NoEncontrado("El producto no existe."));
        Emprendimiento e = p.productos().negocio(pr);
        Usuario u = s.usuario();
        boolean esDueno = u != null && u.getEmprendimientoId() != null && u.getEmprendimientoId() == e.getId();
        if (!p.productos().esVisible(pr) && !esDueno) {
            throw new NoEncontrado("Este producto no está disponible en este momento.");
        }

        StringBuilder c = new StringBuilder();
        c.append("<nav class=\"miga\" aria-label=\"Ruta\"><a href=\"/buscar\">Explorar</a> › <a href=\"/buscar?cat=")
                .append(pr.getCategoria().name()).append("\">").append(esc(pr.getCategoria().etiqueta())).append("</a> › ")
                .append(esc(pr.getNombre())).append("</nav>");
        if (!p.productos().esVisible(pr)) {
            c.append("<div class=\"alerta alerta-info\">Vista previa: este producto está en borrador y los clientes aún no lo ven.</div>");
        }
        c.append("<section class=\"detalle\"><div class=\"detalle-imagen\">").append(co.vecino.web.Vistas.imagen(pr, "det-img")).append("</div><div>");
        if (pr.tienePromocion()) {
            c.append(co.vecino.web.Vistas.descuento(pr.getDescuentoPct())).append(" ");
        }
        c.append("<span class=\"insignia insignia-gris\">").append(pr.getCategoria().icono()).append(" ")
                .append(esc(pr.getCategoria().etiqueta())).append("</span>");
        c.append("<h1 style=\"margin-top:12px\">").append(esc(pr.getNombre())).append("</h1>");
        c.append(co.vecino.web.Vistas.precio(pr));
        if (pr.tienePromocion()) {
            c.append("<p class=\"tenue\">Ahorras ").append(pesos(pr.getPrecio() - pr.precioFinal())).append(" con la promoción.</p>");
        }
        c.append("<p style=\"margin-top:16px\">").append(esc(pr.getDescripcion())).append("</p>");
        c.append("<p class=\"tenue\">").append(pr.getStock() > 0 ? "Disponibles: " + pr.getStock() + " unidades" : "Agotado por ahora").append("</p>");

        List<Cupon> bonos = p.cupones().vigentesDe(e.getId());
        if (!bonos.isEmpty()) {
            Cupon b = bonos.get(0);
            c.append("<div class=\"alerta alerta-exito\" style=\"margin-top:12px\">🎟️ Bono disponible: usa el código <strong>")
                    .append(esc(b.getCodigo())).append("</strong> en tu carrito y obtén ").append(b.getDescuentoPct())
                    .append("% adicional en productos de ").append(esc(e.getNombre())).append(".</div>");
        }

        c.append("<a class=\"detalle-negocio\" href=\"/emprendimiento?id=").append(e.getId()).append("\">")
                .append(co.vecino.web.Vistas.mosaico(e.getCategoria(), "tn-logo", e.getNombre()))
                .append("<div><strong>").append(esc(e.getNombre())).append("</strong><br><span class=\"tenue\">")
                .append(esc(e.getLocalidad())).append(" · Ver emprendimiento</span></div></a>");

        if (pr.getStock() > 0 && p.productos().esVisible(pr)) {
            if (u == null) {
                c.append("<a class=\"btn btn-primario\" href=\"/login?siguiente=").append(url("/producto?id=" + pr.getId()))
                        .append("\">Inicia sesión para comprar</a>");
            } else if (u.getRol() == Rol.CLIENTE) {
                c.append("<form class=\"comprar\" method=\"post\" action=\"/carrito/agregar\">")
                        .append("<input type=\"hidden\" name=\"producto\" value=\"").append(pr.getId()).append("\">")
                        .append("<div class=\"campo\"><label for=\"f-cantidad\">Cantidad</label><input id=\"f-cantidad\" type=\"number\" name=\"cantidad\" value=\"1\" min=\"1\" max=\"")
                        .append(pr.getStock()).append("\"></div>")
                        .append("<button class=\"btn btn-primario\" type=\"submit\">🛒 Agregar al carrito</button></form>");
            } else {
                c.append("<p class=\"alerta alerta-info\">Las compras se hacen con una cuenta de cliente.</p>");
            }
        }
        c.append("</div></section>");

        List<Producto> otros = p.productos().visiblesDe(e.getId()).stream().filter(x -> x.getId() != pr.getId()).limit(4).toList();
        if (!otros.isEmpty()) {
            c.append("<section class=\"seccion\"><h2>Más de ").append(esc(e.getNombre())).append("</h2><div class=\"rejilla\">");
            for (Producto o : otros) {
                c.append(co.vecino.web.Vistas.tarjetaProducto(o, e));
            }
            c.append("</div></section>");
        }
        return Respuesta.html(pagina(s, pr.getNombre(), c.toString()));
    }

    /** Perfil público del negocio: lo que ve el cliente. */
    private Respuesta emprendimiento(Solicitud s) {
        Emprendimiento e = p.emprendimientos().porId(s.entero("id", -1)).orElseThrow(() -> new NoEncontrado("El emprendimiento no existe."));
        Usuario u = s.usuario();
        boolean esDueno = u != null && u.getEmprendimientoId() != null && u.getEmprendimientoId() == e.getId();
        boolean esAdmin = s.tieneRol(Rol.ADMINISTRADOR);
        if (!e.estaAprobado() && !esDueno && !esAdmin) {
            throw new NoEncontrado("Este emprendimiento aún no está publicado.");
        }
        if (!esDueno && !esAdmin && e.estaAprobado()) {
            p.emprendimientos().registrarVisita(e);
            p.repo().guardar();
        }

        StringBuilder c = new StringBuilder();
        if (esDueno) {
            c.append("<div class=\"alerta alerta-info\">Así ven los clientes tu emprendimiento. <a href=\"/panel/negocio\">Volver a mi panel</a></div>");
        }
        c.append("<section class=\"tarjeta\"><div class=\"negocio-cabecera\">")
                .append(co.vecino.web.Vistas.mosaico(e.getCategoria(), "tn-logo", e.getNombre()))
                .append("<div><h2>").append(esc(e.getNombre())).append("</h2><p class=\"tenue\" style=\"margin:0\">")
                .append(esc(e.getCategoria().etiqueta())).append(" · ").append(esc(e.getLocalidad())).append(", Bogotá</p></div></div>")
                .append("<p>").append(esc(e.getDescripcion())).append("</p><div class=\"datos\">")
                .append(PaginasEmprendedor.dato("Productos y servicios", e.getTipoProductos()))
                .append(PaginasEmprendedor.dato("Horario", e.getHorario()))
                .append(PaginasEmprendedor.dato("Dirección", e.getDireccion() + ", " + e.getLocalidad()))
                .append(PaginasEmprendedor.dato("Teléfono", e.getTelefono()))
                .append(PaginasEmprendedor.dato("Correo", e.getCorreoContacto()))
                .append(PaginasEmprendedor.dato("Redes sociales", e.getRedSocial()))
                .append("</div></section>");

        List<Cupon> bonos = p.cupones().vigentesDe(e.getId());
        if (!bonos.isEmpty()) {
            c.append("<section class=\"seccion\"><h2>Bonos disponibles</h2><div class=\"rejilla-negocios\">");
            for (Cupon b : bonos) {
                c.append("<div class=\"tarjeta\"><span class=\"insignia insignia-naranja\">").append(b.getDescuentoPct())
                        .append("% de descuento</span><h3 style=\"margin-top:10px\">").append(esc(b.getDescripcion()))
                        .append("</h3><p class=\"tenue\" style=\"margin:0\">Código <strong>").append(esc(b.getCodigo()))
                        .append("</strong> · válido hasta el ").append(co.vecino.web.Vistas.fecha(b.getVence())).append("</p></div>");
            }
            c.append("</div></section>");
        }

        List<Producto> prods = p.productos().visiblesDe(e.getId());
        c.append("<section class=\"seccion\"><h2>Productos</h2>");
        if (prods.isEmpty()) {
            c.append("<p class=\"tenue\">Este emprendimiento todavía no ha publicado productos.</p>");
        } else {
            c.append("<div class=\"rejilla\">");
            for (Producto pr : prods) {
                c.append(co.vecino.web.Vistas.tarjetaProducto(pr, e));
            }
            c.append("</div>");
        }
        c.append("</section>");

        if (s.tieneRol(Rol.CLIENTE)) {
            c.append("<details class=\"tarjeta\"><summary><strong>¿Tuviste un problema con este negocio? Repórtalo</strong></summary>")
                    .append("<form method=\"post\" action=\"/reportar\" style=\"margin-top:14px\"><input type=\"hidden\" name=\"id\" value=\"")
                    .append(e.getId()).append("\"><div class=\"campo\"><label for=\"f-motivo\">Cuéntanos qué pasó</label>")
                    .append("<textarea id=\"f-motivo\" name=\"motivo\" rows=\"3\" placeholder=\"Mínimo 10 caracteres\"></textarea></div>")
                    .append("<button class=\"btn btn-peligro\" type=\"submit\">Enviar reporte</button>")
                    .append("<p class=\"ayuda\">El equipo administrador revisará tu reporte.</p></form></details>");
        }
        return Respuesta.html(pagina(s, e.getNombre(), c.toString()));
    }

    private Respuesta emprendimientos(Solicitud s) {
        Categoria cat = Categoria.desde(s.p("cat"));
        List<Emprendimiento> lista = p.emprendimientos().aprobados(cat, null);
        StringBuilder c = new StringBuilder("<h1>Emprendimientos de Bogotá</h1><div class=\"categorias\" style=\"margin-bottom:20px\">");
        c.append("<a class=\"chip-cat").append(cat == null ? " activo" : "").append("\" href=\"/emprendimientos\">Todos</a>");
        for (Categoria x : Categoria.values()) {
            c.append("<a class=\"chip-cat").append(x == cat ? " activo" : "").append("\" href=\"/emprendimientos?cat=").append(x.name())
                    .append("\"><span aria-hidden=\"true\">").append(x.icono()).append("</span>").append(esc(x.etiqueta())).append("</a>");
        }
        c.append("</div>");
        if (lista.isEmpty()) {
            c.append("<section class=\"vacio tarjeta\"><div class=\"vacio-icono\">🏪</div><h2>Aún no hay emprendimientos en esta categoría</h2>")
                    .append("<a class=\"btn btn-primario\" href=\"/registro?rol=EMPRENDEDOR\">Registra el tuyo</a></section>");
        } else {
            c.append("<div class=\"rejilla-negocios\">");
            for (Emprendimiento e : lista) {
                c.append(co.vecino.web.Vistas.tarjetaNegocio(e, p.productos().visiblesDe(e.getId()).size()));
            }
            c.append("</div>");
        }
        return Respuesta.html(pagina(s, "Emprendimientos", c.toString()));
    }

    private Respuesta reportar(Solicitud s) {
        Usuario u = s.requerir(Rol.CLIENTE);
        int id = s.entero("id", -1);
        try {
            p.reportes().reportar(u, id, s.p("motivo"));
            s.sesion().flash("exito", "Gracias. Recibimos tu reporte y el equipo lo revisará.");
        } catch (ErrorValidacion e) {
            s.sesion().flash("error", e.getMessage());
        }
        return Respuesta.redirigir("/emprendimiento?id=" + id);
    }
}
