package br.com.esig.taskmanager.service;

import br.com.esig.taskmanager.exception.NegocioException;
import br.com.esig.taskmanager.model.Usuario;
import br.com.esig.taskmanager.model.enums.PapelUsuario;
import br.com.esig.taskmanager.repository.UsuarioRepository;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class UsuarioServiceTest {

    @InjectMocks
    private UsuarioService usuarioService;

    @Mock
    private UsuarioRepository usuarioRepository;

    private Usuario usuario;

    @BeforeEach
    public void setup() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("João");
        usuario.setEmail("joao@email.com");
        usuario.setSenha("123");
        usuario.setPapel(PapelUsuario.MEMBRO);
    }

    @Test
    @DisplayName("Deve salvar um usuário com sucesso quando os dados estão corretos")
    public void deveSalvarUsuarioComSucesso() {
        // Mock: Quando o repositório tentar salvar, ele simplesmente retorna o usuário
        Mockito.when(usuarioRepository.salvar(usuario)).thenReturn(usuario);

        // Ação
        usuarioService.salvar(usuario);

        // Verificação
        Mockito.verify(usuarioRepository, Mockito.times(1)).salvar(usuario);
    }

    @Test
    @DisplayName("Deve lançar exceção ao tentar salvar usuário com e-mail duplicado (capturando erro do banco)")
    public void deveLancarExcecaoQuandoEmailDuplicado() {
        // Mock: Simula o banco de dados lançando uma PersistenceException (violação de constraint)
        PersistenceException persistenceException = new PersistenceException("could not execute statement: ConstraintViolationException");
        Mockito.when(usuarioRepository.salvar(usuario)).thenThrow(persistenceException);

        // Ação e Verificação
        NegocioException exception = Assertions.assertThrows(NegocioException.class, () -> {
            usuarioService.salvar(usuario);
        });

        Assertions.assertEquals("Este e-mail já está cadastrado no sistema. Escolha outro.", exception.getMessage());
    }

    @Test
    @DisplayName("Deve lançar exceção ao tentar salvar usuário sem senha")
    public void deveLancarExcecaoQuandoSenhaVazia() {
        usuario.setSenha("");

        NegocioException exception = Assertions.assertThrows(NegocioException.class, () -> {
            usuarioService.salvar(usuario);
        });

        Assertions.assertEquals("A senha do usuário é obrigatória.", exception.getMessage());
    }
}