package co.vecino.modelo;

import java.io.Serial;
import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/** Cuenta de la plataforma: cliente, emprendedor o administrador. */
public class Usuario implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final int id;
    private final String nombre;
    private final String correo;
    private final String hashClave;
    private final String sal;
    private final Rol rol;
    private Integer emprendimientoId;
    /** Carrito de compras: id de producto → cantidad. */
    private final Map<Integer, Integer> carrito = new LinkedHashMap<>();
    private String cuponCarrito;

    public Usuario(int id, String nombre, String correo, String hashClave, String sal, Rol rol) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.hashClave = hashClave;
        this.sal = sal;
        this.rol = rol;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public String getHashClave() { return hashClave; }
    public String getSal() { return sal; }
    public Rol getRol() { return rol; }
    public Integer getEmprendimientoId() { return emprendimientoId; }
    public void setEmprendimientoId(Integer emprendimientoId) { this.emprendimientoId = emprendimientoId; }
    public Map<Integer, Integer> getCarrito() { return carrito; }
    public String getCuponCarrito() { return cuponCarrito; }
    public void setCuponCarrito(String cuponCarrito) { this.cuponCarrito = cuponCarrito; }

    public int unidadesEnCarrito() {
        return carrito.values().stream().mapToInt(Integer::intValue).sum();
    }

    public String primerNombre() {
        int espacio = nombre.indexOf(' ');
        return espacio > 0 ? nombre.substring(0, espacio) : nombre;
    }
}
