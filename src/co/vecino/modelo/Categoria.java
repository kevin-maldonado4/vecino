package co.vecino.modelo;

/** Segmentos de mercado de los emprendimientos y productos. */
public enum Categoria {
    COMIDA("Comida", "🍲"),
    ARTE("Arte y artesanías", "🎨"),
    ANIMALES("Animales y mascotas", "🐾"),
    MODA("Moda y accesorios", "👜"),
    HOGAR("Hogar y decoración", "🪴"),
    BELLEZA("Belleza y cuidado", "🌸"),
    TECNOLOGIA("Tecnología", "💻"),
    SERVICIOS("Servicios", "🔧"),
    OTROS("Otros", "📦");

    private final String etiqueta;
    private final String icono;

    Categoria(String etiqueta, String icono) {
        this.etiqueta = etiqueta;
        this.icono = icono;
    }

    public String etiqueta() {
        return etiqueta;
    }

    public String icono() {
        return icono;
    }

    /** Convierte el valor de un formulario en categoría; devuelve null si no es válido. */
    public static Categoria desde(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return valueOf(valor.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
