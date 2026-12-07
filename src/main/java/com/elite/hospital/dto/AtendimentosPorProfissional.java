package com.elite.hospital.dto;

public class AtendimentosPorProfissional {

    private final Long profissionalId;
    private final String nome;
    private final int quantidade;

    public AtendimentosPorProfissional(Long profissionalId, String nome, int quantidade) {
        this.profissionalId = profissionalId;
        this.nome = nome;
        this.quantidade = quantidade;
    }

    public Long getProfissionalId() {
        return profissionalId;
    }

    public String getNome() {
        return nome;
    }

    public int getQuantidade() {
        return quantidade;
    }
}
