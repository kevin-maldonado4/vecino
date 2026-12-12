package co.vecino.servicio;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/** Acumula los errores de un formulario y los lanza juntos (criterio: validar antes de enviar). */
public class Validador {
    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}$");

    private final Map<String, String> errores = new LinkedHashMap<>();

    public Validador requerido(String campo, String valor, String etiqueta) {
        if (vacio(valor)) {
            agregar(campo, etiqueta + " es obligatorio.");
        }
        return this;
    }

    public Validador longitud(String campo, String valor, int min, int max, String etiqueta) {
        if (!vacio(valor)) {
            int n = valor.trim().length();
            if (n < min || n > max) {
                agregar(campo, etiqueta + " debe tener entre " + min + " y " + max + " caracteres.");
            }
        }
        return this;
    }

    public Validador correo(String campo, String valor) {
        if (!vacio(valor) && !CORREO.matcher(valor.trim()).matches()) {
            agregar(campo, "Ingresa un correo válido, por ejemplo nombre@correo.com.");
        }
        return this;
    }

    public Validador patron(String campo, String valor, Pattern patron, String mensaje) {
        if (!vacio(valor) && !patron.matcher(valor.trim()).matches()) {
            agregar(campo, mensaje);
        }
        return this;
    }

    public Validador condicion(boolean correcto, String campo, String mensaje) {
        if (!correcto) {
            agregar(campo, mensaje);
        }
        return this;
    }

    public void agregar(String campo, String mensaje) {
        errores.putIfAbsent(campo, mensaje);
    }

    public boolean tieneError(String campo) {
        return errores.containsKey(campo);
    }

    public void lanzarSiHayErrores() {
        if (!errores.isEmpty()) {
            throw new ErrorValidacion(errores);
        }
    }

    public static boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }
}
