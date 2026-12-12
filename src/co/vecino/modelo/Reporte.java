package co.vecino.modelo;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/** Reporte de un cliente sobre un negocio, que valida el administrador (HU-03, criterio 3). */
public class Reporte implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final int id;
    private final int emprendimientoId;
    private final int clienteId;
    private final String motivo;
    private final LocalDateTime fecha = LocalDateTime.now();
    private EstadoReporte estado = EstadoReporte.ABIERTO;
    private String resolucion;

    public Reporte(int id, int emprendimientoId, int clienteId, String motivo) {
        this.id = id;
        this.emprendimientoId = emprendimientoId;
        this.clienteId = clienteId;
        this.motivo = motivo;
    }

    public int getId() { return id; }
    public int getEmprendimientoId() { return emprendimientoId; }
    public int getClienteId() { return clienteId; }
    public String getMotivo() { return motivo; }
    public LocalDateTime getFecha() { return fecha; }
    public EstadoReporte getEstado() { return estado; }
    public void setEstado(EstadoReporte estado) { this.estado = estado; }
    public String getResolucion() { return resolucion; }
    public void setResolucion(String resolucion) { this.resolucion = resolucion; }
}
