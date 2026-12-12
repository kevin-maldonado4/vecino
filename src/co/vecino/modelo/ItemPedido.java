package co.vecino.modelo;

import java.io.Serializable;

/** Línea de un pedido, con los precios congelados en el momento de la compra. */
public record ItemPedido(int productoId, String nombre, int cantidad, long precioUnitario, long precioConDescuento)
        implements Serializable {

    public long subtotal() {
        return precioConDescuento * cantidad;
    }

    public boolean tuvoPromocion() {
        return precioConDescuento < precioUnitario;
    }
}
