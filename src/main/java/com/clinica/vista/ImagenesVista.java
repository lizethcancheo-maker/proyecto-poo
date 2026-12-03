package com.clinica.vista;

import java.nio.file.Files;
import java.nio.file.Path;
import javafx.scene.image.Image;

/**
 * Carga imágenes de productos por su nombre de archivo. Primero busca en la
 * carpeta de imágenes del proyecto (así aparecen enseguida las imágenes recién
 * agregadas, sin recompilar) y, si no está ahí, en los recursos del programa.
 */
public final class ImagenesVista {

    private ImagenesVista() {
    }

    /** @return la imagen, o null si el nombre está vacío o no se encuentra */
    public static Image cargar(Path carpeta, String nombreArchivo) {
        if (nombreArchivo == null || nombreArchivo.isBlank()) {
            return null;
        }
        Path archivo = carpeta.resolve(nombreArchivo);
        if (Files.isRegularFile(archivo)) {
            return new Image(archivo.toUri().toString(), 110.0, 80.0, true, true);
        }
        var recurso = ImagenesVista.class.getResource("/com/clinica/imagenes/" + nombreArchivo);
        return recurso == null ? null : new Image(recurso.toExternalForm(), 110.0, 80.0, true, true);
    }
}
