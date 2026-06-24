package com.contaminacion.repositorio;

import com.contaminacion.modelo.Alerta;
import org.springframework.data.mongodb.repository.MongoRepository;

/** Repositorio Mongo para Alerta (usa Spring Data) */
public interface AlertaMongoRepository extends MongoRepository<Alerta, Integer> {
}

