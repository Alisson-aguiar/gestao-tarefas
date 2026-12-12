package br.com.esig.taskmanager.controller;

import br.com.esig.taskmanager.model.Usuario;
import br.com.esig.taskmanager.model.enums.PapelUsuario;
import br.com.esig.taskmanager.service.UsuarioService;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;

@Named("loginBean")
@SessionScoped
public class LoginBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private UsuarioService usuarioService;

    private String email;
    private String senha;
    private Usuario usuarioLogado;

    public String login() {
        try {
            Usuario usuario = usuarioService.autenticar(email, senha);
            if (usuario != null) {
                this.usuarioLogado = usuario;
                return "/index.xhtml?faces-redirect=true";
            } else {
                FacesContext.getCurrentInstance().addMessage(null, 
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "E-mail ou senha inválidos."));
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erro", "Erro interno ao tentar logar."));
            return null;
        }
    }

    public String logout() {
        this.usuarioLogado = null;
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "/login.xhtml?faces-redirect=true";
    }

    public boolean isLogado() {
        return usuarioLogado != null;
    }
    
    public boolean isAdmin() {
        return isLogado() && usuarioLogado.getPapel() == PapelUsuario.ADMIN;
    }

    // Getters e Setters
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public Usuario getUsuarioLogado() { return usuarioLogado; }
}