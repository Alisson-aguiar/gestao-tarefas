package br.com.esig.taskmanager.service;

import br.com.esig.taskmanager.dto.UsuarioFiltro;
import br.com.esig.taskmanager.exception.NegocioException;
import br.com.esig.taskmanager.model.Usuario;
import br.com.esig.taskmanager.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;

import java.util.List;

@ApplicationScoped
public class UsuarioService {

    @Inject
    private UsuarioRepository usuarioRepository;

    public int contarUsuarios(UsuarioFiltro filtro) {
        return usuarioRepository.contarPorFiltro(filtro);
    }

    public List<Usuario> pesquisarUsuarios(UsuarioFiltro filtro, int primeiro, int tamanho) {
        return usuarioRepository.pesquisarPorFiltro(filtro, primeiro, tamanho);
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.buscarPorId(id);
    }

    public Usuario salvar(Usuario usuario) {
        if (usuario.getSenha() == null || usuario.getSenha().trim().isEmpty()) {
            throw new NegocioException("A senha do usuário é obrigatória.");
        }
        try {
            return usuarioRepository.salvar(usuario);
        } catch (PersistenceException e) {
            if (e.getMessage().contains("ConstraintViolationException") || e.getMessage().contains("could not execute statement")) {
                throw new NegocioException("Este e-mail já está cadastrado no sistema. Escolha outro.");
            }
            throw new NegocioException("Erro ao salvar o usuário no banco de dados.");
        }
    }

    public void excluir(Long id) {
        Usuario usuarioBanco = usuarioRepository.buscarPorId(id);
        if (usuarioBanco != null) {
            usuarioRepository.excluir(usuarioBanco);
        }
    }

    // MÉTODO NOVO ADICIONADO AQUI PARA O LOGIN
    public Usuario autenticar(String email, String senha) {
        if (email == null || senha == null) {
            return null;
        }
        
        // Em um sistema real, a senha deveria ser criptografada (ex: BCrypt) aqui antes de comparar
        List<Usuario> todos = usuarioRepository.buscarTodos();
        return todos.stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email) && u.getSenha().equals(senha))
                .findFirst()
                .orElse(null);
    }
}