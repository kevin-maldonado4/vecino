package co.vecino.modelo;

public enum EstadoProducto implements ConEtiqueta {
    ACTIVO("Activo", "verde"),
    BORRADOR("Borrador", "gris");

    private final String etiqueta;
    private final String clase;

    EstadoProducto(String etiqueta, String clase) {
        this.etiqueta = etiqueta;
        this.clase = clase;
    }

    @Override
    public String etiqueta() {
        return etiqueta;
    }

    @Override
    public String clase() {
        return clase;
    }
}
