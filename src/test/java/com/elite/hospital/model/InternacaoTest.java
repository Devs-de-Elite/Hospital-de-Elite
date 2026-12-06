package com.elite.hospital.model;

import com.elite.hospital.enums.SituacaoInternacao;
import com.elite.hospital.enums.TipoQuarto;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InternacaoTest {

    private Internacao internacao;

    @BeforeEach
    void configurarInternacao() {
        Paciente paciente = new Paciente();
        MedicoClinicoGeral profissional = new MedicoClinicoGeral();
        Quarto quarto = new Quarto();
        quarto.setTipo(TipoQuarto.APARTAMENTO);
        quarto.setCapacidadeMax(2);

        internacao = new Internacao();
        internacao.setPaciente(paciente);
        internacao.setProfissionalResponsavel(profissional);
        internacao.setQuarto(quarto);
        internacao.setDataEntrada(LocalDate.of(2026, 12, 1));
    }

    @Test
    void deveValidarInternacaoComDadosCorretos() {
        internacao.setDataPrevistaAlta(LocalDate.of(2026, 12, 5));

        internacao.validarCondicoes();

        assertEquals(LocalDate.of(2026, 12, 1), internacao.getDataEntrada());
        assertEquals(LocalDate.of(2026, 12, 5), internacao.getDataPrevistaAlta());
    }

    @Test
    void deveRejeitarInternacaoSemDadosObrigatorios() {
        internacao.setPaciente(null);

        assertThrows(RuntimeException.class, () -> internacao.validarCondicoes());
    }

    @Test
    void deveRejeitarPrevisaoDeAltaAnteriorAEntrada() {
        internacao.setDataPrevistaAlta(LocalDate.of(2026, 11, 30));

        assertThrows(RuntimeException.class, () -> internacao.validarCondicoes());
    }

    @Test
    void deveRegistrarAltaNaDataDeEntrada() {
        internacao.setSituacao(SituacaoInternacao.ATIVA);

        internacao.registrarAlta(LocalDate.of(2026, 12, 1));

        assertEquals(LocalDate.of(2026, 12, 1), internacao.getDataAlta());
        assertEquals(SituacaoInternacao.ALTA, internacao.getSituacao());
    }

    @Test
    void deveRejeitarAltaAnteriorAEntrada() {
        internacao.setSituacao(SituacaoInternacao.ATIVA);

        assertThrows(RuntimeException.class,
                () -> internacao.registrarAlta(LocalDate.of(2026, 11, 30)));
    }

    @Test
    void deveRejeitarAltaQuandoInternacaoNaoEstaAtiva() {
        internacao.setSituacao(SituacaoInternacao.ALTA);

        assertThrows(RuntimeException.class,
                () -> internacao.registrarAlta(LocalDate.of(2026, 12, 2)));
    }
}
