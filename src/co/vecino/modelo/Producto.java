package co.vecino.modelo;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/** Producto o servicio publicado por un emprendimiento, con su promoción opcional. */
public class Producto implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final int id;
    private final int emprendimientoId;
    private String nombre;
    private String descripcion;
    private long precio;
    private Categoria categoria;
    private int stock;
    private String imagenUrl;
    /** Porcentaje de descuento de la promoción (0 = sin promoción). */
    private int descuentoPct;
    private EstadoProducto estado = EstadoProducto.BORRADOR;
    private final LocalDateTime creado = LocalDateTime.now();

    public Producto(int id, int emprendimientoId) {
        this.id = id;
        this.emprendimientoId = emprendimientoId;
    }

    public int getId() { return id; }
    public int getEmprendimientoId() { return emprendimientoId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public long getPrecio() { return precio; }
    public void setPrecio(long precio) { this.precio = precio; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
    public int getDescuentoPct() { return descuentoPct; }
    public void setDescuentoPct(int descuentoPct) { this.descuentoPct = descuentoPct; }
    public EstadoProducto getEstado() { return estado; }
    public void setEstado(EstadoProducto estado) { this.estado = estado; }
    public LocalDateTime getCreado() { return creado; }

    public boolean tienePromocion() {
        return descuentoPct > 0;
    }

    public boolean estaActivo() {
        return estado == EstadoProducto.ACTIVO;
    }

    /** Precio con la promoción aplicada, redondeado al peso. */
    public long precioFinal() {
        return Math.round(precio * (100 - descuentoPct) / 100.0);
    }
}
