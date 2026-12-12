package br.com.esig.taskmanager.controller;

import br.com.esig.taskmanager.dto.TarefaFiltro;
import br.com.esig.taskmanager.exception.NegocioException;
import br.com.esig.taskmanager.model.Projeto;
import br.com.esig.taskmanager.model.Tarefa;
import br.com.esig.taskmanager.model.Usuario;
import br.com.esig.taskmanager.model.enums.PrioridadeTarefa;
import br.com.esig.taskmanager.model.enums.StatusTarefa;
import br.com.esig.taskmanager.service.ProjetoService;
import br.com.esig.taskmanager.service.TarefaService;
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

@Named("tarefaBean")
@ViewScoped
public class TarefaBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private TarefaService tarefaService;
    @Inject
    private ProjetoService projetoService;
    @Inject
    private UsuarioService usuarioService;

    private Tarefa tarefa;
    private TarefaFiltro filtro;
    private LazyDataModel<Tarefa> lazyTarefas;
    
    private List<Projeto> listaProjetos;
    private List<Usuario> listaUsuarios;

    @PostConstruct
    public void init() {
        this.filtro = new TarefaFiltro();
        criarLazyModel();
        this.listaProjetos = projetoService.pesquisarProjetos(new br.com.esig.taskmanager.dto.ProjetoFiltro(), 0, 1000); // Carrega projetos
        this.listaUsuarios = usuarioService.pesquisarUsuarios(new br.com.esig.taskmanager.dto.UsuarioFiltro(), 0, 1000);
        novo();
    }

    private void criarLazyModel() {
        this.lazyTarefas = new LazyDataModel<Tarefa>() {
            @Override
            public int count(Map<String, FilterMeta> filterBy) {
                return tarefaService.contarTarefas(filtro);
            }

            @Override
            public List<Tarefa> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
                return tarefaService.pesquisarTarefas(filtro, first, pageSize);
            }
        };
    }

    public void novo() {
        this.tarefa = new Tarefa();
        this.tarefa.setStatus(StatusTarefa.PENDENTE);
        this.tarefa.setPrioridade(PrioridadeTarefa.MEDIA);
    }

    public void salvar() {
        try {
            tarefaService.salvar(this.tarefa);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Tarefa salva com sucesso!"));
            this.tarefa = new Tarefa();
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
            tarefaService.excluir(this.tarefa.getId());
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Tarefa excluída."));
            org.primefaces.PrimeFaces.current().executeScript("PF('dialogExclusao').hide();");
        } catch (Exception e) {
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro ao excluir", e.getMessage()));
        }
    }

    public void pesquisar() {}

    public void limparFiltro() {
        this.filtro = new TarefaFiltro();
    }

    // Getters e Setters
    public Tarefa getTarefa() { return tarefa; }
    public void setTarefa(Tarefa tarefa) { this.tarefa = tarefa; }
    public TarefaFiltro getFiltro() { return filtro; }
    public void setFiltro(TarefaFiltro filtro) { this.filtro = filtro; }
    public LazyDataModel<Tarefa> getLazyTarefas() { return lazyTarefas; }
    public List<Projeto> getListaProjetos() { return listaProjetos; }
    public List<Usuario> getListaUsuarios() { return listaUsuarios; }
    public StatusTarefa[] getStatusTarefa() { return StatusTarefa.values(); }
    public PrioridadeTarefa[] getPrioridadeTarefa() { return PrioridadeTarefa.values(); }
}