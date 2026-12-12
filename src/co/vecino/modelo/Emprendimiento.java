package co.vecino.modelo;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/** Negocio registrado por un emprendedor (HU-01, HU-04). */
public class Emprendimiento implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final int id;
    private final int propietarioId;
    private String nombre;
    private Categoria categoria;
    private String tipoProductos;
    private String descripcion;
    private String localidad;
    private String direccion;
    private String telefono;
    private String correoContacto;
    private String horario;
    private String redSocial;
    private EstadoEmprendimiento estado = EstadoEmprendimiento.PENDIENTE;
    private String motivoRechazo;
    private LocalDateTime fechaSolicitud;
    private LocalDateTime fechaRevision;
    private int visitas;

    public Emprendimiento(int id, int propietarioId) {
        this.id = id;
        this.propietarioId = propietarioId;
        this.fechaSolicitud = LocalDateTime.now();
    }

    public int getId() { return id; }
    public int getPropietarioId() { return propietarioId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public String getTipoProductos() { return tipoProductos; }
    public void setTipoProductos(String tipoProductos) { this.tipoProductos = tipoProductos; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getLocalidad() { return localidad; }
    public void setLocalidad(String localidad) { this.localidad = localidad; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getCorreoContacto() { return correoContacto; }
    public void setCorreoContacto(String correoContacto) { this.correoContacto = correoContacto; }
    public String getHorario() { return horario; }
    public void setHorario(String horario) { this.horario = horario; }
    public String getRedSocial() { return redSocial; }
    public void setRedSocial(String redSocial) { this.redSocial = redSocial; }
    public EstadoEmprendimiento getEstado() { return estado; }
    public void setEstado(EstadoEmprendimiento estado) { this.estado = estado; }
    public String getMotivoRechazo() { return motivoRechazo; }
    public void setMotivoRechazo(String motivoRechazo) { this.motivoRechazo = motivoRechazo; }
    public LocalDateTime getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(LocalDateTime fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }
    public LocalDateTime getFechaRevision() { return fechaRevision; }
    public void setFechaRevision(LocalDateTime fechaRevision) { this.fechaRevision = fechaRevision; }
    public int getVisitas() { return visitas; }
    public void registrarVisita() { visitas++; }

    public boolean estaAprobado() {
        return estado == EstadoEmprendimiento.APROBADO;
    }
}
