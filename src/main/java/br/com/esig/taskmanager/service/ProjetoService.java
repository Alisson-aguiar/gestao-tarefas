package br.com.esig.taskmanager.service;

import br.com.esig.taskmanager.dto.ProjetoFiltro;
import br.com.esig.taskmanager.exception.NegocioException;
import br.com.esig.taskmanager.model.Projeto;
import br.com.esig.taskmanager.model.enums.StatusTarefa;
import br.com.esig.taskmanager.repository.ProjetoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;

@ApplicationScoped
public class ProjetoService {

    @Inject
    private ProjetoRepository projetoRepository;

    public int contarProjetos(ProjetoFiltro filtro) {
        return projetoRepository.contarPorFiltro(filtro);
    }

    public List<Projeto> pesquisarProjetos(ProjetoFiltro filtro, int primeiro, int tamanho) {
        return projetoRepository.pesquisarPorFiltro(filtro, primeiro, tamanho);
    }

    public Projeto buscarPorIdComMembros(Long id) {
        return projetoRepository.buscarComMembros(id);
    }

    public Projeto salvar(Projeto projeto) {
        if (projeto.getNome() == null || projeto.getNome().trim().isEmpty()) {
            throw new NegocioException("O nome do projeto é obrigatório.");
        }
        return projetoRepository.salvar(projeto);
    }

    public void excluir(Long id) {
        Projeto projeto = projetoRepository.buscarComMembros(id);
        if (projeto != null) {
            // Regra de Negócio: Não excluir projeto com tarefas em andamento
            boolean temTarefaEmAndamento = projeto.getTarefas().stream()
                    .anyMatch(t -> t.getStatus() == StatusTarefa.EM_ANDAMENTO);
            
            if (temTarefaEmAndamento) {
                throw new NegocioException("Não é possível excluir um projeto que possui tarefas em andamento.");
            }
            projetoRepository.excluir(projeto);
        }
    }
}