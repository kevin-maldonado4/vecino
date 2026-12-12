package co.vecino;

import co.vecino.datos.Repositorio;
import co.vecino.datos.Semilla;
import co.vecino.modelo.Cupon;
import co.vecino.modelo.Emprendimiento;
import co.vecino.modelo.EstadoEmprendimiento;
import co.vecino.modelo.EstadoPedido;
import co.vecino.modelo.Pedido;
import co.vecino.modelo.Producto;
import co.vecino.modelo.Rol;
import co.vecino.modelo.Usuario;
import co.vecino.servicio.DatosEmprendimiento;
import co.vecino.servicio.DatosProducto;
import co.vecino.servicio.ErrorValidacion;
import co.vecino.servicio.PedidoServicio;
import co.vecino.servicio.Plataforma;
import co.vecino.servicio.ProductoServicio;
import co.vecino.web.Servidor;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Pruebas de aceptación de Vecino, una o más por criterio de las historias de usuario.
 * No requiere librerías: se ejecuta con {@code java -cp bin co.vecino.PruebasVecino}.
 */
public final class PruebasVecino {

    @FunctionalInterface
    private interface Prueba {
        void ejecutar() throws Exception;
    }

    private record Caso(String nombre, Prueba prueba) {
    }

    private static final List<Caso> CASOS = new ArrayList<>();
    private static Plataforma p;

    public static void main(String[] args) {
        caso("HU-01 C1/C3: el formulario del negocio exige nombre, categoría, descripción y ubicación", () -> {
            ErrorValidacion e = esperarError(() -> p.auth().registrarEmprendedor("Ana Ruiz", "ana@correo.com", "Clave1234", "Clave1234",
                    new DatosEmprendimiento("", "", "", "", "", "", "", "", "", "")));
            for (String campo : List.of("negocio", "categoria", "descripcion", "localidad", "telefono")) {
                verificar(e.getErrores().containsKey(campo), "Falta error para el campo " + campo);
            }
            verificar(p.auth().porCorreo("ana@correo.com").isEmpty(), "No debe crearse la cuenta si el formulario tiene errores");
        });
        caso("HU-01 C2 / HU-04 C2: la solicitud nueva queda «Pendiente de revisión»", () -> {
            Usuario u = nuevoEmprendedor("nuevo@correo.com", "  cafe   internet ");
            Emprendimiento e = p.emprendimientos().dePropietario(u).orElseThrow();
            igual(EstadoEmprendimiento.PENDIENTE, e.getEstado());
            igual("Cafe internet", e.getNombre()); // nombre normalizado (revisión del prototipo)
        });
        caso("HU-02 C3: campos vacíos o inválidos no permiten avanzar", () -> {
            ErrorValidacion e = esperarError(() -> p.auth().registrarCliente("", "correo-malo", "corta", "otra"));
            verificar(e.getErrores().keySet().containsAll(List.of("nombre", "correo", "clave", "confirmacion")), "Errores: " + e.getErrores());
            ErrorValidacion e2 = esperarError(() -> p.auth().registrarCliente("Juan Pérez", "juan@correo.com", "Clave1234", "Clave9999"));
            igual("Las contraseñas no coinciden.", e2.getErrores().get("confirmacion"));
        });
        caso("HU-02 C2: con datos válidos se crea la cuenta de cliente", () -> {
            Usuario u = p.auth().registrarCliente("juan pérez", "Juan@Correo.com", "Clave1234", "Clave1234");
            igual(Rol.CLIENTE, u.getRol());
            igual("juan@correo.com", u.getCorreo());
            verificar(!u.getHashClave().contains("Clave1234"), "La contraseña no debe guardarse en texto plano");
        });
        caso("HU-02: no se permiten dos cuentas con el mismo correo", () -> {
            ErrorValidacion e = esperarError(() -> p.auth().registrarCliente("Otra Persona", "cliente@vecino.co", "Clave1234", "Clave1234"));
            verificar(e.getErrores().containsKey("correo"), "Debe rechazar el correo repetido");
        });
        caso("HU-03: el inicio de sesión reconoce el rol de la cuenta y rechaza claves erróneas", () -> {
            igual(Rol.ADMINISTRADOR, p.auth().iniciarSesion("admin@vecino.co", Semilla.CLAVE_ADMIN).getRol());
            igual(Rol.EMPRENDEDOR, p.auth().iniciarSesion("BARRO@vecino.co", Semilla.CLAVE_EMPRENDEDOR).getRol());
            esperarError(() -> p.auth().iniciarSesion("cliente@vecino.co", "ClaveIncorrecta1"));
        });
        caso("HU-05 C3: denegar exige un motivo y aprobar cambia el estado", () -> {
            Usuario u = nuevoEmprendedor("revisar@correo.com", "Panadería La Espiga");
            int id = u.getEmprendimientoId();
            esperarError(() -> p.emprendimientos().rechazar(id, ""));
            esperarError(() -> p.emprendimientos().rechazar(id, "corto"));
            igual(EstadoEmprendimiento.APROBADO, p.emprendimientos().aprobar(id).getEstado());
            esperarError(() -> p.emprendimientos().aprobar(id)); // ya fue revisada
        });
        caso("HU-05: un negocio rechazado puede corregir y reenviar a revisión", () -> {
            Usuario u = nuevoEmprendedor("reenviar@correo.com", "Tienda Ejemplo");
            p.emprendimientos().rechazar(u.getEmprendimientoId(), "Falta describir mejor los productos ofrecidos.");
            Emprendimiento e = p.emprendimientos().actualizar(u, negocio("Tienda Ejemplo"));
            igual(EstadoEmprendimiento.PENDIENTE, e.getEstado());
            verificar(e.getMotivoRechazo() == null, "El motivo debe limpiarse al reenviar");
        });
        caso("Restricción: solo negocios aprobados publican productos y bonos", () -> {
            Usuario u = nuevoEmprendedor("pendiente2@correo.com", "Negocio Pendiente");
            esperarError(() -> p.productos().guardar(u, null, producto("Arepa", "5000", "0")));
            esperarError(() -> p.cupones().crear(u, "PRUEBA10", "10", "Bono de prueba", "2099-01-01"));
        });
        caso("HU-06 C3: el emprendedor agrega productos con precio y promoción", () -> {
            Usuario barro = p.auth().porCorreo("barro@vecino.co").orElseThrow();
            Producto x = p.productos().guardar(barro, null, producto("Plato hondo", "$40.000", "25"));
            igual(40000L, x.getPrecio());
            igual(30000L, x.precioFinal());
            verificar(p.productos().deEmprendimiento(barro.getEmprendimientoId()).contains(x), "El producto debe listarse en el panel");
            ErrorValidacion e = esperarError(() -> p.productos().guardar(barro, null, producto("Malo", "abc", "95")));
            verificar(e.getErrores().containsKey("precio") && e.getErrores().containsKey("descuento"), "Errores: " + e.getErrores());
        });
        caso("HU-06: un emprendedor no puede editar productos de otro negocio", () -> {
            Usuario sabor = p.auth().porCorreo("sabor@vecino.co").orElseThrow();
            Producto kit = buscarProducto("Kit de cerámica");
            esperarError(() -> p.productos().guardar(sabor, kit.getId(), producto("Robado", "1000", "0")));
        });
        caso("HU-07 C1/C3: la búsqueda encuentra productos sin importar tildes", () -> {
            List<Producto> r = p.productos().buscar(new ProductoServicio.Filtro("ceramica", null, null, false, ""));
            verificar(r.stream().anyMatch(x -> x.getNombre().equals("Kit de cerámica")), "Debe encontrar «Kit de cerámica»");
        });
        caso("HU-07 C2: un producto inexistente no devuelve resultados", () -> {
            igual(0, p.productos().buscar(new ProductoServicio.Filtro("bicicleta voladora", null, null, false, "")).size());
        });
        caso("HU-07: filtros por localidad y promociones; los borradores no se muestran", () -> {
            List<Producto> chapinero = p.productos().buscar(new ProductoServicio.Filtro("", null, "Chapinero", false, ""));
            verificar(!chapinero.isEmpty() && chapinero.stream().allMatch(x -> p.productos().negocio(x).getLocalidad().equals("Chapinero")), "Filtro localidad");
            verificar(chapinero.stream().noneMatch(x -> x.getNombre().equals("Jarrón terracota")), "El borrador no debe aparecer");
            verificar(p.productos().buscar(new ProductoServicio.Filtro("", null, null, true, "")).stream().allMatch(Producto::tienePromocion), "Filtro promo");
        });
        caso("HU-08 C1: el carrito indica descuentos de promoción y bono", () -> {
            Usuario c = nuevoCliente("compras1@correo.com");
            Producto kit = buscarProducto("Kit de cerámica");
            p.pedidos().agregar(c, kit.getId(), 1);
            Cupon b = p.pedidos().aplicarCupon(c, "bienvenido10");
            PedidoServicio.ResumenCarrito r = p.pedidos().resumen(c);
            igual(68000L, r.subtotalSinPromo());
            igual(13600L, r.ahorroPromociones()); // 20 %
            igual(5440L, r.descuentoCupon());      // 10 % sobre 54.400
            igual(48960L, r.total());
            igual("BIENVENIDO10", b.getCodigo());
        });
        caso("HU-08: un bono de otro negocio o inexistente no se aplica", () -> {
            Usuario c = nuevoCliente("compras2@correo.com");
            p.pedidos().agregar(c, buscarProducto("Kit de cerámica").getId(), 1);
            esperarError(() -> p.pedidos().aplicarCupon(c, "ALMUERZO15"));
            esperarError(() -> p.pedidos().aplicarCupon(c, "NOEXISTE"));
        });
        caso("HU-08 C2/C3: cancelar conserva el carrito; confirmar en efectivo crea un pedido por negocio", () -> {
            Usuario c = nuevoCliente("compras3@correo.com");
            Producto kit = buscarProducto("Kit de cerámica");
            Producto ajiaco = buscarProducto("Ajiaco santafereño");
            int stockAntes = kit.getStock();
            p.pedidos().agregar(c, kit.getId(), 2);
            p.pedidos().agregar(c, ajiaco.getId(), 1);
            ErrorValidacion e = esperarError(() -> p.pedidos().confirmar(c, "", "", ""));
            verificar(e.getErrores().containsKey("direccion"), "Debe pedir la dirección");
            igual(2, c.getCarrito().size()); // la compra no se hizo: el carrito sigue igual
            List<Pedido> pedidos = p.pedidos().confirmar(c, "Calle 1 # 2-3", "3001234567", "");
            igual(2, pedidos.size());
            verificar(pedidos.stream().allMatch(x -> x.getMetodoPago().startsWith("Efectivo")), "Pago en efectivo");
            igual(stockAntes - 2, kit.getStock());
            verificar(c.getCarrito().isEmpty(), "El carrito se vacía al confirmar");
        });
        caso("HU-08: no se puede pedir más unidades de las disponibles", () -> {
            Usuario c = nuevoCliente("compras4@correo.com");
            Producto x = buscarProducto("Cama para gato");
            esperarError(() -> p.pedidos().agregar(c, x.getId(), x.getStock() + 1));
        });
        caso("Pedidos: cancelar un pedido devuelve las unidades al inventario", () -> {
            Usuario c = nuevoCliente("compras5@correo.com");
            Producto taza = buscarProducto("Taza Amanecer");
            int antes = taza.getStock();
            p.pedidos().agregar(c, taza.getId(), 3);
            Pedido ped = p.pedidos().confirmar(c, "Calle 1 # 2-3", "3001234567", "").get(0);
            Usuario barro = p.auth().porCorreo("barro@vecino.co").orElseThrow();
            p.pedidos().cambiarEstado(barro, ped.getNumero(), EstadoPedido.CANCELADO);
            igual(antes, taza.getStock());
        });
        caso("Persistencia: los datos se guardan y se recuperan del archivo", () -> {
            java.nio.file.Path tmp = java.nio.file.Files.createTempFile("vecino", ".dat");
            java.nio.file.Files.delete(tmp);
            Repositorio r1 = Repositorio.desdeArchivo(tmp);
            Semilla.cargar(new Plataforma(r1));
            r1.guardar();
            Repositorio r2 = Repositorio.desdeArchivo(tmp);
            igual(r1.usuarios().size(), r2.usuarios().size());
            verificar(new Plataforma(r2).auth().porCorreo("barro@vecino.co").isPresent(), "Debe recuperar los usuarios");
            java.nio.file.Files.deleteIfExists(tmp);
        });
        caso("Web: las páginas principales responden y aplican el control de acceso por rol", PruebasVecino::pruebasHttp);

        ejecutar();
    }

    // ------------------------------------------------------------------ pruebas HTTP de extremo a extremo

    private static void pruebasHttp() throws Exception {
        Servidor servidor = new Servidor(p);
        int puerto = servidor.iniciar("localhost", 0);
        String base = "http://localhost:" + puerto;
        try {
            HttpClient anonimo = cliente();
            for (String ruta : List.of("/", "/buscar", "/buscar?q=ceramica", "/emprendimientos", "/proyecto", "/login", "/registro",
                    "/estatico/estilos.css", "/estatico/app.js")) {
                igual(200, get(anonimo, base + ruta).statusCode());
            }
            verificar(get(anonimo, base + "/buscar?q=bicicleta").body().contains("No encontramos productos"), "Aviso sin resultados");
            igual(404, get(anonimo, base + "/no-existe").statusCode());
            HttpResponse<String> protegido = get(anonimo, base + "/admin");
            igual(303, protegido.statusCode());
            verificar(protegido.headers().firstValue("Location").orElse("").startsWith("/login"), "Debe pedir iniciar sesión");

            HttpClient cliente = cliente();
            HttpResponse<String> login = post(cliente, base + "/login", Map.of("correo", "cliente@vecino.co", "clave", Semilla.CLAVE_CLIENTE));
            igual(303, login.statusCode());
            igual("/buscar?promo=1", login.headers().firstValue("Location").orElse(""));
            igual(200, get(cliente, base + "/carrito").statusCode());
            igual(303, get(cliente, base + "/admin").statusCode()); // un cliente no entra al panel de administración

            HttpClient admin = cliente();
            post(admin, base + "/login", Map.of("correo", "admin@vecino.co", "clave", Semilla.CLAVE_ADMIN));
            String panel = get(admin, base + "/admin").body();
            verificar(panel.contains("Ver detalle") && panel.contains("Cafe internet"), "El admin debe ver la solicitud pendiente");

            HttpClient emp = cliente();
            post(emp, base + "/login", Map.of("correo", "barro@vecino.co", "clave", Semilla.CLAVE_EMPRENDEDOR));
            String resumen = get(emp, base + "/panel").body();
            verificar(resumen.contains("Mis productos") && resumen.contains("Pedidos recibidos por día"), "Panel del emprendedor aprobado");

            HttpClient pendiente = cliente();
            post(pendiente, base + "/login", Map.of("correo", "cafe@vecino.co", "clave", Semilla.CLAVE_EMPRENDEDOR));
            String resPend = get(pendiente, base + "/panel").body();
            verificar(resPend.contains("pendiente de revisión") && !resPend.contains("Mis productos"), "HU-04 C3: sin menús de venta si está pendiente");

            HttpResponse<String> registroMalo = post(anonimo, base + "/registro", Map.of("rol", "CLIENTE", "nombre", "", "correo", "x"));
            verificar(registroMalo.body().contains("Revisa los campos marcados"), "Debe mostrar errores en el registro");
        } finally {
            servidor.detener();
        }
    }

    private static HttpClient cliente() {
        return HttpClient.newBuilder().cookieHandler(new CookieManager()).followRedirects(HttpClient.Redirect.NEVER).build();
    }

    private static HttpResponse<String> get(HttpClient c, String url) throws Exception {
        return c.send(HttpRequest.newBuilder(URI.create(url)).GET().build(), HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> post(HttpClient c, String url, Map<String, String> datos) throws Exception {
        String cuerpo = datos.entrySet().stream()
                .map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8) + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        return c.send(HttpRequest.newBuilder(URI.create(url)).header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(cuerpo)).build(), HttpResponse.BodyHandlers.ofString());
    }

    // ------------------------------------------------------------------ ayudas

    private static Usuario nuevoEmprendedor(String correo, String negocio) {
        return p.auth().registrarEmprendedor("Persona Prueba", correo, "Clave1234", "Clave1234", negocio(negocio));
    }

    private static Usuario nuevoCliente(String correo) {
        return p.auth().registrarCliente("Cliente Prueba", correo, "Clave1234", "Clave1234");
    }

    private static DatosEmprendimiento negocio(String nombre) {
        return new DatosEmprendimiento(nombre, "COMIDA", "Comida casera", "Descripción suficientemente larga del negocio de prueba.",
                "Suba", "Calle 100 # 10-10", "3001112233", "", "", "");
    }

    private static DatosProducto producto(String nombre, String precio, String descuento) {
        return new DatosProducto(nombre, "Descripción del producto de prueba.", precio, "ARTE", "5", "", descuento, "ACTIVO");
    }

    private static Producto buscarProducto(String nombre) {
        return p.repo().productos().values().stream().filter(x -> x.getNombre().equals(nombre)).findFirst().orElseThrow();
    }

    private static ErrorValidacion esperarError(Prueba accion) throws Exception {
        try {
            accion.ejecutar();
        } catch (ErrorValidacion e) {
            return e;
        }
        throw new AssertionError("Se esperaba un error de validación y no ocurrió");
    }

    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    private static void igual(Object esperado, Object real) {
        if (!esperado.equals(real)) {
            throw new AssertionError("Se esperaba <" + esperado + "> pero fue <" + real + ">");
        }
    }

    private static void caso(String nombre, Prueba prueba) {
        CASOS.add(new Caso(nombre, prueba));
    }

    private static void ejecutar() {
        int fallas = 0;
        System.out.println("Pruebas de aceptación de Vecino");
        System.out.println("===============================");
        for (Caso c : CASOS) {
            p = new Plataforma(Repositorio.enMemoria());
            Semilla.cargar(p);
            try {
                c.prueba().ejecutar();
                System.out.println("  [OK]    " + c.nombre());
            } catch (Throwable t) {
                fallas++;
                System.out.println("  [FALLA] " + c.nombre());
                System.out.println("          → " + t);
            }
        }
        System.out.println();
        System.out.println((CASOS.size() - fallas) + " de " + CASOS.size() + " pruebas superadas.");
        System.exit(fallas == 0 ? 0 : 1);
    }
}
