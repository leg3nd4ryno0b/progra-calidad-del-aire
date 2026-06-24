package com.contaminacion.repositorio;

import com.contaminacion.modelo.Zona;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Persistencia de zonas: usa Mongo si está disponible, sino archivos .dat. */
@Repository
public class ZonaRepositorio extends RepositorioBase<Zona> {

    private final ZonaMongoRepository mongoRepo;

    @Autowired
    public ZonaRepositorio(@Nullable ZonaMongoRepository mongoRepo) {
        super("zonas.dat");
        this.mongoRepo = mongoRepo;
    }

    @Override
    public synchronized List<Zona> leerTodos() {
        if (mongoRepo != null) {
            long c = mongoRepo.count();
            if (c > 0) return mongoRepo.findAll();
            // Si no hay documentos en Mongo pero sí hay datos en disco, intentar migrarlos
            try {
                List<Zona> desdeArchivo = super.leerTodos();
                if (!desdeArchivo.isEmpty()) {
                    mongoRepo.saveAll(desdeArchivo);
                    return desdeArchivo;
                }
            } catch (Exception e) {
                // Si el archivo .dat es incompatible (después de cambios), ignorar y usar Mongo
                // Los datos iniciales se cargarán después en CargadorDatosIniciales
            }
            return mongoRepo.findAll();
        }
        return super.leerTodos();
    }

    @Override
    public synchronized void guardarTodos(List<Zona> entidades) {
        if (mongoRepo != null) {
            mongoRepo.deleteAll();
            mongoRepo.saveAll(entidades);
            return;
        }
        super.guardarTodos(entidades);
    }
}
