package co.vecino.web;

/** Se lanza cuando una página requiere iniciar sesión o un rol distinto. */
public class AccesoDenegado extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final boolean sinSesion;

    public AccesoDenegado(String mensaje, boolean sinSesion) {
        super(mensaje);
        this.sinSesion = sinSesion;
    }

    public boolean sinSesion() {
        return sinSesion;
    }
}
