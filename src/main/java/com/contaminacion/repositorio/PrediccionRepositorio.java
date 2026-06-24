package com.contaminacion.repositorio;

import com.contaminacion.modelo.Prediccion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Persistencia de predicciones: usa Mongo si está disponible, sino archivos .dat. */
@Repository
public class PrediccionRepositorio extends RepositorioBase<Prediccion> {

    private final PrediccionMongoRepository mongoRepo;

    @Autowired
    public PrediccionRepositorio(@Nullable PrediccionMongoRepository mongoRepo) {
        super("predicciones.dat");
        this.mongoRepo = mongoRepo;
    }

    @Override
    public synchronized List<Prediccion> leerTodos() {
        if (mongoRepo != null) {
            long c = mongoRepo.count();
            if (c > 0) return mongoRepo.findAll();
            try {
                List<Prediccion> desdeArchivo = super.leerTodos();
                if (!desdeArchivo.isEmpty()) {
                    mongoRepo.saveAll(desdeArchivo);
                    return desdeArchivo;
                }
            } catch (Exception e) {
                // Si el archivo .dat es incompatible, ignorar y usar Mongo
            }
            return mongoRepo.findAll();
        }
        return super.leerTodos();
    }

    @Override
    public synchronized void guardarTodos(List<Prediccion> entidades) {
        if (mongoRepo != null) {
            mongoRepo.deleteAll();
            mongoRepo.saveAll(entidades);
            return;
        }
        super.guardarTodos(entidades);
    }
}
