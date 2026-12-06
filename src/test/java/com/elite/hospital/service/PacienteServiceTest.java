package com.elite.hospital.service;

import java.util.List;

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

import com.elite.hospital.model.Paciente;
import com.elite.hospital.repository.PacienteRepository;

@ExtendWith(MockitoExtension.class)
class PacienteServiceTest {

    @Mock
    private PacienteRepository pacienteRepository;

    @InjectMocks
    private PacienteService pacienteService;

    private Paciente paciente;

    @BeforeEach
    void configurarPaciente() {
        paciente = new Paciente();
        paciente.setNome("Maria Silva");
        paciente.setCpf("111.222.333-44");
    }

    @Test
    void deveListarTodosOsPacientes() {
        when(pacienteRepository.findAll()).thenReturn(List.of(paciente));

        List<Paciente> resultado = pacienteService.listarTodos();

        assertEquals(List.of(paciente), resultado);
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoHaPacientes() {
        when(pacienteRepository.findAll()).thenReturn(List.of());

        List<Paciente> resultado = pacienteService.listarTodos();

        assertEquals(0, resultado.size());
    }

    @Test
    void deveCadastrarPacienteValido() {
        when(pacienteRepository.save(paciente)).thenReturn(paciente);

        Paciente resultado = pacienteService.cadastrar(paciente);

        assertEquals(paciente, resultado);
        verify(pacienteRepository).save(paciente);
    }

    @Test
    void deveRejeitarCadastroDePacienteComId() {
        paciente.setId(1L);

        assertThrows(RuntimeException.class, () -> pacienteService.cadastrar(paciente));

        verify(pacienteRepository, never()).save(paciente);
    }
}