package br.com.esig.taskmanager.repository;

import br.com.esig.taskmanager.dto.TarefaFiltro;
import br.com.esig.taskmanager.model.Tarefa;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.criteria.*;

import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class TarefaRepository extends DAO<Tarefa> {

    private static final long serialVersionUID = 1L;

    public TarefaRepository() {
        super(Tarefa.class);
    }

    public int contarPorFiltro(TarefaFiltro filtro) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Tarefa> root = cq.from(Tarefa.class);

        List<Predicate> predicates = criarPredicados(filtro, cb, root);
        cq.where(predicates.toArray(new Predicate[0]));
        cq.select(cb.count(root));

        return em.createQuery(cq).getSingleResult().intValue();
    }

    public List<Tarefa> pesquisarPorFiltro(TarefaFiltro filtro, int primeiro, int tamanho) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Tarefa> cq = cb.createQuery(Tarefa.class);
        Root<Tarefa> root = cq.from(Tarefa.class);

        // JOIN FETCH para trazer Projeto e Responsável na mesma query (evita N+1 e LazyException)
        root.fetch("projeto", JoinType.INNER);
        root.fetch("responsavel", JoinType.LEFT);

        List<Predicate> predicates = criarPredicados(filtro, cb, root);
        cq.where(predicates.toArray(new Predicate[0]));
        cq.orderBy(cb.asc(root.get("prazo"))); // Ordenar por prazo mais próximo

        return em.createQuery(cq)
                .setFirstResult(primeiro)
                .setMaxResults(tamanho)
                .getResultList();
    }

    private List<Predicate> criarPredicados(TarefaFiltro filtro, CriteriaBuilder cb, Root<Tarefa> root) {
        List<Predicate> predicates = new ArrayList<>();
        if (filtro.getTitulo() != null && !filtro.getTitulo().trim().isEmpty()) {
            predicates.add(cb.like(cb.lower(root.get("titulo")), "%" + filtro.getTitulo().toLowerCase() + "%"));
        }
        if (filtro.getStatus() != null) {
            predicates.add(cb.equal(root.get("status"), filtro.getStatus()));
        }
        if (filtro.getPrioridade() != null) {
            predicates.add(cb.equal(root.get("prioridade"), filtro.getPrioridade()));
        }
        if (filtro.getProjetoId() != null) {
            predicates.add(cb.equal(root.get("projeto").get("id"), filtro.getProjetoId()));
        }
        return predicates;
    }
}