package com.elite.hospital.repository;

import com.elite.hospital.model.Profissional;
import com.elite.hospital.enums.SituacaoConsulta;
import com.elite.hospital.model.ProcedimentoCirurgico;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcedimentoCirurgicoRepository extends MongoRepository<ProcedimentoCirurgico, Long> {

    List<ProcedimentoCirurgico> findByProfissionalResponsavelAndSituacao(Profissional cirurgiao, SituacaoConsulta situacao);
    List<ProcedimentoCirurgico> findByProfissionalResponsavelIdAndSituacao(Long cirurgiaoId, SituacaoConsulta situacao);
}