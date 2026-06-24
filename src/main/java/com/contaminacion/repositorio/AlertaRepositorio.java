package com.contaminacion.repositorio;

import com.contaminacion.modelo.Alerta;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Persistencia de alertas: usa Mongo si está disponible, sino archivos .dat. */
@Repository
public class AlertaRepositorio extends RepositorioBase<Alerta> {

    private final AlertaMongoRepository mongoRepo;

    @Autowired
    public AlertaRepositorio(@Nullable AlertaMongoRepository mongoRepo) {
        super("alertas.dat");
        this.mongoRepo = mongoRepo;
    }

    @Override
    public synchronized List<Alerta> leerTodos() {
        if (mongoRepo != null) {
            long c = mongoRepo.count();
            if (c > 0) return mongoRepo.findAll();
            try {
                List<Alerta> desdeArchivo = super.leerTodos();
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
    public synchronized void guardarTodos(List<Alerta> entidades) {
        if (mongoRepo != null) {
            mongoRepo.deleteAll();
            mongoRepo.saveAll(entidades);
            return;
        }
        super.guardarTodos(entidades);
    }
}
