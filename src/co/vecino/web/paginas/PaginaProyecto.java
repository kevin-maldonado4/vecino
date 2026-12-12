package co.vecino.web.paginas;

import co.vecino.web.Respuesta;
import co.vecino.web.Router;
import co.vecino.web.Solicitud;
import co.vecino.web.Vistas;

import static co.vecino.web.Vistas.esc;

/**
 * Documentación del proyecto dentro de la aplicación: contenido de la "Actividad 2 - Documento de
 * formulación" y de la "Actividad 4 - Historias de usuario y prototipos", con la forma de verificar
 * cada historia de usuario en la aplicación.
 */
public class PaginaProyecto {

    private record Historia(String codigo, String titulo, String modulo, String como, String quiero, String para,
                            String[] criterios, String verificar) {
    }

    private static final Historia[] HISTORIAS = {
            new Historia("HU-01", "Registro de nuevo emprendimiento", "Módulo 1: Gestión de emprendimientos",
                    "Emprendedor de Bogotá",
                    "Registrar los datos de mi negocio (nombre, categoría, descripción y ubicación) mediante un formulario en la plataforma",
                    "Que el equipo administrador lo revise y me permita publicar mis productos, servicios y ofertas.",
                    new String[]{"El formulario incluye campos obligatorios: nombre comercial, categoría, descripción y ubicación en Bogotá.",
                            "Al enviar el registro la plataforma asigna automáticamente el estado «Pendiente de revisión».",
                            "Se validan los datos requeridos antes de permitir el envío del formulario."},
                    "/registro?rol=EMPRENDEDOR → enviar vacío para ver las validaciones; completar y enviar para ver el estado pendiente."),
            new Historia("HU-02", "Crear cuenta de cliente", "Módulo 2: Creación de cuenta para clientes", "Cliente de Bogotá",
                    "Descubrir negocios, productos y promociones disponibles en Bogotá", "Cumplir mi objetivo dentro de la plataforma.",
                    new String[]{"Al seleccionar el rol cliente se ven los campos nombre, correo, contraseña y confirmación.",
                            "Con datos válidos, al pulsar «Registrarme» se confirma que la cuenta fue creada y se habilita el acceso.",
                            "Si hay algún campo vacío o no válido se informa el error y no se permite avanzar."},
                    "/registro → rol Cliente. Probar contraseñas distintas, correo inválido o repetido (cliente@vecino.co)."),
            new Historia("HU-03", "Inicio de sesión según el rol", "Módulo 3: Diferentes vistas según el rol",
                    "Cliente, emprendedor y administrador", "Acceder a funcionalidades según mi perfil",
                    "Poder realizar compras, crear productos y gestionar solicitudes.",
                    new String[]{"El cliente consulta una vista con los productos disponibles con promoción/cupón.",
                            "El emprendedor valida su negocio, productos existentes y promociones vigentes.",
                            "El administrador revisa las solicitudes de futuros negocios y valida los reportes de los negocios."},
                    "/login con las cuentas de demostración. El rol se toma de la cuenta (no se muestra «Administrador» al público)."),
            new Historia("HU-04", "Registrar emprendimiento", "Módulo 4: Formulario previo para emprendedores", "Emprendedor",
                    "Solicitar la revisión de mi negocio para promocionarlo en la página", "Dar a conocer los productos que estoy ofreciendo.",
                    new String[]{"Al seleccionar el rol emprendedor en la creación de cuenta se abre un formulario con nombre del comercio, tipo de productos, descripción, ubicación y datos de contacto.",
                            "Una vez enviada la solicitud se guarda con estado pendiente.",
                            "Al iniciar sesión el emprendedor ve si fue aceptado, con nuevos menús relacionados a su emprendimiento."},
                    "Ingresar con cafe@vecino.co (pendiente) y con barro@vecino.co (aprobado) y comparar los menús del panel."),
            new Historia("HU-05", "Revisar y aprobar negocios", "Módulo 5: Solicitudes de emprendimientos", "Administrador",
                    "Verificar las solicitudes de negocios y autorizar negocios",
                    "Brindar oportunidades a nuevos comercios y hacer la página web más visible.",
                    new String[]{"Si existen solicitudes, en el panel se ve el nombre del negocio con un botón de detalle.",
                            "Al pulsar el botón se despliega una ventana con la información del formulario.",
                            "En la ventana hay dos botones: aprobar o denegar; este último con un motivo."},
                    "/admin con admin@vecino.co → «Ver detalle» en «Cafe internet». Denegar sin motivo muestra el error."),
            new Historia("HU-06", "Panel del emprendimiento", "Módulo 6: Panel del rol de emprendimientos", "Emprendedor",
                    "Agregar productos con su respectiva información y promoción", "Ofrecer mis productos a los clientes.",
                    new String[]{"Se visualiza un apartado de «Mi negocio» y de «Productos».",
                            "En «Mi negocio» se ve la información general del emprendimiento.",
                            "En «Productos» se ven los productos, su precio, si tienen promoción y la opción de agregar uno nuevo."},
                    "/panel con barro@vecino.co → Mis productos → Agregar producto; Ofertas y bonos → crear un bono."),
            new Historia("HU-07", "Búsqueda de productos", "Módulo 7: Buscar productos", "Cliente",
                    "Encontrar emprendimientos o productos según mi gusto", "Poder comprar lo que estoy buscando fácilmente.",
                    new String[]{"Existe una barra de búsqueda para productos.",
                            "Si se busca un producto que no existe la web lo indica.",
                            "Al dar clic en un producto se muestra su información."},
                    "/buscar?q=ceramica (sin tilde también funciona) y /buscar?q=bicicleta para ver el aviso sin resultados."),
            new Historia("HU-08", "Confirmar compra", "Módulo 8: Compras de productos", "Cliente",
                    "Confirmar mis compras y tener método de pago en efectivo", "Poder conseguir mis productos deseados.",
                    new String[]{"Si un producto cuenta con descuento/cupón se indica.",
                            "Se tiene método de pago en efectivo.",
                            "Si se cancela la compra el producto se mantiene en el carrito."},
                    "/carrito con cliente@vecino.co → bono BIENVENIDO10 → Continuar → Cancelar (el carrito se conserva) → Confirmar."),
    };

    public void registrar(Router r) {
        r.get("/proyecto", this::documentacion);
    }

    private Respuesta documentacion(Solicitud s) {
        StringBuilder c = new StringBuilder();
        c.append("<h1>Proyecto Vecino</h1><p class=\"tenue\">Aplicación web para la promoción de nuevos emprendimientos de Bogotá mediante bonos y descuentos. ")
                .append("Corporación Universitaria Iberoamericana · Facultad de Ingeniería · Ingeniería de Software · Proyecto de software · Docente: Ana Mosquera.</p>")
                .append("<div class=\"equipo\" style=\"margin-bottom:28px\">")
                .append(Vistas.insignia("Kevin Leonardo Maldonado Bustos", "verde"))
                .append(Vistas.insignia("Luis Santiago Cortés Álvarez", "verde"))
                .append(Vistas.insignia("Reny Cabeza Serna", "verde")).append("</div>");

        c.append("<div class=\"doc\"><nav class=\"doc-indice tarjeta\" aria-label=\"Índice\">")
                .append(indice("introduccion", "Introducción")).append(indice("problematica", "Problemática"))
                .append(indice("alcance", "Alcance y restricciones")).append(indice("criterios", "Criterios de aceptación"))
                .append(indice("objetivos", "Objetivos")).append(indice("justificacion", "Justificación"))
                .append(indice("plazos", "Alcance por plazos")).append(indice("riesgos", "Matriz de riesgos"))
                .append(indice("cronograma", "Cronograma")).append(indice("historias", "Historias de usuario"))
                .append(indice("prototipo", "Prototipo")).append(indice("referencias", "Referencias"))
                .append("</nav><div>");

        seccion(c, "introduccion", "Introducción",
                "<p>A partir de las clases asincrónicas y las lecturas, el equipo propuso un negocio distinto e innovador: una aplicación para nuevos "
                        + "emprendedores que, para atraer al público, ofrece bonos y descuentos que los usuarios pueden comprar a mejor precio. Así, las "
                        + "personas del común y los emprendedores salen ganando mutuamente.</p>"
                        + "<p>El prototipado permite representar la idea de forma visual y probarla antes de construirla por completo, detectar errores, "
                        + "validar requisitos y ajustar el diseño en fases tempranas, reduciendo costos y tiempos de desarrollo.</p>");

        seccion(c, "problematica", "Descripción de la problemática",
                "<p>Hoy es complicado emprender: no solo por las ventas, sino por darse a conocer como marca en un mundo digital donde la relevancia se "
                        + "mide en seguidores y se compite por visualizaciones, por ejemplo en videos cortos de TikTok.</p>"
                        + "<p>La propuesta es una app en la que los nuevos negocios tengan un espacio para ofrecer bonos o descuentos de sus productos o "
                        + "servicios, de modo que la competencia no sea por visualización sino por <strong>precio y oferta</strong>. El emprendimiento se "
                        + "hace más conocido y los clientes obtienen descuentos, con segmentos de mercado como comida, animales, arte, entre otros.</p>");

        seccion(c, "alcance", "Alcance del proyecto y restricciones",
                "<p>La aplicación no deja ningún negocio por fuera (salvo productos dañinos o ilegales) y puede ofrecer todo tipo de productos si los "
                        + "nuevos negocios se registran en ella.</p><ul>"
                        + "<li><strong>Registro de empresas:</strong> si los negocios no se registran no hay oferta; dependemos en gran parte de ellos.</li>"
                        + "<li><strong>Cantidad de bonos/descuentos:</strong> debe existir un acuerdo mutuo para que sea rentable para la plataforma y para el emprendimiento.</li>"
                        + "<li><strong>Envíos:</strong> los negocios de productos se encargan directamente de los envíos, con limitación de ciudad. "
                        + "<em>En la app: cada pedido queda a cargo del emprendimiento, que contacta al cliente para la entrega y el pago en efectivo.</em></li></ul>");

        seccion(c, "criterios", "Criterios de aceptación del documento de formulación",
                tabla(new String[]{"Criterio", "Implementación en la aplicación"}, new String[][]{
                        {"Registro de empresas con formulario (negocio, categoría, descripción, ubicación) pendiente de revisión", "Registro con rol Emprendedor → estado «Pendiente de revisión»"},
                        {"Selección y filtro por categoría para usuarios y emprendedores", "Filtros en /buscar y /emprendimientos; categoría en cada producto"},
                        {"Creación de ofertas/bonos sobre productos o servicios", "Panel → Ofertas y bonos (descuento por producto + códigos de bono)"},
                        {"Publicación de productos con descripción, precio, imágenes y disponibilidad", "Panel → Mis productos → Agregar producto"},
                        {"Filtro de búsqueda centrado en los emprendimientos con más búsquedas", "Orden por relevancia: promociones y negocios con más visitas primero"}}));

        seccion(c, "objetivos", "Objetivos",
                "<h3>Objetivo general</h3><p>Desarrollar una app web orientada a la promoción de nuevos emprendimientos, que permita registrar y publicar "
                        + "productos o servicios, crear y publicar ofertas, bonos o cupones de descuento, y facilite a los compradores buscar emprendimientos "
                        + "o productos de acuerdo con sus intereses y su ubicación.</p><h3>Objetivos específicos</h3><ul>"
                        + "<li>Analizar las necesidades de emprendimientos nuevos y existentes para identificar las principales funcionalidades.</li>"
                        + "<li>Definir los requisitos funcionales y no funcionales: registro de emprendimientos, publicación de productos, ofertas y búsquedas.</li>"
                        + "<li>Diseñar la estructura y la interfaz, con organización por categorías.</li>"
                        + "<li>Desarrollar el registro y gestión de emprendimientos, productos, ofertas y bonos.</li>"
                        + "<li>Implementar mecanismos de búsqueda por diferentes criterios.</li>"
                        + "<li>Validar el funcionamiento mediante pruebas según los requisitos y criterios de aceptación (ver <code>probar.bat</code>).</li></ul>");

        seccion(c, "justificacion", "Justificación",
                "<p>Los comerciantes tienen dificultades para darse a conocer en un entorno digital muy competitivo, donde la visibilidad depende del número "
                        + "de seguidores. Esta aplicación da alcance a los emprendedores en un espacio digital, facilitando la promoción de sus productos, "
                        + "servicios, ofertas, bonos y descuentos.</p>");

        seccion(c, "plazos", "Alcance por plazos",
                "<h3>Corto plazo (implementado en esta versión) " + Vistas.insignia("Producto mínimo funcional", "verde") + "</h3><ul>"
                        + "<li>✅ Registrar emprendimientos mediante un formulario.</li><li>✅ Revisión y aprobación de los emprendimientos registrados.</li>"
                        + "<li>✅ Registrar y publicar productos o servicios.</li><li>✅ Clasificar emprendimientos y productos por categorías.</li>"
                        + "<li>✅ Crear ofertas, bonos y descuentos.</li><li>✅ Consultar emprendimientos y sus productos o servicios.</li>"
                        + "<li>✅ Filtros de búsqueda por categoría y ubicación.</li><li>✅ Información básica de los emprendimientos y sus ofertas.</li></ul>"
                        + "<h3>Mediano plazo</h3><ul><li>Valoraciones y reseñas · Favoritos · Notificaciones de nuevas ofertas</li>"
                        + "<li>✅ Filtros por ubicación, precio, categoría y disponibilidad (parcial: orden por precio y descuento)</li>"
                        + "<li>✅ Estadísticas para emprendedores (parcial: panel con métricas y gráfico)</li>"
                        + "<li>Mejores mecanismos de validación de bonos · Cobertura en otras ciudades</li></ul>"
                        + "<h3>Largo plazo</h3><ul><li>Plataforma a nivel nacional · Métodos de pago (tarjeta, PSE, Nequi) · Integración con mensajería</li>"
                        + "<li>Recomendaciones personalizadas · Aplicación móvil · Análisis de datos de consumo · Alianzas y nuevas categorías</li></ul>");

        seccion(c, "riesgos", "Matriz de riesgos",
                tabla(new String[]{"Riesgo", "Probabilidad", "Impacto", "Nivel", "Medida de prevención", "En la aplicación"}, new String[][]{
                        {"Fallas en la aplicación", "Media", "Alto", "Alto", "Realizar pruebas antes del lanzamiento", "Pruebas automáticas (probar.bat) y validación de formularios"},
                        {"Poca cantidad de usuarios", "Media", "Medio", "Medio", "Promocionar la aplicación en redes sociales", "Bonos, promociones destacadas y perfil público con redes"},
                        {"Problemas de seguridad de datos", "Baja", "Alto", "Alto", "Implementar contraseñas y medidas de protección", "Contraseñas con hash PBKDF2 + sal, sesiones HttpOnly, control por rol"},
                        {"Retrasos en el desarrollo", "Media", "Medio", "Medio", "Organizar actividades y fechas de entrega", "Cronograma por etapas"},
                        {"Falta de recursos económicos", "Media", "Alto", "Alto", "Elaborar y controlar el presupuesto desde el inicio", "Sin dependencias ni licencias: solo el JDK"}}));

        seccion(c, "cronograma", "Cronograma",
                tabla(new String[]{"Actividad", "Responsable", "Duración"}, new String[][]{
                        {"Identificación de necesidades de los emprendedores", "Equipo de trabajo", "1 semana"},
                        {"Diseño de la aplicación", "Equipo de diseño", "1 semana"},
                        {"Desarrollo de la aplicación", "Equipo de desarrollo", "2 semanas"},
                        {"Pruebas y corrección de errores", "Equipo de trabajo", "1 semana"},
                        {"Implementación y lanzamiento", "Equipo de trabajo", "1 semana"},
                        {"Promoción de la aplicación", "Equipo de marketing", "1 semana"},
                        {"Evaluación de resultados", "Todo el equipo", "1 semana"}})
                        + "<p class=\"tenue\">Duración total estimada: 8 semanas. El presupuesto del documento es teórico y se presentó como imagen.</p>");

        StringBuilder hu = new StringBuilder("<p>Historias del documento «Historias de Usuario y Prototipos de la Plataforma Vecino». Todas tienen prioridad alta.</p>");
        for (Historia h : HISTORIAS) {
            hu.append("<article class=\"hu\"><div class=\"hu-cabecera\"><h3>").append(h.codigo()).append(": ").append(esc(h.titulo())).append("</h3>")
                    .append(Vistas.insignia("Implementada", "verde")).append("</div><p class=\"tenue\" style=\"margin:0 0 6px\">").append(esc(h.modulo()))
                    .append(" · Prioridad alta</p><p style=\"margin:0\"><strong>Como</strong> ").append(esc(h.como())).append(", <strong>quiero</strong> ")
                    .append(esc(h.quiero())).append(", <strong>para</strong> ").append(esc(h.para())).append("</p><ol>");
            for (String cr : h.criterios()) {
                hu.append("<li>").append(esc(cr)).append("</li>");
            }
            hu.append("</ol><p class=\"verificar\">🔎 <strong>Cómo verificarla:</strong> ").append(esc(h.verificar())).append("</p></article>");
        }
        seccion(c, "historias", "Historias de usuario", hu.toString());

        seccion(c, "prototipo", "Prototipo y mejoras aplicadas",
                "<p>El prototipo completo está en Figma: <a href=\"https://www.figma.com/make/2g55QsFjdsYIhi3Qq07QAT/Sin-t%C3%ADtulo?fullscreen=1&amp;t=jYDNMUi6gnd8COLY-1&amp;code-node-id=0-6\" "
                        + "target=\"_blank\" rel=\"noopener\">abrir prototipo</a>. La aplicación aplica las observaciones de la revisión:</p><ul>"
                        + "<li>«Hecho en Bogotá» con texto claro sobre el panel verde (antes casi ilegible) y mayor contraste en textos grises.</li>"
                        + "<li>Botón para mostrar/ocultar contraseña y mensajes de error y validación visibles en cada campo.</li>"
                        + "<li>El inicio de sesión ya no expone la opción «Administrador»: el rol se obtiene de la cuenta.</li>"
                        + "<li>«Mi negocio» con horario, redes sociales y vista previa de cómo lo ve el cliente.</li>"
                        + "<li>«Registro recibido» indica el tiempo de revisión y ofrece «Editar mis datos»; el nombre del negocio se normaliza.</li>"
                        + "<li>El gráfico del panel tiene ejes, valores, período y leyenda; las métricas indican su período.</li>"
                        + "<li>«Mis productos» con acciones por producto (editar, publicar/borrador, eliminar), búsqueda y filtro; «Sin promoción» en gris neutro.</li>"
                        + "<li>«Pedido recibido» muestra número de orden, productos, total, tiempo y medio de contacto, y la acción «Ver mis pedidos».</li></ul>");

        seccion(c, "referencias", "Referencias",
                "<ul><li>Pressman, R. S. (2021). <em>Ingeniería de software</em>. McGraw-Hill Interamericana. Cap. 24–26, pp. 490–548.</li>"
                        + "<li>Omaña, M. (2012). <em>Manufactura esbelta: una contribución para el desarrollo de software con calidad</em>. Red Enlace, pp. 14–18.</li>"
                        + "<li>Sommerville, I. (2005). <em>Ingeniería del software</em>. Pearson Educación.</li>"
                        + "<li>Gual Ortí, J. (2016). <em>Fundamentos del modelado y prototipado virtual en el diseño de productos</em>. Universitat Jaume I. Cap. 2 y 3.</li>"
                        + "<li>Suárez, E. C. (2017). Prototipo, contexto e ingeniería del software. <em>Estudios de Postgrado en Sistemas de Información</em>, 2-20.</li></ul>");

        c.append("</div></div>");
        return Respuesta.html(Vistas.pagina(s, "Documentación del proyecto", c.toString()));
    }

    private static String indice(String id, String texto) {
        return "<a href=\"#" + id + "\">" + esc(texto) + "</a>";
    }

    private static void seccion(StringBuilder c, String id, String titulo, String cuerpo) {
        c.append("<section class=\"tarjeta\" id=\"").append(id).append("\"><h2>").append(esc(titulo)).append("</h2>").append(cuerpo).append("</section>");
    }

    private static String tabla(String[] cabeceras, String[][] filas) {
        StringBuilder b = new StringBuilder("<div class=\"tabla-envoltura\"><table class=\"tabla\"><thead><tr>");
        for (String h : cabeceras) {
            b.append("<th>").append(esc(h)).append("</th>");
        }
        b.append("</tr></thead><tbody>");
        for (String[] f : filas) {
            b.append("<tr>");
            for (String x : f) {
                String clase = switch (x) {
                    case "Alto" -> Vistas.insignia(x, "rojo");
                    case "Medio", "Media" -> Vistas.insignia(x, "ambar");
                    case "Baja" -> Vistas.insignia(x, "verde");
                    default -> esc(x);
                };
                b.append("<td>").append(clase).append("</td>");
            }
            b.append("</tr>");
        }
        return b.append("</tbody></table></div>").toString();
    }
}
