package io.miku01.deluxe.persistence;

import io.miku01.deluxe.exception.PersistenciaException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

/**
 * Carpeta donde se guardan los datos del usuario (base de datos e imágenes).
 * Va en %LOCALAPPDATA% para que funcione aunque la app esté instalada en Program Files,
 * donde no se puede escribir.
 */
public final class DirectorioDatos {

    private static final String NOMBRE = "MikuDeluxe";
    private static Path raizCache;

    private DirectorioDatos() {
    }

    public static synchronized Path raiz() {
        if (raizCache == null) {
            String base = System.getenv("LOCALAPPDATA");
            Path dir = (base != null && !base.isBlank())
                    ? Path.of(base, NOMBRE)
                    : Path.of(System.getProperty("user.home"), "." + NOMBRE.toLowerCase());
            try {
                Files.createDirectories(dir);
            } catch (IOException e) {
                throw new PersistenciaException("No se pudo crear la carpeta de datos: " + dir, e);
            }
            raizCache = dir;
        }
        return raizCache;
    }

    /** Las rutas relativas (como imagenes_productos/...) se resuelven dentro de la carpeta de datos. */
    public static Path resolver(String ruta) {
        try {
            Path p = Path.of(ruta);
            return p.isAbsolute() ? p : raiz().resolve(p);
        } catch (InvalidPathException e) {
            throw new PersistenciaException("Ruta de imagen no válida: " + ruta, e);
        }
    }
}
