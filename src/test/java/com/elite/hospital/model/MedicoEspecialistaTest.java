package com.elite.hospital.model;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.elite.hospital.enums.Especialidade;
import com.elite.hospital.enums.PrioridadeAtendimento;
import com.elite.hospital.enums.SituacaoConsulta;

class MedicoEspecialistaTest {

    private MedicoEspecialista medico;
    private Paciente paciente;
    private ConsultaEspecializada consulta;
    private AtendimentoEmergencia emergencia;

    @BeforeEach
    void configurarMedico() {
        medico = new MedicoEspecialista();
        medico.setEspecialidade(Especialidade.CARDIOLOGIA);
        paciente = new Paciente();

        consulta = new ConsultaEspecializada();
        consulta.setPaciente(paciente);
        consulta.setProfissionalResponsavel(medico);
        consulta.setDataHora(LocalDateTime.of(2026, 12, 10, 14, 0));
        consulta.setEspecialidade(Especialidade.CARDIOLOGIA);
        consulta.setSituacao(SituacaoConsulta.AGENDADA);

        emergencia = new AtendimentoEmergencia();
        emergencia.setPaciente(paciente);
        emergencia.setProfissionalResponsavel(medico);
        emergencia.setDataHora(LocalDateTime.of(2026, 12, 10, 14, 0));
        emergencia.setPrioridade(PrioridadeAtendimento.CRITICA);
        emergencia.setSituacao(SituacaoConsulta.AGENDADA);
    }

    @Test
    void deveConcluirConsultaEspecializadaConfirmada() {
        consulta.setSituacao(SituacaoConsulta.CONFIRMADA);

        medico.RealizarAtendimento(consulta, "Solicitado ecocardiograma");

        assertEquals(SituacaoConsulta.CONCLUIDA, consulta.getSituacao());
        assertEquals("Solicitado ecocardiograma", consulta.getObservacoes());
    }

    @Test
    void deveConcluirConsultaEspecializadaEmAtendimento() {
        consulta.setSituacao(SituacaoConsulta.CONFIRMADA);
        consulta.setSituacao(SituacaoConsulta.EM_ATENDIMENTO);

        medico.RealizarAtendimento(consulta, "Retorno em 15 dias");

        assertEquals(SituacaoConsulta.CONCLUIDA, consulta.getSituacao());
        assertEquals("Retorno em 15 dias", consulta.getObservacoes());
    }

    @Test
    void deveRejeitarConsultaEspecializadaAgendada() {
        assertThrows(RuntimeException.class,
                () -> medico.RealizarAtendimento(consulta, "Observação"));
    }

    @Test
    void deveRejeitarConsultaComEspecialidadeDiferenteDaDoMedico() {
        consulta.setSituacao(SituacaoConsulta.CONFIRMADA);
        consulta.setEspecialidade(Especialidade.NEUROLOGIA);

        assertThrows(RuntimeException.class,
                () -> medico.RealizarAtendimento(consulta, "Observação"));
    }

    @Test
    void deveConcluirEmergenciaEmAtendimento() {
        emergencia.setSituacao(SituacaoConsulta.EM_ATENDIMENTO);

        medico.RealizarAtendimento(emergencia, null);

        assertEquals(SituacaoConsulta.CONCLUIDA, emergencia.getSituacao());
    }

    @Test
    void deveRejeitarEmergenciaNaoIniciada() {
        assertThrows(RuntimeException.class,
                () -> medico.RealizarAtendimento(emergencia, null));
    }

    @Test
    void deveRejeitarAtendimentoDeOutroProfissional() {
        consulta.setSituacao(SituacaoConsulta.CONFIRMADA);
        MedicoEspecialista outroMedico = new MedicoEspecialista();
        outroMedico.setEspecialidade(Especialidade.CARDIOLOGIA);
        consulta.setProfissionalResponsavel(outroMedico);

        assertThrows(RuntimeException.class,
                () -> medico.RealizarAtendimento(consulta, "Observação"));
    }
}