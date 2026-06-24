package com.contaminacion.repositorio;

import com.contaminacion.excepciones.PersistenciaException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio genérico abstracto que persiste entidades en archivos binarios
 * mediante serialización de Java. Es el equivalente orientado a objetos de las
 * operaciones fwrite/fread sobre archivos ".dat" del programa original en C.
 *
 * Aplica ABSTRACCIÓN: define el contrato común de almacenamiento.
 * Aplica GENERICIDAD (<T>) para reutilizar el mismo código en todas las entidades.
 *
 * @param <T> tipo de entidad serializable a almacenar
 */
public abstract class RepositorioBase<T extends Serializable> {

    /** Carpeta donde se guardan los archivos .dat (configurable). */
    protected static final String CARPETA_DATOS = "datos";

    private final Path archivo;

    protected RepositorioBase(String nombreArchivo) {
        try {
            Path carpeta = Paths.get(CARPETA_DATOS);
            if (!Files.exists(carpeta)) {
                Files.createDirectories(carpeta);
            }
            this.archivo = carpeta.resolve(nombreArchivo);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo preparar el almacenamiento", e);
        }
    }

    /** Lee todas las entidades almacenadas. Devuelve lista vacía si el archivo no existe. */
    @SuppressWarnings("unchecked")
    public synchronized List<T> leerTodos() {
        if (!Files.exists(archivo)) {
            return new ArrayList<>();
        }
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(archivo)))) {
            Object obj = in.readObject();
            if (obj instanceof List<?> lista) {
                return new ArrayList<>((List<T>) lista);
            }
            return new ArrayList<>();
        } catch (EOFException e) {
            return new ArrayList<>();
        } catch (IOException | ClassNotFoundException e) {
            throw new PersistenciaException("Error al leer " + archivo, e);
        }
    }

    /** Sobrescribe el archivo con la lista completa de entidades. */
    public synchronized void guardarTodos(List<T> entidades) {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(Files.newOutputStream(archivo)))) {
            out.writeObject(new ArrayList<>(entidades));
        } catch (IOException e) {
            throw new PersistenciaException("Error al guardar " + archivo, e);
        }
    }
}
