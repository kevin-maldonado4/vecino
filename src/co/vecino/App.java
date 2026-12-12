package co.vecino;

import co.vecino.datos.Repositorio;
import co.vecino.datos.Semilla;
import co.vecino.servicio.Plataforma;
import co.vecino.web.Servidor;

import java.awt.Desktop;
import java.io.IOException;
import java.net.BindException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

/**
 * Vecino — plataforma web para la promoción de nuevos emprendimientos de Bogotá.
 *
 * <p>Uso: {@code java -cp bin co.vecino.App [--puerto=8080] [--abrir] [--reiniciar]}</p>
 * <ul>
 *     <li>{@code --abrir}: abre el navegador al iniciar.</li>
 *     <li>{@code --reiniciar}: borra los datos guardados y vuelve a cargar los datos de demostración.</li>
 * </ul>
 */
public final class App {
    private static final Path ARCHIVO_DATOS = Path.of("datos", "vecino.dat");

    private App() {
    }

    public static void main(String[] args) throws IOException {
        List<String> a = Arrays.asList(args);
        int puerto = a.stream().filter(x -> x.startsWith("--puerto=")).map(x -> Integer.parseInt(x.substring(9)))
                .findFirst().orElse(8080);

        if (a.contains("--reiniciar")) {
            Files.deleteIfExists(ARCHIVO_DATOS);
            System.out.println("Datos reiniciados.");
        }
        Repositorio repo = Repositorio.desdeArchivo(ARCHIVO_DATOS);
        Plataforma plataforma = new Plataforma(repo);
        if (repo.estaVacio()) {
            System.out.println("Cargando datos de demostración…");
            Semilla.cargar(plataforma);
            repo.guardar();
        }

        Servidor servidor = new Servidor(plataforma);
        int real = -1;
        for (int intento = 0; intento < 10 && real < 0; intento++) {
            try {
                real = servidor.iniciar("localhost", puerto + intento);
            } catch (BindException e) {
                System.out.println("El puerto " + (puerto + intento) + " está ocupado, probando el siguiente…");
            }
        }
        if (real < 0) {
            System.err.println("No se encontró un puerto libre a partir de " + puerto + ".");
            System.exit(1);
        }

        String url = "http://localhost:" + real + "/";
        System.out.println();
        System.out.println("  Vecino está funcionando en " + url);
        System.out.println();
        System.out.println("  Cuentas de demostración:");
        System.out.println("    Cliente ........ cliente@vecino.co / " + Semilla.CLAVE_CLIENTE);
        System.out.println("    Emprendedor .... barro@vecino.co   / " + Semilla.CLAVE_EMPRENDEDOR);
        System.out.println("    Administrador .. admin@vecino.co   / " + Semilla.CLAVE_ADMIN);
        System.out.println();
        System.out.println("  Presiona Ctrl+C para detener el servidor.");

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            repo.guardar();
            servidor.detener();
        }));

        if (a.contains("--abrir")) {
            abrirNavegador(url);
        }
    }

    private static void abrirNavegador(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(url));
            }
        } catch (IOException | UnsupportedOperationException e) {
            System.out.println("Abre " + url + " en tu navegador.");
        }
    }
}
