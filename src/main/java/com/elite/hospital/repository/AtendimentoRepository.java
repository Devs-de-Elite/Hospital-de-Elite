package com.elite.hospital.repository;

import com.elite.hospital.model.Atendimento;
import com.elite.hospital.enums.SituacaoConsulta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;

@Repository
public interface AtendimentoRepository extends JpaRepository<Atendimento, Long> {
    List<Atendimento> findBySituacaoIn(List<SituacaoConsulta> situacoes);
    List<Atendimento> findBySituacao(SituacaoConsulta situacao);

    
    boolean existsByProfissionalResponsavelIdAndDataHoraAndSituacaoIn(
        Long profissionalId,
        LocalDateTime dataHora,
        List<SituacaoConsulta> situacoes
    );

    boolean existsByPacienteIdAndDataHoraAndSituacaoIn(
        Long pacienteId,
        LocalDateTime dataHora,
        List<SituacaoConsulta> situacoes
    );
}