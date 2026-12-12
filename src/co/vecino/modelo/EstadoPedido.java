package co.vecino.modelo;

public enum EstadoPedido implements ConEtiqueta {
    RECIBIDO("Recibido", "ambar"),
    CONFIRMADO("Confirmado", "azul"),
    ENTREGADO("Entregado", "verde"),
    CANCELADO("Cancelado", "rojo");

    private final String etiqueta;
    private final String clase;

    EstadoPedido(String etiqueta, String clase) {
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
