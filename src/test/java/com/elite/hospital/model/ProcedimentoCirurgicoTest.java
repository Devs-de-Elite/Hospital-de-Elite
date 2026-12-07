package com.elite.hospital.model;

import com.elite.hospital.exceptions.ProfissionalIncompativelException;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.elite.hospital.enums.SituacaoConsulta;
import com.elite.hospital.enums.TipoCirurgia;

class ProcedimentoCirurgicoTest {

    private ProcedimentoCirurgico procedimento;
    private Cirurgiao cirurgiao;

    @BeforeEach
    void configurarProcedimento() {
        cirurgiao = new Cirurgiao();
        procedimento = new ProcedimentoCirurgico();
        procedimento.setPaciente(new Paciente());
        procedimento.setProfissionalResponsavel(cirurgiao);
        procedimento.setDataHora(LocalDateTime.of(2026, 12, 10, 8, 0));
        procedimento.setDescricao("Apendicectomia");
        procedimento.setTipoCirurgia(TipoCirurgia.ELETIVA);
        procedimento.setSituacao(SituacaoConsulta.AGENDADA);
    }

    @Test
    void deveAceitarProcedimentoComCondicoesValidas() {
        procedimento.validarCondicoes();

        assertEquals(cirurgiao, procedimento.getProfissionalResponsavel());
    }

    @Test
    void deveRejeitarProcedimentoSemCirurgiaoComoResponsavel() {
        procedimento.setProfissionalResponsavel(new MedicoClinicoGeral());

        assertThrows(ProfissionalIncompativelException.class, () -> procedimento.validarCondicoes());
    }

    @Test
    void deveRejeitarProcedimentoSemDescricao() {
        procedimento.setDescricao(null);

        assertThrows(RuntimeException.class, () -> procedimento.validarCondicoes());
    }

    @Test
    void deveRejeitarProcedimentoSemTipoDeCirurgia() {
        procedimento.setTipoCirurgia(null);

        assertThrows(RuntimeException.class, () -> procedimento.validarCondicoes());
    }

    @Test
    void deveIniciarProcedimentoAgendado() {
        procedimento.setSituacao(SituacaoConsulta.EM_ATENDIMENTO);

        assertEquals(SituacaoConsulta.EM_ATENDIMENTO, procedimento.getSituacao());
    }

    @Test
    void deveCancelarProcedimentoAgendado() {
        procedimento.setSituacao(SituacaoConsulta.CANCELADA);

        assertEquals(SituacaoConsulta.CANCELADA, procedimento.getSituacao());
    }

    @Test
    void deveConcluirProcedimentoIniciadoComDataEfetiva() {
        procedimento.setSituacao(SituacaoConsulta.EM_ATENDIMENTO);
        procedimento.setDataHoraEfetiva(LocalDateTime.of(2026, 12, 10, 8, 15));

        procedimento.setSituacao(SituacaoConsulta.CONCLUIDA);

        assertEquals(SituacaoConsulta.CONCLUIDA, procedimento.getSituacao());
    }

    @Test
    void deveRejeitarConclusaoSemDataEfetiva() {
        procedimento.setSituacao(SituacaoConsulta.EM_ATENDIMENTO);

        assertThrows(RuntimeException.class,
                () -> procedimento.setSituacao(SituacaoConsulta.CONCLUIDA));
    }

    @Test
    void deveRejeitarConclusaoDeProcedimentoNaoIniciado() {
        procedimento.setDataHoraEfetiva(LocalDateTime.of(2026, 12, 10, 8, 15));

        assertThrows(RuntimeException.class,
                () -> procedimento.setSituacao(SituacaoConsulta.CONCLUIDA));
    }

    @Test
    void deveRejeitarSituacaoConfirmada() {
        assertThrows(RuntimeException.class,
                () -> procedimento.setSituacao(SituacaoConsulta.CONFIRMADA));
    }

    @Test
    void deveRejeitarSituacaoNaoCompareceu() {
        assertThrows(RuntimeException.class,
                () -> procedimento.setSituacao(SituacaoConsulta.NAO_COMPARECEU));
    }

    @Test
    void deveRejeitarProcedimentoNovoQueNaoComecaAgendado() {
        ProcedimentoCirurgico novoProcedimento = new ProcedimentoCirurgico();

        assertThrows(RuntimeException.class,
                () -> novoProcedimento.setSituacao(SituacaoConsulta.EM_ATENDIMENTO));
    }

    @Test
    void deveRejeitarAlterarProcedimentoJaConcluido() {
        procedimento.setSituacao(SituacaoConsulta.EM_ATENDIMENTO);
        procedimento.setDataHoraEfetiva(LocalDateTime.of(2026, 12, 10, 8, 15));
        procedimento.setSituacao(SituacaoConsulta.CONCLUIDA);

        assertThrows(RuntimeException.class,
                () -> procedimento.setSituacao(SituacaoConsulta.CANCELADA));
    }
}