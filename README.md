# Vecino — Plataforma de emprendimientos de Bogotá

Aplicación web en **Java 21** construida a partir de los documentos del proyecto:

- *Actividad 2 – Documento de formulación del proyecto* (problemática, objetivos, alcance, criterios de aceptación, matriz de riesgos, cronograma).
- *Actividad 4 – Historias de usuario y prototipos de la Plataforma Vecino* (HU-01 a HU-08 y revisión de los prototipos de Figma).

No usa librerías externas: solo el JDK (servidor HTTP incluido en `com.sun.net.httpserver`).

## Cómo ejecutarla

| Acción | Windows | Linux / macOS |
|---|---|---|
| Iniciar la aplicación (abre el navegador) | `ejecutar.bat` | `./vecino.sh` |
| Ejecutar las pruebas de aceptación | `probar.bat` | `./vecino.sh probar` |
| Volver a los datos de demostración | `ejecutar.bat --reiniciar` | `./vecino.sh --reiniciar` |

Luego abre <http://localhost:8080>. Si el puerto está ocupado se usa el siguiente libre (8081, 8082…).

### Desde Visual Studio Code

1. Abre la carpeta `vecino` en VS Code (*Archivo → Abrir carpeta*).
2. Instala la extensión recomendada **Extension Pack for Java** (`vscjava.vscode-java-pack`) si VS Code lo sugiere.
3. Ve a *Ejecutar y depurar* (Ctrl+Shift+D) y elige **Vecino: iniciar servidor** o **Vecino: pruebas de aceptación**.
4. Para ver la app dentro del editor: Ctrl+Shift+P → *Simple Browser: Show* → `http://localhost:8080`.

## Cuentas de demostración

| Perfil | Correo | Contraseña |
|---|---|---|
| Cliente | `cliente@vecino.co` | `Cliente123` |
| Emprendedor (aprobado: Barro & Alma) | `barro@vecino.co` | `Emprende123` |
| Emprendedor (pendiente: Cafe internet) | `cafe@vecino.co` | `Emprende123` |
| Emprendedor (rechazado) | `pedro@vecino.co` | `Emprende123` |
| Administrador | `admin@vecino.co` | `Admin12345` |

## Historias de usuario y dónde verificarlas

| HU | Funcionalidad | Ruta |
|---|---|---|
| HU-01 | Registro de emprendimiento con validación y estado *Pendiente de revisión* | `/registro?rol=EMPRENDEDOR` |
| HU-02 | Crear cuenta de cliente (nombre, correo, contraseña, confirmación) | `/registro` |
| HU-03 | Inicio de sesión: cada rol llega a su vista | `/login` |
| HU-04 | Formulario previo del emprendedor y menús nuevos al ser aprobado | `/panel` |
| HU-05 | Solicitudes: *Ver detalle*, aprobar o denegar con motivo | `/admin` |
| HU-06 | Panel: Mi negocio, Mis productos (precio, promoción, agregar) | `/panel/productos` |
| HU-07 | Búsqueda con aviso de "sin resultados" y detalle del producto | `/buscar` |
| HU-08 | Carrito, bonos, pago en efectivo, cancelar conserva el carrito | `/carrito` |

La página `/proyecto` muestra toda la documentación (objetivos, alcance, riesgos, cronograma e historias) dentro de la aplicación.

## Estructura

```
src/co/vecino/
  App.java                  punto de entrada
  modelo/                   entidades: Usuario, Emprendimiento, Producto, Cupon, Pedido, Reporte…
  datos/                    Repositorio (memoria + archivo datos/vecino.dat) y Semilla (datos demo)
  servicio/                 reglas de negocio y validaciones de cada historia de usuario
  web/                      servidor HTTP, sesiones, enrutador, vistas HTML, estilos
  web/paginas/              páginas públicas, cuenta, cliente, emprendedor, administrador, proyecto
test/co/vecino/
  PruebasVecino.java        21 pruebas de aceptación (servicios + HTTP de extremo a extremo)
```

## Seguridad (matriz de riesgos)

- Contraseñas guardadas con hash **PBKDF2-SHA256** y sal aleatoria; nunca en texto plano.
- Sesiones con cookie `HttpOnly` y `SameSite=Lax`; el id de sesión se renueva al iniciar sesión.
- El rol se toma de la cuenta (el inicio de sesión no expone un acceso de administrador).
- Todo el contenido escrito por usuarios se escapa antes de mostrarse (prevención de XSS).
