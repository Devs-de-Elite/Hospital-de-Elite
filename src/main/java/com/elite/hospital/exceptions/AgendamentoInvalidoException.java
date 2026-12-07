package com.elite.hospital.exceptions;

public class AgendamentoInvalidoException extends RuntimeException {
    public AgendamentoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
