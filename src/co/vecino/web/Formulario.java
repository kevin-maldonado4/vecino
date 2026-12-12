package co.vecino.web;

import java.util.HashMap;
import java.util.Map;

/** Valores escritos por el usuario y errores por campo, para volver a pintar un formulario. */
public class Formulario {
    private final Map<String, String> valores;
    private final Map<String, String> errores;

    private Formulario(Map<String, String> valores, Map<String, String> errores) {
        this.valores = valores;
        this.errores = errores;
    }

    public static Formulario vacio() {
        return new Formulario(new HashMap<>(), Map.of());
    }

    public static Formulario de(Solicitud s) {
        return new Formulario(new HashMap<>(s.valores()), Map.of());
    }

    public static Formulario con(Map<String, String> valores) {
        return new Formulario(new HashMap<>(valores), Map.of());
    }

    public Formulario conErrores(Map<String, String> e) {
        return new Formulario(valores, e);
    }

    public String v(String campo) {
        String x = valores.get(campo);
        return x == null ? "" : x;
    }

    public Formulario poner(String campo, String valor) {
        valores.put(campo, valor == null ? "" : valor);
        return this;
    }

    public String error(String campo) {
        return errores.get(campo);
    }

    public boolean tieneErrores() {
        return !errores.isEmpty();
    }

    public Map<String, String> errores() {
        return errores;
    }
}
