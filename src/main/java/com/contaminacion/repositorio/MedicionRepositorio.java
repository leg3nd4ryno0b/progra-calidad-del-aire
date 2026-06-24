package com.contaminacion.repositorio;

import com.contaminacion.modelo.Medicion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Persistencia de mediciones: usa Mongo si está disponible, sino archivos .dat. */
@Repository
public class MedicionRepositorio extends RepositorioBase<Medicion> {

    private final MedicionMongoRepository mongoRepo;

    @Autowired
    public MedicionRepositorio(@Nullable MedicionMongoRepository mongoRepo) {
        super("mediciones.dat");
        this.mongoRepo = mongoRepo;
    }

    @Override
    public synchronized List<Medicion> leerTodos() {
        if (mongoRepo != null) {
            long c = mongoRepo.count();
            if (c > 0) return mongoRepo.findAll();
            try {
                List<Medicion> desdeArchivo = super.leerTodos();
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

    /** Inserta o actualiza UNA medicion sin borrar el resto de la coleccion. */
    public synchronized Medicion guardar(Medicion medicion) {
        if (mongoRepo != null) {
            return mongoRepo.save(medicion);
        }
        List<Medicion> mediciones = super.leerTodos();
        boolean reemplazada = false;
        for (int i = 0; i < mediciones.size(); i++) {
            if (mediciones.get(i).getId() != null && mediciones.get(i).getId().equals(medicion.getId())) {
                mediciones.set(i, medicion);
                reemplazada = true;
                break;
            }
        }
        if (!reemplazada) mediciones.add(medicion);
        super.guardarTodos(mediciones);
        return medicion;
    }

    /** Elimina UNA medicion por ID. */
    public synchronized void eliminarPorId(int id) {
        if (mongoRepo != null) {
            mongoRepo.deleteById(id);
            return;
        }
        List<Medicion> mediciones = super.leerTodos();
        mediciones.removeIf(m -> m.getId() != null && m.getId() == id);
        super.guardarTodos(mediciones);
    }

    @Override
    public synchronized void guardarTodos(List<Medicion> entidades) {
        if (mongoRepo != null) {
            mongoRepo.deleteAll();
            mongoRepo.saveAll(entidades);
            return;
        }
        super.guardarTodos(entidades);
    }
}