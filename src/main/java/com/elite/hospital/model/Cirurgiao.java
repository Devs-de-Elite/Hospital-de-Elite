package com.elite.hospital.model;


import org.springframework.data.mongodb.core.mapping.Document;
import com.elite.hospital.enums.SituacaoConsulta;
import com.elite.hospital.enums.Especialidade;
@Document(collection = "profissionais")
public class Cirurgiao extends Profissional {

    private String atuacaoCirurgica;

    public Cirurgiao() {
        setEspecialidade(Especialidade.CIRURGIA_GERAL);
    }

    public String getAtuacaoCirurgica() {
        return atuacaoCirurgica;
    }

    public void setAtuacaoCirurgica(String atuacaoCirurgica) {
        this.atuacaoCirurgica = atuacaoCirurgica;
    }

    @Override
    public void RealizarAtendimento(Atendimento atendimento, String observacoes) {
        validarResponsabilidade(atendimento);
        if (!(atendimento instanceof ProcedimentoCirurgico procedimento)) {
            throw new RuntimeException("O cirurgião realiza procedimentos cirúrgicos.");
        }
        procedimento.validarSituacao(SituacaoConsulta.CONCLUIDA);
        procedimento.setObservacoesPosOperatorias(observacoes);
        procedimento.setSituacao(SituacaoConsulta.CONCLUIDA);
    }
}
