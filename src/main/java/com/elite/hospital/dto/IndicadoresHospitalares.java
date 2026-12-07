package com.elite.hospital.dto;

import java.util.List;
import java.util.Map;

public class IndicadoresHospitalares {

    private final int consultasRealizadas;
    private final int quartosDisponiveis;
    private final int quartosOcupados;
    private final Map<String, Integer> atendimentosPorModalidade;
    private final List<AtendimentosPorProfissional> atendimentosPorProfissional;

    public IndicadoresHospitalares(int consultasRealizadas, int quartosDisponiveis, int quartosOcupados,
                                   Map<String, Integer> atendimentosPorModalidade,
                                   List<AtendimentosPorProfissional> atendimentosPorProfissional) {
        this.consultasRealizadas = consultasRealizadas;
        this.quartosDisponiveis = quartosDisponiveis;
        this.quartosOcupados = quartosOcupados;
        this.atendimentosPorModalidade = atendimentosPorModalidade;
        this.atendimentosPorProfissional = atendimentosPorProfissional;
    }

    public int getConsultasRealizadas() {
        return consultasRealizadas;
    }

    public int getQuartosDisponiveis() {
        return quartosDisponiveis;
    }

    public int getQuartosOcupados() {
        return quartosOcupados;
    }

    public Map<String, Integer> getAtendimentosPorModalidade() {
        return atendimentosPorModalidade;
    }

    public List<AtendimentosPorProfissional> getAtendimentosPorProfissional() {
        return atendimentosPorProfissional;
    }
}
