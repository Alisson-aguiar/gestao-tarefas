package br.com.esig.taskmanager.model.enums;

public enum PapelUsuario {
    ADMIN("Administrador"),
    GERENTE("Gerente de Projeto"),
    MEMBRO("Membro da Equipe");

    private final String descricao;

    PapelUsuario(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}