package br.com.esig.taskmanager.repository;

import br.com.esig.taskmanager.dto.UsuarioFiltro;
import br.com.esig.taskmanager.model.Usuario;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.CriteriaBuilder;

import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class UsuarioRepository extends DAO<Usuario> {

    private static final long serialVersionUID = 1L;

    public UsuarioRepository() {
        super(Usuario.class);
    }

    // Conta quantos registros existem com os filtros aplicados (necessário para o LazyDataModel saber o total de páginas)
    public int contarPorFiltro(UsuarioFiltro filtro) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Usuario> root = cq.from(Usuario.class);

        List<Predicate> predicates = criarPredicados(filtro, cb, root);
        cq.where(predicates.toArray(new Predicate[0]));
        cq.select(cb.count(root));

        return em.createQuery(cq).getSingleResult().intValue();
    }

    // Busca apenas os registros da página atual
    public List<Usuario> pesquisarPorFiltro(UsuarioFiltro filtro, int primeiroRegistro, int tamanhoPagina) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Usuario> cq = cb.createQuery(Usuario.class);
        Root<Usuario> root = cq.from(Usuario.class);

        List<Predicate> predicates = criarPredicados(filtro, cb, root);
        cq.where(predicates.toArray(new Predicate[0]));
        cq.orderBy(cb.asc(root.get("id"))); // Ordena por ID por padrão

        return em.createQuery(cq)
                .setFirstResult(primeiroRegistro)
                .setMaxResults(tamanhoPagina)
                .getResultList();
    }

    // Método auxiliar que constrói os filtros WHERE dinamicamente
    private List<Predicate> criarPredicados(UsuarioFiltro filtro, CriteriaBuilder cb, Root<Usuario> root) {
        List<Predicate> predicates = new ArrayList<>();

        if (filtro.getNome() != null && !filtro.getNome().trim().isEmpty()) {
            predicates.add(cb.like(cb.lower(root.get("nome")), "%" + filtro.getNome().toLowerCase() + "%"));
        }
        if (filtro.getEmail() != null && !filtro.getEmail().trim().isEmpty()) {
            predicates.add(cb.like(cb.lower(root.get("email")), "%" + filtro.getEmail().toLowerCase() + "%"));
        }
        if (filtro.getPapel() != null) {
            predicates.add(cb.equal(root.get("papel"), filtro.getPapel()));
        }

        return predicates;
    }
}