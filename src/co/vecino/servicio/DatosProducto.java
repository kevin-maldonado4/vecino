package co.vecino.servicio;

/** Datos del formulario de producto, tal como llegan del navegador (HU-06). */
public record DatosProducto(
        String nombre,
        String descripcion,
        String precio,
        String categoria,
        String stock,
        String imagenUrl,
        String descuento,
        String estado) {
}
