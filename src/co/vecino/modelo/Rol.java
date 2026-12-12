package co.vecino.modelo;

/** Perfiles de acceso de la plataforma (HU-03). */
public enum Rol {
    CLIENTE("Cliente"),
    EMPRENDEDOR("Emprendedor"),
    ADMINISTRADOR("Administrador");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }
}
