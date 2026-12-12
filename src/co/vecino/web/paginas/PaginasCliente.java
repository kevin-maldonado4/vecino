package co.vecino.web.paginas;

import co.vecino.modelo.Emprendimiento;
import co.vecino.modelo.ItemPedido;
import co.vecino.modelo.Pedido;
import co.vecino.modelo.Rol;
import co.vecino.modelo.Usuario;
import co.vecino.servicio.ErrorValidacion;
import co.vecino.servicio.PedidoServicio.LineaCarrito;
import co.vecino.servicio.PedidoServicio.ResumenCarrito;
import co.vecino.servicio.Plataforma;
import co.vecino.web.Formulario;
import co.vecino.web.Respuesta;
import co.vecino.web.Router;
import co.vecino.web.Solicitud;
import co.vecino.web.Vistas;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static co.vecino.web.Vistas.esc;
import static co.vecino.web.Vistas.pesos;

/** Carrito, bonos y confirmación de compra en efectivo (HU-08). */
public class PaginasCliente {
    private final Plataforma p;

    public PaginasCliente(Plataforma p) {
        this.p = p;
    }

    public void registrar(Router r) {
        r.get("/carrito", this::carrito);
        r.post("/carrito/agregar", this::agregar);
        r.post("/carrito/actualizar", this::actualizar);
        r.post("/carrito/quitar", this::quitar);
        r.post("/carrito/cupon", this::cupon);
        r.post("/carrito/cupon/quitar", this::quitarCupon);
        r.get("/checkout", s -> checkout(s, Formulario.vacio()));
        r.post("/checkout", this::confirmar);
        r.get("/checkout/cancelar", this::cancelar);
        r.get("/pedido/confirmado", this::confirmado);
        r.get("/mis-pedidos", this::misPedidos);
    }

    private Respuesta agregar(Solicitud s) {
        Usuario u = s.requerir(Rol.CLIENTE);
        int id = s.entero("producto", -1);
        try {
            p.pedidos().agregar(u, id, s.entero("cantidad", 1));
            String nombre = p.productos().porId(id).map(x -> x.getNombre()).orElse("Producto");
            s.sesion().flash("exito", nombre + " se agregó a tu carrito.");
        } catch (ErrorValidacion e) {
            s.sesion().flash("error", e.getMessage());
            return Respuesta.redirigir("/producto?id=" + id);
        }
        return Respuesta.redirigir("/carrito");
    }

    private Respuesta actualizar(Solicitud s) {
        Usuario u = s.requerir(Rol.CLIENTE);
        p.pedidos().actualizar(u, s.entero("producto", -1), s.entero("cantidad", 1));
        return Respuesta.redirigir("/carrito");
    }

    private Respuesta quitar(Solicitud s) {
        Usuario u = s.requerir(Rol.CLIENTE);
        p.pedidos().quitar(u, s.entero("producto", -1));
        s.sesion().flash("info", "Quitamos el producto de tu carrito.");
        return Respuesta.redirigir("/carrito");
    }

    private Respuesta cupon(Solicitud s) {
        Usuario u = s.requerir(Rol.CLIENTE);
        var c = p.pedidos().aplicarCupon(u, s.p("codigo"));
        s.sesion().flash("exito", "Bono " + c.getCodigo() + " aplicado: " + c.getDescuentoPct() + "% de descuento.");
        return Respuesta.redirigir("/carrito");
    }

    private Respuesta quitarCupon(Solicitud s) {
        p.pedidos().quitarCupon(s.requerir(Rol.CLIENTE));
        return Respuesta.redirigir("/carrito");
    }

    private Respuesta carrito(Solicitud s) {
        Usuario u = s.requerir(Rol.CLIENTE);
        ResumenCarrito r = p.pedidos().resumen(u);
        StringBuilder c = new StringBuilder("<h1>Tu carrito</h1>");
        if (r.vacio()) {
            c.append("<section class=\"vacio tarjeta\"><div class=\"vacio-icono\">🛒</div><h2>Tu carrito está vacío</h2>")
                    .append("<p>Descubre productos con descuento de los emprendimientos de Bogotá.</p>")
                    .append("<a class=\"btn btn-primario\" href=\"/buscar?promo=1\">Ver promociones</a></section>");
            return Respuesta.html(Vistas.pagina(s, "Carrito", c.toString()));
        }
        c.append("<div class=\"carrito\"><div>");
        for (Map.Entry<Emprendimiento, List<LineaCarrito>> g : r.porNegocio().entrySet()) {
            c.append("<section class=\"tarjeta grupo-negocio\"><h3>").append(g.getKey().getCategoria().icono()).append(" <a href=\"/emprendimiento?id=")
                    .append(g.getKey().getId()).append("\">").append(esc(g.getKey().getNombre())).append("</a></h3>");
            for (LineaCarrito l : g.getValue()) {
                var pr = l.producto();
                c.append("<div class=\"linea\">").append(Vistas.imagen(pr, "mini"))
                        .append("<div><a href=\"/producto?id=").append(pr.getId()).append("\"><strong>").append(esc(pr.getNombre()))
                        .append("</strong></a><br>").append(Vistas.precio(pr));
                if (pr.tienePromocion()) {
                    c.append(Vistas.descuento(pr.getDescuentoPct()));
                }
                c.append("</div><form class=\"linea-cantidad\" method=\"post\" action=\"/carrito/actualizar\">")
                        .append("<input type=\"hidden\" name=\"producto\" value=\"").append(pr.getId()).append("\">")
                        .append("<label class=\"sr\" for=\"c-").append(pr.getId()).append("\" hidden>Cantidad</label>")
                        .append("<input id=\"c-").append(pr.getId()).append("\" type=\"number\" name=\"cantidad\" min=\"0\" max=\"")
                        .append(pr.getStock()).append("\" value=\"").append(l.cantidad()).append("\" aria-label=\"Cantidad de ")
                        .append(esc(pr.getNombre())).append("\" data-autoenviar>")
                        .append("<noscript><button class=\"btn btn-secundario btn-pequeno\">Actualizar</button></noscript></form>")
                        .append("<div class=\"num\"><strong>").append(pesos(l.subtotal())).append("</strong><form method=\"post\" action=\"/carrito/quitar\">")
                        .append("<input type=\"hidden\" name=\"producto\" value=\"").append(pr.getId()).append("\">")
                        .append("<button class=\"btn btn-texto btn-pequeno\" type=\"submit\">Quitar</button></form></div></div>");
            }
            c.append("</section>");
        }
        c.append("</div>").append(resumen(r, true)).append("</div>");
        return Respuesta.html(Vistas.pagina(s, "Carrito", c.toString()));
    }

    /** Caja de totales; con {@code editable} muestra el formulario del bono y el botón de continuar. */
    private static String resumen(ResumenCarrito r, boolean editable) {
        StringBuilder c = new StringBuilder("<aside class=\"tarjeta resumen\"><h2>Resumen</h2>");
        c.append(fila("Subtotal", pesos(r.subtotalSinPromo()), ""));
        if (r.ahorroPromociones() > 0) {
            c.append(fila("Promociones", "−" + pesos(r.ahorroPromociones()), "ahorro"));
        }
        if (r.cupon() != null) {
            c.append(fila("Bono " + r.cupon().getCodigo() + " (" + r.cupon().getDescuentoPct() + "%)", "−" + pesos(r.descuentoCupon()), "ahorro"));
        }
        c.append("<div class=\"resumen-total\"><span>Total</span><span>").append(pesos(r.total())).append("</span></div>");
        if (editable) {
            if (r.cupon() == null) {
                c.append("<form class=\"cupon-form\" method=\"post\" action=\"/carrito/cupon\">")
                        .append("<input type=\"text\" name=\"codigo\" placeholder=\"Código de bono\" aria-label=\"Código de bono\">")
                        .append("<button class=\"btn btn-secundario\" type=\"submit\">Aplicar</button></form>");
            } else {
                c.append("<form method=\"post\" action=\"/carrito/cupon/quitar\" style=\"margin:10px 0\"><button class=\"btn btn-texto btn-pequeno\">Quitar bono</button></form>");
            }
            c.append("<a class=\"btn btn-primario btn-bloque\" href=\"/checkout\">Continuar con la compra</a>")
                    .append("<p class=\"ayuda\" style=\"text-align:center\">Pago en efectivo al recibir.</p>");
        }
        return c.append("</aside>").toString();
    }

    private static String fila(String a, String b, String clase) {
        return "<div class=\"resumen-fila " + clase + "\"><span>" + esc(a) + "</span><span>" + b + "</span></div>";
    }

    private Respuesta checkout(Solicitud s, Formulario f) {
        Usuario u = s.requerir(Rol.CLIENTE);
        ResumenCarrito r = p.pedidos().resumen(u);
        if (r.vacio()) {
            s.sesion().flash("info", "Tu carrito está vacío.");
            return Respuesta.redirigir("/carrito");
        }
        StringBuilder c = new StringBuilder("<h1>Confirmar compra</h1><div class=\"carrito\"><div>");
        c.append(Vistas.alertaFormulario(f));
        c.append("<form method=\"post\" action=\"/checkout\" novalidate id=\"form-compra\"><section class=\"tarjeta\"><h2>Productos</h2><ul class=\"subtabla\">");
        for (LineaCarrito l : r.lineas()) {
            c.append("<li>").append(l.cantidad()).append(" × ").append(esc(l.producto().getNombre())).append(" — ")
                    .append(esc(l.negocio().getNombre())).append(" · <strong>").append(pesos(l.subtotal())).append("</strong>");
            if (l.producto().tienePromocion()) {
                c.append(" ").append(Vistas.descuento(l.producto().getDescuentoPct()));
            }
            c.append("</li>");
        }
        c.append("</ul>");
        if (r.cupon() != null) {
            c.append("<p class=\"alerta alerta-exito\" style=\"margin:14px 0 0\">🎟️ Bono <strong>").append(esc(r.cupon().getCodigo()))
                    .append("</strong> aplicado: ahorras ").append(pesos(r.descuentoCupon())).append(" adicionales.</p>");
        }
        int negocios = r.porNegocio().size();
        if (negocios > 1) {
            c.append("<p class=\"ayuda\">Tu compra incluye ").append(negocios)
                    .append(" emprendimientos: se generará un pedido para cada uno y cada negocio te contactará.</p>");
        }
        c.append("</section><section class=\"tarjeta\"><h2>Método de pago</h2><div class=\"pago\">")
                .append("<label class=\"elegido\"><input type=\"radio\" name=\"pago\" value=\"EFECTIVO\" checked> 💵 <span><strong>Efectivo contra entrega</strong><br>")
                .append("<span class=\"tenue\">Pagas al recibir tu pedido.</span></span></label>")
                .append("<label class=\"deshabilitado\"><input type=\"radio\" disabled> 💳 <span>Tarjeta, PSE o Nequi<br><span class=\"tenue\">Próximamente (alcance a largo plazo)</span></span></label>")
                .append("</div></section>");
        c.append("<section class=\"tarjeta\"><h2>Datos de entrega</h2>")
                .append(Vistas.campo(f, "text", "direccion", "Dirección de entrega", "Ej. Calle 72 # 10-34, apto 501", "autocomplete=\"street-address\""))
                .append(Vistas.campo(f, "tel", "telefono", "Teléfono de contacto", "Ej. 300 123 4567", "autocomplete=\"tel\""))
                .append(Vistas.areaTexto(f, "nota", "Nota para el emprendimiento (opcional)", "Ej. Tocar el timbre del segundo piso", 2))
                .append("<div class=\"acciones\"><button class=\"btn btn-primario\" type=\"submit\">Confirmar compra</button>")
                .append("<a class=\"btn btn-secundario\" href=\"/checkout/cancelar\">Cancelar</a></div></section></form></div>");
        c.append(resumen(r, false)).append("</div>");
        return Respuesta.html(Vistas.pagina(s, "Confirmar compra", c.toString()));
    }

    private Respuesta confirmar(Solicitud s) {
        Usuario u = s.requerir(Rol.CLIENTE);
        try {
            List<Pedido> pedidos = p.pedidos().confirmar(u, s.p("direccion"), s.p("telefono"), s.p("nota"));
            List<String> nums = new ArrayList<>();
            pedidos.forEach(x -> nums.add(String.valueOf(x.getNumero())));
            return Respuesta.redirigir("/pedido/confirmado?n=" + String.join(",", nums));
        } catch (ErrorValidacion e) {
            return checkout(s, Formulario.de(s).conErrores(e.getErrores()));
        }
    }

    /** HU-08 criterio 3: si se cancela la compra, los productos siguen en el carrito. */
    private Respuesta cancelar(Solicitud s) {
        s.requerir(Rol.CLIENTE);
        s.sesion().flash("info", "Cancelaste la compra. Tus productos siguen guardados en el carrito.");
        return Respuesta.redirigir("/carrito");
    }

    private Respuesta confirmado(Solicitud s) {
        Usuario u = s.requerir(Rol.CLIENTE);
        List<Pedido> pedidos = new ArrayList<>();
        for (String n : s.p("n").split(",")) {
            Pedido x = p.pedidos().porNumero(co.vecino.servicio.Texto.entero(n, -1));
            if (x != null && x.getClienteId() == u.getId()) {
                pedidos.add(x);
            }
        }
        if (pedidos.isEmpty()) {
            return Respuesta.redirigir("/mis-pedidos");
        }
        StringBuilder c = new StringBuilder("<section class=\"tarjeta confirmacion\" style=\"margin-top:20px\"><div class=\"check-grande\">✓</div>")
                .append("<h1>¡Pedido recibido!</h1><p class=\"tenue\">")
                .append(pedidos.size() == 1 ? "El emprendimiento te contactará" : "Cada emprendimiento te contactará")
                .append(" al <strong>").append(esc(pedidos.get(0).getTelefonoContacto()))
                .append("</strong> en las próximas 24 horas para coordinar la entrega y el pago en efectivo.</p>");
        long total = 0;
        for (Pedido x : pedidos) {
            c.append(recibo(x));
            total += x.total();
        }
        if (pedidos.size() > 1) {
            c.append("<p><strong>Total a pagar: ").append(pesos(total)).append("</strong></p>");
        }
        c.append("<div class=\"acciones\" style=\"justify-content:center\"><a class=\"btn btn-primario\" href=\"/buscar\">Seguir explorando</a>")
                .append("<a class=\"btn btn-secundario\" href=\"/mis-pedidos\">Ver mis pedidos</a></div></section>");
        return Respuesta.html(Vistas.pagina(s, "Pedido recibido", c.toString()));
    }

    private String recibo(Pedido x) {
        Emprendimiento e = p.emprendimientos().porId(x.getEmprendimientoId()).orElseThrow();
        StringBuilder c = new StringBuilder("<div class=\"recibo\"><div class=\"recibo-cabecera\"><span>Pedido #").append(x.getNumero())
                .append(" · ").append(esc(e.getNombre())).append("</span>").append(Vistas.insignia(x.getEstado())).append("</div><ul>");
        for (ItemPedido i : x.getItems()) {
            c.append("<li>").append(i.cantidad()).append(" × ").append(esc(i.nombre())).append(" — ").append(pesos(i.subtotal()));
            if (i.tuvoPromocion()) {
                c.append(" <span class=\"tenue\">(antes ").append(pesos(i.precioUnitario() * i.cantidad())).append(")</span>");
            }
            c.append("</li>");
        }
        c.append("</ul>");
        if (x.getCupon() != null) {
            c.append("<p style=\"margin:8px 0 0\">Bono ").append(esc(x.getCupon())).append(": −").append(pesos(x.getDescuentoCupon())).append("</p>");
        }
        c.append("<p style=\"margin:8px 0 0\"><strong>Total: ").append(pesos(x.total())).append("</strong> · ").append(esc(x.getMetodoPago()))
                .append("<br><span class=\"tenue\">").append(Vistas.fechaHora(x.getFecha())).append(" · Entrega en ")
                .append(esc(x.getDireccionEntrega())).append("</span></p></div>");
        return c.toString();
    }

    private Respuesta misPedidos(Solicitud s) {
        Usuario u = s.requerir(Rol.CLIENTE);
        List<Pedido> pedidos = p.pedidos().deCliente(u);
        StringBuilder c = new StringBuilder("<h1>Mis pedidos</h1>");
        if (pedidos.isEmpty()) {
            c.append("<section class=\"vacio tarjeta\"><div class=\"vacio-icono\">📦</div><h2>Aún no tienes pedidos</h2>")
                    .append("<a class=\"btn btn-primario\" href=\"/buscar\">Explorar productos</a></section>");
        } else {
            c.append("<div class=\"rejilla-negocios\">");
            for (Pedido x : pedidos) {
                c.append("<div class=\"tarjeta\" style=\"margin:0\">").append(recibo(x)).append("</div>");
            }
            c.append("</div>");
        }
        return Respuesta.html(Vistas.pagina(s, "Mis pedidos", c.toString()));
    }
}
