package com.elite.hospital.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.mapping.event.AbstractMongoEventListener;
import org.springframework.data.mongodb.core.mapping.event.BeforeConvertEvent;
import org.springframework.stereotype.Component;

import com.elite.hospital.model.Atendimento;
import com.elite.hospital.model.Internacao;
import com.elite.hospital.model.Paciente;
import com.elite.hospital.model.Profissional;
import com.elite.hospital.model.Quarto;
import com.elite.hospital.service.SequenciaService;

@Component
public class IdListener extends AbstractMongoEventListener<Object> {

    @Autowired
    private SequenciaService sequencias;

    @Override
    public void onBeforeConvert(BeforeConvertEvent<Object> evento) {
        Object entidade = evento.getSource();

        if (entidade instanceof Paciente p && p.getId() == null) {
            p.setId(sequencias.proximo("pacientes"));
        } else if (entidade instanceof Quarto q && q.getId() == null) {
            q.setId(sequencias.proximo("quartos"));
        } else if (entidade instanceof Internacao i && i.getId() == null) {
            i.setId(sequencias.proximo("internacoes"));
        } else if (entidade instanceof Profissional pr && pr.getId() == null) {
            pr.setId(sequencias.proximo("profissionais"));
        } else if (entidade instanceof Atendimento a && a.getId() == null) {
            a.setId(sequencias.proximo("atendimentos"));
        }
    }
}