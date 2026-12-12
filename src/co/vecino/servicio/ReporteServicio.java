package co.vecino.servicio;

import co.vecino.datos.Repositorio;
import co.vecino.modelo.Emprendimiento;
import co.vecino.modelo.EstadoReporte;
import co.vecino.modelo.Reporte;
import co.vecino.modelo.Usuario;

import java.util.Comparator;
import java.util.List;

/** Reportes de clientes sobre negocios, que el administrador valida (HU-03, criterio 3). */
public class ReporteServicio {
    private final Repositorio repo;
    private final EmprendimientoServicio emprendimientos;

    public ReporteServicio(Repositorio repo, EmprendimientoServicio emprendimientos) {
        this.repo = repo;
        this.emprendimientos = emprendimientos;
    }

    public Reporte reportar(Usuario cliente, int emprendimientoId, String motivo) {
        Emprendimiento e = emprendimientos.porId(emprendimientoId).filter(Emprendimiento::estaAprobado)
                .orElseThrow(() -> new ErrorValidacion("general", "El emprendimiento no existe."));
        Validador v = new Validador();
        v.requerido("motivo", motivo, "El motivo").longitud("motivo", motivo, 10, 400, "El motivo");
        v.lanzarSiHayErrores();
        Reporte r = new Reporte(repo.nuevoId(), e.getId(), cliente.getId(), motivo.trim());
        repo.reportes().put(r.getId(), r);
        return r;
    }

    public Reporte resolver(int id, boolean valido, String resolucion) {
        Reporte r = repo.reportes().get(id);
        if (r == null) {
            throw new ErrorValidacion("general", "El reporte no existe.");
        }
        if (r.getEstado() != EstadoReporte.ABIERTO) {
            throw new ErrorValidacion("general", "El reporte ya fue resuelto.");
        }
        r.setEstado(valido ? EstadoReporte.VALIDADO : EstadoReporte.DESCARTADO);
        r.setResolucion(Validador.vacio(resolucion) ? null : resolucion.trim());
        return r;
    }

    public List<Reporte> todos() {
        return repo.reportes().values().stream()
                .sorted(Comparator.comparing((Reporte r) -> r.getEstado() != EstadoReporte.ABIERTO)
                        .thenComparing(Reporte::getFecha, Comparator.reverseOrder()))
                .toList();
    }

    public long abiertos() {
        return repo.reportes().values().stream().filter(r -> r.getEstado() == EstadoReporte.ABIERTO).count();
    }
}
