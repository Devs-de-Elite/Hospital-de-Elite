package com.elite.hospital.exceptions;

public class AtendimentoIndisponivelException extends RuntimeException {

    public AtendimentoIndisponivelException(String mensagem) {
        super(mensagem);
    }
}