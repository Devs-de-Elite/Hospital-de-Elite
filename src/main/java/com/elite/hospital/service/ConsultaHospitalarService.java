package com.elite.hospital.service;

import com.elite.hospital.dto.AtendimentosPorProfissional;
import com.elite.hospital.dto.IndicadoresHospitalares;
import com.elite.hospital.enums.SituacaoConsulta;
import com.elite.hospital.enums.SituacaoInternacao;
import com.elite.hospital.model.Atendimento;
import com.elite.hospital.model.AtendimentoEmergencia;
import com.elite.hospital.model.ConsultaEspecializada;
import com.elite.hospital.model.ConsultaRotina;
import com.elite.hospital.model.Internacao;
import com.elite.hospital.model.ProcedimentoCirurgico;
import com.elite.hospital.model.Profissional;
import com.elite.hospital.model.Quarto;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

@Service
public class ConsultaHospitalarService {

    private final AtendimentoService atendimentoService;
    private final QuartoService quartoService;
    private final InternacaoService internacaoService;

    public ConsultaHospitalarService(AtendimentoService atendimentoService, QuartoService quartoService,
                                     InternacaoService internacaoService) {
        this.atendimentoService = atendimentoService;
        this.quartoService = quartoService;
        this.internacaoService = internacaoService;
    }

    public List<Atendimento> filtrarAtendimentos(String pacienteId, String profissionalId,
                                                SituacaoConsulta situacao) {
        return filtrar(atendimentoService.listarTodos(), atendimento -> {
            if (pacienteId != null && !pacienteId.isBlank()) {
                if (atendimento.getPaciente() == null
                        || !pacienteId.equals(atendimento.getPaciente().getId())) {
                    return false;
                }
            }

            if (profissionalId != null && !profissionalId.isBlank()) {
                if (!profissionalId.equals(idDoProfissional(atendimento))) {
                    return false;
                }
            }

            return situacao == null || atendimento.getSituacao() == situacao;
        });
    }

    public List<AtendimentoEmergencia> listarEmergenciasPorPrioridade() {
        List<AtendimentoEmergencia> emergencias = new ArrayList<>();
        for (Atendimento atendimento : atendimentoService.listarTodos()) {
            if (atendimento instanceof AtendimentoEmergencia) {
                emergencias.add((AtendimentoEmergencia) atendimento);
            }
        }

        Comparator<AtendimentoEmergencia> porPrioridadeEHorario = (primeira, segunda) -> {
            int comparacao = Integer.compare(nivelDaPrioridade(segunda), nivelDaPrioridade(primeira));
            if (comparacao != 0) {
                return comparacao;
            }

            LocalDateTime primeiroHorario = primeira.getDataHora();
            LocalDateTime segundoHorario = segunda.getDataHora();
            if (primeiroHorario == null && segundoHorario == null) {
                return 0;
            }
            if (primeiroHorario == null) {
                return 1;
            }
            if (segundoHorario == null) {
                return -1;
            }
            return primeiroHorario.compareTo(segundoHorario);
        };
        emergencias.sort(porPrioridadeEHorario);
        return emergencias;
    }

    public List<Quarto> listarQuartosDisponiveis() {
        List<Quarto> quartos = quartoService.listarTodos();
        return filtrarQuartosComVaga(quartos, ocupacaoDosQuartos());
    }

    public IndicadoresHospitalares consultarIndicadores(LocalDate inicio, LocalDate fim) {
        List<Atendimento> atendimentos = filtrar(atendimentoService.listarTodos(),
                atendimento -> estaNoPeriodo(atendimento, inicio, fim));
        List<Atendimento> consultasRealizadas = filtrar(atendimentos,
                atendimento -> atendimento.getSituacao() == SituacaoConsulta.CONCLUIDA
                        && (atendimento instanceof ConsultaRotina || atendimento instanceof ConsultaEspecializada));

        List<Quarto> quartos = quartoService.listarTodos();
        Map<String, Integer> ocupacao = ocupacaoDosQuartos();
        int quartosDisponiveis = filtrarQuartosComVaga(quartos, ocupacao).size();
        int quartosOcupados = filtrar(quartos, quarto -> ocupacao.getOrDefault(quarto.getId(), 0) > 0).size();

        return new IndicadoresHospitalares(consultasRealizadas.size(), quartosDisponiveis, quartosOcupados,
                contarPor(atendimentos, atendimento -> modalidadeDoAtendimento(atendimento)),
                contarPorProfissional(atendimentos));
    }

    private List<Quarto> filtrarQuartosComVaga(List<Quarto> quartos, Map<String, Integer> ocupacao) {
        return filtrar(quartos, quarto -> quarto.possuiVaga(ocupacao.getOrDefault(quarto.getId(), 0)));
    }

    private Map<String, Integer> ocupacaoDosQuartos() {
        List<Internacao> internacoesAtivas = filtrar(internacaoService.listarTodas(),
                internacao -> internacao.getSituacao() == SituacaoInternacao.ATIVA);
        return contarPor(internacoesAtivas, internacao -> {
            Quarto quarto = internacao.getQuarto();
            if (quarto == null) {
                return null;
            }
            return quarto.getId();
        });
    }

    private List<AtendimentosPorProfissional> contarPorProfissional(List<Atendimento> atendimentos) {
        Map<String, Integer> totais = contarPor(atendimentos, atendimento -> idDoProfissional(atendimento));
        Map<String, String> nomes = new HashMap<>();

        for (Atendimento atendimento : atendimentos) {
            Profissional profissional = atendimento.getProfissionalResponsavel();
            if (profissional != null && profissional.getId() != null) {
                nomes.put(profissional.getId(), profissional.getNome());
            }
        }

        List<AtendimentosPorProfissional> resultado = new ArrayList<>();
        for (String id : totais.keySet()) {
            resultado.add(new AtendimentosPorProfissional(id, nomes.get(id), totais.get(id)));
        }
        return resultado;
    }

    private String idDoProfissional(Atendimento atendimento) {
        Profissional profissional = atendimento.getProfissionalResponsavel();
        if (profissional == null) {
            return null;
        }
        return profissional.getId();
    }

    private String modalidadeDoAtendimento(Atendimento atendimento) {
        if (atendimento instanceof ConsultaRotina) {
            return "ROTINA";
        }
        if (atendimento instanceof ConsultaEspecializada) {
            return "ESPECIALIZADA";
        }
        if (atendimento instanceof AtendimentoEmergencia) {
            return "EMERGENCIA";
        }
        if (atendimento instanceof ProcedimentoCirurgico) {
            return "CIRURGICO";
        }
        return "OUTRA";
    }

    private boolean estaNoPeriodo(Atendimento atendimento, LocalDate inicio, LocalDate fim) {
        if (inicio == null && fim == null) {
            return true;
        }

        LocalDateTime dataHora = atendimento.getDataHora();
        if (dataHora == null) {
            return false;
        }

        LocalDate data = dataHora.toLocalDate();
        return (inicio == null || !data.isBefore(inicio)) && (fim == null || !data.isAfter(fim));
    }

    private int nivelDaPrioridade(AtendimentoEmergencia emergencia) {
        if (emergencia.getPrioridade() == null) {
            return -1;
        }
        // O enum PrioridadeAtendimento vai da menor para a maior prioridade.
        return emergencia.getPrioridade().ordinal();
    }

    private <T> List<T> filtrar(List<T> itens, Predicate<T> criterio) {
        List<T> resultado = new ArrayList<>();
        for (T item : itens) {
            if (criterio.test(item)) {
                resultado.add(item);
            }
        }
        return resultado;
    }

    private <T> Map<String, Integer> contarPor(List<T> itens, Function<T, String> obterChave) {
        Map<String, Integer> totais = new HashMap<>();
        for (T item : itens) {
            String chave = obterChave.apply(item);
            if (chave != null) {
                int quantidade = totais.getOrDefault(chave, 0);
                totais.put(chave, quantidade + 1);
            }
        }
        return totais;
    }
}
