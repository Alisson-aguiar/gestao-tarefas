package br.com.esig.taskmanager.dto;

import br.com.esig.taskmanager.model.enums.PrioridadeTarefa;
import br.com.esig.taskmanager.model.enums.StatusTarefa;

public class TarefaFiltro {
    private String titulo;
    private StatusTarefa status;
    private PrioridadeTarefa prioridade;
    private Long projetoId;

    // Getters e Setters
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public StatusTarefa getStatus() { return status; }
    public void setStatus(StatusTarefa status) { this.status = status; }

    public PrioridadeTarefa getPrioridade() { return prioridade; }
    public void setPrioridade(PrioridadeTarefa prioridade) { this.prioridade = prioridade; }

    public Long getProjetoId() { return projetoId; }
    public void setProjetoId(Long projetoId) { this.projetoId = projetoId; }
}