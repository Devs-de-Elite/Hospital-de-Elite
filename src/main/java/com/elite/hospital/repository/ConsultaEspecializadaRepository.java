package com.elite.hospital.repository;

import com.elite.hospital.model.ConsultaEspecializada;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConsultaEspecializadaRepository extends MongoRepository<ConsultaEspecializada, String> {

}
