package com.elite.hospital.service;

import java.util.List;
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
import com.elite.hospital.model.Cirurgiao;
import com.elite.hospital.model.MedicoClinicoGeral;
import com.elite.hospital.model.MedicoEspecialista;
import com.elite.hospital.model.Paciente;
import com.elite.hospital.model.Profissional;
import com.elite.hospital.repository.MedicoEspecialistaRepository;
import com.elite.hospital.repository.PacienteRepository;
import com.elite.hospital.repository.ProfissionalRepository;

@ExtendWith(MockitoExtension.class)
class CategoriaProfissionalServiceTest {

    @Mock
    private MedicoEspecialistaRepository especialistaRepository;

    @Mock
    private ProfissionalRepository profissionalRepository;

    @Mock
    private PacienteRepository pacienteRepository;

    @InjectMocks
    private CategoriaProfissionalService categoriaProfissionalService;

    private MedicoClinicoGeral clinico;
    private MedicoEspecialista especialista;
    private Paciente paciente;

    @BeforeEach
    void configurarProfissionais() {
        clinico = new MedicoClinicoGeral();
        especialista = new MedicoEspecialista();
        especialista.setEspecialidade(Especialidade.CARDIOLOGIA);
        paciente = new Paciente();
    }

    @Test
    void deveCadastrarProfissionalValido() {
        when(profissionalRepository.save(clinico)).thenReturn(clinico);

        Profissional resultado = categoriaProfissionalService.cadastrar(clinico);

        assertEquals(clinico, resultado);
        verify(profissionalRepository).save(clinico);
    }

    @Test
    void deveRejeitarCadastroDeProfissionalComId() {
        clinico.setId(1L);

        assertThrows(RuntimeException.class,
                () -> categoriaProfissionalService.cadastrar(clinico));

        verify(profissionalRepository, never()).save(clinico);
    }

    @Test
    void deveCadastrarEspecialistaNoRepositorioDeEspecialistas() {
        when(especialistaRepository.save(especialista)).thenReturn(especialista);

        Profissional resultado = categoriaProfissionalService.cadastrar(especialista);

        assertEquals(especialista, resultado);
        verify(especialistaRepository).save(especialista);
        verify(profissionalRepository, never()).save(especialista);
    }

    @Test
    void deveRejeitarCadastroDeEspecialistaSemEspecialidade() {
        especialista.setEspecialidade(null);

        assertThrows(RuntimeException.class,
                () -> categoriaProfissionalService.cadastrarEspecialista(especialista));

        verify(especialistaRepository, never()).save(especialista);
    }

    @Test
    void deveCadastrarCirurgiao() {
        Cirurgiao cirurgiao = new Cirurgiao();
        when(profissionalRepository.save(cirurgiao)).thenReturn(cirurgiao);

        Cirurgiao resultado = categoriaProfissionalService.cadastrarCirurgiao(cirurgiao);

        assertEquals(cirurgiao, resultado);
        verify(profissionalRepository).save(cirurgiao);
    }

    @Test
    void deveListarEspecialistasDisponiveisDaEspecialidade() {
        when(especialistaRepository.findByEspecialidadeAndDisponivelTrue(Especialidade.CARDIOLOGIA))
                .thenReturn(List.of(especialista));

        List<MedicoEspecialista> resultado =
                categoriaProfissionalService.listarEspecialistas(Especialidade.CARDIOLOGIA);

        assertEquals(List.of(especialista), resultado);
    }

    @Test
    void deveListarTodosOsEspecialistasDisponiveisQuandoNaoInformaEspecialidade() {
        when(especialistaRepository.findByDisponivelTrue()).thenReturn(List.of(especialista));

        List<MedicoEspecialista> resultado = categoriaProfissionalService.listarEspecialistas(null);

        assertEquals(List.of(especialista), resultado);
    }

    @Test
    void deveEncaminharPacienteParaEspecialistaDisponivel() {
        when(profissionalRepository.findById(1L)).thenReturn(Optional.of(clinico));
        when(pacienteRepository.findById(2L)).thenReturn(Optional.of(paciente));
        when(especialistaRepository.findByEspecialidadeAndDisponivelTrue(Especialidade.CARDIOLOGIA))
                .thenReturn(List.of(especialista));

        MedicoEspecialista resultado =
                categoriaProfissionalService.encaminhar(1L, 2L, Especialidade.CARDIOLOGIA);

        assertEquals(especialista, resultado);
    }

    @Test
    void deveRejeitarEncaminhamentoPorProfissionalQueNaoEClinicoGeral() {
        when(profissionalRepository.findById(1L)).thenReturn(Optional.of(especialista));

        assertThrows(RuntimeException.class,
                () -> categoriaProfissionalService.encaminhar(1L, 2L, Especialidade.CARDIOLOGIA));

        verify(pacienteRepository, never()).findById(2L);
    }

    @Test
    void deveRejeitarEncaminhamentoComProfissionalInexistente() {
        when(profissionalRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> categoriaProfissionalService.encaminhar(99L, 2L, Especialidade.CARDIOLOGIA));

        verify(pacienteRepository, never()).findById(2L);
    }

    @Test
    void deveRejeitarEncaminhamentoComPacienteInexistente() {
        when(profissionalRepository.findById(1L)).thenReturn(Optional.of(clinico));
        when(pacienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> categoriaProfissionalService.encaminhar(1L, 99L, Especialidade.CARDIOLOGIA));

        verify(especialistaRepository, never())
                .findByEspecialidadeAndDisponivelTrue(Especialidade.CARDIOLOGIA);
    }

    @Test
    void deveRejeitarEncaminhamentoSemEspecialistaDisponivel() {
        when(profissionalRepository.findById(1L)).thenReturn(Optional.of(clinico));
        when(pacienteRepository.findById(2L)).thenReturn(Optional.of(paciente));
        when(especialistaRepository.findByEspecialidadeAndDisponivelTrue(Especialidade.CARDIOLOGIA))
                .thenReturn(List.of());

        assertThrows(RuntimeException.class,
                () -> categoriaProfissionalService.encaminhar(1L, 2L, Especialidade.CARDIOLOGIA));
    }
}