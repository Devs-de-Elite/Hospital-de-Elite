package com.elite.hospital.model;



import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import com.elite.hospital.enums.TipoQuarto;
@Document(collection = "quartos")
public class Quarto {
    @Id
    private String id;
    @Indexed(unique = true)
    private int numero;
    private int andar;
    private int capacidadeMax;
    private TipoQuarto tipo;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public int getAndar() {
        return andar;
    }

    public void setAndar(int andar) {
        this.andar = andar;
    }

    public int getCapacidadeMax() {
        return capacidadeMax;
    }

    public void setCapacidadeMax(int capacidadeMax) {
        this.capacidadeMax = capacidadeMax;
    }

    public TipoQuarto getTipo() {
        return tipo;
    }

    public void setTipo(TipoQuarto tipo) {
        this.tipo = tipo;
    }

    public void validarCondicoes() {
        if (tipo == null || capacidadeMax <= 0) {
            throw new RuntimeException("Informe o tipo e uma capacidade positiva para o quarto.");
        }
    }

    public boolean possuiVaga(long ocupacaoAtual) {
        return ocupacaoAtual < capacidadeMax;
    }
}
