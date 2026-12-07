package com.elite.hospital.service;

import com.elite.hospital.enums.SituacaoConsulta;
import com.elite.hospital.enums.TipoCirurgia;
import com.elite.hospital.model.Atendimento;
import com.elite.hospital.model.AtendimentoEmergencia;
import com.elite.hospital.model.Cirurgiao;
import com.elite.hospital.model.MedicoClinicoGeral;
import com.elite.hospital.model.ConsultaRotina;
import com.elite.hospital.model.Paciente;
import com.elite.hospital.model.ProcedimentoCirurgico;
import com.elite.hospital.repository.AtendimentoRepository;
import com.elite.hospital.repository.PacienteRepository;
import com.elite.hospital.repository.ProfissionalRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AtendimentoServiceTest {

    @Mock
    private AtendimentoRepository atendimentoRepository;

    @Mock
    private PacienteRepository pacienteRepository;

    @Mock
    private ProfissionalRepository profissionalRepository;

    @InjectMocks
    private AtendimentoService atendimentoService;

    private Paciente paciente;
    private ConsultaRotina consulta;
    private Cirurgiao cirurgiao;

    @BeforeEach
    void configurarAtendimento() {
        paciente = new Paciente();
        consulta = criarConsultaValida();
        consulta.setDataHoraFim(consulta.getDataHora().plusMinutes(30));
        consulta.setPaciente(paciente);
        cirurgiao = new Cirurgiao();
    }

    @Test
    void deveMarcarConsultaComoAgendada() {
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionalRepository.findById(2L))
                .thenReturn(Optional.of(consulta.getProfissionalResponsavel()));
        when(atendimentoRepository.save(consulta)).thenReturn(consulta);

        Atendimento resultado = atendimentoService.marcarAtendimento(consulta, 1L, 2L);

        assertEquals(consulta, resultado);
        assertEquals(paciente, consulta.getPaciente());
        assertEquals(SituacaoConsulta.AGENDADA, consulta.getSituacao());
        verify(atendimentoRepository).save(consulta);
    }

    @Test
    void deveRejeitarNovoAtendimentoComId() {
        consulta.setId(10L);

        assertThrows(RuntimeException.class,
                () -> atendimentoService.marcarAtendimento(consulta, 1L, 2L));

        verify(pacienteRepository, never()).findById(1L);
        verify(atendimentoRepository, never()).save(consulta);
    }

    @Test
    void deveRejeitarMarcacaoQuandoPacienteNaoExiste() {
        when(pacienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> atendimentoService.marcarAtendimento(consulta, 99L, 2L));

        verify(profissionalRepository, never()).findById(2L);
        verify(atendimentoRepository, never()).save(consulta);
    }

    @Test
    void deveRejeitarMarcacaoQuandoProfissionalNaoExiste() {
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionalRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> atendimentoService.marcarAtendimento(consulta, 1L, 99L));

        verify(atendimentoRepository, never()).save(consulta);
    }

    @Test
    void deveRejeitarNovoAtendimentoQueNaoComecaAgendado() {
        consulta.setSituacao(SituacaoConsulta.AGENDADA);
        consulta.setSituacao(SituacaoConsulta.CONFIRMADA);
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionalRepository.findById(2L))
                .thenReturn(Optional.of(consulta.getProfissionalResponsavel()));

        assertThrows(RuntimeException.class,
                () -> atendimentoService.marcarAtendimento(consulta, 1L, 2L));

        verify(atendimentoRepository, never()).save(consulta);
    }

    @Test
    void deveAtualizarSituacaoDoAtendimento() {
        consulta.setSituacao(SituacaoConsulta.AGENDADA);
        consulta.setSituacao(SituacaoConsulta.CONFIRMADA);
        when(atendimentoRepository.findById(10L)).thenReturn(Optional.of(consulta));
        when(atendimentoRepository.save(consulta)).thenReturn(consulta);

        Atendimento resultado =
                atendimentoService.atualizarSituacao(10L, SituacaoConsulta.EM_ATENDIMENTO);

        assertEquals(SituacaoConsulta.EM_ATENDIMENTO, resultado.getSituacao());
        verify(atendimentoRepository).save(consulta);
    }

    @Test
    void deveRejeitarAtualizacaoDeAtendimentoInexistente() {
        when(atendimentoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> atendimentoService.atualizarSituacao(99L, SituacaoConsulta.CONFIRMADA));

        verify(atendimentoRepository, never()).save(consulta);
    }

    @Test
    void deveDefinirDataEfetivaAoIniciarProcedimentoCirurgico() {
        ProcedimentoCirurgico procedimento = criarProcedimentoValido();
        when(atendimentoRepository.findById(20L)).thenReturn(Optional.of(procedimento));
        when(atendimentoRepository.save(procedimento)).thenReturn(procedimento);

        Atendimento resultado =
                atendimentoService.atualizarSituacao(20L, SituacaoConsulta.EM_ATENDIMENTO);

        assertEquals(SituacaoConsulta.EM_ATENDIMENTO, resultado.getSituacao());
        assertNotNull(procedimento.getDataHoraEfetiva());
        verify(atendimentoRepository).save(procedimento);
    }

    @Test
    void deveAdicionarObservacaoAConsultaDeRotinaConcluida() {
        consulta.setSituacao(SituacaoConsulta.AGENDADA);
        consulta.setSituacao(SituacaoConsulta.CONFIRMADA);
        consulta.setSituacao(SituacaoConsulta.EM_ATENDIMENTO);
        consulta.setSituacao(SituacaoConsulta.CONCLUIDA);
        when(atendimentoRepository.findById(10L)).thenReturn(Optional.of(consulta));
        when(atendimentoRepository.save(consulta)).thenReturn(consulta);

        Atendimento resultado = atendimentoService.adicionarObservacao(10L, "Retorno recomendado");

        assertEquals("Retorno recomendado", consulta.getObservacoes());
        assertEquals(consulta, resultado);
        verify(atendimentoRepository).save(consulta);
    }

    @Test
    void deveRejeitarObservacaoEmAtendimentoQueNaoEConsultaDeRotina() {
        AtendimentoEmergencia emergencia = new AtendimentoEmergencia();
        when(atendimentoRepository.findById(10L)).thenReturn(Optional.of(emergencia));

        assertThrows(RuntimeException.class,
                () -> atendimentoService.adicionarObservacao(10L, "Observação"));

        verify(atendimentoRepository, never()).save(emergencia);
    }

    @Test
    void deveRejeitarObservacaoAntesDaConclusaoDaConsulta() {
        consulta.setSituacao(SituacaoConsulta.AGENDADA);
        when(atendimentoRepository.findById(10L)).thenReturn(Optional.of(consulta));

        assertThrows(RuntimeException.class,
                () -> atendimentoService.adicionarObservacao(10L, "Observação"));

        verify(atendimentoRepository, never()).save(consulta);
    }

    @Test
    void deveListarAtendimentosAguardandoAvaliacao() {
        List<Atendimento> atendimentos = List.of(consulta);
        when(atendimentoRepository.findBySituacaoIn(
                List.of(SituacaoConsulta.AGENDADA, SituacaoConsulta.CONFIRMADA)))
                .thenReturn(atendimentos);

        List<Atendimento> resultado = atendimentoService.listarAguardandoAvaliacao();

        assertEquals(atendimentos, resultado);
    }

    @Test
    void deveListarAtendimentosAvaliados() {
        List<Atendimento> atendimentos = List.of(consulta);
        when(atendimentoRepository.findBySituacaoIn(
                List.of(SituacaoConsulta.EM_ATENDIMENTO, SituacaoConsulta.CONCLUIDA)))
                .thenReturn(atendimentos);

        List<Atendimento> resultado = atendimentoService.listarAvaliados();

        assertEquals(atendimentos, resultado);
    }

    private ConsultaRotina criarConsultaValida() {
        ConsultaRotina novaConsulta = new ConsultaRotina();
        novaConsulta.setDataHora(LocalDateTime.of(2026, 12, 6, 10, 0));
        novaConsulta.setProfissionalResponsavel(new MedicoClinicoGeral());
        novaConsulta.setMotivo("Consulta de rotina");
        return novaConsulta;
    }

    private ProcedimentoCirurgico criarProcedimentoValido() {
        ProcedimentoCirurgico procedimento = new ProcedimentoCirurgico();
        procedimento.setPaciente(paciente);
        procedimento.setProfissionalResponsavel(cirurgiao);
        procedimento.setDataHora(LocalDateTime.of(2026, 12, 6, 11, 0));
        procedimento.setDescricao("Procedimento de teste");
        procedimento.setTipoCirurgia(TipoCirurgia.ELETIVA);
        procedimento.setSituacao(SituacaoConsulta.AGENDADA);
        return procedimento;
    }
}
