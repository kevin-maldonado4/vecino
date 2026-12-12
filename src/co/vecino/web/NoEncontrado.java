package co.vecino.web;

/** Recurso inexistente → página 404. */
public class NoEncontrado extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public NoEncontrado(String mensaje) {
        super(mensaje);
    }
}
