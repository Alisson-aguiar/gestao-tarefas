package br.com.esig.taskmanager.service;

import br.com.esig.taskmanager.dto.TarefaFiltro;
import br.com.esig.taskmanager.exception.NegocioException;
import br.com.esig.taskmanager.model.Projeto;
import br.com.esig.taskmanager.model.Tarefa;
import br.com.esig.taskmanager.model.enums.StatusTarefa;
import br.com.esig.taskmanager.repository.ProjetoRepository;
import br.com.esig.taskmanager.repository.TarefaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class TarefaService {

    @Inject
    private TarefaRepository tarefaRepository;

    @Inject
    private ProjetoRepository projetoRepository;

    public int contarTarefas(TarefaFiltro filtro) {
        return tarefaRepository.contarPorFiltro(filtro);
    }

    public List<Tarefa> pesquisarTarefas(TarefaFiltro filtro, int primeiro, int tamanho) {
        return tarefaRepository.pesquisarPorFiltro(filtro, primeiro, tamanho);
    }

    public Tarefa salvar(Tarefa tarefa) {
        // REGRA 1: O título é obrigatório
        if (tarefa.getTitulo() == null || tarefa.getTitulo().trim().isEmpty()) {
            throw new NegocioException("O título da tarefa é obrigatório.");
        }

        // REGRA 2: Prazo não pode ser anterior à data atual
        if (tarefa.getPrazo() != null && tarefa.getPrazo().isBefore(LocalDate.now())) {
            throw new NegocioException("O prazo da tarefa não pode ser uma data no passado.");
        }

        // REGRA 3: Tarefa não pode ser concluída sem responsável
        if (tarefa.getStatus() == StatusTarefa.CONCLUIDA && tarefa.getResponsavel() == null) {
            throw new NegocioException("Uma tarefa não pode ser concluída sem um responsável.");
        }

        // REGRA 4: O responsável precisa ser membro do projeto
        if (tarefa.getResponsavel() != null && tarefa.getProjeto() != null) {
            Projeto projeto = projetoRepository.buscarComMembros(tarefa.getProjeto().getId());
            boolean isMembro = projeto.getMembros().stream()
                    .anyMatch(m -> m.getId().equals(tarefa.getResponsavel().getId()));
            
            if (!isMembro) {
                throw new NegocioException("O responsável pela tarefa deve ser um membro do projeto.");
            }
        }

        return tarefaRepository.salvar(tarefa);
    }

    public void excluir(Long id) {
        Tarefa tarefa = tarefaRepository.buscarPorId(id);
        if (tarefa != null) {
            tarefaRepository.excluir(tarefa);
        }
    }
}