package co.vecino.modelo;

public enum EstadoReporte implements ConEtiqueta {
    ABIERTO("Abierto", "ambar"),
    VALIDADO("Validado", "rojo"),
    DESCARTADO("Descartado", "gris");

    private final String etiqueta;
    private final String clase;

    EstadoReporte(String etiqueta, String clase) {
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
