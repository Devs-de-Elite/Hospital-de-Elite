package com.elite.hospital.model;

import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ConsultaRotinaTest {

    private ConsultaRotina consulta;

    @BeforeEach
    void configurarConsulta() {
        consulta = new ConsultaRotina();
        consulta.setPaciente(new Paciente());
        consulta.setProfissionalResponsavel(new MedicoClinicoGeral());
        consulta.setDataHora(LocalDateTime.of(2026, 12, 5, 10, 0));
        consulta.setMotivo("Consulta de rotina");
    }

    @Test
    void deveValidarConsultaComDadosCorretos() {
        consulta.validarCondicoes();
    }

    @Test
    void deveRejeitarConsultaSemMotivo() {
        consulta.setMotivo(null);

        assertThrows(RuntimeException.class,
                () -> consulta.validarCondicoes());
    }

    @Test
    void deveRejeitarMotivoEmBranco() {
        consulta.setMotivo("   ");

        assertThrows(RuntimeException.class,
                () -> consulta.validarCondicoes());
    }

    @Test
    void deveRejeitarProfissionalQueNaoEClinicoGeral() {
        consulta.setProfissionalResponsavel(new MedicoEspecialista());

        assertThrows(RuntimeException.class,
                () -> consulta.validarCondicoes());
    }
}
