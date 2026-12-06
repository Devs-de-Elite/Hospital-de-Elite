package com.elite.hospital.model;

import com.elite.hospital.enums.SituacaoConsulta;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AtendimentoTest {

    private ConsultaRotina atendimento;

    @BeforeEach
    void configurarAtendimento() {
        atendimento = new ConsultaRotina();
        atendimento.setPaciente(new Paciente());
        atendimento.setProfissionalResponsavel(new MedicoClinicoGeral());
        atendimento.setDataHora(LocalDateTime.of(2026, 12, 5, 10, 0));
        atendimento.setMotivo("Consulta de rotina");
    }

    @Test
    void deveValidarAtendimentoComDadosCorretos() {
        atendimento.validarCondicoes();

        assertEquals("Consulta de rotina", atendimento.getMotivo());
        assertEquals(LocalDateTime.of(2026, 12, 5, 10, 0), atendimento.getDataHora());
    }

    @Test
    void devePermitirFluxoNormalDeSituacoes() {
        atendimento.setSituacao(SituacaoConsulta.AGENDADA);
        atendimento.setSituacao(SituacaoConsulta.CONFIRMADA);
        atendimento.setSituacao(SituacaoConsulta.EM_ATENDIMENTO);
        atendimento.setSituacao(SituacaoConsulta.CONCLUIDA);

        assertEquals(SituacaoConsulta.CONCLUIDA, atendimento.getSituacao());
    }

    @Test
    void deveRejeitarConclusaoDeAtendimentoAgendado() {
        atendimento.setSituacao(SituacaoConsulta.AGENDADA);

        assertThrows(RuntimeException.class,
                () -> atendimento.setSituacao(SituacaoConsulta.CONCLUIDA));
    }

    @Test
    void deveRejeitarSituacaoNula() {
        assertThrows(RuntimeException.class,
                () -> atendimento.setSituacao(null));
    }
}
