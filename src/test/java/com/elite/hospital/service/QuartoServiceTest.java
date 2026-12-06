package com.elite.hospital.service;


import com.elite.hospital.enums.SituacaoInternacao;
import com.elite.hospital.enums.TipoQuarto;
import com.elite.hospital.model.Quarto;
import com.elite.hospital.repository.InternacaoRepository;
import com.elite.hospital.repository.QuartoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class QuartoServiceTest {

    @Mock
    private QuartoRepository quartoRepository;

    @Mock 
    private InternacaoRepository internacaoRepository;

    @InjectMocks
    private QuartoService quartoService;

    private Quarto quarto;

    private Quarto criarQuartoValido(){
        Quarto quarto = new Quarto();
        quarto.setTipo(TipoQuarto.APARTAMENTO);
        quarto.setCapacidadeMax(2);
        return quarto;
    }

    @BeforeEach 
    void configurarQuarto(){
        quarto = criarQuartoValido();
    }

    @Test
    void deveCadastrarQuartoValido(){
        when(quartoRepository.save(quarto)).thenReturn(quarto);

        Quarto resultado = quartoService.cadastrar(quarto);
        
        assertEquals(quarto, resultado);
        verify(quartoRepository).save(quarto);
    }

    @Test 
    void deveRejeitarCadastroDeQuartoComId(){
        quarto.setId(1L);
        assertThrows(RuntimeException.class, () -> quartoService.cadastrar(quarto));
        verify(quartoRepository, never()).save(quarto);
    }

    @Test 
    void deveRejeitarCadastroDeQuartoInvalido(){
        quarto.setCapacidadeMax(0);
        assertThrows(RuntimeException.class, () -> quartoService.cadastrar(quarto));
        verify(quartoRepository, never()).save(quarto);
    }

    @Test 
    void deveRetornarOcupacaoAtualDoQuarto(){
        when(quartoRepository.existsById(1L)).thenReturn(true);
        when(internacaoRepository.countByQuartoIdAndSituacao(1L, SituacaoInternacao.ATIVA)).thenReturn(1L);

        long ocupacao = quartoService.ocupacaoAtual(1L);

        assertEquals(1L, ocupacao);
    
    }

    @Test 
    void deveRejeitarConsultaDeOcupacaoDeQuartoInexistente(){
        when(quartoRepository.existsById(99L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> quartoService.ocupacaoAtual(99L));

        verify(internacaoRepository, never()).countByQuartoIdAndSituacao(99L, SituacaoInternacao.ATIVA);
    }
}
