# Sistema de Gestão de Tarefas Colaborativo 🚀

Sistema web desenvolvido como projeto de portfólio para demonstrar domínio em **Java EE (Jakarta EE)**, **JSF**, **PrimeFaces**, **JPA/Hibernate** e **Regras de Negócio**. O projeto simula um ambiente corporativo de gestão de projetos e tarefas, com controle de acesso, auditoria e validações rigorosas.

## 🛠️ Tecnologias Utilizadas

*   **Java 17** (LTS)
*   **Jakarta EE 10** (Faces 4.0, CDI 4.0, Persistence 3.1)
*   **JSF + PrimeFaces 14** (Interface reativa com AJAX)
*   **Hibernate ORM 6.6** (Mapeamento e Criteria API)
*   **PostgreSQL 17** (Banco de dados relacional)
*   **Apache Tomcat 10.1** (Servlet Container)
*   **Weld 5.1** (Implementação CDI para o Tomcat)
*   **Maven** (Gerenciamento de dependências)
*   **JUnit 5 + Mockito** (Testes unitários da camada de serviço)
*   **SLF4J + Logback** (Logging)

## 🏗️ Arquitetura e Padrões de Projeto

O projeto foi estruturado em **camadas**, garantindo a separação de responsabilidades (SoC) e facilidade de manutenção:

*   **`model`**: Entidades JPA, Enums e a classe `BaseEntity` (MappedSuperclass) para auditoria e soft delete.
*   **`repository` (DAO)**: Acesso a dados com `EntityManager`, uso de `Criteria API` para filtros dinâmicos e paginação `Lazy`.
*   **`service`**: Centralização das regras de negócio. Todas as validações ocorrem aqui, garantindo que a lógica não fique presa à interface.
*   **`controller` (Bean)**: Beans CDI `@Named` e `@ViewScoped` que gerenciam o estado da tela e tratam as exceções.
*   **`converter` / `validator`**: Integração limpa entre a tela e o banco de dados.
*   **`exception`**: Exceções customizadas (`NegocioException`) para erros previsíveis.

### Padrões Utilizados:
*   **Producer (CDI)**: Criação e fechamento do `EntityManager` gerenciados pelo container.
*   **DAO Genérico**: Uso de Generics para evitar repetição de código de CRUD.
*   **DTO (Data Transfer Object)**: Filtros transferindo dados de forma limpa para a camada de persistência.
*   **Lazy Loading**: Implementação do `LazyDataModel` do PrimeFaces para performance em tabelas.
*   **Soft Delete**: Exclusão lógica usando a anotação nativa `@SoftDelete` do Hibernate 6, mantendo o histórico de dados.

## ⚖️ Regras de Negócio Implementadas

As regras abaixo foram testadas unitariamente e são validadas na camada de `Service`:

1.  **E-mail Único**: Não permite cadastrar dois usuários com o mesmo e-mail (protegido pela constraint do banco de dados).
2.  **Prazo no Passado**: Uma tarefa não pode ter um prazo anterior à data atual.
3.  **Conclusão sem Responsável**: Uma tarefa não pode ser marcada como `CONCLUIDA` se não tiver um usuário responsável atribuído.
4.  **Responsável no Projeto**: O usuário atribuído a uma tarefa deve, obrigatoriamente, ser um membro do projeto ao qual a tarefa pertence.
5.  **Exclusão de Projeto Bloqueada**: Projetos que possuem tarefas com status `EM_ANDAMENTO` não podem ser excluídos.
6.  **Controle de Acesso**: Apenas usuários logados podem acessar as páginas internas (protegido via `Filter`).

## 🚀 Como executar o projeto

### Pré-requisitos
*   Java 17 (JDK)
*   Maven 3.9+
*   PostgreSQL 17
*   Apache Tomcat 10.1

### Passo a passo
1.  **Crie o banco de dados** no PostgreSQL:
    ```sql
    CREATE DATABASE taskmanager WITH ENCODING 'UTF8';
    
**Obs**: O Hibernate configurará as tabelas automaticamente (hbm2ddl.auto=update) ao iniciar.
2.  **Configure a conexão:** Verifique se as credenciais no arquivo:
    src/main/resources/META-INF/persistence.xml coincidem com a do seu PostgreSQL local (porta, usuário e senha).
    
3.  **Compile e empacote** a aplicação:
    ```sql
    mvn clean package
4.  **Faça o deploy** no Tomcat:
    Copie o arquivo target/gestao-tarefas.war para a pasta webapps do seu Tomcat e inicie o servidor.
    
6.  **Acesse no navegador:**
    ```text
    http://localhost:8080/gestao-tarefas/

### 🧪 Testes

Para rodar os testes unitários (JUnit + Mockito):

    ```bash
    mvn test

Os testes validam as regras de negócio de prazos, atribuições e exclusões na camada de serviço, sem necessidade de conexão com o banco.

### 👨‍💻 Autor

[Alisson Aguiar]

LinkedIn: [https://www.linkedin.com/in/alisson-aguiars2k/]

<<<<<<< HEAD
GitHub: [https://github.com/Alisson-aguiar/profile]
=======
GitHub: [https://github.com/Alisson-aguiar/profile]
>>>>>>> 9076799e1834d18a4b1b0ff64aba4bb4199cb4fb
