package co.vecino.web.paginas;

import co.vecino.modelo.Cupon;
import co.vecino.modelo.Emprendimiento;
import co.vecino.modelo.EstadoEmprendimiento;
import co.vecino.modelo.EstadoPedido;
import co.vecino.modelo.EstadoProducto;
import co.vecino.modelo.ItemPedido;
import co.vecino.modelo.Pedido;
import co.vecino.modelo.Producto;
import co.vecino.modelo.Rol;
import co.vecino.modelo.Usuario;
import co.vecino.servicio.DatosProducto;
import co.vecino.servicio.ErrorValidacion;
import co.vecino.servicio.Plataforma;
import co.vecino.servicio.Texto;
import co.vecino.web.Formulario;
import co.vecino.web.NoEncontrado;
import co.vecino.web.Respuesta;
import co.vecino.web.Router;
import co.vecino.web.Solicitud;
import co.vecino.web.Vistas;
import co.vecino.web.Vistas.ItemMenu;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static co.vecino.web.Vistas.campo;
import static co.vecino.web.Vistas.esc;
import static co.vecino.web.Vistas.pesos;

/** Panel del rol emprendedor (HU-04 criterio 3, HU-06) con productos, ofertas, bonos y pedidos. */
public class PaginasEmprendedor {
    private static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("EEE d", Locale.forLanguageTag("es-CO"));

    private final Plataforma p;

    public PaginasEmprendedor(Plataforma p) {
        this.p = p;
    }

    public void registrar(Router r) {
        r.get("/panel", this::resumen);
        r.get("/panel/negocio", this::negocio);
        r.get("/panel/negocio/editar", s -> editarNegocio(s, null));
        r.post("/panel/negocio/editar", this::guardarNegocio);
        r.get("/panel/productos", this::productos);
        r.get("/panel/productos/nuevo", s -> formularioProducto(s, null, null));
        r.get("/panel/productos/editar", s -> formularioProducto(s, s.entero("id", -1), null));
        r.post("/panel/productos/guardar", this::guardarProducto);
        r.post("/panel/productos/estado", this::estadoProducto);
        r.post("/panel/productos/eliminar", this::eliminarProducto);
        r.get("/panel/ofertas", s -> ofertas(s, Formulario.vacio()));
        r.post("/panel/ofertas/crear", this::crearBono);
        r.post("/panel/ofertas/estado", this::estadoBono);
        r.get("/panel/pedidos", this::pedidos);
        r.post("/panel/pedidos/estado", this::estadoPedido);
    }

    // ------------------------------------------------------------------ estructura

    private record Contexto(Usuario usuario, Emprendimiento negocio) {
    }

    private Contexto contexto(Solicitud s) {
        Usuario u = s.requerir(Rol.EMPRENDEDOR);
        Emprendimiento e = p.emprendimientos().dePropietario(u).orElseThrow(() -> new NoEncontrado("No tienes un emprendimiento registrado."));
        return new Contexto(u, e);
    }

    /** Si el negocio no está aprobado, las secciones de venta no están disponibles. */
    private Contexto contextoAprobado(Solicitud s) {
        Contexto c = contexto(s);
        if (!c.negocio().estaAprobado()) {
            throw new ErrorValidacion("general", "Esta sección se habilita cuando tu emprendimiento sea aprobado.");
        }
        return c;
    }

    /** HU-04 criterio 3: al ser aceptado aparecen nuevos menús relacionados con el emprendimiento. */
    private List<ItemMenu> menu(Emprendimiento e) {
        List<ItemMenu> m = new ArrayList<>();
        m.add(new ItemMenu("resumen", "📊", "Resumen", "/panel", 0));
        m.add(new ItemMenu("negocio", "🏪", "Mi negocio", "/panel/negocio", 0));
        if (e.estaAprobado()) {
            m.add(new ItemMenu("productos", "📦", "Mis productos", "/panel/productos", 0));
            m.add(new ItemMenu("ofertas", "🎟️", "Ofertas y bonos", "/panel/ofertas", 0));
            long nuevos = p.pedidos().deEmprendimiento(e.getId()).stream().filter(x -> x.getEstado() == EstadoPedido.RECIBIDO).count();
            m.add(new ItemMenu("pedidos", "🧾", "Pedidos", "/panel/pedidos", nuevos));
        }
        m.add(new ItemMenu("publico", "👁️", "Ver como cliente", "/emprendimiento?id=" + e.getId(), 0));
        return m;
    }

    private Respuesta html(Solicitud s, Contexto c, String titulo, String activo, String contenido) {
        return Respuesta.html(Vistas.panel(s, titulo, activo, menu(c.negocio()), contenido));
    }

    static String dato(String etiqueta, String valor) {
        return "<div><span class=\"dato-etiqueta\">" + esc(etiqueta) + "</span><span class=\"dato-valor\">"
                + (valor == null || valor.isBlank() ? "<span class=\"tenue\">Sin información</span>" : esc(valor)) + "</span></div>";
    }

    // ------------------------------------------------------------------ resumen

    private Respuesta resumen(Solicitud s) {
        Contexto ctx = contexto(s);
        Emprendimiento e = ctx.negocio();
        StringBuilder c = new StringBuilder();
        if (e.getEstado() == EstadoEmprendimiento.PENDIENTE) {
            c.append("<div class=\"estado-solicitud\"><span class=\"estado-icono\">⏳</span><div><strong>Tu solicitud está pendiente de revisión</strong><br>")
                    .append("Enviada el ").append(Vistas.fecha(e.getFechaSolicitud()))
                    .append(". El equipo de Vecino la revisará en 1 a 2 días hábiles. Cuando sea aprobada podrás publicar productos, ofertas y bonos.</div></div>")
                    .append(pasos(1));
            return html(s, ctx, "Hola, " + ctx.usuario().primerNombre(), "resumen", c.toString());
        }
        if (e.getEstado() == EstadoEmprendimiento.RECHAZADO) {
            c.append("<div class=\"estado-solicitud rechazado\"><span class=\"estado-icono\">✋</span><div><strong>Tu solicitud no fue aprobada</strong><br>")
                    .append("Motivo: ").append(esc(e.getMotivoRechazo()))
                    .append("<br>Puedes corregir la información y volver a enviarla a revisión.</div></div>")
                    .append("<a class=\"btn btn-primario\" href=\"/panel/negocio/editar\">Corregir y reenviar</a>");
            return html(s, ctx, "Hola, " + ctx.usuario().primerNombre(), "resumen", c.toString());
        }

        List<Producto> prods = p.productos().deEmprendimiento(e.getId());
        long activos = prods.stream().filter(Producto::estaActivo).count();
        long borradores = prods.size() - activos;
        long conPromo = prods.stream().filter(x -> x.estaActivo() && x.tienePromocion()).count();
        List<Pedido> pedidos = p.pedidos().deEmprendimiento(e.getId());
        Map<LocalDate, Integer> porDia = p.pedidos().pedidosPorDia(e.getId(), 7);
        int semana = porDia.values().stream().mapToInt(Integer::intValue).sum();
        long porConfirmar = pedidos.stream().filter(x -> x.getEstado() == EstadoPedido.RECIBIDO).count();
        long ventas = pedidos.stream().filter(x -> x.getEstado() == EstadoPedido.ENTREGADO).mapToLong(Pedido::total).sum();
        long bonos = p.cupones().vigentesDe(e.getId()).size();

        c.append("<div class=\"alerta alerta-exito\">✅ Tu emprendimiento <strong>").append(esc(e.getNombre()))
                .append("</strong> está aprobado y visible para los clientes desde el ").append(Vistas.fecha(e.getFechaRevision())).append(".</div>");
        c.append("<div class=\"metricas\">")
                .append(metrica("📦", activos, "Productos activos", borradores + (borradores == 1 ? " borrador" : " borradores") + " · " + conPromo + " con promoción"))
                .append(metrica("🧾", semana, "Pedidos en los últimos 7 días", porConfirmar + " por confirmar"))
                .append(metrica("💵", pesos(ventas), "Ventas entregadas", "Total histórico, pago en efectivo"))
                .append(metrica("👁️", e.getVisitas(), "Visitas a tu perfil", bonos + (bonos == 1 ? " bono vigente" : " bonos vigentes")))
                .append("</div>");

        int max = Math.max(1, porDia.values().stream().mapToInt(Integer::intValue).max().orElse(1));
        int tope = max <= 4 ? 4 : (int) Math.ceil(max / 4.0) * 4;
        c.append("<section class=\"tarjeta\"><div class=\"tarjeta-titulo\"><div><h2>Pedidos recibidos por día</h2>")
                .append("<p class=\"tenue\" style=\"margin:0\">Últimos 7 días, del ").append(Vistas.fecha(LocalDate.now().minusDays(6)))
                .append(" al ").append(Vistas.fecha(LocalDate.now())).append("</p></div><a class=\"btn btn-secundario btn-pequeno\" href=\"/panel/pedidos\">Ver pedidos</a></div>");
        c.append("<div class=\"grafico\" role=\"img\" aria-label=\"Gráfico de barras de pedidos por día\"><div class=\"eje-y\">");
        for (int i = 4; i >= 0; i--) {
            c.append("<span>").append(tope * i / 4).append("</span>");
        }
        c.append("</div><div class=\"barras\">");
        for (Map.Entry<LocalDate, Integer> d : porDia.entrySet()) {
            boolean hoy = d.getKey().equals(LocalDate.now());
            int alto = d.getValue() * 100 / tope;
            c.append("<div class=\"barra-col").append(hoy ? " hoy" : "").append("\"><span class=\"barra-valor\">").append(d.getValue())
                    .append("</span><div class=\"barra-rect\" style=\"height:").append(alto).append("%\"></div><span class=\"barra-dia\">")
                    .append(hoy ? "Hoy" : DIA.format(d.getKey())).append("</span></div>");
        }
        c.append("</div></div><div class=\"leyenda\"><span>Pedidos del día</span><span class=\"l-hoy\">Hoy (día en curso)</span>")
                .append("<span style=\"margin-left:auto\" class=\"sin-marca\">Eje vertical: número de pedidos</span></div></section>");

        c.append("<section class=\"tarjeta\"><div class=\"tarjeta-titulo\"><h2>Accesos rápidos</h2></div><div class=\"acciones\">")
                .append("<a class=\"btn btn-primario\" href=\"/panel/productos/nuevo\">+ Agregar producto</a>")
                .append("<a class=\"btn btn-secundario\" href=\"/panel/ofertas\">Crear bono</a>")
                .append("<a class=\"btn btn-secundario\" href=\"/emprendimiento?id=").append(e.getId()).append("\">Ver mi página pública</a></div></section>");
        return html(s, ctx, "Resumen", "resumen", c.toString());
    }

    private static String pasos(int actual) {
        String[] t = {"Cuenta creada", "Solicitud en revisión", "Aprobación", "Publica tus productos"};
        StringBuilder b = new StringBuilder("<section class=\"tarjeta\"><h2>¿Qué sigue?</h2><ol>");
        for (int i = 0; i < t.length; i++) {
            b.append("<li>").append(i <= actual ? "<strong>" + t[i] + "</strong>" + (i < actual ? " ✓" : " (en curso)") : t[i]).append("</li>");
        }
        return b.append("</ol><a class=\"btn btn-secundario\" href=\"/panel/negocio/editar\">Completar o corregir mis datos</a></section>").toString();
    }

    private static String metrica(String icono, Object valor, String etiqueta, String detalle) {
        return "<div class=\"metrica\"><div class=\"metrica-icono\" aria-hidden=\"true\">" + icono + "</div><strong>" + esc(String.valueOf(valor))
                + "</strong><span class=\"m-etiqueta\">" + esc(etiqueta) + "</span><br><span class=\"m-detalle\">" + esc(detalle) + "</span></div>";
    }

    // ------------------------------------------------------------------ mi negocio

    private Respuesta negocio(Solicitud s) {
        Contexto ctx = contexto(s);
        Emprendimiento e = ctx.negocio();
        String c = "<section class=\"tarjeta\"><div class=\"negocio-cabecera\">" + Vistas.mosaico(e.getCategoria(), "tn-logo", e.getNombre())
                + "<div style=\"flex:1\"><h2>" + esc(e.getNombre()) + "</h2>" + Vistas.insignia(e.getEstado()) + "</div>"
                + "<div class=\"acciones\"><a class=\"btn btn-primario\" href=\"/panel/negocio/editar\">Editar información</a>"
                + (e.estaAprobado() ? "<a class=\"btn btn-secundario\" href=\"/emprendimiento?id=" + e.getId() + "\">Vista previa del cliente</a>" : "")
                + "</div></div><div class=\"datos\">"
                + dato("Descripción", e.getDescripcion())
                + dato("Productos y servicios", e.getTipoProductos())
                + dato("Categoría", e.getCategoria().etiqueta())
                + dato("Ubicación", e.getDireccion() + ", " + e.getLocalidad() + " (Bogotá)")
                + dato("Teléfono", e.getTelefono())
                + dato("Correo", e.getCorreoContacto())
                + dato("Horario", e.getHorario())
                + dato("Redes sociales", e.getRedSocial())
                + dato("Solicitud enviada", Vistas.fecha(e.getFechaSolicitud()))
                + dato("Revisión", e.getFechaRevision() == null ? "Pendiente" : Vistas.fecha(e.getFechaRevision()))
                + "</div>"
                + (e.getMotivoRechazo() != null ? "<div class=\"alerta alerta-error\" style=\"margin:20px 0 0\">Motivo del rechazo: " + esc(e.getMotivoRechazo()) + "</div>" : "")
                + "</section>";
        return html(s, ctx, "Mi negocio", "negocio", c);
    }

    private Respuesta editarNegocio(Solicitud s, Formulario f) {
        Contexto ctx = contexto(s);
        Emprendimiento e = ctx.negocio();
        if (f == null) {
            Map<String, String> v = new LinkedHashMap<>();
            v.put("negocio", e.getNombre());
            v.put("categoria", e.getCategoria().name());
            v.put("tipoProductos", e.getTipoProductos());
            v.put("descripcion", e.getDescripcion());
            v.put("localidad", e.getLocalidad());
            v.put("direccion", e.getDireccion());
            v.put("telefono", e.getTelefono());
            v.put("correoContacto", e.getCorreoContacto());
            v.put("horario", e.getHorario());
            v.put("redSocial", e.getRedSocial());
            f = Formulario.con(v);
        }
        String aviso = e.getEstado() == EstadoEmprendimiento.RECHAZADO
                ? "<div class=\"alerta alerta-info\">Al guardar, tu solicitud se enviará de nuevo a revisión.</div>" : "";
        String c = aviso + "<section class=\"tarjeta\">" + Vistas.alertaFormulario(f)
                + "<form method=\"post\" action=\"/panel/negocio/editar\" novalidate>" + PaginasCuenta.formularioNegocio(f)
                + "<div class=\"acciones\"><button class=\"btn btn-primario\" type=\"submit\">"
                + (e.getEstado() == EstadoEmprendimiento.RECHAZADO ? "Guardar y reenviar a revisión" : "Guardar cambios")
                + "</button><a class=\"btn btn-secundario\" href=\"/panel/negocio\">Cancelar</a></div></form></section>";
        return html(s, ctx, "Editar información del negocio", "negocio", c);
    }

    private Respuesta guardarNegocio(Solicitud s) {
        Contexto ctx = contexto(s);
        boolean eraRechazado = ctx.negocio().getEstado() == EstadoEmprendimiento.RECHAZADO;
        try {
            p.emprendimientos().actualizar(ctx.usuario(), PaginasCuenta.datosNegocio(s));
            s.sesion().flash("exito", eraRechazado ? "Guardamos los cambios y tu solicitud volvió a revisión." : "La información de tu negocio se actualizó.");
            return Respuesta.redirigir(eraRechazado ? "/panel" : "/panel/negocio");
        } catch (ErrorValidacion e) {
            return editarNegocio(s, Formulario.de(s).conErrores(e.getErrores()));
        }
    }

    // ------------------------------------------------------------------ productos

    private Respuesta productos(Solicitud s) {
        Contexto ctx = contextoAprobado(s);
        String q = Texto.normalizar(s.p("q"));
        String estado = s.p("estado");
        List<Producto> todos = p.productos().deEmprendimiento(ctx.negocio().getId());
        List<Producto> lista = todos.stream()
                .filter(x -> q.isEmpty() || Texto.normalizar(x.getNombre()).contains(q))
                .filter(x -> estado.isEmpty() || x.getEstado().name().equals(estado))
                .toList();

        StringBuilder c = new StringBuilder();
        c.append("<div class=\"tarjeta-titulo\"><form class=\"filtro-tabla\" method=\"get\" action=\"/panel/productos\">")
                .append("<input type=\"search\" name=\"q\" value=\"").append(esc(s.p("q"))).append("\" placeholder=\"Buscar producto\" aria-label=\"Buscar producto\">")
                .append("<select name=\"estado\" aria-label=\"Estado\" data-autoenviar><option value=\"\">Todos los estados</option>");
        for (EstadoProducto ep : EstadoProducto.values()) {
            c.append("<option value=\"").append(ep.name()).append("\"").append(ep.name().equals(estado) ? " selected" : "").append(">")
                    .append(ep.etiqueta()).append("</option>");
        }
        c.append("</select><button class=\"btn btn-secundario\" type=\"submit\">Filtrar</button></form>")
                .append("<a class=\"btn btn-primario\" href=\"/panel/productos/nuevo\">+ Agregar producto</a></div>");

        if (todos.isEmpty()) {
            c.append("<section class=\"vacio tarjeta\"><div class=\"vacio-icono\">📦</div><h2>Aún no tienes productos</h2>")
                    .append("<p>Publica tu primer producto o servicio para que los clientes lo encuentren.</p>")
                    .append("<a class=\"btn btn-primario\" href=\"/panel/productos/nuevo\">Agregar producto</a></section>");
            return html(s, ctx, "Mis productos", "productos", c.toString());
        }
        c.append("<p class=\"tenue\">").append(todos.stream().filter(Producto::estaActivo).count()).append(" activos · ")
                .append(todos.stream().filter(x -> !x.estaActivo()).count()).append(" en borrador. Los borradores no son visibles para los clientes.</p>");
        c.append("<div class=\"tabla-envoltura\"><table class=\"tabla\"><thead><tr><th>Producto</th><th class=\"num\">Precio</th><th>Promoción</th>")
                .append("<th class=\"num\">Disponibles</th><th>Estado</th><th>Acciones</th></tr></thead><tbody>");
        for (Producto x : lista) {
            c.append("<tr><td><div class=\"celda-producto\">").append(Vistas.imagen(x, "mini")).append("<div><strong>").append(esc(x.getNombre()))
                    .append("</strong><br><span class=\"tenue\">").append(esc(x.getCategoria().etiqueta())).append("</span></div></div></td>")
                    .append("<td class=\"num\">").append(x.tienePromocion() ? "<s class=\"tenue\">" + pesos(x.getPrecio()) + "</s><br><strong>" + pesos(x.precioFinal()) + "</strong>" : pesos(x.getPrecio()))
                    .append("</td><td>").append(Vistas.descuento(x.getDescuentoPct())).append("</td>")
                    .append("<td class=\"num\">").append(x.getStock() == 0 ? "<span class=\"insignia insignia-rojo\">Agotado</span>" : x.getStock()).append("</td>")
                    .append("<td>").append(Vistas.insignia(x.getEstado())).append("</td><td><div class=\"acciones\">")
                    .append("<a class=\"btn btn-secundario btn-pequeno\" href=\"/panel/productos/editar?id=").append(x.getId()).append("\">Editar</a>")
                    .append(formAccion("/panel/productos/estado", x.getId(), x.estaActivo() ? "Pasar a borrador" : "Publicar", "btn-secundario", null))
                    .append(formAccion("/panel/productos/eliminar", x.getId(), "Eliminar", "btn-peligro", "¿Eliminar " + x.getNombre() + "? Esta acción no se puede deshacer."))
                    .append("</div></td></tr>");
        }
        if (lista.isEmpty()) {
            c.append("<tr><td colspan=\"6\" class=\"tenue\" style=\"text-align:center;padding:24px\">Ningún producto coincide con el filtro.</td></tr>");
        }
        c.append("</tbody></table></div>");
        return html(s, ctx, "Mis productos", "productos", c.toString());
    }

    private static String formAccion(String accion, int id, String texto, String clase, String confirmar) {
        return "<form method=\"post\" action=\"" + accion + "\"" + (confirmar != null ? " data-confirmar=\"" + esc(confirmar) + "\"" : "")
                + "><input type=\"hidden\" name=\"id\" value=\"" + id + "\"><button class=\"btn " + clase + " btn-pequeno\" type=\"submit\">"
                + esc(texto) + "</button></form>";
    }

    private Respuesta formularioProducto(Solicitud s, Integer id, Formulario f) {
        Contexto ctx = contextoAprobado(s);
        if (f == null) {
            if (id != null) {
                Producto x = p.productos().propio(ctx.usuario(), id);
                Map<String, String> v = new LinkedHashMap<>();
                v.put("id", String.valueOf(x.getId()));
                v.put("nombre", x.getNombre());
                v.put("descripcion", x.getDescripcion());
                v.put("precio", String.valueOf(x.getPrecio()));
                v.put("categoria", x.getCategoria().name());
                v.put("stock", String.valueOf(x.getStock()));
                v.put("imagenUrl", x.getImagenUrl());
                v.put("descuento", String.valueOf(x.getDescuentoPct()));
                v.put("estado", x.getEstado().name());
                f = Formulario.con(v);
            } else {
                f = Formulario.vacio().poner("categoria", ctx.negocio().getCategoria().name()).poner("estado", "ACTIVO").poner("descuento", "0").poner("stock", "1");
            }
        }
        boolean nuevo = f.v("id").isEmpty();
        Map<String, String> estados = new LinkedHashMap<>();
        estados.put("ACTIVO", "Activo: visible para los clientes");
        estados.put("BORRADOR", "Borrador: solo lo ves tú");
        String c = "<section class=\"tarjeta\">" + Vistas.alertaFormulario(f)
                + "<form method=\"post\" action=\"/panel/productos/guardar\" novalidate><input type=\"hidden\" name=\"id\" value=\"" + esc(f.v("id")) + "\">"
                + campo(f, "text", "nombre", "Nombre del producto o servicio", "Ej. Kit de cerámica", "")
                + Vistas.areaTexto(f, "descripcion", "Descripción", "Materiales, tamaño, qué incluye…", 3)
                + "<div class=\"fila-3\">"
                + campo(f, "text", "precio", "Precio (COP)", "Ej. 68.000", "inputmode=\"numeric\"")
                + campo(f, "number", "stock", "Unidades disponibles", "Ej. 10", "min=\"0\"")
                + campo(f, "number", "descuento", "Promoción (% de descuento)", "0 = sin promoción", "min=\"0\" max=\"90\"")
                + "</div><div class=\"fila\">"
                + Vistas.seleccion(f, "categoria", "Categoría", Vistas.opcionesCategorias(), null)
                + Vistas.seleccion(f, "estado", "Estado de publicación", estados, null)
                + "</div>"
                + campo(f, "url", "imagenUrl", "Imagen (enlace, opcional)", "https://…/foto.jpg", "")
                + "<p class=\"ayuda\" style=\"margin-top:-8px\">Si no agregas imagen se mostrará el ícono de la categoría.</p>"
                + "<div class=\"acciones\" style=\"margin-top:16px\"><button class=\"btn btn-primario\" type=\"submit\">"
                + (nuevo ? "Publicar producto" : "Guardar cambios") + "</button><a class=\"btn btn-secundario\" href=\"/panel/productos\">Cancelar</a></div>"
                + "</form></section>";
        return html(s, ctx, nuevo ? "Agregar producto" : "Editar producto", "productos", c);
    }

    private Respuesta guardarProducto(Solicitud s) {
        Contexto ctx = contextoAprobado(s);
        Integer id = s.p("id").isEmpty() ? null : s.entero("id", -1);
        DatosProducto d = new DatosProducto(s.p("nombre"), s.p("descripcion"), s.p("precio"), s.p("categoria"), s.p("stock"),
                s.p("imagenUrl"), s.p("descuento"), s.p("estado"));
        try {
            Producto x = p.productos().guardar(ctx.usuario(), id, d);
            s.sesion().flash("exito", (id == null ? "Publicamos " : "Actualizamos ") + x.getNombre()
                    + (x.estaActivo() ? "." : " como borrador (no visible para clientes)."));
            return Respuesta.redirigir("/panel/productos");
        } catch (ErrorValidacion e) {
            return formularioProducto(s, id, Formulario.de(s).conErrores(e.getErrores()));
        }
    }

    private Respuesta estadoProducto(Solicitud s) {
        Contexto ctx = contextoAprobado(s);
        Producto x = p.productos().alternarEstado(ctx.usuario(), s.entero("id", -1));
        s.sesion().flash("exito", x.getNombre() + (x.estaActivo() ? " ahora está publicado." : " pasó a borrador."));
        return Respuesta.redirigir(s.volver("/panel/productos"));
    }

    private Respuesta eliminarProducto(Solicitud s) {
        Contexto ctx = contexto(s);
        Producto x = p.productos().propio(ctx.usuario(), s.entero("id", -1));
        p.productos().eliminar(ctx.usuario(), x.getId());
        s.sesion().flash("info", "Eliminamos " + x.getNombre() + ".");
        return Respuesta.redirigir("/panel/productos");
    }

    // ------------------------------------------------------------------ ofertas y bonos

    private Respuesta ofertas(Solicitud s, Formulario f) {
        Contexto ctx = contextoAprobado(s);
        int id = ctx.negocio().getId();
        List<Producto> promos = p.productos().deEmprendimiento(id).stream().filter(Producto::tienePromocion).toList();
        List<Cupon> bonos = p.cupones().deEmprendimiento(id);
        StringBuilder c = new StringBuilder();

        c.append("<section class=\"tarjeta\"><div class=\"tarjeta-titulo\"><div><h2>Productos en promoción</h2>")
                .append("<p class=\"tenue\" style=\"margin:0\">El descuento se configura en cada producto.</p></div>")
                .append("<a class=\"btn btn-secundario\" href=\"/panel/productos\">Gestionar productos</a></div>");
        if (promos.isEmpty()) {
            c.append("<p class=\"tenue\">No tienes productos en promoción. Edita un producto y agrégale un porcentaje de descuento.</p>");
        } else {
            c.append("<div class=\"tabla-envoltura\"><table class=\"tabla\"><thead><tr><th>Producto</th><th>Descuento</th><th class=\"num\">Precio normal</th>")
                    .append("<th class=\"num\">Precio con promoción</th><th>Estado</th><th></th></tr></thead><tbody>");
            for (Producto x : promos) {
                c.append("<tr><td><strong>").append(esc(x.getNombre())).append("</strong></td><td>").append(Vistas.descuento(x.getDescuentoPct()))
                        .append("</td><td class=\"num\">").append(pesos(x.getPrecio())).append("</td><td class=\"num\"><strong>").append(pesos(x.precioFinal()))
                        .append("</strong></td><td>").append(Vistas.insignia(x.getEstado())).append("</td><td><a class=\"btn btn-secundario btn-pequeno\" href=\"/panel/productos/editar?id=")
                        .append(x.getId()).append("\">Editar</a></td></tr>");
            }
            c.append("</tbody></table></div>");
        }
        c.append("</section>");

        c.append("<section class=\"tarjeta\"><h2>Crear bono o cupón</h2><p class=\"tenue\">Los clientes escriben el código en su carrito y reciben el descuento sobre tus productos.</p>")
                .append(Vistas.alertaFormulario(f))
                .append("<form method=\"post\" action=\"/panel/ofertas/crear\" novalidate><div class=\"fila-3\">")
                .append(campo(f, "text", "codigo", "Código", "Ej. BIENVENIDO10", "style=\"text-transform:uppercase\""))
                .append(campo(f, "number", "descuento", "Descuento (%)", "Entre 5 y 90", "min=\"5\" max=\"90\""))
                .append(campo(f, "date", "vence", "Válido hasta", "", "min=\"" + LocalDate.now() + "\""))
                .append("</div>").append(campo(f, "text", "descripcionBono", "Descripción", "Ej. Bono de bienvenida en toda la tienda", ""))
                .append("<button class=\"btn btn-primario\" type=\"submit\">Crear bono</button></form></section>");

        c.append("<section class=\"tarjeta\"><h2>Mis bonos</h2>");
        if (bonos.isEmpty()) {
            c.append("<p class=\"tenue\">Aún no has creado bonos.</p>");
        } else {
            LocalDate hoy = LocalDate.now();
            c.append("<div class=\"tabla-envoltura\"><table class=\"tabla\"><thead><tr><th>Código</th><th>Descripción</th><th>Descuento</th><th>Vence</th>")
                    .append("<th class=\"num\">Usos</th><th>Estado</th><th></th></tr></thead><tbody>");
            for (Cupon b : bonos) {
                String est = b.estaVigente(hoy) ? Vistas.insignia("Vigente", "verde")
                        : !b.isActivo() ? Vistas.insignia("Pausado", "gris") : Vistas.insignia("Vencido", "rojo");
                c.append("<tr><td><code><strong>").append(esc(b.getCodigo())).append("</strong></code></td><td>").append(esc(b.getDescripcion()))
                        .append("</td><td>").append(b.getDescuentoPct()).append("%</td><td>").append(Vistas.fecha(b.getVence()))
                        .append("</td><td class=\"num\">").append(b.getUsos()).append("</td><td>").append(est).append("</td><td>")
                        .append(formAccion("/panel/ofertas/estado", b.getId(), b.isActivo() ? "Pausar" : "Activar", "btn-secundario", null))
                        .append("</td></tr>");
            }
            c.append("</tbody></table></div>");
        }
        c.append("</section>");
        return html(s, ctx, "Ofertas y bonos", "ofertas", c.toString());
    }

    private Respuesta crearBono(Solicitud s) {
        Contexto ctx = contextoAprobado(s);
        try {
            Cupon b = p.cupones().crear(ctx.usuario(), s.p("codigo"), s.p("descuento"), s.p("descripcionBono"), s.p("vence"));
            s.sesion().flash("exito", "Creamos el bono " + b.getCodigo() + ".");
            return Respuesta.redirigir("/panel/ofertas");
        } catch (ErrorValidacion e) {
            return ofertas(s, Formulario.de(s).conErrores(e.getErrores()));
        }
    }

    private Respuesta estadoBono(Solicitud s) {
        Contexto ctx = contextoAprobado(s);
        Cupon b = p.cupones().alternar(ctx.usuario(), s.entero("id", -1));
        s.sesion().flash("exito", "El bono " + b.getCodigo() + (b.isActivo() ? " está activo." : " quedó pausado."));
        return Respuesta.redirigir("/panel/ofertas");
    }

    // ------------------------------------------------------------------ pedidos

    private Respuesta pedidos(Solicitud s) {
        Contexto ctx = contextoAprobado(s);
        List<Pedido> lista = p.pedidos().deEmprendimiento(ctx.negocio().getId());
        StringBuilder c = new StringBuilder();
        if (lista.isEmpty()) {
            c.append("<section class=\"vacio tarjeta\"><div class=\"vacio-icono\">🧾</div><h2>Aún no tienes pedidos</h2>")
                    .append("<p>Crea promociones y bonos para atraer a tus primeros clientes.</p></section>");
            return html(s, ctx, "Pedidos", "pedidos", c.toString());
        }
        c.append("<p class=\"tenue\">Contacta al cliente para coordinar la entrega y el pago en efectivo, y actualiza el estado del pedido.</p>");
        c.append("<div class=\"tabla-envoltura\"><table class=\"tabla\"><thead><tr><th>Pedido</th><th>Cliente</th><th>Productos</th>")
                .append("<th class=\"num\">Total</th><th>Estado</th><th>Actualizar</th></tr></thead><tbody>");
        for (Pedido x : lista) {
            String cliente = p.auth().porId(x.getClienteId()).map(Usuario::getNombre).orElse("Cliente");
            c.append("<tr><td><strong>#").append(x.getNumero()).append("</strong><br><span class=\"tenue\">").append(Vistas.fechaHora(x.getFecha()))
                    .append("</span></td><td>").append(esc(cliente)).append("<br><span class=\"tenue\">📞 ").append(esc(x.getTelefonoContacto()))
                    .append("<br>📍 ").append(esc(x.getDireccionEntrega())).append("</span>")
                    .append(x.getNota() == null || x.getNota().isBlank() ? "" : "<br><em>“" + esc(x.getNota()) + "”</em>")
                    .append("</td><td><ul class=\"subtabla\">");
            for (ItemPedido i : x.getItems()) {
                c.append("<li>").append(i.cantidad()).append(" × ").append(esc(i.nombre())).append("</li>");
            }
            c.append("</ul>").append(x.getCupon() != null ? "<span class=\"tenue\">Bono " + esc(x.getCupon()) + "</span>" : "")
                    .append("</td><td class=\"num\"><strong>").append(pesos(x.total())).append("</strong><br><span class=\"tenue\">Efectivo</span></td><td>")
                    .append(Vistas.insignia(x.getEstado())).append("</td><td>");
            if (x.getEstado() == EstadoPedido.RECIBIDO || x.getEstado() == EstadoPedido.CONFIRMADO) {
                c.append("<div class=\"acciones\">");
                if (x.getEstado() == EstadoPedido.RECIBIDO) {
                    c.append(formEstado(x, EstadoPedido.CONFIRMADO, "Confirmar", "btn-verde", null));
                } else {
                    c.append(formEstado(x, EstadoPedido.ENTREGADO, "Marcar entregado", "btn-verde", null));
                }
                c.append(formEstado(x, EstadoPedido.CANCELADO, "Cancelar", "btn-peligro", "¿Cancelar el pedido #" + x.getNumero() + "? Las unidades vuelven a tu inventario."))
                        .append("</div>");
            } else {
                c.append("<span class=\"tenue\">—</span>");
            }
            c.append("</td></tr>");
        }
        c.append("</tbody></table></div>");
        return html(s, ctx, "Pedidos", "pedidos", c.toString());
    }

    private static String formEstado(Pedido x, EstadoPedido e, String texto, String clase, String confirmar) {
        return "<form method=\"post\" action=\"/panel/pedidos/estado\"" + (confirmar != null ? " data-confirmar=\"" + esc(confirmar) + "\"" : "")
                + "><input type=\"hidden\" name=\"numero\" value=\"" + x.getNumero() + "\"><input type=\"hidden\" name=\"estado\" value=\"" + e.name()
                + "\"><button class=\"btn " + clase + " btn-pequeno\" type=\"submit\">" + esc(texto) + "</button></form>";
    }

    private Respuesta estadoPedido(Solicitud s) {
        Contexto ctx = contextoAprobado(s);
        EstadoPedido nuevo;
        try {
            nuevo = EstadoPedido.valueOf(s.p("estado"));
        } catch (IllegalArgumentException e) {
            nuevo = null;
        }
        Pedido x = p.pedidos().cambiarEstado(ctx.usuario(), s.entero("numero", -1), nuevo);
        s.sesion().flash("exito", "El pedido #" + x.getNumero() + " quedó " + x.getEstado().etiqueta().toLowerCase() + ".");
        return Respuesta.redirigir("/panel/pedidos");
    }
}
