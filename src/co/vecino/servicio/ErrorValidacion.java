package co.vecino.servicio;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Error de negocio con los mensajes por campo que se muestran en el formulario. */
public class ErrorValidacion extends RuntimeException {
    private final Map<String, String> errores;

    public ErrorValidacion(Map<String, String> errores) {
        super(String.join(" ", errores.values()));
        this.errores = Collections.unmodifiableMap(new LinkedHashMap<>(errores));
    }

    public ErrorValidacion(String campo, String mensaje) {
        this(Map.of(campo, mensaje));
    }

    public Map<String, String> getErrores() {
        return errores;
    }
}
