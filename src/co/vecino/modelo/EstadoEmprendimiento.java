package co.vecino.modelo;

public enum EstadoEmprendimiento implements ConEtiqueta {
    PENDIENTE("Pendiente de revisión", "ambar"),
    APROBADO("Aprobado", "verde"),
    RECHAZADO("Rechazado", "rojo");

    private final String etiqueta;
    private final String clase;

    EstadoEmprendimiento(String etiqueta, String clase) {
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
