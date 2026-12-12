package co.vecino.servicio;

import co.vecino.datos.Repositorio;
import co.vecino.modelo.Rol;
import co.vecino.modelo.Usuario;

import java.util.Optional;

/** Creación de cuentas e inicio de sesión (HU-02, HU-03, HU-04). */
public class AuthServicio {
    public static final int CLAVE_MINIMA = 8;

    private final Repositorio repo;
    private final EmprendimientoServicio emprendimientos;

    public AuthServicio(Repositorio repo, EmprendimientoServicio emprendimientos) {
        this.repo = repo;
        this.emprendimientos = emprendimientos;
    }

    /** HU-02: nombre, correo, contraseña y confirmación; error si algún campo está vacío o no es válido. */
    public Usuario registrarCliente(String nombre, String correo, String clave, String confirmacion) {
        Validador v = validarCuenta(nombre, correo, clave, confirmacion);
        v.lanzarSiHayErrores();
        return crear(nombre, correo, clave, Rol.CLIENTE);
    }

    /** HU-04: al elegir el rol emprendedor se pide además el formulario del negocio, que queda pendiente. */
    public Usuario registrarEmprendedor(String nombre, String correo, String clave, String confirmacion,
                                        DatosEmprendimiento negocio) {
        Validador v = validarCuenta(nombre, correo, clave, confirmacion);
        emprendimientos.validar(negocio, v);
        v.lanzarSiHayErrores();
        Usuario u = crear(nombre, correo, clave, Rol.EMPRENDEDOR);
        emprendimientos.solicitar(u, negocio);
        return u;
    }

    /** Las cuentas de administrador no se crean desde el registro público. */
    public Usuario crearAdministrador(String nombre, String correo, String clave) {
        Validador v = validarCuenta(nombre, correo, clave, clave);
        v.lanzarSiHayErrores();
        return crear(nombre, correo, clave, Rol.ADMINISTRADOR);
    }

    /** HU-03: el rol se toma de la cuenta, así nadie puede "elegir" entrar como administrador. */
    public Usuario iniciarSesion(String correo, String clave) {
        Validador v = new Validador();
        v.requerido("correo", correo, "El correo").correo("correo", correo);
        v.requerido("clave", clave, "La contraseña");
        v.lanzarSiHayErrores();
        return porCorreo(correo)
                .filter(u -> Seguridad.verificar(clave, u.getSal(), u.getHashClave()))
                .orElseThrow(() -> new ErrorValidacion("general", "El correo o la contraseña no son correctos."));
    }

    public Optional<Usuario> porId(Integer id) {
        return id == null ? Optional.empty() : Optional.ofNullable(repo.usuarios().get(id));
    }

    public Optional<Usuario> porCorreo(String correo) {
        String c = Texto.limpiar(correo).toLowerCase();
        return repo.usuarios().values().stream().filter(u -> u.getCorreo().equals(c)).findFirst();
    }

    private Validador validarCuenta(String nombre, String correo, String clave, String confirmacion) {
        Validador v = new Validador();
        v.requerido("nombre", nombre, "El nombre").longitud("nombre", nombre, 3, 60, "El nombre");
        v.requerido("correo", correo, "El correo").correo("correo", correo);
        if (!v.tieneError("correo") && porCorreo(correo).isPresent()) {
            v.agregar("correo", "Ya existe una cuenta con este correo. Inicia sesión o usa otro.");
        }
        v.requerido("clave", clave, "La contraseña");
        if (!Validador.vacio(clave)) {
            v.condicion(clave.length() >= CLAVE_MINIMA, "clave", "La contraseña debe tener mínimo " + CLAVE_MINIMA + " caracteres.");
            v.condicion(clave.chars().anyMatch(Character::isLetter) && clave.chars().anyMatch(Character::isDigit),
                    "clave", "La contraseña debe combinar letras y números.");
        }
        v.requerido("confirmacion", confirmacion, "La confirmación de la contraseña");
        if (!Validador.vacio(clave) && !Validador.vacio(confirmacion)) {
            v.condicion(clave.equals(confirmacion), "confirmacion", "Las contraseñas no coinciden.");
        }
        return v;
    }

    private Usuario crear(String nombre, String correo, String clave, Rol rol) {
        String sal = Seguridad.nuevaSal();
        Usuario u = new Usuario(repo.nuevoId(), Texto.limpiarNombre(nombre), Texto.limpiar(correo).toLowerCase(),
                Seguridad.hash(clave, sal), sal, rol);
        repo.usuarios().put(u.getId(), u);
        return u;
    }
}
