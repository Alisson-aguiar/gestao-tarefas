package br.com.esig.taskmanager.controller;

import br.com.esig.taskmanager.dto.ProjetoFiltro;
import br.com.esig.taskmanager.exception.NegocioException;
import br.com.esig.taskmanager.model.Projeto;
import br.com.esig.taskmanager.model.Usuario;
import br.com.esig.taskmanager.service.ProjetoService;
import br.com.esig.taskmanager.service.UsuarioService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.primefaces.model.DualListModel;
import org.primefaces.model.FilterMeta;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Named("projetoBean")
@ViewScoped
public class ProjetoBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private ProjetoService projetoService;

    @Inject
    private UsuarioService usuarioService;

    private Projeto projeto;
    private ProjetoFiltro filtro;
    private LazyDataModel<Projeto> lazyProjetos;
    
    // Componente para mover usuários entre as listas
    private DualListModel<Usuario> membrosPickList;

    @PostConstruct
    public void init() {
        this.filtro = new ProjetoFiltro();
        criarLazyModel();
        novo();
    }

    private void criarLazyModel() {
        this.lazyProjetos = new LazyDataModel<Projeto>() {
            @Override
            public int count(Map<String, FilterMeta> filterBy) {
                return projetoService.contarProjetos(filtro);
            }

            @Override
            public List<Projeto> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
                return projetoService.pesquisarProjetos(filtro, first, pageSize);
            }
        };
    }

    public void novo() {
        this.projeto = new Projeto();
        carregarPickList(new ArrayList<>());
    }

    public void prepararEdicao(Projeto projetoSelecionado) {
        // Busca o projeto com os membros carregados (evita LazyInitializationException)
        this.projeto = projetoService.buscarPorIdComMembros(projetoSelecionado.getId());
        carregarPickList(new ArrayList<>(this.projeto.getMembros()));
    }

    private void carregarPickList(List<Usuario> selecionados) {
        // Todos os usuários ativos do sistema
        List<Usuario> source = usuarioService.pesquisarUsuarios(new br.com.esig.taskmanager.dto.UsuarioFiltro(), 0, 1000);
        
        // Remove da origem os que já estão selecionados
        source.removeIf(u -> selecionados.stream().anyMatch(s -> s.getId().equals(u.getId())));
        
        this.membrosPickList = new DualListModel<>(source, selecionados);
    }

    public void salvar() {
        try {
            // Pega os membros que foram movidos para a direita na PickList
            Set<Usuario> membrosSelecionados = new HashSet<>(membrosPickList.getTarget());
            this.projeto.setMembros(membrosSelecionados);

            projetoService.salvar(this.projeto);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Projeto salvo com sucesso!"));
            this.projeto = new Projeto();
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
            projetoService.excluir(this.projeto.getId());
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Projeto excluído."));
            org.primefaces.PrimeFaces.current().executeScript("PF('dialogExclusao').hide();");
        } catch (NegocioException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro de Negócio", e.getMessage()));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro ao excluir", e.getMessage()));
        }
    }

    public void limparFiltro() {
        this.filtro = new ProjetoFiltro();
    }

    public void pesquisar() {
        // Método vazio. O LazyDataModel já vai interceptar a requisição 
        // e buscar os dados com o filtro atualizado.
    }

    // Getters e Setters
    public Projeto getProjeto() { return projeto; }
    public void setProjeto(Projeto projeto) { this.projeto = projeto; }
    public ProjetoFiltro getFiltro() { return filtro; }
    public void setFiltro(ProjetoFiltro filtro) { this.filtro = filtro; }
    public LazyDataModel<Projeto> getLazyProjetos() { return lazyProjetos; }
    public DualListModel<Usuario> getMembrosPickList() { return membrosPickList; }
    public void setMembrosPickList(DualListModel<Usuario> membrosPickList) { this.membrosPickList = membrosPickList; }
}