package com.elite.hospital.model;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PacienteTest {

    private Paciente paciente;

    @BeforeEach
    void configurarPaciente() {
        paciente = new Paciente();
        paciente.setId(1L);
        paciente.setNome("Maria Silva");
        paciente.setCpf("111.222.333-44");
        paciente.setDataNascimento(LocalDate.of(1990, 5, 20));
        paciente.setTelefone("(31) 99999-0000");
        paciente.setEndereco("Rua das Flores, 100");
        paciente.setEmail("maria@email.com");
    }

    @Test
    void deveGuardarDadosDoPaciente() {
        assertEquals(1L, paciente.getId());
        assertEquals("Maria Silva", paciente.getNome());
        assertEquals("111.222.333-44", paciente.getCpf());
        assertEquals(LocalDate.of(1990, 5, 20), paciente.getDataNascimento());
        assertEquals("(31) 99999-0000", paciente.getTelefone());
        assertEquals("Rua das Flores, 100", paciente.getEndereco());
        assertEquals("maria@email.com", paciente.getEmail());
    }

    @Test
    void deveIniciarPacienteSemDados() {
        Paciente novoPaciente = new Paciente();

        assertNull(novoPaciente.getId());
        assertNull(novoPaciente.getNome());
        assertNull(novoPaciente.getCpf());
        assertNull(novoPaciente.getDataNascimento());
        assertNull(novoPaciente.getTelefone());
        assertNull(novoPaciente.getEndereco());
        assertNull(novoPaciente.getEmail());
    }

    @Test
    void devePermitirAtualizarDadosDoPaciente() {
        paciente.setTelefone("(31) 98888-1111");
        paciente.setEndereco("Avenida Brasil, 200");
        paciente.setEmail("maria.silva@email.com");

        assertEquals("(31) 98888-1111", paciente.getTelefone());
        assertEquals("Avenida Brasil, 200", paciente.getEndereco());
        assertEquals("maria.silva@email.com", paciente.getEmail());
        assertEquals("Maria Silva", paciente.getNome());
    }
}