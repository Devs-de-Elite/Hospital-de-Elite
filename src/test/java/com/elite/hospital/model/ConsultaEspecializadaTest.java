package com.elite.hospital.model;

import com.elite.hospital.exceptions.ProfissionalIncompativelException;

import com.elite.hospital.enums.Especialidade;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ConsultaEspecializadaTest {

    private ConsultaEspecializada consulta;
    private MedicoEspecialista especialista;

    @BeforeEach
    void configurarConsulta() {
        especialista = new MedicoEspecialista();
        especialista.setEspecialidade(Especialidade.CARDIOLOGIA);

        consulta = new ConsultaEspecializada();
        consulta.setPaciente(new Paciente());
        consulta.setProfissionalResponsavel(especialista);
        consulta.setDataHora(LocalDateTime.of(2026, 12, 5, 10, 0));
        consulta.setEspecialidade(Especialidade.CARDIOLOGIA);
    }

    @Test
    void deveValidarConsultaComEspecialistaCompativel() {
        consulta.validarCondicoes();
    }

    @Test
    void deveRejeitarConsultaSemEspecialidade() {
        consulta.setEspecialidade(null);

        assertThrows(RuntimeException.class,
                () -> consulta.validarCondicoes());
    }

    @Test
    void deveRejeitarEspecialistaDeOutraEspecialidade() {
        especialista.setEspecialidade(Especialidade.NEUROLOGIA);

        assertThrows(ProfissionalIncompativelException.class,
                () -> consulta.validarCondicoes());
    }

    @Test
    void deveRejeitarProfissionalQueNaoEEspecialista() {
        consulta.setProfissionalResponsavel(new MedicoClinicoGeral());

        assertThrows(ProfissionalIncompativelException.class,
                () -> consulta.validarCondicoes());
    }
}
