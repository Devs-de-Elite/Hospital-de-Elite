package com.elite.hospital.service;

import com.elite.hospital.enums.SituacaoConsulta;
import com.elite.hospital.exceptions.AgendamentoInvalidoException;
import com.elite.hospital.exceptions.AtendimentoIndisponivelException;
import com.elite.hospital.model.Atendimento;
import com.elite.hospital.model.Cirurgiao;
import com.elite.hospital.model.ConsultaRotina;
import com.elite.hospital.model.Paciente;
import com.elite.hospital.model.ProcedimentoCirurgico;
import com.elite.hospital.repository.AtendimentoRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DisponibilidadeAtendimentoTest {

    private static final LocalDateTime INICIO = LocalDateTime.of(2026, 12, 8, 9, 0);

    @Mock
    private AtendimentoRepository repositorio;

    @InjectMocks
    private AtendimentoService servico;

    @Test
    void deveBloquearMesmaSalaQuandoPeriodosSeSobrepoem() {
        existe(cirurgia(1L, 2L, "SALA 1", 0, 60));
        var nova = cirurgia(3L, 4L, "  sala  1 ", 30, 90);
        var erro = assertThrows(AtendimentoIndisponivelException.class,
                () -> servico.validarDisponibilidade(nova));
        assertTrue(erro.getMessage().contains("sala"));
    }

    @Test
    void devePermitirHorarioConsecutivoOuSalasDiferentes() {
        existe(cirurgia(1L, 2L, "SALA 1", 0, 60));
        assertDoesNotThrow(() -> servico.validarDisponibilidade(cirurgia(1L, 2L, "SALA 1", 60, 90)));
        assertDoesNotThrow(() -> servico.validarDisponibilidade(cirurgia(3L, 4L, "SALA 2", 15, 45)));
    }

    @Test
    void deveExigirSalaEFimPosteriorAoInicio() {
        assertThrows(AgendamentoInvalidoException.class,
                () -> servico.validarDisponibilidade(cirurgia(1L, 2L, "", 0, 60)));
        assertThrows(AgendamentoInvalidoException.class,
                () -> servico.validarDisponibilidade(cirurgia(1L, 2L, "SALA 1", 10, 10)));
    }

    @Test
    void deveBloquearPeriodosSobrepostosDoMesmoPaciente() {
        existe(configurar(new ConsultaRotina(), 1L, 2L, 0, 60));
        var erro = assertThrows(AtendimentoIndisponivelException.class, () ->
                servico.validarDisponibilidade(configurar(new ConsultaRotina(), 1L, 3L, 30, 70)));
        assertTrue(erro.getMessage().contains("paciente"));
    }

    @Test
    void deveBloquearMesmoHorarioDoProfissionalEmRegistroAntigoSemFim() {
        Atendimento antigo = configurar(new ConsultaRotina(), 1L, 2L, 0, 60);
        antigo.setDataHoraFim(null);
        existe(antigo);
        var erro = assertThrows(AtendimentoIndisponivelException.class, () ->
                servico.validarDisponibilidade(configurar(new ConsultaRotina(), 3L, 2L, 0, 30)));
        assertTrue(erro.getMessage().contains("profissional"));
    }

    @Test
    void deveConsultarSomenteSituacoesQueMantemAReserva() {
        existe(cirurgia(1L, 2L, "SALA 1", 0, 60));
        assertDoesNotThrow(() -> servico.validarDisponibilidade(cirurgia(3L, 4L, "SALA 2", 0, 60)));
        org.mockito.Mockito.verify(repositorio).findBySituacaoIn(List.of(
                SituacaoConsulta.AGENDADA, SituacaoConsulta.CONFIRMADA, SituacaoConsulta.EM_ATENDIMENTO));
    }

    private void existe(Atendimento atendimento) {
        when(repositorio.findBySituacaoIn(List.of(SituacaoConsulta.AGENDADA,
                SituacaoConsulta.CONFIRMADA, SituacaoConsulta.EM_ATENDIMENTO)))
                .thenReturn(List.of(atendimento));
    }

    private ProcedimentoCirurgico cirurgia(Long paciente, Long profissional, String sala, int inicio, int fim) {
        var cirurgia = new ProcedimentoCirurgico();
        cirurgia.setSalaCirurgica(sala);
        configurar(cirurgia, paciente, profissional, inicio, fim);
        return cirurgia;
    }

    private Atendimento configurar(Atendimento atendimento, Long paciente, Long profissional, int inicio, int fim) {
        var p = new Paciente();
        p.setId(paciente);
        var responsavel = new Cirurgiao();
        responsavel.setId(profissional);
        atendimento.setPaciente(p);
        atendimento.setProfissionalResponsavel(responsavel);
        atendimento.setDataHora(INICIO.plusMinutes(inicio));
        atendimento.setDataHoraFim(INICIO.plusMinutes(fim));
        return atendimento;
    }
}
