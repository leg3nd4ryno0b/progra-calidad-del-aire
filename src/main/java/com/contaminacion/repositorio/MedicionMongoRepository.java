package com.contaminacion.repositorio;

import com.contaminacion.modelo.Medicion;
import org.springframework.data.mongodb.repository.MongoRepository;

/** Repositorio Mongo para Medicion (usa Spring Data) */
public interface MedicionMongoRepository extends MongoRepository<Medicion, Integer> {
}

