package com.elite.hospital.repository;

import com.elite.hospital.model.Quarto;
import com.elite.hospital.model.Internacao;
import com.elite.hospital.enums.SituacaoInternacao;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InternacaoRepository extends MongoRepository<Internacao, String> {
    long countByQuartoAndSituacao(Quarto quarto, SituacaoInternacao situacao);
    long countByQuartoIdAndSituacao(String quartoId, SituacaoInternacao situacao);
}
