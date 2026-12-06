package com.elite.hospital.repository;

import com.elite.hospital.model.Profissional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfissionalRepository extends MongoRepository<Profissional, String> {
    
}