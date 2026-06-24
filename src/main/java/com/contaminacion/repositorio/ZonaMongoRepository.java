package com.contaminacion.repositorio;

import com.contaminacion.modelo.Zona;
import org.springframework.data.mongodb.repository.MongoRepository;

/** Repositorio Mongo para Zona (usa Spring Data) */
public interface ZonaMongoRepository extends MongoRepository<Zona, Integer> {
}

