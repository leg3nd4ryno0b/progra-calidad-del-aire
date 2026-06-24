package com.contaminacion.repositorio;

import com.contaminacion.modelo.Reporte;
import org.springframework.data.mongodb.repository.MongoRepository;

/** Repositorio Mongo para Reporte (usa Spring Data) */
public interface ReporteMongoRepository extends MongoRepository<Reporte, Integer> {
}

