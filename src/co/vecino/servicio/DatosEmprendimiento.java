package co.vecino.servicio;

/** Datos del formulario de registro / edición de un emprendimiento (HU-01, HU-04). */
public record DatosEmprendimiento(
        String nombre,
        String categoria,
        String tipoProductos,
        String descripcion,
        String localidad,
        String direccion,
        String telefono,
        String correoContacto,
        String horario,
        String redSocial) {
}
