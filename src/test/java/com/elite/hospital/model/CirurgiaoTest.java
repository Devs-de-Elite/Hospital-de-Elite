package com.elite.hospital.model;

import com.elite.hospital.enums.SituacaoConsulta;
import com.elite.hospital.enums.TipoCirurgia;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CirurgiaoTest {

    private Cirurgiao cirurgiao;
    private ProcedimentoCirurgico procedimento;

    @BeforeEach
    void configurarProcedimento() {
        cirurgiao = new Cirurgiao();
        procedimento = new ProcedimentoCirurgico();
        procedimento.setPaciente(new Paciente());
        procedimento.setProfissionalResponsavel(cirurgiao);
        procedimento.setDataHora(LocalDateTime.of(2026, 12, 5, 10, 0));
        procedimento.setDescricao("Procedimento de teste");
        procedimento.setTipoCirurgia(TipoCirurgia.ELETIVA);
        procedimento.setSituacao(SituacaoConsulta.AGENDADA);
        procedimento.setSituacao(SituacaoConsulta.EM_ATENDIMENTO);
        procedimento.setDataHoraEfetiva(LocalDateTime.of(2026, 12, 5, 10, 15));
    }

    @Test
    void deveConcluirProcedimentoSobResponsabilidadeDoCirurgiao() {
        cirurgiao.RealizarAtendimento(procedimento, "Recuperação sem intercorrências");

        assertEquals(SituacaoConsulta.CONCLUIDA, procedimento.getSituacao());
        assertEquals("Recuperação sem intercorrências",
                procedimento.getObservacoesPosOperatorias());
    }

    @Test
    void deveRejeitarProcedimentoDeOutroCirurgiao() {
        Cirurgiao outroCirurgiao = new Cirurgiao();

        assertThrows(RuntimeException.class,
                () -> outroCirurgiao.RealizarAtendimento(procedimento, "Observação"));
    }

    @Test
    void deveRejeitarConclusaoDeProcedimentoNaoIniciado() {
        procedimento.setDataHoraEfetiva(null);

        assertThrows(RuntimeException.class,
                () -> cirurgiao.RealizarAtendimento(procedimento, "Observação"));
    }
}
