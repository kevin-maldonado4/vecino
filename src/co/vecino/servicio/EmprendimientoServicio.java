package co.vecino.servicio;

import co.vecino.datos.Repositorio;
import co.vecino.modelo.Bogota;
import co.vecino.modelo.Categoria;
import co.vecino.modelo.Emprendimiento;
import co.vecino.modelo.EstadoEmprendimiento;
import co.vecino.modelo.Usuario;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/** Registro, revisión y aprobación de emprendimientos (HU-01, HU-04, HU-05). */
public class EmprendimientoServicio {
    private static final Pattern TELEFONO = Pattern.compile("^[0-9 +()-]{7,20}$");

    private final Repositorio repo;

    public EmprendimientoServicio(Repositorio repo) {
        this.repo = repo;
    }

    /** HU-01 criterio 1 y 3: campos obligatorios validados antes de aceptar el envío. */
    public void validar(DatosEmprendimiento d, Validador v) {
        v.requerido("negocio", d.nombre(), "El nombre comercial")
                .longitud("negocio", d.nombre(), 3, 80, "El nombre comercial");
        v.condicion(Categoria.desde(d.categoria()) != null, "categoria", "Selecciona una categoría.");
        v.requerido("tipoProductos", d.tipoProductos(), "El tipo de productos o servicios")
                .longitud("tipoProductos", d.tipoProductos(), 3, 120, "El tipo de productos");
        v.requerido("descripcion", d.descripcion(), "La descripción")
                .longitud("descripcion", d.descripcion(), 20, 600, "La descripción");
        v.condicion(Bogota.esLocalidad(d.localidad()), "localidad", "Selecciona la localidad de Bogotá donde está tu negocio.");
        v.requerido("direccion", d.direccion(), "La dirección")
                .longitud("direccion", d.direccion(), 5, 120, "La dirección");
        v.requerido("telefono", d.telefono(), "El teléfono de contacto")
                .patron("telefono", d.telefono(), TELEFONO, "Ingresa un teléfono válido (solo números, de 7 a 20 caracteres).");
        v.correo("correoContacto", d.correoContacto());
        v.longitud("horario", d.horario(), 0, 80, "El horario");
        v.longitud("redSocial", d.redSocial(), 0, 80, "La red social");
    }

    /** HU-01 criterio 2 / HU-04 criterio 2: toda solicitud nueva queda "Pendiente de revisión". */
    public Emprendimiento solicitar(Usuario propietario, DatosEmprendimiento d) {
        Validador v = new Validador();
        validar(d, v);
        v.lanzarSiHayErrores();
        Emprendimiento e = new Emprendimiento(repo.nuevoId(), propietario.getId());
        copiar(d, e);
        e.setEstado(EstadoEmprendimiento.PENDIENTE);
        repo.emprendimientos().put(e.getId(), e);
        propietario.setEmprendimientoId(e.getId());
        return e;
    }

    /** Edita la información del negocio. Si había sido rechazado, se reenvía a revisión. */
    public Emprendimiento actualizar(Usuario propietario, DatosEmprendimiento d) {
        Emprendimiento e = dePropietario(propietario)
                .orElseThrow(() -> new ErrorValidacion("general", "No tienes un emprendimiento registrado."));
        Validador v = new Validador();
        validar(d, v);
        v.lanzarSiHayErrores();
        copiar(d, e);
        if (e.getEstado() == EstadoEmprendimiento.RECHAZADO) {
            e.setEstado(EstadoEmprendimiento.PENDIENTE);
            e.setMotivoRechazo(null);
            e.setFechaSolicitud(LocalDateTime.now());
        }
        return e;
    }

    /** HU-05 criterio 3: aprobar una solicitud pendiente. */
    public Emprendimiento aprobar(int id) {
        Emprendimiento e = pendiente(id);
        e.setEstado(EstadoEmprendimiento.APROBADO);
        e.setMotivoRechazo(null);
        e.setFechaRevision(LocalDateTime.now());
        return e;
    }

    /** HU-05 criterio 3: denegar una solicitud, siempre con un motivo. */
    public Emprendimiento rechazar(int id, String motivo) {
        Validador v = new Validador();
        v.requerido("motivo", motivo, "El motivo del rechazo")
                .longitud("motivo", motivo, 10, 400, "El motivo del rechazo");
        v.lanzarSiHayErrores();
        Emprendimiento e = pendiente(id);
        e.setEstado(EstadoEmprendimiento.RECHAZADO);
        e.setMotivoRechazo(motivo.trim());
        e.setFechaRevision(LocalDateTime.now());
        return e;
    }

    private Emprendimiento pendiente(int id) {
        Emprendimiento e = porId(id).orElseThrow(() -> new ErrorValidacion("general", "La solicitud no existe."));
        if (e.getEstado() != EstadoEmprendimiento.PENDIENTE) {
            throw new ErrorValidacion("general", "La solicitud de " + e.getNombre() + " ya fue revisada.");
        }
        return e;
    }

    public Optional<Emprendimiento> porId(int id) {
        return Optional.ofNullable(repo.emprendimientos().get(id));
    }

    public Optional<Emprendimiento> dePropietario(Usuario u) {
        return u.getEmprendimientoId() == null ? Optional.empty() : porId(u.getEmprendimientoId());
    }

    public List<Emprendimiento> pendientes() {
        return repo.emprendimientos().values().stream()
                .filter(e -> e.getEstado() == EstadoEmprendimiento.PENDIENTE)
                .sorted(Comparator.comparing(Emprendimiento::getFechaSolicitud))
                .toList();
    }

    public List<Emprendimiento> todos(EstadoEmprendimiento filtro) {
        return repo.emprendimientos().values().stream()
                .filter(e -> filtro == null || e.getEstado() == filtro)
                .sorted(Comparator.comparing(Emprendimiento::getNombre, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public List<Emprendimiento> aprobados(Categoria categoria, String localidad) {
        return repo.emprendimientos().values().stream()
                .filter(Emprendimiento::estaAprobado)
                .filter(e -> categoria == null || e.getCategoria() == categoria)
                .filter(e -> Validador.vacio(localidad) || e.getLocalidad().equals(localidad))
                .sorted(Comparator.comparingInt(Emprendimiento::getVisitas).reversed())
                .toList();
    }

    /** Negocios aprobados cuyo nombre o tipo de productos coincide con el texto buscado. */
    public List<Emprendimiento> buscar(String texto) {
        String t = Texto.normalizar(texto);
        if (t.isEmpty()) {
            return List.of();
        }
        return aprobados(null, null).stream()
                .filter(e -> Texto.normalizar(e.getNombre() + " " + e.getTipoProductos()).contains(t))
                .toList();
    }

    public void registrarVisita(Emprendimiento e) {
        e.registrarVisita();
    }

    private void copiar(DatosEmprendimiento d, Emprendimiento e) {
        e.setNombre(Texto.limpiarNombre(d.nombre()));
        e.setCategoria(Categoria.desde(d.categoria()));
        e.setTipoProductos(Texto.limpiar(d.tipoProductos()));
        e.setDescripcion(Texto.limpiar(d.descripcion()));
        e.setLocalidad(Texto.limpiar(d.localidad()));
        e.setDireccion(Texto.limpiar(d.direccion()));
        e.setTelefono(Texto.limpiar(d.telefono()));
        e.setCorreoContacto(Texto.limpiar(d.correoContacto()).toLowerCase());
        e.setHorario(Texto.limpiar(d.horario()));
        e.setRedSocial(Texto.limpiar(d.redSocial()));
    }
}
