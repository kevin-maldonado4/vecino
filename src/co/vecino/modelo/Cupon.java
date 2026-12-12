package co.vecino.modelo;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/** Bono o cupón de descuento creado por un emprendimiento. */
public class Cupon implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final int id;
    private final int emprendimientoId;
    private final String codigo;
    private final int descuentoPct;
    private final String descripcion;
    private final LocalDate vence;
    private boolean activo = true;
    private int usos;

    public Cupon(int id, int emprendimientoId, String codigo, int descuentoPct, String descripcion, LocalDate vence) {
        this.id = id;
        this.emprendimientoId = emprendimientoId;
        this.codigo = codigo;
        this.descuentoPct = descuentoPct;
        this.descripcion = descripcion;
        this.vence = vence;
    }

    public int getId() { return id; }
    public int getEmprendimientoId() { return emprendimientoId; }
    public String getCodigo() { return codigo; }
    public int getDescuentoPct() { return descuentoPct; }
    public String getDescripcion() { return descripcion; }
    public LocalDate getVence() { return vence; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public int getUsos() { return usos; }
    public void registrarUso() { usos++; }

    public boolean estaVigente(LocalDate hoy) {
        return activo && !hoy.isAfter(vence);
    }
}
