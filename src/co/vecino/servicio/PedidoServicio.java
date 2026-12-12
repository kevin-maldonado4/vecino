package co.vecino.servicio;

import co.vecino.datos.Repositorio;
import co.vecino.modelo.Cupon;
import co.vecino.modelo.Emprendimiento;
import co.vecino.modelo.EstadoPedido;
import co.vecino.modelo.ItemPedido;
import co.vecino.modelo.Pedido;
import co.vecino.modelo.Producto;
import co.vecino.modelo.Usuario;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** Carrito, cupones y confirmación de compra con pago en efectivo (HU-08). */
public class PedidoServicio {
    private static final Pattern TELEFONO = Pattern.compile("^[0-9 +()-]{7,20}$");

    public record LineaCarrito(Producto producto, Emprendimiento negocio, int cantidad) {
        public long subtotalSinPromo() {
            return producto.getPrecio() * cantidad;
        }

        public long subtotal() {
            return producto.precioFinal() * cantidad;
        }
    }

    public record ResumenCarrito(List<LineaCarrito> lineas, Cupon cupon, long subtotalSinPromo, long ahorroPromociones,
                                 long descuentoCupon, long total) {
        public boolean vacio() {
            return lineas.isEmpty();
        }

        public Map<Emprendimiento, List<LineaCarrito>> porNegocio() {
            Map<Emprendimiento, List<LineaCarrito>> m = new LinkedHashMap<>();
            for (LineaCarrito l : lineas) {
                m.computeIfAbsent(l.negocio(), k -> new ArrayList<>()).add(l);
            }
            return m;
        }
    }

    private final Repositorio repo;
    private final ProductoServicio productos;
    private final CuponServicio cupones;

    public PedidoServicio(Repositorio repo, ProductoServicio productos, CuponServicio cupones) {
        this.repo = repo;
        this.productos = productos;
        this.cupones = cupones;
    }

    public void agregar(Usuario cliente, int productoId, int cantidad) {
        Producto p = productos.porId(productoId).filter(productos::esVisible)
                .orElseThrow(() -> new ErrorValidacion("general", "Este producto ya no está disponible."));
        if (cantidad < 1) {
            throw new ErrorValidacion("cantidad", "La cantidad debe ser al menos 1.");
        }
        int actual = cliente.getCarrito().getOrDefault(productoId, 0);
        if (actual + cantidad > p.getStock()) {
            throw new ErrorValidacion("cantidad", "Solo hay " + p.getStock() + " unidades disponibles de " + p.getNombre()
                    + (actual > 0 ? " (ya tienes " + actual + " en tu carrito)." : "."));
        }
        cliente.getCarrito().put(productoId, actual + cantidad);
    }

    public void actualizar(Usuario cliente, int productoId, int cantidad) {
        if (!cliente.getCarrito().containsKey(productoId)) {
            return;
        }
        if (cantidad <= 0) {
            quitar(cliente, productoId);
            return;
        }
        Producto p = productos.porId(productoId).orElseThrow(() -> new ErrorValidacion("general", "Producto no disponible."));
        if (cantidad > p.getStock()) {
            throw new ErrorValidacion("cantidad", "Solo hay " + p.getStock() + " unidades disponibles de " + p.getNombre() + ".");
        }
        cliente.getCarrito().put(productoId, cantidad);
    }

    public void quitar(Usuario cliente, int productoId) {
        cliente.getCarrito().remove(productoId);
        validarCuponVigente(cliente);
    }

    /** Aplica un bono del negocio. Debe estar vigente y el carrito debe tener productos de ese negocio. */
    public Cupon aplicarCupon(Usuario cliente, String codigo) {
        if (Validador.vacio(codigo)) {
            throw new ErrorValidacion("codigo", "Escribe el código del bono.");
        }
        Cupon c = cupones.buscar(codigo).filter(x -> x.estaVigente(LocalDate.now()))
                .orElseThrow(() -> new ErrorValidacion("codigo", "El código «" + codigo.trim() + "» no existe o ya venció."));
        boolean aplica = resumen(cliente).lineas().stream().anyMatch(l -> l.negocio().getId() == c.getEmprendimientoId());
        if (!aplica) {
            throw new ErrorValidacion("codigo", "Este bono es de otro emprendimiento: agrega sus productos para usarlo.");
        }
        cliente.setCuponCarrito(c.getCodigo());
        return c;
    }

    public void quitarCupon(Usuario cliente) {
        cliente.setCuponCarrito(null);
    }

    public ResumenCarrito resumen(Usuario cliente) {
        List<LineaCarrito> lineas = new ArrayList<>();
        // Se descartan productos que hayan sido eliminados o pausados después de agregarlos.
        cliente.getCarrito().entrySet().removeIf(en -> productos.porId(en.getKey()).filter(productos::esVisible).isEmpty());
        for (Map.Entry<Integer, Integer> en : cliente.getCarrito().entrySet()) {
            Producto p = productos.porId(en.getKey()).orElseThrow();
            lineas.add(new LineaCarrito(p, productos.negocio(p), en.getValue()));
        }
        long sinPromo = lineas.stream().mapToLong(LineaCarrito::subtotalSinPromo).sum();
        long conPromo = lineas.stream().mapToLong(LineaCarrito::subtotal).sum();
        Cupon cupon = cuponAplicable(cliente, lineas);
        long descCupon = cupon == null ? 0 : descuentoCupon(cupon, lineas);
        return new ResumenCarrito(lineas, cupon, sinPromo, sinPromo - conPromo, descCupon, conPromo - descCupon);
    }

    /**
     * HU-08: confirma la compra. Se crea un pedido por cada emprendimiento, ya que cada uno
     * contacta al cliente para coordinar la entrega y el pago en efectivo. Vacía el carrito.
     */
    public List<Pedido> confirmar(Usuario cliente, String direccion, String telefono, String nota) {
        ResumenCarrito r = resumen(cliente);
        Validador v = new Validador();
        v.condicion(!r.vacio(), "general", "Tu carrito está vacío.");
        v.requerido("direccion", direccion, "La dirección de entrega").longitud("direccion", direccion, 5, 120, "La dirección");
        v.requerido("telefono", telefono, "El teléfono de contacto")
                .patron("telefono", telefono, TELEFONO, "Ingresa un teléfono válido para que el emprendimiento te contacte.");
        v.longitud("nota", nota, 0, 300, "La nota");
        for (LineaCarrito l : r.lineas()) {
            v.condicion(l.cantidad() <= l.producto().getStock(), "general",
                    "Ya no hay suficientes unidades de " + l.producto().getNombre() + ". Ajusta la cantidad.");
        }
        v.lanzarSiHayErrores();

        List<Pedido> creados = new ArrayList<>();
        for (Map.Entry<Emprendimiento, List<LineaCarrito>> grupo : r.porNegocio().entrySet()) {
            List<ItemPedido> items = new ArrayList<>();
            for (LineaCarrito l : grupo.getValue()) {
                Producto p = l.producto();
                items.add(new ItemPedido(p.getId(), p.getNombre(), l.cantidad(), p.getPrecio(), p.precioFinal()));
                p.setStock(p.getStock() - l.cantidad());
            }
            boolean usaCupon = r.cupon() != null && r.cupon().getEmprendimientoId() == grupo.getKey().getId();
            Pedido pedido = new Pedido(repo.nuevoNumeroPedido(), cliente.getId(), grupo.getKey().getId(), items,
                    usaCupon ? r.cupon().getCodigo() : null, usaCupon ? r.descuentoCupon() : 0,
                    Texto.limpiar(direccion), Texto.limpiar(telefono), Texto.limpiar(nota));
            repo.pedidos().put(pedido.getNumero(), pedido);
            creados.add(pedido);
        }
        if (r.cupon() != null) {
            r.cupon().registrarUso();
        }
        cliente.getCarrito().clear();
        cliente.setCuponCarrito(null);
        return creados;
    }

    public List<Pedido> deCliente(Usuario cliente) {
        return repo.pedidos().values().stream().filter(p -> p.getClienteId() == cliente.getId())
                .sorted(Comparator.comparing(Pedido::getFecha).reversed()).toList();
    }

    public List<Pedido> deEmprendimiento(int emprendimientoId) {
        return repo.pedidos().values().stream().filter(p -> p.getEmprendimientoId() == emprendimientoId)
                .sorted(Comparator.comparing(Pedido::getFecha).reversed()).toList();
    }

    public Pedido porNumero(int numero) {
        return repo.pedidos().get(numero);
    }

    /** El emprendimiento avanza el pedido; si lo cancela se devuelven las unidades al inventario. */
    public Pedido cambiarEstado(Usuario emprendedor, int numero, EstadoPedido nuevo) {
        Pedido p = repo.pedidos().get(numero);
        if (p == null || emprendedor.getEmprendimientoId() == null || p.getEmprendimientoId() != emprendedor.getEmprendimientoId()) {
            throw new ErrorValidacion("general", "El pedido no existe o no pertenece a tu emprendimiento.");
        }
        if (nuevo == null) {
            throw new ErrorValidacion("general", "Estado no válido.");
        }
        if (p.getEstado() == EstadoPedido.CANCELADO || p.getEstado() == EstadoPedido.ENTREGADO) {
            throw new ErrorValidacion("general", "El pedido #" + numero + " ya está " + p.getEstado().etiqueta().toLowerCase() + ".");
        }
        if (nuevo == EstadoPedido.CANCELADO) {
            for (ItemPedido i : p.getItems()) {
                productos.porId(i.productoId()).ifPresent(prod -> prod.setStock(prod.getStock() + i.cantidad()));
            }
        }
        p.setEstado(nuevo);
        return p;
    }

    /** Pedidos recibidos por día en los últimos {@code dias} días (para el gráfico del panel). */
    public Map<LocalDate, Integer> pedidosPorDia(int emprendimientoId, int dias) {
        Map<LocalDate, Integer> m = new LinkedHashMap<>();
        LocalDate hoy = LocalDate.now();
        for (int i = dias - 1; i >= 0; i--) {
            m.put(hoy.minusDays(i), 0);
        }
        for (Pedido p : deEmprendimiento(emprendimientoId)) {
            m.computeIfPresent(p.getFecha().toLocalDate(), (k, n) -> n + 1);
        }
        return m;
    }

    private Cupon cuponAplicable(Usuario cliente, List<LineaCarrito> lineas) {
        if (cliente.getCuponCarrito() == null) {
            return null;
        }
        Cupon c = cupones.buscar(cliente.getCuponCarrito()).filter(x -> x.estaVigente(LocalDate.now())).orElse(null);
        if (c == null || lineas.stream().noneMatch(l -> l.negocio().getId() == c.getEmprendimientoId())) {
            return null;
        }
        return c;
    }

    private void validarCuponVigente(Usuario cliente) {
        if (cliente.getCuponCarrito() != null && resumen(cliente).cupon() == null) {
            cliente.setCuponCarrito(null);
        }
    }

    /** El bono se aplica sobre el subtotal (ya con promociones) de los productos de su negocio. */
    private static long descuentoCupon(Cupon c, List<LineaCarrito> lineas) {
        long base = lineas.stream().filter(l -> l.negocio().getId() == c.getEmprendimientoId())
                .mapToLong(LineaCarrito::subtotal).sum();
        return Math.round(base * c.getDescuentoPct() / 100.0);
    }
}
