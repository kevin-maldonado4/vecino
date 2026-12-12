package co.vecino.servicio;

import co.vecino.datos.Repositorio;
import co.vecino.modelo.Cupon;
import co.vecino.modelo.Emprendimiento;
import co.vecino.modelo.Usuario;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/** Bonos y cupones de descuento de cada emprendimiento ("Creación de las ofertas/bonos"). */
public class CuponServicio {
    private static final Pattern CODIGO = Pattern.compile("^[A-Z0-9]{4,15}$");

    private final Repositorio repo;
    private final EmprendimientoServicio emprendimientos;

    public CuponServicio(Repositorio repo, EmprendimientoServicio emprendimientos) {
        this.repo = repo;
        this.emprendimientos = emprendimientos;
    }

    public Cupon crear(Usuario emprendedor, String codigo, String descuento, String descripcion, String vence) {
        Emprendimiento e = emprendimientos.dePropietario(emprendedor)
                .filter(Emprendimiento::estaAprobado)
                .orElseThrow(() -> new ErrorValidacion("general", "Tu emprendimiento debe estar aprobado para crear bonos."));
        String cod = Texto.limpiar(codigo).toUpperCase(Locale.ROOT);
        int pct = Texto.entero(descuento, -1);
        LocalDate fecha = null;
        try {
            fecha = Validador.vacio(vence) ? null : LocalDate.parse(vence.trim());
        } catch (DateTimeParseException ignorada) {
            // se informa abajo
        }

        Validador v = new Validador();
        v.requerido("codigo", cod, "El código")
                .patron("codigo", cod, CODIGO, "El código debe tener de 4 a 15 letras o números, sin espacios.");
        if (!v.tieneError("codigo") && buscar(cod).isPresent()) {
            v.agregar("codigo", "Ya existe un bono con ese código.");
        }
        v.condicion(pct >= 5 && pct <= ProductoServicio.DESCUENTO_MAXIMO, "descuento", "El descuento debe estar entre 5 y 90 por ciento.");
        v.requerido("descripcionBono", descripcion, "La descripción").longitud("descripcionBono", descripcion, 5, 120, "La descripción");
        v.condicion(fecha != null, "vence", "Indica la fecha de vencimiento.");
        if (fecha != null) {
            v.condicion(!fecha.isBefore(LocalDate.now()), "vence", "La fecha de vencimiento no puede estar en el pasado.");
        }
        v.lanzarSiHayErrores();

        Cupon c = new Cupon(repo.nuevoId(), e.getId(), cod, pct, Texto.limpiarNombre(descripcion), fecha);
        repo.cupones().put(c.getId(), c);
        return c;
    }

    public Cupon alternar(Usuario emprendedor, int id) {
        Cupon c = repo.cupones().get(id);
        if (c == null || emprendedor.getEmprendimientoId() == null || c.getEmprendimientoId() != emprendedor.getEmprendimientoId()) {
            throw new ErrorValidacion("general", "El bono no existe o no pertenece a tu emprendimiento.");
        }
        c.setActivo(!c.isActivo());
        return c;
    }

    public Optional<Cupon> buscar(String codigo) {
        String cod = Texto.limpiar(codigo).toUpperCase(Locale.ROOT);
        return repo.cupones().values().stream().filter(c -> c.getCodigo().equals(cod)).findFirst();
    }

    public List<Cupon> deEmprendimiento(int emprendimientoId) {
        return repo.cupones().values().stream()
                .filter(c -> c.getEmprendimientoId() == emprendimientoId)
                .sorted(Comparator.comparing(Cupon::getVence))
                .toList();
    }

    public List<Cupon> vigentesDe(int emprendimientoId) {
        LocalDate hoy = LocalDate.now();
        return deEmprendimiento(emprendimientoId).stream().filter(c -> c.estaVigente(hoy)).toList();
    }
}
