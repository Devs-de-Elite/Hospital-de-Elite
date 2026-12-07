package com.elite.hospital.controller;

import com.elite.hospital.dto.IndicadoresHospitalares;
import com.elite.hospital.enums.SituacaoConsulta;
import com.elite.hospital.model.Atendimento;
import com.elite.hospital.model.AtendimentoEmergencia;
import com.elite.hospital.model.Quarto;
import com.elite.hospital.service.ConsultaHospitalarService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ConsultaHospitalarController {

    private final ConsultaHospitalarService consultaHospitalarService;

    public ConsultaHospitalarController(ConsultaHospitalarService consultaHospitalarService) {
        this.consultaHospitalarService = consultaHospitalarService;
    }

    @GetMapping("/atendimentos/filtrados")
    public List<Atendimento> filtrarAtendimentos(
            @RequestParam(name = "pacienteId", required = false) String pacienteId,
            @RequestParam(name = "profissionalId", required = false) String profissionalId,
            @RequestParam(name = "situacao", required = false) SituacaoConsulta situacao) {
        return consultaHospitalarService.filtrarAtendimentos(pacienteId, profissionalId, situacao);
    }

    @GetMapping("/atendimentos/emergencias")
    public List<AtendimentoEmergencia> listarEmergencias() {
        return consultaHospitalarService.listarEmergenciasPorPrioridade();
    }

    @GetMapping("/quartos/disponiveis")
    public List<Quarto> listarQuartosDisponiveis() {
        return consultaHospitalarService.listarQuartosDisponiveis();
    }

    @GetMapping("/indicadores")
    public IndicadoresHospitalares consultarIndicadores(
            @RequestParam(name = "inicio", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(name = "fim", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        if (inicio != null && fim != null && inicio.isAfter(fim)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A data inicial deve ser igual ou anterior à data final.");
        }

        return consultaHospitalarService.consultarIndicadores(inicio, fim);
    }
}
