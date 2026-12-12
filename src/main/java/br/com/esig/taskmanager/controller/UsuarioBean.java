package br.com.esig.taskmanager.controller;

import br.com.esig.taskmanager.dto.UsuarioFiltro;
import br.com.esig.taskmanager.exception.NegocioException;
import br.com.esig.taskmanager.model.Usuario;
import br.com.esig.taskmanager.model.enums.PapelUsuario;
import br.com.esig.taskmanager.service.UsuarioService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.primefaces.model.FilterMeta;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Named("usuarioBean")
@ViewScoped
public class UsuarioBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private UsuarioService usuarioService;

    private Usuario usuario;
    private UsuarioFiltro filtro;
    private LazyDataModel<Usuario> lazyUsuarios;

    @PostConstruct
    public void init() {
        this.usuario = new Usuario();
        this.filtro = new UsuarioFiltro();
        criarLazyModel();
    }

    private void criarLazyModel() {
        this.lazyUsuarios = new LazyDataModel<Usuario>() {
            @Override
            public int count(Map<String, FilterMeta> filterBy) {
                return usuarioService.contarUsuarios(filtro);
            }

            @Override
            public List<Usuario> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
                return usuarioService.pesquisarUsuarios(filtro, first, pageSize);
            }
        };
    }

    public void pesquisar() {}

    public void limparFiltro() {
        this.filtro = new UsuarioFiltro();
    }

    public void novo() {
        this.usuario = new Usuario();
    }

    public void salvar() {
        try {
            usuarioService.salvar(this.usuario);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Usuário salvo com sucesso!"));
            this.usuario = new Usuario();
        } catch (NegocioException e) {
            FacesContext.getCurrentInstance().validationFailed();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro de Negócio", e.getMessage()));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().validationFailed();
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Erro Inesperado", e.getMessage()));
        }
    }

    public void excluir() {
        try {
            usuarioService.excluir(this.usuario.getId());
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Usuário excluído."));
            org.primefaces.PrimeFaces.current().executeScript("PF('dialogExclusao').hide();");
        } catch (Exception e) {
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro ao excluir", e.getMessage()));
        }
    }

    public PapelUsuario[] getPapeis() {
        return PapelUsuario.values();
    }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public UsuarioFiltro getFiltro() { return filtro; }
    public void setFiltro(UsuarioFiltro filtro) { this.filtro = filtro; }

    public LazyDataModel<Usuario> getLazyUsuarios() { return lazyUsuarios; }
}