package com.contaminacion.repositorio;

import com.contaminacion.modelo.Reporte;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Persistencia de reportes: usa Mongo si está disponible, sino archivos .dat. */
@Repository
public class ReporteRepositorio extends RepositorioBase<Reporte> {

    private final ReporteMongoRepository mongoRepo;

    @Autowired
    public ReporteRepositorio(@Nullable ReporteMongoRepository mongoRepo) {
        super("reportes.dat");
        this.mongoRepo = mongoRepo;
    }

    @Override
    public synchronized List<Reporte> leerTodos() {
        if (mongoRepo != null) {
            long c = mongoRepo.count();
            if (c > 0) return mongoRepo.findAll();
            try {
                List<Reporte> desdeArchivo = super.leerTodos();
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
    public synchronized void guardarTodos(List<Reporte> entidades) {
        if (mongoRepo != null) {
            mongoRepo.deleteAll();
            mongoRepo.saveAll(entidades);
            return;
        }
        super.guardarTodos(entidades);
    }
}
