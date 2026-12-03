package com.clinica.persistencia;

import com.clinica.excepcion.PersistenciaException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Clase base de todos los repositorios. Sabe leer y escribir UN archivo JSON
 * completo; las subclases solo indican qué archivo es, qué tipo de dato guarda
 * y cuál es su contenido inicial.
 * <p>
 * Buenas prácticas aplicadas:
 * <ul>
 *   <li>UTF-8 siempre, para que acentos y "ñ" no se dañen.</li>
 *   <li>Si el archivo no existe se crea con los datos iniciales.</li>
 *   <li>Escritura segura: primero se escribe un archivo temporal y luego se
 *       reemplaza el original, así un corte de luz no deja el JSON a medias.</li>
 * </ul>
 *
 * @param <T> tipo de dato que guarda el archivo (lista, mapa u objeto)
 */
public abstract class RepositorioJson<T> {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    private final Path archivo;
    private final Type tipo;

    protected RepositorioJson(Path archivo, Type tipo) {
        this.archivo = archivo;
        this.tipo = tipo;
    }

    /** Contenido con el que se crea el archivo la primera vez. */
    protected abstract T valorInicial();

    public Path getArchivo() {
        return archivo;
    }

    /** Lee el archivo; si no existe lo crea con {@link #valorInicial()}. */
    public synchronized T cargar() {
        if (!Files.exists(archivo)) {
            T inicial = valorInicial();
            guardar(inicial);
            return inicial;
        }
        try (Reader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            T datos = GSON.fromJson(lector, tipo);
            return datos != null ? datos : valorInicial();
        } catch (IOException | JsonParseException e) {
            throw new PersistenciaException("No se pudo leer el archivo " + archivo.getFileName(), e);
        }
    }

    /** Escribe todo el contenido de forma segura (archivo temporal + reemplazo). */
    public synchronized void guardar(T datos) {
        try {
            Files.createDirectories(archivo.toAbsolutePath().getParent());
            Path temporal = archivo.resolveSibling(archivo.getFileName() + ".tmp");
            try (Writer escritor = Files.newBufferedWriter(temporal, StandardCharsets.UTF_8)) {
                GSON.toJson(datos, tipo, escritor);
            }
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar el archivo " + archivo.getFileName(), e);
        }
    }
}
