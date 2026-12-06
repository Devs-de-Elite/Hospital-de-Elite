package com.elite.hospital.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.elite.hospital.enums.SituacaoConsulta;
import com.elite.hospital.enums.TipoCirurgia;
import com.elite.hospital.model.Cirurgiao;
import com.elite.hospital.model.MedicoClinicoGeral;
import com.elite.hospital.model.Paciente;
import com.elite.hospital.model.ProcedimentoCirurgico;
import com.elite.hospital.repository.PacienteRepository;
import com.elite.hospital.repository.ProcedimentoCirurgicoRepository;
import com.elite.hospital.repository.ProfissionalRepository;

@ExtendWith(MockitoExtension.class)
class ProcedimentoCirurgicoServiceTest {

    @Mock
    private AtendimentoService atendimentoService;
    
    @Mock
    private ProcedimentoCirurgicoRepository procedimentoRepository;

    @Mock
    private PacienteRepository pacienteRepository;

    @Mock
    private ProfissionalRepository profissionalRepository;

    @InjectMocks
    private ProcedimentoCirurgicoService procedimentoCirurgicoService;

    private ProcedimentoCirurgico procedimento;
    private Paciente paciente;
    private Cirurgiao cirurgiao;

    @BeforeEach
    void configurarProcedimento() {
        paciente = new Paciente();
        cirurgiao = new Cirurgiao();

        procedimento = new ProcedimentoCirurgico();
        procedimento.setPaciente(paciente);
        procedimento.setProfissionalResponsavel(cirurgiao);
        procedimento.setDataHora(LocalDateTime.of(2026, 12, 10, 8, 0));
        procedimento.setDescricao("Apendicectomia");
        procedimento.setTipoCirurgia(TipoCirurgia.ELETIVA);
    }

    @Test
    void deveMarcarProcedimentoValido() {
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionalRepository.findById(2L)).thenReturn(Optional.of(cirurgiao));
        when(procedimentoRepository.save(procedimento)).thenReturn(procedimento);

        ProcedimentoCirurgico resultado = procedimentoCirurgicoService.marcarProcedimento(procedimento, 1L, 2L);

        assertEquals(procedimento, resultado);
        assertEquals(paciente, resultado.getPaciente());
        assertEquals(cirurgiao, resultado.getProfissionalResponsavel());
        assertEquals(SituacaoConsulta.AGENDADA, resultado.getSituacao());
        verify(procedimentoRepository).save(procedimento);
    }

    @Test
    void deveLimparDataEfetivaAoMarcarProcedimento() {
        procedimento.setDataHoraEfetiva(LocalDateTime.of(2026, 12, 10, 8, 15));
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionalRepository.findById(2L)).thenReturn(Optional.of(cirurgiao));
        when(procedimentoRepository.save(procedimento)).thenReturn(procedimento);

        ProcedimentoCirurgico resultado = procedimentoCirurgicoService.marcarProcedimento(procedimento, 1L, 2L);

        assertNull(resultado.getDataHoraEfetiva());
    }

    @Test
    void deveRejeitarMarcacaoComPacienteInexistente() {
        when(pacienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> procedimentoCirurgicoService.marcarProcedimento(procedimento, 99L, 2L));

        verify(procedimentoRepository, never()).save(procedimento);
    }

    @Test
    void deveRejeitarMarcacaoComCirurgiaoInexistente() {
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionalRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> procedimentoCirurgicoService.marcarProcedimento(procedimento, 1L, 99L));

        verify(procedimentoRepository, never()).save(procedimento);
    }

    @Test
    void deveRejeitarMarcacaoComIdPreexistente() {
        procedimento.setId(10L);
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionalRepository.findById(2L)).thenReturn(Optional.of(cirurgiao));

        assertThrows(RuntimeException.class,
                () -> procedimentoCirurgicoService.marcarProcedimento(procedimento, 1L, 2L));

        verify(procedimentoRepository, never()).save(procedimento);
    }

    @Test
    void deveRejeitarMarcacaoQueNaoComecaAgendada() {
        procedimento.setSituacao(SituacaoConsulta.AGENDADA);
        procedimento.setSituacao(SituacaoConsulta.EM_ATENDIMENTO);
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionalRepository.findById(2L)).thenReturn(Optional.of(cirurgiao));

        assertThrows(RuntimeException.class,
                () -> procedimentoCirurgicoService.marcarProcedimento(procedimento, 1L, 2L));

        verify(procedimentoRepository, never()).save(procedimento);
    }

    @Test
    void deveIniciarProcedimentoAgendado() {
        procedimento.setSituacao(SituacaoConsulta.AGENDADA);
        when(procedimentoRepository.findById(5L)).thenReturn(Optional.of(procedimento));
        when(procedimentoRepository.save(procedimento)).thenReturn(procedimento);

        ProcedimentoCirurgico resultado = procedimentoCirurgicoService.iniciar(5L);

        assertEquals(SituacaoConsulta.EM_ATENDIMENTO, resultado.getSituacao());
        assertNotNull(resultado.getDataHoraEfetiva());
        verify(procedimentoRepository).save(procedimento);
    }

    @Test
    void deveRejeitarInicioDeProcedimentoInexistente() {
        when(procedimentoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> procedimentoCirurgicoService.iniciar(99L));

        verify(procedimentoRepository, never()).save(procedimento);
    }

    @Test
    void deveRejeitarInicioDeProcedimentoComCondicoesInvalidas() {
        procedimento.setSituacao(SituacaoConsulta.AGENDADA);
        procedimento.setDescricao(null);
        when(procedimentoRepository.findById(5L)).thenReturn(Optional.of(procedimento));

        assertThrows(RuntimeException.class, () -> procedimentoCirurgicoService.iniciar(5L));

        verify(procedimentoRepository, never()).save(procedimento);
    }

    @Test
    void deveConcluirProcedimentoIniciadoRegistrandoObservacoes() {
        procedimento.setSituacao(SituacaoConsulta.AGENDADA);
        procedimento.setSituacao(SituacaoConsulta.EM_ATENDIMENTO);
        procedimento.setDataHoraEfetiva(LocalDateTime.of(2026, 12, 10, 8, 15));
        when(procedimentoRepository.findById(5L)).thenReturn(Optional.of(procedimento));
        when(procedimentoRepository.save(procedimento)).thenReturn(procedimento);

        ProcedimentoCirurgico resultado = procedimentoCirurgicoService.concluir(5L, "Sem intercorrências");

        assertEquals(SituacaoConsulta.CONCLUIDA, resultado.getSituacao());
        assertEquals("Sem intercorrências", resultado.getObservacoesPosOperatorias());
        verify(procedimentoRepository).save(procedimento);
    }

    @Test
    void deveRejeitarConclusaoDeProcedimentoNaoIniciado() {
        procedimento.setSituacao(SituacaoConsulta.AGENDADA);
        when(procedimentoRepository.findById(5L)).thenReturn(Optional.of(procedimento));

        assertThrows(RuntimeException.class,
                () -> procedimentoCirurgicoService.concluir(5L, "Sem intercorrências"));

        verify(procedimentoRepository, never()).save(procedimento);
    }

    @Test
    void deveCancelarProcedimentoAgendado() {
        procedimento.setSituacao(SituacaoConsulta.AGENDADA);
        when(procedimentoRepository.findById(5L)).thenReturn(Optional.of(procedimento));
        when(procedimentoRepository.save(procedimento)).thenReturn(procedimento);

        ProcedimentoCirurgico resultado = procedimentoCirurgicoService.cancelar(5L);

        assertEquals(SituacaoConsulta.CANCELADA, resultado.getSituacao());
        verify(procedimentoRepository).save(procedimento);
    }

    @Test
    void deveRejeitarCancelamentoDeProcedimentoJaConcluido() {
        procedimento.setSituacao(SituacaoConsulta.AGENDADA);
        procedimento.setSituacao(SituacaoConsulta.EM_ATENDIMENTO);
        procedimento.setDataHoraEfetiva(LocalDateTime.of(2026, 12, 10, 8, 15));
        procedimento.setSituacao(SituacaoConsulta.CONCLUIDA);
        when(procedimentoRepository.findById(5L)).thenReturn(Optional.of(procedimento));

        assertThrows(RuntimeException.class, () -> procedimentoCirurgicoService.cancelar(5L));

        verify(procedimentoRepository, never()).save(procedimento);
    }

    @Test
    void deveListarProcedimentosRealizadosPeloCirurgiao() {
        when(profissionalRepository.findById(2L)).thenReturn(Optional.of(cirurgiao));
        when(procedimentoRepository.findByProfissionalResponsavelIdAndSituacao(
                2L, SituacaoConsulta.CONCLUIDA)).thenReturn(List.of(procedimento));

        List<ProcedimentoCirurgico> resultado = procedimentoCirurgicoService.listarRealizados(2L);

        assertEquals(List.of(procedimento), resultado);
    }

    @Test
    void deveRejeitarListagemDeRealizadosComCirurgiaoInexistente() {
        when(profissionalRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> procedimentoCirurgicoService.listarRealizados(99L));

        verify(procedimentoRepository, never()).findByProfissionalResponsavelIdAndSituacao(
                99L, SituacaoConsulta.CONCLUIDA);
    }

    @Test
    void deveRejeitarListagemDeRealizadosDeProfissionalQueNaoECirurgiao() {
        when(profissionalRepository.findById(2L)).thenReturn(Optional.of(new MedicoClinicoGeral()));

        assertThrows(RuntimeException.class,
                () -> procedimentoCirurgicoService.listarRealizados(2L));

        verify(procedimentoRepository, never()).findByProfissionalResponsavelIdAndSituacao(
                2L, SituacaoConsulta.CONCLUIDA);
    }
}