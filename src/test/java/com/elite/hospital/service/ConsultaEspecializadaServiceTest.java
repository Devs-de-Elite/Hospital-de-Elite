package com.elite.hospital.service;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

import com.elite.hospital.enums.Especialidade;
import com.elite.hospital.enums.SituacaoConsulta;
import com.elite.hospital.exceptions.AgendamentoInvalidoException;
import com.elite.hospital.model.ConsultaEspecializada;
import com.elite.hospital.model.MedicoClinicoGeral;
import com.elite.hospital.model.MedicoEspecialista;
import com.elite.hospital.model.Paciente;
import com.elite.hospital.repository.ConsultaEspecializadaRepository;
import com.elite.hospital.repository.PacienteRepository;
import com.elite.hospital.repository.ProfissionalRepository;

@ExtendWith(MockitoExtension.class)
class ConsultaEspecializadaServiceTest {

    @Mock
    private AtendimentoService atendimentoService;

    @Mock
    private ConsultaEspecializadaRepository consultaRepository;

    @Mock
    private PacienteRepository pacienteRepository;

    @Mock
    private ProfissionalRepository profissionalRepository;

    @InjectMocks
    private ConsultaEspecializadaService consultaEspecializadaService;

    private ConsultaEspecializada consulta;
    private Paciente paciente;
    private MedicoEspecialista especialista;

    @BeforeEach
    void configurarConsulta() {
        paciente = new Paciente();
        especialista = new MedicoEspecialista();
        especialista.setEspecialidade(Especialidade.CARDIOLOGIA);

        consulta = new ConsultaEspecializada();
        consulta.setPaciente(paciente);
        consulta.setProfissionalResponsavel(especialista);
        consulta.setDataHora(LocalDateTime.of(2026, 12, 10, 14, 0));
        consulta.setEspecialidade(Especialidade.CARDIOLOGIA);
        consulta.setMotivo("Retorno cardiológico");
    }

    @Test
    void deveMarcarConsultaValida() {
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionalRepository.findById(2L)).thenReturn(Optional.of(especialista));
        when(consultaRepository.save(consulta)).thenReturn(consulta);

        ConsultaEspecializada resultado = consultaEspecializadaService.marcarConsulta(consulta, 1L, 2L);

        assertEquals(consulta, resultado);
        assertEquals(paciente, resultado.getPaciente());
        assertEquals(especialista, resultado.getProfissionalResponsavel());
        assertEquals("Retorno cardiológico", resultado.getMotivo());
        assertEquals(SituacaoConsulta.AGENDADA, resultado.getSituacao());
        verify(consultaRepository).save(consulta);
    }

    @Test
    void deveRejeitarNovaConsultaEspecializadaSemMotivo() {
        consulta.setMotivo(" ");
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionalRepository.findById(2L)).thenReturn(Optional.of(especialista));

        assertThrows(AgendamentoInvalidoException.class,
                () -> consultaEspecializadaService.marcarConsulta(consulta, 1L, 2L));
        verify(consultaRepository, never()).save(consulta);
    }

    @Test
    void deveRejeitarMarcacaoComPacienteInexistente() {
        when(pacienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> consultaEspecializadaService.marcarConsulta(consulta, 99L, 2L));

        verify(consultaRepository, never()).save(consulta);
    }

    @Test
    void deveRejeitarMarcacaoComProfissionalInexistente() {
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionalRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> consultaEspecializadaService.marcarConsulta(consulta, 1L, 99L));

        verify(consultaRepository, never()).save(consulta);
    }

    @Test
    void deveRejeitarMarcacaoComIdPreexistente() {
        consulta.setId(10L);
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionalRepository.findById(2L)).thenReturn(Optional.of(especialista));

        assertThrows(RuntimeException.class,
                () -> consultaEspecializadaService.marcarConsulta(consulta, 1L, 2L));

        verify(consultaRepository, never()).save(consulta);
    }

    @Test
    void deveRejeitarMarcacaoComProfissionalQueNaoEEspecialista() {
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionalRepository.findById(2L)).thenReturn(Optional.of(new MedicoClinicoGeral()));

        assertThrows(RuntimeException.class,
                () -> consultaEspecializadaService.marcarConsulta(consulta, 1L, 2L));

        verify(consultaRepository, never()).save(consulta);
    }

    @Test
    void deveRejeitarMarcacaoQueNaoComecaAgendada() {
        consulta.setSituacao(SituacaoConsulta.AGENDADA);
        consulta.setSituacao(SituacaoConsulta.CONFIRMADA);
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionalRepository.findById(2L)).thenReturn(Optional.of(especialista));

        assertThrows(RuntimeException.class,
                () -> consultaEspecializadaService.marcarConsulta(consulta, 1L, 2L));

        verify(consultaRepository, never()).save(consulta);
    }

    @Test
    void deveConfirmarConsultaAgendada() {
        consulta.setSituacao(SituacaoConsulta.AGENDADA);
        when(consultaRepository.findById(5L)).thenReturn(Optional.of(consulta));
        when(consultaRepository.save(consulta)).thenReturn(consulta);

        ConsultaEspecializada resultado =
                consultaEspecializadaService.atualizarSituacao(5L, SituacaoConsulta.CONFIRMADA);

        assertEquals(SituacaoConsulta.CONFIRMADA, resultado.getSituacao());
        verify(consultaRepository).save(consulta);
    }

    @Test
    void deveIniciarConsultaConfirmada() {
        consulta.setSituacao(SituacaoConsulta.AGENDADA);
        consulta.setSituacao(SituacaoConsulta.CONFIRMADA);
        when(consultaRepository.findById(5L)).thenReturn(Optional.of(consulta));
        when(consultaRepository.save(consulta)).thenReturn(consulta);

        ConsultaEspecializada resultado =
                consultaEspecializadaService.atualizarSituacao(5L, SituacaoConsulta.EM_ATENDIMENTO);

        assertEquals(SituacaoConsulta.EM_ATENDIMENTO, resultado.getSituacao());
        verify(consultaRepository).save(consulta);
    }

    @Test
    void deveRejeitarInicioDeConsultaComCondicoesInvalidas() {
        consulta.setSituacao(SituacaoConsulta.AGENDADA);
        consulta.setSituacao(SituacaoConsulta.CONFIRMADA);
        consulta.setProfissionalResponsavel(null);
        when(consultaRepository.findById(5L)).thenReturn(Optional.of(consulta));

        assertThrows(RuntimeException.class,
                () -> consultaEspecializadaService.atualizarSituacao(5L, SituacaoConsulta.EM_ATENDIMENTO));

        verify(consultaRepository, never()).save(consulta);
    }

    @Test
    void deveRejeitarAtualizacaoDeSituacaoDeConsultaInexistente() {
        when(consultaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> consultaEspecializadaService.atualizarSituacao(99L, SituacaoConsulta.CONFIRMADA));

        verify(consultaRepository, never()).save(consulta);
    }

    @Test
    void deveRejeitarTransicaoInvalidaDeSituacao() {
        consulta.setSituacao(SituacaoConsulta.AGENDADA);
        when(consultaRepository.findById(5L)).thenReturn(Optional.of(consulta));

        assertThrows(RuntimeException.class,
                () -> consultaEspecializadaService.atualizarSituacao(5L, SituacaoConsulta.CONCLUIDA));

        verify(consultaRepository, never()).save(consulta);
    }

    @Test
    void deveRegistrarObservacoesDeConsultaEmAtendimento() {
        consulta.setSituacao(SituacaoConsulta.AGENDADA);
        consulta.setSituacao(SituacaoConsulta.CONFIRMADA);
        consulta.setSituacao(SituacaoConsulta.EM_ATENDIMENTO);
        when(consultaRepository.findById(5L)).thenReturn(Optional.of(consulta));
        when(consultaRepository.save(consulta)).thenReturn(consulta);

        ConsultaEspecializada resultado =
                consultaEspecializadaService.registrarObservacoes(5L, "Solicitado ecocardiograma");

        assertEquals("Solicitado ecocardiograma", resultado.getObservacoes());
        verify(consultaRepository).save(consulta);
    }

    @Test
    void deveRejeitarObservacoesDeConsultaNaoIniciada() {
        consulta.setSituacao(SituacaoConsulta.AGENDADA);
        when(consultaRepository.findById(5L)).thenReturn(Optional.of(consulta));

        assertThrows(RuntimeException.class,
                () -> consultaEspecializadaService.registrarObservacoes(5L, "Observação"));

        verify(consultaRepository, never()).save(consulta);
    }
}
