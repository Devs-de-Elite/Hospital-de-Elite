package com.elite.hospital.model;

import com.elite.hospital.enums.Especialidade;
import com.elite.hospital.enums.PrioridadeAtendimento;
import com.elite.hospital.enums.SituacaoConsulta;
import java.time.LocalDateTime;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MedicoClinicoGeralTest {

    private MedicoClinicoGeral medico;
    private Paciente paciente;
    private ConsultaRotina consulta;
    private AtendimentoEmergencia emergencia;

    private MedicoEspecialista criarEspecialista(Especialidade especialidade, boolean disponivel) {
        MedicoEspecialista especialista = new MedicoEspecialista();
        especialista.setEspecialidade(especialidade);
        especialista.setDisponivel(disponivel);
        return especialista;
    }

    @BeforeEach
    void configurarMedico() {
        medico = new MedicoClinicoGeral();
        paciente = new Paciente();

        consulta = new ConsultaRotina();
        consulta.setPaciente(paciente);
        consulta.setProfissionalResponsavel(medico);
        consulta.setDataHora(LocalDateTime.of(2026, 12, 10, 9, 0));
        consulta.setMotivo("Check-up anual");
        consulta.setSituacao(SituacaoConsulta.AGENDADA);

        emergencia = new AtendimentoEmergencia();
        emergencia.setPaciente(paciente);
        emergencia.setProfissionalResponsavel(medico);
        emergencia.setDataHora(LocalDateTime.of(2026, 12, 10, 9, 0));
        emergencia.setPrioridade(PrioridadeAtendimento.ALTA);
        emergencia.setSituacao(SituacaoConsulta.AGENDADA);
    }

    @Test
    void deveConcluirConsultaDeRotinaConfirmada() {
        consulta.setSituacao(SituacaoConsulta.CONFIRMADA);

        medico.RealizarAtendimento(consulta, "Paciente saudável");

        assertEquals(SituacaoConsulta.CONCLUIDA, consulta.getSituacao());
        assertEquals("Paciente saudável", consulta.getObservacoes());
    }

    @Test
    void deveConcluirConsultaDeRotinaEmAtendimento() {
        consulta.setSituacao(SituacaoConsulta.CONFIRMADA);
        consulta.setSituacao(SituacaoConsulta.EM_ATENDIMENTO);

        medico.RealizarAtendimento(consulta, "Retorno em 30 dias");

        assertEquals(SituacaoConsulta.CONCLUIDA, consulta.getSituacao());
        assertEquals("Retorno em 30 dias", consulta.getObservacoes());
    }

    @Test
    void deveRejeitarConsultaDeRotinaAgendada() {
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
        consulta.setProfissionalResponsavel(new MedicoClinicoGeral());

        assertThrows(RuntimeException.class,
                () -> medico.RealizarAtendimento(consulta, "Observação"));
    }

    @Test
    void deveEncaminharParaEspecialistaDisponivelDaArea() {
        MedicoEspecialista cardiologista = criarEspecialista(Especialidade.CARDIOLOGIA, true);
        ArrayList<MedicoEspecialista> lista = new ArrayList<>();
        lista.add(criarEspecialista(Especialidade.NEUROLOGIA, true));
        lista.add(cardiologista);

        MedicoEspecialista resultado = medico.encaminharPaciente(paciente, lista, "CARDIOLOGIA");

        assertEquals(cardiologista, resultado);
    }

    @Test
    void deveIgnorarEspecialistaIndisponivelNoEncaminhamento() {
        MedicoEspecialista disponivel = criarEspecialista(Especialidade.CARDIOLOGIA, true);
        ArrayList<MedicoEspecialista> lista = new ArrayList<>();
        lista.add(criarEspecialista(Especialidade.CARDIOLOGIA, false));
        lista.add(disponivel);

        MedicoEspecialista resultado = medico.encaminharPaciente(paciente, lista, "CARDIOLOGIA");

        assertEquals(disponivel, resultado);
    }

    @Test
    void deveRejeitarEncaminhamentoSemEspecialistaDisponivel() {
        ArrayList<MedicoEspecialista> lista = new ArrayList<>();
        lista.add(criarEspecialista(Especialidade.CARDIOLOGIA, false));

        assertThrows(RuntimeException.class,
                () -> medico.encaminharPaciente(paciente, lista, "CARDIOLOGIA"));
    }

    @Test
    void deveRejeitarEncaminhamentoSemPaciente() {
        ArrayList<MedicoEspecialista> lista = new ArrayList<>();
        lista.add(criarEspecialista(Especialidade.CARDIOLOGIA, true));

        assertThrows(RuntimeException.class,
                () -> medico.encaminharPaciente(null, lista, "CARDIOLOGIA"));
    }
}