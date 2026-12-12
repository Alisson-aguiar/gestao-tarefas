package br.com.esig.taskmanager.repository;

import br.com.esig.taskmanager.dto.ProjetoFiltro;
import br.com.esig.taskmanager.model.Projeto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class ProjetoRepository extends DAO<Projeto> {

    private static final long serialVersionUID = 1L;

    public ProjetoRepository() {
        super(Projeto.class);
    }

    public int contarPorFiltro(ProjetoFiltro filtro) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Projeto> root = cq.from(Projeto.class);

        List<Predicate> predicates = criarPredicados(filtro, cb, root);
        cq.where(predicates.toArray(new Predicate[0]));
        cq.select(cb.count(root));

        return em.createQuery(cq).getSingleResult().intValue();
    }

    public List<Projeto> pesquisarPorFiltro(ProjetoFiltro filtro, int primeiro, int tamanho) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Projeto> cq = cb.createQuery(Projeto.class);
        Root<Projeto> root = cq.from(Projeto.class);

        List<Predicate> predicates = criarPredicados(filtro, cb, root);
        cq.where(predicates.toArray(new Predicate[0]));
        cq.orderBy(cb.asc(root.get("nome")));

        return em.createQuery(cq)
                .setFirstResult(primeiro)
                .setMaxResults(tamanho)
                .getResultList();
    }

    // Busca um projeto e já traz a lista de membros carregada (JOIN FETCH)
    public Projeto buscarComMembros(Long id) {
        try {
            return em.createQuery("SELECT p FROM Projeto p LEFT JOIN FETCH p.membros WHERE p.id = :id", Projeto.class)
                    .setParameter("id", id)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }

    private List<Predicate> criarPredicados(ProjetoFiltro filtro, CriteriaBuilder cb, Root<Projeto> root) {
        List<Predicate> predicates = new ArrayList<>();
        if (filtro.getNome() != null && !filtro.getNome().trim().isEmpty()) {
            predicates.add(cb.like(cb.lower(root.get("nome")), "%" + filtro.getNome().toLowerCase() + "%"));
        }
        return predicates;
    }
}