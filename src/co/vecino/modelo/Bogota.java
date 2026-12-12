package co.vecino.modelo;

import java.util.List;

/** Localidades de Bogotá D.C. usadas para ubicar los emprendimientos. */
public final class Bogota {
    public static final List<String> LOCALIDADES = List.of(
            "Usaquén", "Chapinero", "Santa Fe", "San Cristóbal", "Usme", "Tunjuelito", "Bosa",
            "Kennedy", "Fontibón", "Engativá", "Suba", "Barrios Unidos", "Teusaquillo", "Los Mártires",
            "Antonio Nariño", "Puente Aranda", "La Candelaria", "Rafael Uribe Uribe", "Ciudad Bolívar", "Sumapaz");

    private Bogota() {
    }

    public static boolean esLocalidad(String valor) {
        return valor != null && LOCALIDADES.contains(valor.trim());
    }
}
