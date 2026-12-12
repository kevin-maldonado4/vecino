package co.vecino.web;

/** Sesión del navegador: usuario conectado y un mensaje "flash" que se muestra una sola vez. */
public class Sesion {
    private final String id;
    private Integer usuarioId;
    private String flashTipo;
    private String flashMensaje;

    Sesion(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public Integer usuarioId() {
        return usuarioId;
    }

    void setUsuarioId(Integer usuarioId) {
        this.usuarioId = usuarioId;
    }

    /** tipo: "exito", "error" o "info". */
    public void flash(String tipo, String mensaje) {
        this.flashTipo = tipo;
        this.flashMensaje = mensaje;
    }

    /** Devuelve {tipo, mensaje} y lo borra, o null si no hay mensaje. */
    public String[] tomarFlash() {
        if (flashMensaje == null) {
            return null;
        }
        String[] f = {flashTipo, flashMensaje};
        flashTipo = null;
        flashMensaje = null;
        return f;
    }
}
