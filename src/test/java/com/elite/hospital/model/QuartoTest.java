package com.elite.hospital.model;

import com.elite.hospital.enums.TipoQuarto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;

public class QuartoTest {
    private Quarto quarto;

    @BeforeEach
    void configurarQuarto(){
        quarto = new Quarto();
        quarto.setTipo(TipoQuarto.APARTAMENTO);
        quarto.setCapacidadeMax(2);
    }

    @Test
    void deveValidarQuartoComDadosCorretos(){
    
        quarto.validarCondicoes();

        assertEquals(TipoQuarto.APARTAMENTO, quarto.getTipo());
        assertEquals(2, quarto.getCapacidadeMax());
    }

    @Test 
    void deveRejeitarQuartoSemTipo(){
        quarto.setTipo(null);

        assertThrows(RuntimeException.class, () -> quarto.validarCondicoes());
    }

    @Test
    void deveRejeitarQuartoComCapacidadeZero(){
        quarto.setCapacidadeMax(0);

        assertThrows(RuntimeException.class, () -> quarto.validarCondicoes());
    }

    @Test 
    void deveRejeitarQuartoComCapacidadeNegativa(){
        quarto.setCapacidadeMax(-1);
        assertThrows(RuntimeException.class, () -> quarto.validarCondicoes());
    }

    @Test 
    void devePossuirVagaSeOcupacaoAtualForMenorQueCapacidadeMaxima(){
        assertTrue(quarto.possuiVaga(1));
    }

    @Test
    void deveEstarLotadoQuandoOcupacaoIgualACapacidade(){
        assertFalse(quarto.possuiVaga(2));
    }
    
    @Test 
    void naoDevePossuirVagaAcimaDaCapacidade(){
        assertFalse(quarto.possuiVaga(3));
    }
}
