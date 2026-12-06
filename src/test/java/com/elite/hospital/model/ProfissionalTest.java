package com.elite.hospital.model;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProfissionalTest {

    private MedicoClinicoGeral profissional;
    private ConsultaRotina consulta;

    @BeforeEach
    void configurarProfissional() {
        profissional = new MedicoClinicoGeral();
        profissional.setId(1L);
        profissional.setNome("Dr. João Souza");
        profissional.setRegistroProfissional("CRM-MG 12345");
        profissional.setTelefone("(31) 3333-0000");
        profissional.setEmail("joao@hospital.com");

        consulta = new ConsultaRotina();
        consulta.setPaciente(new Paciente());
        consulta.setProfissionalResponsavel(profissional);
        consulta.setDataHora(LocalDateTime.of(2026, 12, 10, 9, 0));
        consulta.setMotivo("Check-up anual");
    }

    @Test
    void deveGuardarDadosDoProfissional() {
        assertEquals(1L, profissional.getId());
        assertEquals("Dr. João Souza", profissional.getNome());
        assertEquals("CRM-MG 12345", profissional.getRegistroProfissional());
        assertEquals("(31) 3333-0000", profissional.getTelefone());
        assertEquals("joao@hospital.com", profissional.getEmail());
    }

    @Test
    void deveIniciarDisponivel() {
        assertTrue(new MedicoClinicoGeral().isDisponivel());
    }

    @Test
    void devePermitirMarcarProfissionalComoIndisponivel() {
        profissional.setDisponivel(false);

        assertFalse(profissional.isDisponivel());
    }

    @Test
    void deveAceitarResponsabilidadeDoProprioProfissional() {
        profissional.validarResponsabilidade(consulta);

        assertEquals(profissional, consulta.getProfissionalResponsavel());
    }

    @Test
    void deveAceitarResponsavelComMesmoIdEmOutraInstancia() {
        MedicoClinicoGeral mesmoProfissional = new MedicoClinicoGeral();
        mesmoProfissional.setId(1L);
        consulta.setProfissionalResponsavel(mesmoProfissional);

        profissional.validarResponsabilidade(consulta);

        assertEquals(mesmoProfissional, consulta.getProfissionalResponsavel());
    }

    @Test
    void deveRejeitarAtendimentoDeProfissionalComIdDiferente() {
        MedicoClinicoGeral outroProfissional = new MedicoClinicoGeral();
        outroProfissional.setId(2L);
        consulta.setProfissionalResponsavel(outroProfissional);

        assertThrows(RuntimeException.class,
                () -> profissional.validarResponsabilidade(consulta));
    }

    @Test
    void deveRejeitarProfissionalSemIdComoResponsavelDeOutraInstancia() {
        MedicoClinicoGeral semId = new MedicoClinicoGeral();
        MedicoClinicoGeral outroSemId = new MedicoClinicoGeral();
        consulta.setProfissionalResponsavel(outroSemId);

        assertThrows(RuntimeException.class,
                () -> semId.validarResponsabilidade(consulta));
    }

    @Test
    void deveRejeitarAtendimentoSemResponsavel() {
        consulta.setProfissionalResponsavel(null);

        assertThrows(RuntimeException.class,
                () -> profissional.validarResponsabilidade(consulta));
    }

    @Test
    void deveRejeitarResponsabilidadePorAtendimentoInvalido() {
        consulta.setDataHora(null);

        assertThrows(RuntimeException.class,
                () -> profissional.validarResponsabilidade(consulta));
    }
}