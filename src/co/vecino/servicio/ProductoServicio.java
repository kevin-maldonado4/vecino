package co.vecino.servicio;

import co.vecino.datos.Repositorio;
import co.vecino.modelo.Categoria;
import co.vecino.modelo.Emprendimiento;
import co.vecino.modelo.EstadoProducto;
import co.vecino.modelo.Producto;
import co.vecino.modelo.Usuario;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** Publicación de productos y búsqueda para clientes (HU-06, HU-07). */
public class ProductoServicio {
    public static final int DESCUENTO_MAXIMO = 90;

    /** Criterios de búsqueda del cliente. */
    public record Filtro(String texto, Categoria categoria, String localidad, boolean soloPromociones, String orden) {
    }

    private final Repositorio repo;
    private final EmprendimientoServicio emprendimientos;

    public ProductoServicio(Repositorio repo, EmprendimientoServicio emprendimientos) {
        this.repo = repo;
        this.emprendimientos = emprendimientos;
    }

    /** Crea (productoId == null) o edita un producto. Solo negocios aprobados pueden publicar. */
    public Producto guardar(Usuario emprendedor, Integer productoId, DatosProducto d) {
        Emprendimiento e = emprendimientoAprobado(emprendedor);
        long precio = Texto.pesos(d.precio());
        int stock = Texto.entero(d.stock(), -1);
        int descuento = Validador.vacio(d.descuento()) ? 0 : Texto.entero(d.descuento(), -1);

        Validador v = new Validador();
        v.requerido("nombre", d.nombre(), "El nombre del producto").longitud("nombre", d.nombre(), 3, 80, "El nombre del producto");
        v.requerido("descripcion", d.descripcion(), "La descripción").longitud("descripcion", d.descripcion(), 10, 800, "La descripción");
        v.requerido("precio", d.precio(), "El precio");
        if (!v.tieneError("precio")) {
            v.condicion(precio >= 100, "precio", "Ingresa un precio válido en pesos (mínimo $100).");
        }
        v.condicion(Categoria.desde(d.categoria()) != null, "categoria", "Selecciona una categoría.");
        v.condicion(stock >= 0 && stock <= 100_000, "stock", "La disponibilidad debe ser un número entre 0 y 100.000.");
        v.condicion(descuento >= 0 && descuento <= DESCUENTO_MAXIMO, "descuento",
                "El descuento debe ser un porcentaje entre 0 y " + DESCUENTO_MAXIMO + ".");
        String url = Texto.limpiar(d.imagenUrl());
        v.condicion(url.isEmpty() || url.startsWith("https://") || url.startsWith("http://"), "imagenUrl",
                "La imagen debe ser un enlace que empiece por https://");
        v.lanzarSiHayErrores();

        Producto p;
        if (productoId == null) {
            p = new Producto(repo.nuevoId(), e.getId());
            repo.productos().put(p.getId(), p);
        } else {
            p = propio(emprendedor, productoId);
        }
        p.setNombre(Texto.limpiarNombre(d.nombre()));
        p.setDescripcion(Texto.limpiar(d.descripcion()));
        p.setPrecio(precio);
        p.setCategoria(Categoria.desde(d.categoria()));
        p.setStock(stock);
        p.setImagenUrl(url);
        p.setDescuentoPct(descuento);
        p.setEstado("BORRADOR".equals(d.estado()) ? EstadoProducto.BORRADOR : EstadoProducto.ACTIVO);
        return p;
    }

    public Producto alternarEstado(Usuario emprendedor, int productoId) {
        emprendimientoAprobado(emprendedor);
        Producto p = propio(emprendedor, productoId);
        p.setEstado(p.estaActivo() ? EstadoProducto.BORRADOR : EstadoProducto.ACTIVO);
        return p;
    }

    public void eliminar(Usuario emprendedor, int productoId) {
        Producto p = propio(emprendedor, productoId);
        repo.productos().remove(p.getId());
        repo.usuarios().values().forEach(u -> u.getCarrito().remove(p.getId()));
    }

    /** Devuelve el producto solo si pertenece al negocio del emprendedor. */
    public Producto propio(Usuario emprendedor, int productoId) {
        Producto p = repo.productos().get(productoId);
        if (p == null || emprendedor.getEmprendimientoId() == null || p.getEmprendimientoId() != emprendedor.getEmprendimientoId()) {
            throw new ErrorValidacion("general", "El producto no existe o no pertenece a tu emprendimiento.");
        }
        return p;
    }

    public Optional<Producto> porId(int id) {
        return Optional.ofNullable(repo.productos().get(id));
    }

    public List<Producto> deEmprendimiento(int emprendimientoId) {
        return repo.productos().values().stream()
                .filter(p -> p.getEmprendimientoId() == emprendimientoId)
                .sorted(Comparator.comparing(Producto::getCreado).reversed())
                .toList();
    }

    /** Un producto se ve en la tienda si está activo y su negocio está aprobado. */
    public boolean esVisible(Producto p) {
        return p.estaActivo() && emprendimientos.porId(p.getEmprendimientoId()).map(Emprendimiento::estaAprobado).orElse(false);
    }

    public List<Producto> visiblesDe(int emprendimientoId) {
        return deEmprendimiento(emprendimientoId).stream().filter(this::esVisible).toList();
    }

    /** HU-07: búsqueda por texto, categoría, localidad y promociones. */
    public List<Producto> buscar(Filtro f) {
        String texto = Texto.normalizar(f.texto());
        Stream<Producto> s = repo.productos().values().stream()
                .filter(this::esVisible)
                .filter(p -> f.categoria() == null || p.getCategoria() == f.categoria())
                .filter(p -> !f.soloPromociones() || p.tienePromocion());
        if (!Validador.vacio(f.localidad())) {
            s = s.filter(p -> negocio(p).getLocalidad().equals(f.localidad()));
        }
        if (!texto.isEmpty()) {
            s = s.filter(p -> Texto.normalizar(p.getNombre() + " " + p.getDescripcion() + " " + negocio(p).getNombre()
                    + " " + p.getCategoria().etiqueta()).contains(texto));
        }
        Comparator<Producto> orden = switch (f.orden() == null ? "" : f.orden()) {
            case "precio_asc" -> Comparator.comparingLong(Producto::precioFinal);
            case "precio_desc" -> Comparator.comparingLong(Producto::precioFinal).reversed();
            case "descuento" -> Comparator.comparingInt(Producto::getDescuentoPct).reversed();
            case "recientes" -> Comparator.comparing(Producto::getCreado).reversed();
            default -> Comparator.comparing((Producto p) -> !p.tienePromocion())
                    .thenComparing(p -> negocio(p).getVisitas(), Comparator.reverseOrder())
                    .thenComparing(Producto::getNombre);
        };
        return s.sorted(orden).toList();
    }

    public List<Producto> destacadosEnPromocion(int maximo) {
        return buscar(new Filtro("", null, null, true, "descuento")).stream().limit(maximo).toList();
    }

    public Emprendimiento negocio(Producto p) {
        return emprendimientos.porId(p.getEmprendimientoId()).orElseThrow();
    }

    private Emprendimiento emprendimientoAprobado(Usuario emprendedor) {
        Emprendimiento e = emprendimientos.dePropietario(emprendedor)
                .orElseThrow(() -> new ErrorValidacion("general", "Primero registra tu emprendimiento."));
        if (!e.estaAprobado()) {
            throw new ErrorValidacion("general", "Tu emprendimiento debe estar aprobado para publicar productos u ofertas.");
        }
        return e;
    }
}
