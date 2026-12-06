package com.elite.hospital.repository;

import com.elite.hospital.enums.Especialidade;
import com.elite.hospital.model.MedicoEspecialista;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicoEspecialistaRepository extends MongoRepository<MedicoEspecialista, String> {

    List<MedicoEspecialista> findByEspecialidadeAndDisponivelTrue(Especialidade especialidade);
    List<MedicoEspecialista> findByDisponivelTrue();
}
