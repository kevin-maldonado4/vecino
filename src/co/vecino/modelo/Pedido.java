package co.vecino.modelo;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/** Compra confirmada por un cliente a un emprendimiento (HU-08). Pago en efectivo. */
public class Pedido implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final int numero;
    private final int clienteId;
    private final int emprendimientoId;
    private final List<ItemPedido> items;
    private final String cupon;
    private final long descuentoCupon;
    private final String direccionEntrega;
    private final String telefonoContacto;
    private final String nota;
    private final String metodoPago = "Efectivo contra entrega";
    private LocalDateTime fecha = LocalDateTime.now();
    private EstadoPedido estado = EstadoPedido.RECIBIDO;

    public Pedido(int numero, int clienteId, int emprendimientoId, List<ItemPedido> items, String cupon,
                  long descuentoCupon, String direccionEntrega, String telefonoContacto, String nota) {
        this.numero = numero;
        this.clienteId = clienteId;
        this.emprendimientoId = emprendimientoId;
        this.items = List.copyOf(items);
        this.cupon = cupon;
        this.descuentoCupon = descuentoCupon;
        this.direccionEntrega = direccionEntrega;
        this.telefonoContacto = telefonoContacto;
        this.nota = nota;
    }

    public int getNumero() { return numero; }
    public int getClienteId() { return clienteId; }
    public int getEmprendimientoId() { return emprendimientoId; }
    public List<ItemPedido> getItems() { return items; }
    public String getCupon() { return cupon; }
    public long getDescuentoCupon() { return descuentoCupon; }
    public String getDireccionEntrega() { return direccionEntrega; }
    public String getTelefonoContacto() { return telefonoContacto; }
    public String getNota() { return nota; }
    public String getMetodoPago() { return metodoPago; }
    public LocalDateTime getFecha() { return fecha; }
    /** Solo se usa para construir los datos de demostración con fechas pasadas. */
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public EstadoPedido getEstado() { return estado; }
    public void setEstado(EstadoPedido estado) { this.estado = estado; }

    public long subtotal() {
        return items.stream().mapToLong(ItemPedido::subtotal).sum();
    }

    public long total() {
        return Math.max(0, subtotal() - descuentoCupon);
    }

    public int unidades() {
        return items.stream().mapToInt(ItemPedido::cantidad).sum();
    }
}
