package br.com.esig.taskmanager.repository;

import br.com.esig.taskmanager.model.BaseEntity;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaQuery;

import java.io.Serializable;
import java.util.List;

public abstract class DAO<T extends BaseEntity> implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    protected EntityManager em;

    private final Class<T> classe;

    public DAO(Class<T> classe) {
        this.classe = classe;
    }

    public T buscarPorId(Long id) {
        return em.find(classe, id);
    }

    public List<T> buscarTodos() {
        CriteriaQuery<T> query = em.getCriteriaBuilder().createQuery(classe);
        query.select(query.from(classe));
        return em.createQuery(query).getResultList();
    }

    public T salvar(T entidade) {
        try {
            em.getTransaction().begin();
            if (entidade.getId() == null) {
                em.persist(entidade);
            } else {
                entidade = em.merge(entidade);
            }
            em.getTransaction().commit();
            return entidade;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }

    public void excluir(T entidade) {
        try {
            em.getTransaction().begin();
            // O merge garante que o Hibernate traga a versão mais recente do banco antes de deletar
            T entidadeGerenciada = em.merge(entidade);
            em.remove(entidadeGerenciada);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }
}