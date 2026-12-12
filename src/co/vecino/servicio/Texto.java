package co.vecino.servicio;

import java.text.Normalizer;
import java.util.Locale;

/** Utilidades de texto: normalización para búsquedas y para nombres de negocios. */
public final class Texto {
    private Texto() {
    }

    /** Minúsculas y sin tildes, para comparar "Cafe" con "Café". */
    public static String normalizar(String s) {
        if (s == null) {
            return "";
        }
        String sinTildes = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.toLowerCase(Locale.ROOT).trim();
    }

    /** Quita espacios repetidos y pone en mayúscula la primera letra ("cafe internet" → "Cafe internet"). */
    public static String limpiarNombre(String s) {
        if (s == null) {
            return "";
        }
        String limpio = s.trim().replaceAll("\\s+", " ");
        if (limpio.isEmpty()) {
            return limpio;
        }
        return limpio.substring(0, 1).toUpperCase(Locale.forLanguageTag("es")) + limpio.substring(1);
    }

    public static String limpiar(String s) {
        return s == null ? "" : s.trim();
    }

    /** Interpreta precios escritos como "68.000", "$68000" o "68,000". Devuelve -1 si no es un número. */
    public static long pesos(String s) {
        if (s == null) {
            return -1;
        }
        String digitos = s.replace("$", "").replace(".", "").replace(",", "").replace(" ", "").trim();
        if (digitos.isEmpty() || !digitos.chars().allMatch(Character::isDigit) || digitos.length() > 12) {
            return -1;
        }
        return Long.parseLong(digitos);
    }

    /** Entero a partir del texto de un formulario, o el valor por defecto si no es válido. */
    public static int entero(String s, int porDefecto) {
        try {
            return Integer.parseInt(s.trim());
        } catch (RuntimeException e) {
            return porDefecto;
        }
    }
}
