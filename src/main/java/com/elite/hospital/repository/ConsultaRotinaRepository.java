package com.elite.hospital.repository;

import com.elite.hospital.model.ConsultaRotina;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository 
public interface ConsultaRotinaRepository extends MongoRepository<ConsultaRotina, String>{
    
}