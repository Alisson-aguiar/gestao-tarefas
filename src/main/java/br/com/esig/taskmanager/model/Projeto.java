package br.com.esig.taskmanager.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "projetos")
public class Projeto extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    // Mapeamento @ManyToMany: Um projeto tem vários membros, um membro pode estar em vários projetos.
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "projeto_membro",
        joinColumns = @JoinColumn(name = "projeto_id"),
        inverseJoinColumns = @JoinColumn(name = "usuario_id")
    )
    private Set<Usuario> membros = new HashSet<>();

    // Mapeamento @OneToMany: Um projeto tem várias tarefas.
    // Cascade ALL e orphanRemoval=true significa que se uma tarefa for removida da lista, ela é apagada do banco.
    @OneToMany(mappedBy = "projeto", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Tarefa> tarefas = new ArrayList<>();

    public Projeto() {}

    public Projeto(String nome, String descricao) {
        this.nome = nome;
        this.descricao = descricao;
    }

    // Métodos utilitários para gerenciar relacionamentos (boa prática JPA)
    public void adicionarMembro(Usuario usuario) {
        this.membros.add(usuario);
    }

    public void removerMembro(Usuario usuario) {
        this.membros.remove(usuario);
    }

    public void adicionarTarefa(Tarefa tarefa) {
        tarefa.setProjeto(this);
        this.tarefas.add(tarefa);
    }

    public void removerTarefa(Tarefa tarefa) {
        this.tarefas.remove(tarefa);
        tarefa.setProjeto(null);
    }

    // Getters e Setters
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public Set<Usuario> getMembros() { return membros; }
    public void setMembros(Set<Usuario> membros) { this.membros = membros; }

    public List<Tarefa> getTarefas() { return tarefas; }
    public void setTarefas(List<Tarefa> tarefas) { this.tarefas = tarefas; }
}