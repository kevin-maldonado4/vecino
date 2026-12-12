package co.vecino.datos;

import co.vecino.modelo.EstadoPedido;
import co.vecino.modelo.Pedido;
import co.vecino.modelo.Usuario;
import co.vecino.servicio.DatosEmprendimiento;
import co.vecino.servicio.DatosProducto;
import co.vecino.servicio.Plataforma;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Datos de demostración basados en los prototipos (Barro &amp; Alma, Kit de cerámica a $68.000 con 20% OFF,
 * Taza Amanecer con 15% OFF, solicitud pendiente de "Cafe internet"...).
 */
public final class Semilla {
    public static final String CLAVE_ADMIN = "Admin12345";
    public static final String CLAVE_EMPRENDEDOR = "Emprende123";
    public static final String CLAVE_CLIENTE = "Cliente123";

    private Semilla() {
    }

    public static void cargar(Plataforma p) {
        p.auth().crearAdministrador("Equipo Vecino", "admin@vecino.co", CLAVE_ADMIN);
        Usuario cliente = p.auth().registrarCliente("Laura Gómez", "cliente@vecino.co", CLAVE_CLIENTE, CLAVE_CLIENTE);
        Usuario cliente2 = p.auth().registrarCliente("Andrés Pardo", "andres@vecino.co", CLAVE_CLIENTE, CLAVE_CLIENTE);

        Usuario barro = emprendedor(p, "Camila Rojas", "barro@vecino.co", new DatosEmprendimiento(
                "Barro & Alma", "ARTE", "Cerámica artesanal, tazas, jarrones y kits",
                "Taller de cerámica hecha a mano en Chapinero. Creamos piezas únicas y kits para que aprendas a moldear en casa.",
                "Chapinero", "Calle 57 # 9-21, local 2", "310 456 7890", "hola@barroyalma.co",
                "Lunes a sábado, 10:00 a. m. a 7:00 p. m.", "@barroyalma"));
        Usuario sabor = emprendedor(p, "Rosa Martínez", "sabor@vecino.co", new DatosEmprendimiento(
                "Sabor de la Abuela", "COMIDA", "Comida típica colombiana a domicilio",
                "Cocina casera bogotana: ajiaco, tamales y postres preparados cada mañana con recetas familiares.",
                "Teusaquillo", "Carrera 19 # 39-40", "315 222 3344", "pedidos@sabordelaabuela.co",
                "Todos los días, 8:00 a. m. a 4:00 p. m.", "@sabordelaabuela"));
        Usuario patitas = emprendedor(p, "Julián Herrera", "patitas@vecino.co", new DatosEmprendimiento(
                "Patitas Felices", "ANIMALES", "Snacks naturales y accesorios para mascotas",
                "Galletas horneadas sin conservantes, camas y juguetes hechos en Suba para perros y gatos.",
                "Suba", "Calle 145 # 91-19", "320 789 1122", "",
                "Lunes a viernes, 9:00 a. m. a 6:00 p. m.", "@patitasfelices.bog"));
        Usuario hilo = emprendedor(p, "Valentina Ruiz", "hilo@vecino.co", new DatosEmprendimiento(
                "Hilo y Aguja", "MODA", "Bolsos tejidos y accesorios",
                "Bolsos, mochilas y bufandas tejidas a mano por mujeres de Usaquén, con materiales sostenibles.",
                "Usaquén", "Carrera 6 # 119-24", "301 555 6677", "hiloyaguja@correo.com",
                "Martes a domingo, 11:00 a. m. a 8:00 p. m.", "@hiloyaguja"));
        emprendedor(p, "Mateo Sánchez", "cafe@vecino.co", new DatosEmprendimiento(
                "cafe internet", "SERVICIOS", "Impresiones, internet y trámites en línea",
                "Café internet de barrio en Kennedy: impresiones, escaneo, fotocopias y ayuda con trámites digitales.",
                "Kennedy", "Avenida 1 de Mayo # 72-15", "312 000 4455", "", "", ""));
        Usuario rechazado = emprendedor(p, "Pedro Gil", "pedro@vecino.co", new DatosEmprendimiento(
                "Tienda Todo a Mil", "OTROS", "Productos varios importados",
                "Venta de productos varios importados sin marca para el hogar y la oficina.",
                "Los Mártires", "Calle 13 # 18-50", "311 111 2233", "", "", ""));

        int[] visitas = {142, 96, 63, 38};
        List<Usuario> aprobados = List.of(barro, sabor, patitas, hilo);
        for (int i = 0; i < aprobados.size(); i++) {
            var negocio = p.emprendimientos().aprobar(aprobados.get(i).getEmprendimientoId());
            negocio.setFechaSolicitud(LocalDateTime.now().minusDays(20 - i));
            negocio.setFechaRevision(LocalDateTime.now().minusDays(18 - i));
            for (int v = 0; v < visitas[i]; v++) {
                negocio.registrarVisita();
            }
        }
        p.emprendimientos().rechazar(rechazado.getEmprendimientoId(),
                "No es un emprendimiento local: los productos son de reventa importada y no se indica el origen.");

        int kit = producto(p, barro, "Kit de cerámica", "Kit para principiantes: 1 kg de arcilla, herramientas de modelado y guía paso a paso para crear tus primeras piezas.", 68000, "ARTE", 12, 20, true);
        int taza = producto(p, barro, "Taza Amanecer", "Taza de cerámica esmaltada en tonos naranja y arena, 350 ml. Apta para microondas y lavavajillas.", 35000, "HOGAR", 20, 15, true);
        producto(p, barro, "Jarrón terracota", "Jarrón de terracota pintado a mano, 25 cm de alto. Pieza única.", 95000, "HOGAR", 3, 0, false);
        int ajiaco = producto(p, sabor, "Ajiaco santafereño", "Porción familiar de ajiaco con pollo, mazorca, alcaparras, crema y aguacate. Para 2 personas.", 42000, "COMIDA", 30, 10, true);
        int tamal = producto(p, sabor, "Tamal tolimense", "Tamal envuelto en hoja de plátano con cerdo, pollo, arveja y zanahoria.", 9500, "COMIDA", 50, 0, true);
        producto(p, sabor, "Postre de natas", "Postre tradicional bogotano, porción de 250 g.", 12000, "COMIDA", 25, 25, true);
        int galletas = producto(p, patitas, "Galletas de avena para perro", "Bolsa de 300 g de galletas horneadas con avena, zanahoria y pollo, sin conservantes.", 18000, "ANIMALES", 40, 0, true);
        producto(p, patitas, "Cama para gato", "Cama acolchada lavable de 50 cm, tela antipelo.", 79000, "ANIMALES", 8, 30, true);
        producto(p, hilo, "Mochila tejida", "Mochila tejida en crochet con hilo de algodón reciclado. Varios colores.", 120000, "MODA", 6, 0, true);
        producto(p, hilo, "Bufanda de lana", "Bufanda de lana de oveja tejida a mano, 1,8 m.", 55000, "MODA", 10, 20, true);

        p.cupones().crear(barro, "BIENVENIDO10", "10", "Bono de bienvenida en toda la tienda", LocalDate.now().plusMonths(2).toString());
        p.cupones().crear(sabor, "ALMUERZO15", "15", "Descuento en almuerzos de semana", LocalDate.now().plusWeeks(3).toString());

        // Pedidos de ejemplo repartidos en la última semana, para el gráfico del panel.
        int[][] historial = {{kit, 1, 6}, {taza, 2, 5}, {kit, 1, 3}, {taza, 1, 3}, {kit, 2, 1}, {ajiaco, 2, 2}, {tamal, 4, 0}, {galletas, 2, 4}};
        for (int i = 0; i < historial.length; i++) {
            Usuario comprador = i % 2 == 0 ? cliente : cliente2;
            p.pedidos().agregar(comprador, historial[i][0], historial[i][1]);
            Pedido pedido = p.pedidos().confirmar(comprador, "Calle 72 # 10-34, apto 501", "300 123 4567", "").get(0);
            pedido.setFecha(LocalDateTime.now().minusDays(historial[i][2]).withHour(11 + i % 6));
            if (historial[i][2] >= 3) {
                pedido.setEstado(EstadoPedido.ENTREGADO);
            } else if (historial[i][2] >= 1) {
                pedido.setEstado(EstadoPedido.CONFIRMADO);
            }
        }

        p.reportes().reportar(cliente2, sabor.getEmprendimientoId(),
                "El pedido llegó una hora tarde y no contestaban el teléfono para avisar.");

        // Deja algo en el carrito de la clienta de demostración.
        p.pedidos().agregar(cliente, taza, 1);
    }

    private static Usuario emprendedor(Plataforma p, String nombre, String correo, DatosEmprendimiento negocio) {
        return p.auth().registrarEmprendedor(nombre, correo, CLAVE_EMPRENDEDOR, CLAVE_EMPRENDEDOR, negocio);
    }

    private static int producto(Plataforma p, Usuario dueno, String nombre, String descripcion, long precio,
                                String categoria, int stock, int descuento, boolean activo) {
        return p.productos().guardar(dueno, null, new DatosProducto(nombre, descripcion, String.valueOf(precio), categoria,
                String.valueOf(stock), "", String.valueOf(descuento), activo ? "ACTIVO" : "BORRADOR")).getId();
    }
}
