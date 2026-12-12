package br.com.esig.taskmanager.dto;

import br.com.esig.taskmanager.model.enums.PapelUsuario;

public class UsuarioFiltro {
    private String nome;
    private String email;
    private PapelUsuario papel;

    // Getters e Setters
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public PapelUsuario getPapel() { return papel; }
    public void setPapel(PapelUsuario papel) { this.papel = papel; }
}