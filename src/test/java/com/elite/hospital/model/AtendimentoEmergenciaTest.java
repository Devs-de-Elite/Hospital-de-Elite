package com.elite.hospital.model;

import com.elite.hospital.enums.PrioridadeAtendimento;
import com.elite.hospital.enums.SituacaoConsulta;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AtendimentoEmergenciaTest {

    private AtendimentoEmergencia atendimento;

    @BeforeEach
    void configurarAtendimento() {
        atendimento = new AtendimentoEmergencia();
        atendimento.setPaciente(new Paciente());
        atendimento.setProfissionalResponsavel(new MedicoClinicoGeral());
        atendimento.setDataHora(LocalDateTime.of(2026, 12, 5, 10, 0));
        atendimento.setPrioridade(PrioridadeAtendimento.ALTA);
    }

    @Test
    void deveValidarEmergenciaComDadosCorretos() {
        atendimento.validarCondicoes();

        assertEquals(PrioridadeAtendimento.ALTA, atendimento.getPrioridade());
    }

    @Test
    void deveRejeitarEmergenciaSemPrioridade() {
        atendimento.setPrioridade(null);

        assertThrows(RuntimeException.class,
                () -> atendimento.validarCondicoes());
    }

    @Test
    void devePermitirIniciarDiretamenteEmergenciaAgendada() {
        atendimento.setSituacao(SituacaoConsulta.AGENDADA);

        atendimento.setSituacao(SituacaoConsulta.EM_ATENDIMENTO);

        assertEquals(SituacaoConsulta.EM_ATENDIMENTO, atendimento.getSituacao());
    }
}
