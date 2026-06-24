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
            try {
                List<Zona> desdeArchivo = super.leerTodos();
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

    /** Inserta o actualiza UNA zona sin borrar el resto de la coleccion. */
    public synchronized Zona guardar(Zona zona) {
        if (mongoRepo != null) {
            return mongoRepo.save(zona);
        }
        List<Zona> zonas = super.leerTodos();
        boolean reemplazada = false;
        for (int i = 0; i < zonas.size(); i++) {
            if (zonas.get(i).getId() != null && zonas.get(i).getId().equals(zona.getId())) {
                zonas.set(i, zona);
                reemplazada = true;
                break;
            }
        }
        if (!reemplazada) zonas.add(zona);
        super.guardarTodos(zonas);
        return zona;
    }

    /** Elimina UNA zona por ID. */
    public synchronized void eliminarPorId(int id) {
        if (mongoRepo != null) {
            mongoRepo.deleteById(id);
            return;
        }
        List<Zona> zonas = super.leerTodos();
        zonas.removeIf(z -> z.getId() != null && z.getId() == id);
        super.guardarTodos(zonas);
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