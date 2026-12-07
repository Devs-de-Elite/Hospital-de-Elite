package com.elite.hospital.service;

import com.elite.hospital.enums.SituacaoInternacao;
import com.elite.hospital.enums.TipoQuarto;
import com.elite.hospital.exceptions.InternacaoAtivaException;
import com.elite.hospital.exceptions.QuartoSemVagasException;
import com.elite.hospital.model.Internacao;
import com.elite.hospital.model.MedicoClinicoGeral;
import com.elite.hospital.model.Paciente;
import com.elite.hospital.model.Quarto;
import com.elite.hospital.repository.InternacaoRepository;
import com.elite.hospital.repository.PacienteRepository;
import com.elite.hospital.repository.ProfissionalRepository;
import com.elite.hospital.repository.QuartoRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InternacaoServiceTest {

    @Mock
    private InternacaoRepository internacaoRepository;

    @Mock
    private PacienteRepository pacienteRepository;

    @Mock
    private ProfissionalRepository profissionalRepository;

    @Mock
    private QuartoRepository quartoRepository;

    @InjectMocks
    private InternacaoService internacaoService;

    private Internacao internacao;
    private Paciente paciente;
    private MedicoClinicoGeral profissional;
    private Quarto quarto;

    @BeforeEach
    void configurarInternacao() {
        paciente = new Paciente();
        profissional = new MedicoClinicoGeral();
        quarto = new Quarto();
        quarto.setTipo(TipoQuarto.APARTAMENTO);
        quarto.setCapacidadeMax(2);

        internacao = new Internacao();
        internacao.setDataEntrada(LocalDate.of(2026, 12, 1));
    }

    @Test
    void deveInternarPacienteEmQuartoComVaga() {
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionalRepository.findById(2L)).thenReturn(Optional.of(profissional));
        when(quartoRepository.findById(3L)).thenReturn(Optional.of(quarto));
        when(internacaoRepository.countByQuartoIdAndSituacao(
                3L, SituacaoInternacao.ATIVA)).thenReturn(1L);
        when(internacaoRepository.save(internacao)).thenReturn(internacao);

        Internacao resultado = internacaoService.internar(internacao, 1L, 2L, 3L);

        assertEquals(internacao, resultado);
        assertEquals(paciente, resultado.getPaciente());
        assertEquals(profissional, resultado.getProfissionalResponsavel());
        assertEquals(quarto, resultado.getQuarto());
        assertEquals(SituacaoInternacao.ATIVA, resultado.getSituacao());
        verify(internacaoRepository).save(internacao);
    }

    @Test
    void deveRejeitarInternacaoQuandoQuartoEstaLotado() {
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionalRepository.findById(2L)).thenReturn(Optional.of(profissional));
        when(quartoRepository.findById(3L)).thenReturn(Optional.of(quarto));
        when(internacaoRepository.countByQuartoIdAndSituacao(
                3L, SituacaoInternacao.ATIVA)).thenReturn(2L);

        assertThrows(QuartoSemVagasException.class,
                () -> internacaoService.internar(internacao, 1L, 2L, 3L));

        verify(internacaoRepository, never()).save(internacao);
    }

    @Test
    void deveImpedirSegundaInternacaoMesmoEmOutroQuarto() {
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionalRepository.findById(2L)).thenReturn(Optional.of(profissional));
        when(internacaoRepository.existsByPacienteIdAndSituacao(1L, SituacaoInternacao.ATIVA))
                .thenReturn(true);

        assertThrows(InternacaoAtivaException.class,
                () -> internacaoService.internar(internacao, 1L, 2L, 4L));
        verify(internacaoRepository, never()).save(internacao);
    }

    @Test
    void deveLiberarVagaEPermitirNovaInternacaoDepoisDaAlta() {
        Internacao anterior = new Internacao();
        anterior.setDataEntrada(internacao.getDataEntrada().minusDays(1));
        anterior.setSituacao(SituacaoInternacao.ATIVA);
        quarto.setCapacidadeMax(1);

        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionalRepository.findById(2L)).thenReturn(Optional.of(profissional));
        when(quartoRepository.findById(3L)).thenReturn(Optional.of(quarto));
        when(internacaoRepository.findById(10L)).thenReturn(Optional.of(anterior));
        when(internacaoRepository.save(anterior)).thenReturn(anterior);
        when(internacaoRepository.existsByPacienteIdAndSituacao(1L, SituacaoInternacao.ATIVA))
                .thenAnswer(pedido -> anterior.getSituacao() == SituacaoInternacao.ATIVA);
        when(internacaoRepository.countByQuartoIdAndSituacao(3L, SituacaoInternacao.ATIVA))
                .thenAnswer(pedido -> anterior.getSituacao() == SituacaoInternacao.ATIVA ? 1L : 0L);
        when(internacaoRepository.save(internacao)).thenReturn(internacao);

        internacaoService.registrarAlta(10L, internacao.getDataEntrada());
        assertEquals(SituacaoInternacao.ALTA, anterior.getSituacao());
        assertEquals(SituacaoInternacao.ATIVA, internacaoService.internar(internacao, 1L, 2L, 3L).getSituacao());
    }

    @Test
    void deveRejeitarInternacaoComIdPreexistente() {
        internacao.setId(10L);

        assertThrows(RuntimeException.class,
                () -> internacaoService.internar(internacao, 1L, 2L, 3L));

        verify(internacaoRepository, never()).save(internacao);
    }

    @Test
    void deveRegistrarAltaDeInternacaoAtiva() {
        internacao.setSituacao(SituacaoInternacao.ATIVA);
        when(internacaoRepository.findById(10L)).thenReturn(Optional.of(internacao));
        when(internacaoRepository.save(internacao)).thenReturn(internacao);

        Internacao resultado = internacaoService.registrarAlta(
                10L, LocalDate.of(2026, 12, 3));

        assertEquals(LocalDate.of(2026, 12, 3), resultado.getDataAlta());
        assertEquals(SituacaoInternacao.ALTA, resultado.getSituacao());
        verify(internacaoRepository).save(internacao);
    }

    @Test
    void deveRejeitarAltaAnteriorADataDeEntrada() {
        internacao.setSituacao(SituacaoInternacao.ATIVA);
        when(internacaoRepository.findById(10L)).thenReturn(Optional.of(internacao));

        assertThrows(RuntimeException.class,
                () -> internacaoService.registrarAlta(10L, LocalDate.of(2026, 11, 30)));

        verify(internacaoRepository, never()).save(internacao);
    }
}
