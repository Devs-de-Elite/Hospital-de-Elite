package com.elite.hospital.controller;

import com.elite.hospital.exceptions.AtendimentoIndisponivelException;
import com.elite.hospital.exceptions.AgendamentoInvalidoException;
import com.elite.hospital.exceptions.InternacaoAtivaException;
import com.elite.hospital.exceptions.ProfissionalIncompativelException;
import com.elite.hospital.exceptions.QuartoSemVagasException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class TratadorExcecoesHospitalares {

    @ExceptionHandler({AtendimentoIndisponivelException.class, QuartoSemVagasException.class, InternacaoAtivaException.class})
    public ResponseEntity<Map<String, String>> tratarConflito(RuntimeException excecao) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("mensagem", excecao.getMessage()));
    }

    @ExceptionHandler(AgendamentoInvalidoException.class)
    public ResponseEntity<Map<String, String>> tratarAgendamentoInvalido(AgendamentoInvalidoException excecao) {
        return ResponseEntity.badRequest().body(Map.of("mensagem", excecao.getMessage()));
    }

    @ExceptionHandler(ProfissionalIncompativelException.class)
    public ResponseEntity<Map<String, String>> tratarProfissionalIncompativel(
            ProfissionalIncompativelException excecao) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT)
                .body(Map.of("mensagem", excecao.getMessage()));
    }
}
