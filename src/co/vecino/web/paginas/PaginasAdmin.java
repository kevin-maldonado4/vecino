package co.vecino.web.paginas;

import co.vecino.modelo.Emprendimiento;
import co.vecino.modelo.EstadoEmprendimiento;
import co.vecino.modelo.EstadoReporte;
import co.vecino.modelo.Reporte;
import co.vecino.modelo.Rol;
import co.vecino.modelo.Usuario;
import co.vecino.servicio.ErrorValidacion;
import co.vecino.servicio.Plataforma;
import co.vecino.web.Respuesta;
import co.vecino.web.Router;
import co.vecino.web.Solicitud;
import co.vecino.web.Vistas;
import co.vecino.web.Vistas.ItemMenu;

import java.util.List;

import static co.vecino.web.Vistas.esc;

/** Panel del administrador: solicitudes de negocios (HU-05) y validación de reportes (HU-03). */
public class PaginasAdmin {
    private final Plataforma p;

    public PaginasAdmin(Plataforma p) {
        this.p = p;
    }

    public void registrar(Router r) {
        r.get("/admin", s -> solicitudes(s, null, null));
        r.post("/admin/aprobar", this::aprobar);
        r.post("/admin/rechazar", this::rechazar);
        r.get("/admin/emprendimientos", this::emprendimientos);
        r.get("/admin/reportes", this::reportes);
        r.post("/admin/reportes/resolver", this::resolver);
    }

    private List<ItemMenu> menu() {
        return List.of(
                new ItemMenu("solicitudes", "📥", "Solicitudes", "/admin", p.emprendimientos().pendientes().size()),
                new ItemMenu("emprendimientos", "🏪", "Emprendimientos", "/admin/emprendimientos", 0),
                new ItemMenu("reportes", "🚩", "Reportes", "/admin/reportes", p.reportes().abiertos()));
    }

    private Respuesta html(Solicitud s, String titulo, String activo, String contenido) {
        return Respuesta.html(Vistas.panel(s, titulo, activo, menu(), contenido));
    }

    /**
     * HU-05: criterio 1 lista de solicitudes con botón "Ver detalle"; criterio 2 ventana con la
     * información del formulario; criterio 3 botones Aprobar y Denegar (este último con motivo).
     */
    private Respuesta solicitudes(Solicitud s, Integer conError, String error) {
        s.requerir(Rol.ADMINISTRADOR);
        List<Emprendimiento> pend = p.emprendimientos().pendientes();
        StringBuilder c = new StringBuilder();
        c.append("<p class=\"tenue\">Revisa la información de cada negocio antes de autorizar que publique productos y ofertas.</p>");
        if (pend.isEmpty()) {
            c.append("<section class=\"vacio tarjeta\"><div class=\"vacio-icono\">🎉</div><h2>No hay solicitudes pendientes</h2>")
                    .append("<p>Cuando un emprendedor se registre, su solicitud aparecerá aquí.</p></section>");
            return html(s, "Solicitudes de emprendimientos", "solicitudes", c.toString());
        }
        c.append("<div class=\"tabla-envoltura\"><table class=\"tabla\"><thead><tr><th>Negocio</th><th>Categoría</th><th>Localidad</th>")
                .append("<th>Enviada</th><th>Estado</th><th></th></tr></thead><tbody>");
        for (Emprendimiento e : pend) {
            c.append("<tr><td><div class=\"celda-producto\">").append(Vistas.mosaico(e.getCategoria(), "mini", e.getNombre()))
                    .append("<strong>").append(esc(e.getNombre())).append("</strong></div></td><td>").append(esc(e.getCategoria().etiqueta()))
                    .append("</td><td>").append(esc(e.getLocalidad())).append("</td><td>").append(Vistas.fecha(e.getFechaSolicitud()))
                    .append("</td><td>").append(Vistas.insignia(e.getEstado())).append("</td><td>")
                    .append("<button class=\"btn btn-secundario btn-pequeno\" type=\"button\" data-abrir=\"detalle-").append(e.getId())
                    .append("\">Ver detalle</button></td></tr>");
        }
        c.append("</tbody></table></div>");
        for (Emprendimiento e : pend) {
            c.append(dialogo(e, conError != null && conError == e.getId() ? error : null));
        }
        return html(s, "Solicitudes de emprendimientos", "solicitudes", c.toString());
    }

    private String dialogo(Emprendimiento e, String error) {
        Usuario dueno = p.auth().porId(e.getPropietarioId()).orElse(null);
        return "<dialog id=\"detalle-" + e.getId() + "\" aria-labelledby=\"titulo-" + e.getId() + "\"" + (error != null ? " data-abrir-al-cargar" : "") + ">"
                + "<div class=\"dialogo-cabecera\"><h2 id=\"titulo-" + e.getId() + "\">" + esc(e.getNombre()) + "</h2>"
                + "<button class=\"cerrar\" type=\"button\" data-cerrar aria-label=\"Cerrar\">×</button></div>"
                + "<div class=\"dialogo-cuerpo\"><div class=\"datos\">"
                + PaginasEmprendedor.dato("Emprendedor", dueno == null ? "" : dueno.getNombre() + " (" + dueno.getCorreo() + ")")
                + PaginasEmprendedor.dato("Categoría", e.getCategoria().etiqueta())
                + PaginasEmprendedor.dato("Tipo de productos", e.getTipoProductos())
                + PaginasEmprendedor.dato("Ubicación", e.getDireccion() + ", " + e.getLocalidad())
                + PaginasEmprendedor.dato("Teléfono", e.getTelefono())
                + PaginasEmprendedor.dato("Correo del negocio", e.getCorreoContacto())
                + PaginasEmprendedor.dato("Horario", e.getHorario())
                + PaginasEmprendedor.dato("Redes sociales", e.getRedSocial())
                + "</div><div style=\"margin-top:16px\">" + PaginasEmprendedor.dato("Descripción", e.getDescripcion()) + "</div></div>"
                + "<div class=\"dialogo-pie\">"
                + (error != null ? "<div class=\"alerta alerta-error\">" + esc(error) + "</div>" : "")
                + "<form method=\"post\" action=\"/admin/rechazar\" novalidate><input type=\"hidden\" name=\"id\" value=\"" + e.getId() + "\">"
                + "<div class=\"campo" + (error != null ? " con-error" : "") + "\"><label for=\"motivo-" + e.getId() + "\">Motivo (obligatorio para denegar)</label>"
                + "<textarea id=\"motivo-" + e.getId() + "\" name=\"motivo\" rows=\"2\" placeholder=\"Explica al emprendedor qué debe corregir\"></textarea></div>"
                + "<div class=\"acciones\" style=\"justify-content:flex-end\"><button class=\"btn btn-peligro\" type=\"submit\">Denegar</button>"
                + "<button class=\"btn btn-verde\" type=\"submit\" formaction=\"/admin/aprobar\">Aprobar</button></div></form></div></dialog>";
    }

    private Respuesta aprobar(Solicitud s) {
        s.requerir(Rol.ADMINISTRADOR);
        Emprendimiento e = p.emprendimientos().aprobar(s.entero("id", -1));
        s.sesion().flash("exito", e.getNombre() + " fue aprobado. Ya puede publicar productos y ofertas.");
        return Respuesta.redirigir("/admin");
    }

    private Respuesta rechazar(Solicitud s) {
        s.requerir(Rol.ADMINISTRADOR);
        int id = s.entero("id", -1);
        try {
            Emprendimiento e = p.emprendimientos().rechazar(id, s.p("motivo"));
            s.sesion().flash("info", "Se denegó la solicitud de " + e.getNombre() + ". El emprendedor verá el motivo en su panel.");
            return Respuesta.redirigir("/admin");
        } catch (ErrorValidacion err) {
            String msg = err.getErrores().getOrDefault("motivo", err.getMessage());
            return solicitudes(s, id, msg);
        }
    }

    private Respuesta emprendimientos(Solicitud s) {
        s.requerir(Rol.ADMINISTRADOR);
        EstadoEmprendimiento filtro = null;
        try {
            filtro = s.p("estado").isEmpty() ? null : EstadoEmprendimiento.valueOf(s.p("estado"));
        } catch (IllegalArgumentException ignorada) {
            // filtro inválido: se muestran todos
        }
        StringBuilder c = new StringBuilder("<div class=\"categorias\" style=\"margin-bottom:16px\">");
        c.append("<a class=\"chip-cat").append(filtro == null ? " activo" : "").append("\" href=\"/admin/emprendimientos\">Todos</a>");
        for (EstadoEmprendimiento x : EstadoEmprendimiento.values()) {
            c.append("<a class=\"chip-cat").append(x == filtro ? " activo" : "").append("\" href=\"/admin/emprendimientos?estado=").append(x.name())
                    .append("\">").append(esc(x.etiqueta())).append("</a>");
        }
        c.append("</div><div class=\"tabla-envoltura\"><table class=\"tabla\"><thead><tr><th>Negocio</th><th>Categoría</th><th>Localidad</th>")
                .append("<th class=\"num\">Productos</th><th class=\"num\">Visitas</th><th>Estado</th><th>Observación</th></tr></thead><tbody>");
        for (Emprendimiento e : p.emprendimientos().todos(filtro)) {
            c.append("<tr><td><a href=\"/emprendimiento?id=").append(e.getId()).append("\"><strong>").append(esc(e.getNombre())).append("</strong></a></td><td>")
                    .append(esc(e.getCategoria().etiqueta())).append("</td><td>").append(esc(e.getLocalidad())).append("</td><td class=\"num\">")
                    .append(p.productos().deEmprendimiento(e.getId()).size()).append("</td><td class=\"num\">").append(e.getVisitas())
                    .append("</td><td>").append(Vistas.insignia(e.getEstado())).append("</td><td class=\"tenue\">")
                    .append(esc(e.getMotivoRechazo() == null ? "" : e.getMotivoRechazo())).append("</td></tr>");
        }
        c.append("</tbody></table></div>");
        return html(s, "Emprendimientos", "emprendimientos", c.toString());
    }

    private Respuesta reportes(Solicitud s) {
        s.requerir(Rol.ADMINISTRADOR);
        List<Reporte> lista = p.reportes().todos();
        StringBuilder c = new StringBuilder("<p class=\"tenue\">Reportes enviados por los clientes sobre los negocios publicados.</p>");
        if (lista.isEmpty()) {
            c.append("<section class=\"vacio tarjeta\"><div class=\"vacio-icono\">✅</div><h2>No hay reportes</h2></section>");
            return html(s, "Reportes de negocios", "reportes", c.toString());
        }
        c.append("<div class=\"tabla-envoltura\"><table class=\"tabla\"><thead><tr><th>Negocio</th><th>Reportado por</th><th>Motivo</th>")
                .append("<th>Fecha</th><th>Estado</th><th>Acción</th></tr></thead><tbody>");
        for (Reporte r : lista) {
            String negocio = p.emprendimientos().porId(r.getEmprendimientoId()).map(Emprendimiento::getNombre).orElse("—");
            String cliente = p.auth().porId(r.getClienteId()).map(Usuario::getNombre).orElse("—");
            c.append("<tr><td><a href=\"/emprendimiento?id=").append(r.getEmprendimientoId()).append("\">").append(esc(negocio)).append("</a></td><td>")
                    .append(esc(cliente)).append("</td><td>").append(esc(r.getMotivo()))
                    .append(r.getResolucion() != null ? "<br><span class=\"tenue\">Resolución: " + esc(r.getResolucion()) + "</span>" : "")
                    .append("</td><td>").append(Vistas.fecha(r.getFecha())).append("</td><td>").append(Vistas.insignia(r.getEstado())).append("</td><td>");
            if (r.getEstado() == EstadoReporte.ABIERTO) {
                c.append("<form method=\"post\" action=\"/admin/reportes/resolver\" class=\"acciones\"><input type=\"hidden\" name=\"id\" value=\"").append(r.getId())
                        .append("\"><input type=\"text\" name=\"resolucion\" placeholder=\"Nota (opcional)\" aria-label=\"Nota de resolución\" style=\"min-width:160px\">")
                        .append("<button class=\"btn btn-peligro btn-pequeno\" name=\"valido\" value=\"1\" type=\"submit\">Validar</button>")
                        .append("<button class=\"btn btn-secundario btn-pequeno\" name=\"valido\" value=\"0\" type=\"submit\">Descartar</button></form>");
            } else {
                c.append("<span class=\"tenue\">Resuelto</span>");
            }
            c.append("</td></tr>");
        }
        c.append("</tbody></table></div>");
        return html(s, "Reportes de negocios", "reportes", c.toString());
    }

    private Respuesta resolver(Solicitud s) {
        s.requerir(Rol.ADMINISTRADOR);
        Reporte r = p.reportes().resolver(s.entero("id", -1), "1".equals(s.p("valido")), s.p("resolucion"));
        s.sesion().flash("exito", "El reporte quedó " + r.getEstado().etiqueta().toLowerCase() + ".");
        return Respuesta.redirigir("/admin/reportes");
    }
}
