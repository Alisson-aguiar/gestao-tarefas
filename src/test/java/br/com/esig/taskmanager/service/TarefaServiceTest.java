package br.com.esig.taskmanager.service;

import br.com.esig.taskmanager.exception.NegocioException;
import br.com.esig.taskmanager.model.Projeto;
import br.com.esig.taskmanager.model.Tarefa;
import br.com.esig.taskmanager.model.Usuario;
import br.com.esig.taskmanager.model.enums.StatusTarefa;
import br.com.esig.taskmanager.repository.ProjetoRepository;
import br.com.esig.taskmanager.repository.TarefaRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.HashSet;

@ExtendWith(MockitoExtension.class)
public class TarefaServiceTest {

    @InjectMocks
    private TarefaService tarefaService;

    @Mock
    private TarefaRepository tarefaRepository;

    @Mock
    private ProjetoRepository projetoRepository;

    private Tarefa tarefa;
    private Projeto projeto;
    private Usuario usuario;

    @BeforeEach
    public void setup() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("João");

        projeto = new Projeto();
        projeto.setId(1L);
        projeto.setMembros(new HashSet<>());
        projeto.adicionarMembro(usuario); // João faz parte do projeto

        tarefa = new Tarefa();
        tarefa.setId(1L);
        tarefa.setTitulo("Tarefa Teste");
        tarefa.setPrazo(LocalDate.now().plusDays(5));
        tarefa.setProjeto(projeto);
        tarefa.setResponsavel(usuario);
        tarefa.setStatus(StatusTarefa.PENDENTE);
    }

    @Test
    @DisplayName("Deve salvar tarefa com sucesso quando tudo está válido")
    public void deveSalvarTarefaComSucesso() {
        // Mock da busca do projeto com membros
        Mockito.when(projetoRepository.buscarComMembros(1L)).thenReturn(projeto);

        tarefaService.salvar(tarefa);

        Mockito.verify(tarefaRepository, Mockito.times(1)).salvar(tarefa);
    }

    @Test
    @DisplayName("Deve lançar exceção quando o prazo for no passado")
    public void deveLancarExcecaoPrazoNoPassado() {
        tarefa.setPrazo(LocalDate.now().minusDays(1)); // Ontem

        NegocioException exception = Assertions.assertThrows(NegocioException.class, () -> {
            tarefaService.salvar(tarefa);
        });

        Assertions.assertEquals("O prazo da tarefa não pode ser uma data no passado.", exception.getMessage());
    }

    @Test
    @DisplayName("Deve lançar exceção ao concluir tarefa sem responsável")
    public void deveLancarExcecaoConcluirSemResponsavel() {
        tarefa.setStatus(StatusTarefa.CONCLUIDA);
        tarefa.setResponsavel(null); // Sem responsável

        NegocioException exception = Assertions.assertThrows(NegocioException.class, () -> {
            tarefaService.salvar(tarefa);
        });

        Assertions.assertEquals("Uma tarefa não pode ser concluída sem um responsável.", exception.getMessage());
    }

    @Test
    @DisplayName("Deve lançar exceção quando responsável não for membro do projeto")
    public void deveLancarExcecaoResponsavelForaDoProjeto() {
        Usuario usuarioFora = new Usuario();
        usuarioFora.setId(2L);
        usuario.setNome("Maria");
        tarefa.setResponsavel(usuarioFora); // Maria não está no projeto

        Mockito.when(projetoRepository.buscarComMembros(1L)).thenReturn(projeto);

        NegocioException exception = Assertions.assertThrows(NegocioException.class, () -> {
            tarefaService.salvar(tarefa);
        });

        Assertions.assertEquals("O responsável pela tarefa deve ser um membro do projeto.", exception.getMessage());
    }
}