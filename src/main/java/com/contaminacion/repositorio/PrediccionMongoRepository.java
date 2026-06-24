package com.contaminacion.repositorio;

import com.contaminacion.modelo.Prediccion;
import org.springframework.data.mongodb.repository.MongoRepository;

/** Repositorio Mongo para Prediccion (usa Spring Data) */
public interface PrediccionMongoRepository extends MongoRepository<Prediccion, Integer> {
}

