package co.vecino.datos;

import co.vecino.modelo.Cupon;
import co.vecino.modelo.Emprendimiento;
import co.vecino.modelo.Pedido;
import co.vecino.modelo.Producto;
import co.vecino.modelo.Reporte;
import co.vecino.modelo.Usuario;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Almacenamiento de la plataforma. Mantiene todo en memoria y, si se indica un archivo,
 * lo guarda en disco después de cada operación para que los datos sobrevivan a un reinicio.
 */
public class Repositorio {

    private static class Datos implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
        int secuencia = 1;
        int secuenciaPedido = 1001;
        final Map<Integer, Usuario> usuarios = new LinkedHashMap<>();
        final Map<Integer, Emprendimiento> emprendimientos = new LinkedHashMap<>();
        final Map<Integer, Producto> productos = new LinkedHashMap<>();
        final Map<Integer, Cupon> cupones = new LinkedHashMap<>();
        final Map<Integer, Pedido> pedidos = new LinkedHashMap<>();
        final Map<Integer, Reporte> reportes = new LinkedHashMap<>();
    }

    private final Path archivo;
    private Datos datos = new Datos();

    private Repositorio(Path archivo) {
        this.archivo = archivo;
    }

    /** Repositorio sin archivo, útil para pruebas. */
    public static Repositorio enMemoria() {
        return new Repositorio(null);
    }

    /** Carga los datos del archivo si existe; si no existe o está dañado, inicia vacío. */
    public static Repositorio desdeArchivo(Path archivo) {
        Repositorio repo = new Repositorio(archivo);
        if (Files.exists(archivo)) {
            try (InputStream in = Files.newInputStream(archivo); ObjectInputStream ois = new ObjectInputStream(in)) {
                repo.datos = (Datos) ois.readObject();
            } catch (IOException | ClassNotFoundException | ClassCastException e) {
                System.err.println("No se pudo leer " + archivo + " (" + e.getMessage() + "). Se iniciará con datos nuevos.");
                repo.datos = new Datos();
            }
        }
        return repo;
    }

    public boolean estaVacio() {
        return datos.usuarios.isEmpty();
    }

    public int nuevoId() {
        return datos.secuencia++;
    }

    public int nuevoNumeroPedido() {
        return datos.secuenciaPedido++;
    }

    public Map<Integer, Usuario> usuarios() { return datos.usuarios; }
    public Map<Integer, Emprendimiento> emprendimientos() { return datos.emprendimientos; }
    public Map<Integer, Producto> productos() { return datos.productos; }
    public Map<Integer, Cupon> cupones() { return datos.cupones; }
    public Map<Integer, Pedido> pedidos() { return datos.pedidos; }
    public Map<Integer, Reporte> reportes() { return datos.reportes; }

    /** Escribe los datos en disco de forma atómica (archivo temporal + reemplazo). */
    public void guardar() {
        if (archivo == null) {
            return;
        }
        try {
            Path carpeta = archivo.toAbsolutePath().getParent();
            if (carpeta != null) {
                Files.createDirectories(carpeta);
            }
            Path temporal = archivo.resolveSibling(archivo.getFileName() + ".tmp");
            try (OutputStream out = Files.newOutputStream(temporal); ObjectOutputStream oos = new ObjectOutputStream(out)) {
                oos.writeObject(datos);
            }
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("No se pudieron guardar los datos: " + e.getMessage());
        }
    }
}
