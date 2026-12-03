package com.clinica.persistencia;

import com.clinica.excepcion.NegocioException;
import com.clinica.excepcion.PersistenciaException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;

/**
 * Guarda las imágenes de los productos nuevos dentro de la carpeta de imágenes
 * del proyecto ({@code src/main/resources/com/clinica/imagenes}). La imagen se
 * copia con el código del producto como nombre (ej. {@code prod-009.png}), así
 * no se sobrescriben las imágenes que ya existen.
 */
public class ImagenRepositorio {

    private static final Set<String> EXTENSIONES = Set.of("png", "jpg", "jpeg", "gif");

    private final Path carpeta;

    public ImagenRepositorio(Path carpeta) {
        this.carpeta = carpeta;
    }

    public Path getCarpeta() {
        return carpeta;
    }

    /**
     * Copia la imagen elegida a la carpeta de imágenes.
     *
     * @return el nombre del archivo guardado (es lo que se escribe en catalogo.json)
     */
    public String guardar(Path origen, String codigo) {
        String nombre = origen.getFileName().toString();
        int punto = nombre.lastIndexOf('.');
        String extension = punto < 0 ? "" : nombre.substring(punto + 1).toLowerCase(Locale.ROOT);

        if (!Files.isRegularFile(origen) || !EXTENSIONES.contains(extension)) {
            throw new NegocioException("Imagen no válida", "Elige un archivo de imagen PNG, JPG o GIF.");
        }
        if (!Files.isDirectory(carpeta)) {
            throw new NegocioException("Carpeta de imágenes",
                    "No se encontró la carpeta de imágenes: " + carpeta.toAbsolutePath()
                            + "\nEjecuta el programa desde la raíz del proyecto o usa -Dclinica.imagenes=ruta.");
        }

        Path destino = carpeta.resolve(codigo.toLowerCase(Locale.ROOT) + "." + extension);
        try {
            Files.copy(origen, destino, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo copiar la imagen a " + destino, e);
        }
        return destino.getFileName().toString();
    }
}
