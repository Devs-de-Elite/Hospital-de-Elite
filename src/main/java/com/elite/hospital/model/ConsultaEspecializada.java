package com.elite.hospital.model;

import org.springframework.data.mongodb.core.mapping.Document;
import com.elite.hospital.enums.Especialidade;
import com.elite.hospital.enums.SituacaoConsulta;
import com.elite.hospital.exceptions.ProfissionalIncompativelException;
import com.elite.hospital.exceptions.AgendamentoInvalidoException;

@Document(collection = "atendimentos")
public class ConsultaEspecializada extends Atendimento {
    private Especialidade especialidade;
    private String motivo;
    private String observacoes;

    public Especialidade getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(Especialidade especialidade) {
        this.especialidade = especialidade;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public void validarMotivo() {
        if (motivo == null || motivo.isBlank()) {
            throw new AgendamentoInvalidoException("Informe o motivo da consulta especializada.");
        }
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    @Override
    public void validarCondicoes() {
        super.validarCondicoes();
        if (especialidade == null) {
            throw new RuntimeException("A consulta especializada deve informar a especialidade.");
        }
        if (!(getProfissionalResponsavel() instanceof MedicoEspecialista especialista)) {
            throw new ProfissionalIncompativelException("A consulta especializada deve ser realizada por um médico especialista.");
        }
        if (especialista.getEspecialidade() != especialidade) {
            throw new ProfissionalIncompativelException("A especialidade do profissional não é compatível com o atendimento solicitado.");
        }
    }

}
