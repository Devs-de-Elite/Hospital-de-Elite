package com.elite.hospital.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import com.elite.hospital.model.Sequencia;

@Service
public class SequenciaService {

    @Autowired
    private MongoOperations mongo;

    public Long proximo(String nome) {
        Sequencia sequencia = mongo.findAndModify(
                Query.query(Criteria.where("_id").is(nome)),
                new Update().inc("valor", 1),
                FindAndModifyOptions.options().returnNew(true).upsert(true),
                Sequencia.class);
        return sequencia.getValor();
    }
}