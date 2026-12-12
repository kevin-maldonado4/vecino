package co.vecino.web.paginas;

import co.vecino.datos.Semilla;
import co.vecino.modelo.Emprendimiento;
import co.vecino.modelo.Rol;
import co.vecino.modelo.Usuario;
import co.vecino.servicio.AuthServicio;
import co.vecino.servicio.DatosEmprendimiento;
import co.vecino.servicio.ErrorValidacion;
import co.vecino.servicio.Plataforma;
import co.vecino.web.Formulario;
import co.vecino.web.Respuesta;
import co.vecino.web.Router;
import co.vecino.web.Solicitud;
import co.vecino.web.Vistas;

import static co.vecino.web.Vistas.campo;
import static co.vecino.web.Vistas.esc;

/** Crear cuenta (HU-02, HU-04), iniciar sesión según el rol (HU-03) y confirmación de registro. */
public class PaginasCuenta {
    private final Plataforma p;

    public PaginasCuenta(Plataforma p) {
        this.p = p;
    }

    public void registrar(Router r) {
        r.get("/login", s -> Respuesta.html(vistaLogin(s, Formulario.de(s))));
        r.post("/login", this::login);
        r.get("/registro", s -> Respuesta.html(vistaRegistro(s, Formulario.de(s).poner("rol",
                "EMPRENDEDOR".equals(s.p("rol")) ? "EMPRENDEDOR" : "CLIENTE"))));
        r.post("/registro", this::registro);
        r.get("/registro/recibido", this::recibido);
        r.post("/logout", s -> {
            s.cerrarSesion();
            s.sesion().flash("info", "Cerraste sesión. ¡Vuelve pronto!");
            return Respuesta.redirigir("/");
        });
        r.get("/recuperar", this::recuperar);
    }

    // ------------------------------------------------------------------ inicio de sesión

    private Respuesta login(Solicitud s) {
        Formulario f = Formulario.de(s);
        try {
            Usuario u = p.auth().iniciarSesion(s.p("correo"), s.crudo("clave"));
            s.iniciarSesion(u, !s.p("recordar").isEmpty());
            s.sesion().flash("exito", "¡Hola de nuevo, " + u.primerNombre() + "! Ingresaste como " + u.getRol().etiqueta().toLowerCase() + ".");
            return Respuesta.redirigir(destino(s.p("siguiente"), u));
        } catch (ErrorValidacion e) {
            return Respuesta.html(vistaLogin(s, f.conErrores(e.getErrores())));
        }
    }

    /** HU-03: cada rol llega a su vista; se respeta la página pedida si es interna. */
    private static String destino(String siguiente, Usuario u) {
        if (siguiente != null && siguiente.startsWith("/") && !siguiente.startsWith("//") && !siguiente.startsWith("/login")) {
            return siguiente;
        }
        return switch (u.getRol()) {
            case CLIENTE -> "/buscar?promo=1";
            case EMPRENDEDOR -> "/panel";
            case ADMINISTRADOR -> "/admin";
        };
    }

    private String vistaLogin(Solicitud s, Formulario f) {
        StringBuilder c = new StringBuilder();
        c.append("<div class=\"acceso\">").append(panelMarca("Bienvenido de nuevo",
                "Ingresa para ver las promociones de tus negocios favoritos, administrar tu emprendimiento o revisar solicitudes."));
        c.append("<div class=\"acceso-form\">").append(pestanas(true));
        c.append("<h1 style=\"font-size:1.5rem\">Iniciar sesión</h1>");
        c.append("<p class=\"tenue\">Tu perfil (cliente, emprendedor o administrador) se reconoce automáticamente con tu cuenta.</p>");
        c.append(flashLocal(s)).append(Vistas.alertaFormulario(f));
        c.append("<form method=\"post\" action=\"/login\" novalidate>");
        c.append("<input type=\"hidden\" name=\"siguiente\" value=\"").append(esc(f.v("siguiente"))).append("\">");
        c.append(campo(f, "email", "correo", "Correo electrónico", "tucorreo@ejemplo.com", "autocomplete=\"email\""));
        c.append(campo(f, "password", "clave", "Contraseña", "Tu contraseña", "autocomplete=\"current-password\""));
        c.append("<div class=\"enlaces-acceso\"><label class=\"check\" style=\"margin:0\"><input type=\"checkbox\" name=\"recordar\" value=\"1\"")
                .append(f.v("recordar").isEmpty() ? "" : " checked").append("> Recordarme</label>")
                .append("<a href=\"/recuperar\">¿Olvidaste tu contraseña?</a></div>");
        c.append("<button class=\"btn btn-primario btn-bloque\" type=\"submit\">Ingresar a mi cuenta</button></form>");
        c.append("<p class=\"legal\">¿No tienes cuenta? <a href=\"/registro\">Créala gratis</a></p>");
        c.append(cuentasDemo());
        c.append("</div></div>");
        return Vistas.paginaSimple(s, "Iniciar sesión", c.toString());
    }

    private static String cuentasDemo() {
        return "<details class=\"demo\"><summary>Cuentas de demostración</summary><table>"
                + fila("Cliente", "cliente@vecino.co", Semilla.CLAVE_CLIENTE)
                + fila("Emprendedor (aprobado)", "barro@vecino.co", Semilla.CLAVE_EMPRENDEDOR)
                + fila("Emprendedor (pendiente)", "cafe@vecino.co", Semilla.CLAVE_EMPRENDEDOR)
                + fila("Emprendedor (rechazado)", "pedro@vecino.co", Semilla.CLAVE_EMPRENDEDOR)
                + fila("Administrador", "admin@vecino.co", Semilla.CLAVE_ADMIN)
                + "</table></details>";
    }

    private static String fila(String rol, String correo, String clave) {
        return "<tr><td>" + rol + "</td><td><code>" + correo + "</code></td><td><code>" + clave + "</code></td></tr>";
    }

    private Respuesta recuperar(Solicitud s) {
        String c = "<div class=\"acceso\">" + panelMarca("¿Olvidaste tu contraseña?", "Te ayudamos a recuperar el acceso a tu cuenta.")
                + "<div class=\"acceso-form\"><h1 style=\"font-size:1.5rem\">Recuperar acceso</h1>"
                + "<p>Escríbenos a <strong>soporte@vecino.co</strong> desde el correo con el que te registraste y te enviaremos un enlace para crear una nueva contraseña.</p>"
                + "<p class=\"tenue\">La recuperación automática por correo está planeada para el alcance a mediano plazo (notificaciones).</p>"
                + "<a class=\"btn btn-primario\" href=\"/login\">Volver a iniciar sesión</a></div></div>";
        return Respuesta.html(Vistas.paginaSimple(s, "Recuperar contraseña", c));
    }

    // ------------------------------------------------------------------ registro

    private Respuesta registro(Solicitud s) {
        Formulario f = Formulario.de(s);
        boolean emprendedor = "EMPRENDEDOR".equals(s.p("rol"));
        try {
            Usuario u;
            if (emprendedor) {
                u = p.auth().registrarEmprendedor(s.p("nombre"), s.p("correo"), s.crudo("clave"), s.crudo("confirmacion"), datosNegocio(s));
            } else {
                u = p.auth().registrarCliente(s.p("nombre"), s.p("correo"), s.crudo("clave"), s.crudo("confirmacion"));
            }
            s.iniciarSesion(u, false);
            if (emprendedor) {
                return Respuesta.redirigir("/registro/recibido");
            }
            s.sesion().flash("exito", "¡Tu cuenta fue creada, " + u.primerNombre() + "! Ya puedes explorar y comprar en Vecino.");
            return Respuesta.redirigir("/buscar?promo=1");
        } catch (ErrorValidacion e) {
            return Respuesta.html(vistaRegistro(s, f.conErrores(e.getErrores())));
        }
    }

    static DatosEmprendimiento datosNegocio(Solicitud s) {
        return new DatosEmprendimiento(s.p("negocio"), s.p("categoria"), s.p("tipoProductos"), s.p("descripcion"),
                s.p("localidad"), s.p("direccion"), s.p("telefono"), s.p("correoContacto"), s.p("horario"), s.p("redSocial"));
    }

    private String vistaRegistro(Solicitud s, Formulario f) {
        boolean emp = "EMPRENDEDOR".equals(f.v("rol"));
        StringBuilder c = new StringBuilder();
        c.append("<div class=\"acceso\">").append(panelMarca("Compra local, apoya a tu vecino",
                "Crea tu cuenta para encontrar bonos y descuentos de los nuevos emprendimientos de Bogotá, o registra tu propio negocio."));
        c.append("<div class=\"acceso-form\">").append(pestanas(false));
        c.append("<h1 style=\"font-size:1.5rem\">Crear cuenta</h1>");
        c.append(Vistas.alertaFormulario(f));
        c.append("<form method=\"post\" action=\"/registro\" novalidate data-registro class=\"").append(emp ? "es-emprendedor" : "").append("\">");
        c.append("<fieldset style=\"border:0;padding:0;margin:0\"><legend class=\"campo\" style=\"padding:0;font-size:.9rem\">¿Cómo quieres usar Vecino?</legend><div class=\"roles\">")
                .append(rol("CLIENTE", "Cliente", "Quiero comprar local", !emp))
                .append(rol("EMPRENDEDOR", "Emprendedor", "Quiero vender mis productos", emp))
                .append("</div></fieldset>");
        c.append(campo(f, "text", "nombre", "Nombre completo", "Ej. Laura Gómez", "autocomplete=\"name\""));
        c.append(campo(f, "email", "correo", "Correo electrónico", "tucorreo@ejemplo.com", "autocomplete=\"email\""));
        c.append("<div class=\"fila\">")
                .append(campo(f, "password", "clave", "Contraseña", "Mínimo " + AuthServicio.CLAVE_MINIMA + " caracteres", "autocomplete=\"new-password\""))
                .append(campo(f, "password", "confirmacion", "Confirmar contraseña", "Repite la contraseña", "autocomplete=\"new-password\""))
                .append("</div><p class=\"ayuda\" style=\"margin-top:-8px;margin-bottom:16px\">Usa letras y números.</p>");

        c.append("<div class=\"solo-emprendedor\"><fieldset><legend>Datos de tu emprendimiento</legend>")
                .append("<p class=\"ayuda\" style=\"margin-top:0;margin-bottom:14px\">El equipo de Vecino revisará esta información antes de habilitar la publicación de productos.</p>")
                .append(formularioNegocio(f))
                .append("</fieldset></div>");

        c.append("<button class=\"btn btn-primario btn-bloque\" type=\"submit\">Registrarme</button></form>");
        c.append("<p class=\"legal\">Al registrarte aceptas los términos de uso y la política de tratamiento de datos personales (Ley 1581 de 2012).</p>");
        c.append("</div></div>");
        return Vistas.paginaSimple(s, "Crear cuenta", c.toString());
    }

    /** Campos del negocio, compartidos entre el registro y la edición en el panel. */
    static String formularioNegocio(Formulario f) {
        return campo(f, "text", "negocio", "Nombre comercial", "Ej. Barro & Alma", "")
                + "<div class=\"fila\">"
                + Vistas.seleccion(f, "categoria", "Categoría", Vistas.opcionesCategorias(), "Selecciona…")
                + campo(f, "text", "tipoProductos", "Tipo de productos o servicios", "Ej. Cerámica artesanal", "")
                + "</div>"
                + Vistas.areaTexto(f, "descripcion", "Descripción", "Cuéntales a los clientes qué hace especial a tu negocio (mínimo 20 caracteres)", 3)
                + "<div class=\"fila\">"
                + Vistas.seleccion(f, "localidad", "Localidad en Bogotá", Vistas.opcionesLocalidades(), "Selecciona…")
                + campo(f, "text", "direccion", "Dirección", "Ej. Calle 57 # 9-21", "")
                + "</div><div class=\"fila\">"
                + campo(f, "tel", "telefono", "Teléfono de contacto", "Ej. 310 456 7890", "autocomplete=\"tel\"")
                + campo(f, "email", "correoContacto", "Correo del negocio (opcional)", "negocio@correo.com", "")
                + "</div><div class=\"fila\">"
                + campo(f, "text", "horario", "Horario de atención (opcional)", "Ej. Lunes a sábado, 9 a. m. a 6 p. m.", "")
                + campo(f, "text", "redSocial", "Red social (opcional)", "Ej. @minegocio", "")
                + "</div>";
    }

    private static String rol(String valor, String titulo, String texto, boolean marcado) {
        return "<div class=\"rol\"><input type=\"radio\" id=\"rol-" + valor + "\" name=\"rol\" value=\"" + valor + "\"" + (marcado ? " checked" : "")
                + "><label for=\"rol-" + valor + "\"><strong>" + titulo + "</strong><span>" + texto + "</span></label></div>";
    }

    /** HU-04 criterio 2 y revisión del prototipo "Registro recibido". */
    private Respuesta recibido(Solicitud s) {
        Usuario u = s.requerir(Rol.EMPRENDEDOR);
        Emprendimiento e = p.emprendimientos().dePropietario(u).orElse(null);
        if (e == null) {
            return Respuesta.redirigir("/panel");
        }
        String c = "<section class=\"tarjeta confirmacion\" style=\"margin-top:20px\"><div class=\"check-grande\">✓</div>"
                + "<h1>¡Tu emprendimiento ya está en camino!</h1>"
                + "<p class=\"tenue\">Recibimos la solicitud de <strong>" + esc(e.getNombre()) + "</strong>. El equipo de Vecino revisará los datos "
                + "antes de habilitar la publicación de tus productos.</p>"
                + "<div class=\"estado-solicitud\" style=\"text-align:left\"><span class=\"estado-icono\">⏳</span><div><strong>Estado de la solicitud: "
                + esc(e.getEstado().etiqueta()) + "</strong><br><span>La revisión tarda de 1 a 2 días hábiles. Verás el resultado en tu panel "
                + "y, si se aprueba, se habilitarán los menús de productos, ofertas y pedidos.</span></div></div>"
                + "<p class=\"tenue\">Mientras esperas puedes completar o corregir la información de tu negocio.</p>"
                + "<div class=\"acciones\" style=\"justify-content:center\"><a class=\"btn btn-primario\" href=\"/panel\">Ir a mi panel</a>"
                + "<a class=\"btn btn-secundario\" href=\"/panel/negocio/editar\">Editar mis datos</a></div></section>";
        return Respuesta.html(Vistas.pagina(s, "Registro recibido", c));
    }

    // ------------------------------------------------------------------ piezas comunes

    private static String panelMarca(String titulo, String texto) {
        return "<div class=\"acceso-marca\">" + Vistas.marca() + "<h2>" + esc(titulo) + "</h2><p>" + esc(texto) + "</p>"
                + "<div class=\"prueba-social\"><span aria-hidden=\"true\">🤝</span><span><strong>Más de 2.000 personas</strong> ya compran local con Vecino.</span></div></div>";
    }

    private static String pestanas(boolean login) {
        return "<nav class=\"pestanas\" aria-label=\"Acceso\"><a href=\"/login\" class=\"" + (login ? "activo" : "") + "\">Iniciar sesión</a>"
                + "<a href=\"/registro\" class=\"" + (login ? "" : "activo") + "\">Crear cuenta</a></nav>";
    }

    private static String flashLocal(Solicitud s) {
        String[] f = s.sesion().tomarFlash();
        return f == null ? "" : "<div class=\"alerta alerta-" + f[0] + "\" role=\"status\">" + esc(f[1]) + "</div>";
    }
}
