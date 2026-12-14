# Cadastro de Produtos com JPA e Hibernate

Atividade do curso Desenvolvedor Back-End Java (EBAC), Módulo 32: a classe `Produto` mapeada com JPA. O Hibernate cria a tabela no PostgreSQL sozinho, e os testes em JUnit 4 conferem o cadastro.

**Autora:** Clarisse Montenegro

## Objetivo

1. Criar do zero o projeto com JPA.
2. Criar a classe `Produto` com três propriedades e mapeá-la.
3. Conferir que a tabela é criada automaticamente.
4. Salvar o produto no banco.
5. Opcional: buscar, alterar, excluir e listar.

O projeto não tem um programa para executar: o resultado são as classes, a tabela criada e os testes.

## Como funciona

```mermaid
flowchart LR
    T[ProdutoTest] --> D[ProdutoDao]
    D --> J[JpaUtil]
    J --> X[persistence.xml]
    J --> H[Hibernate]
    P[Produto] --> H
    H --> B[(vendas_jpa)]
```

| Parte | Responsabilidade |
|---|---|
| [Produto](src/main/java/br/com/cmontenegro/domain/Produto.java) | A entidade, com as anotações que descrevem a tabela |
| [ProdutoDao](src/main/java/br/com/cmontenegro/dao/ProdutoDao.java) | As operações, cada uma em uma transação |
| [JpaUtil](src/main/java/br/com/cmontenegro/dao/JpaUtil.java) | Iniciar a JPA uma única vez |
| [persistence.xml](src/main/java/META-INF/persistence.xml) | O endereço do banco e as opções do Hibernate |

A **JPA** é a especificação: define as anotações e o `EntityManager`. O **Hibernate** é a implementação: gera e executa o SQL. O código só importa classes de `javax.persistence`.

## O mapeamento

Além do `id`, o produto tem três propriedades: `codigo`, `nome` e `valor`.

| No Java | No banco |
|---|---|
| `@Table(name = "TB_PRODUTO")` | Tabela `tb_produto` |
| `@Id` | Chave primária |
| `@SequenceGenerator(sequenceName = "sq_produto")` | Sequence `sq_produto`, que gera o id |
| `length = 10` | `varchar(10)` |
| `nullable = false` | `not null` |
| `unique = true` | Não aceita código repetido |
| `precision = 10, scale = 2` | `numeric(10,2)` |

O valor é um `BigDecimal`, que guarda os centavos com exatidão. O `Double` pode arredondar.

### A tabela criada sozinha

Nenhum arquivo do projeto tem `CREATE TABLE`. Na primeira execução, com o banco vazio, este é o SQL que o Hibernate mostra no console:

```sql
create table TB_PRODUTO (
   id int8 not null,
    CODIGO varchar(10) not null,
    NOME varchar(50) not null,
    VALOR numeric(10, 2) not null,
    primary key (id)
)
```

Depois ele cria a regra do código único e a sequence. Quem liga esse comportamento é a opção `hibernate.hbm2ddl.auto`, com o valor `update`. Se a tabela for apagada com `DROP TABLE tb_produto;`, ela volta na execução seguinte.

## As operações

| Método | O que usa da JPA | Se o produto não estiver no banco |
|---|---|---|
| `cadastrar` | `persist` | É cadastrado |
| `buscarPorId` | `find` | Devolve `null` |
| `alterar` | `find` e `merge` | `IllegalArgumentException` |
| `excluir` | `find` e `remove` | Não faz nada |
| `buscarTodos` | Consulta JPQL: `SELECT p FROM Produto p ORDER BY p.id` | Devolve uma lista vazia |

A JPQL se parece com o SQL, mas usa o nome da **classe** e dos **atributos**, e não os da tabela.

## Os testes

> **Atenção:** depois de cada teste, todos os produtos são apagados. Use um banco só para os testes.

São 9, em [ProdutoTest](src/test/java/br/com/cmontenegro/ProdutoTest.java):

| Testes | O que verificam |
|---|---|
| `cadastrar`, `buscarPorId`, `alterar`, `excluir` e `buscarTodos` | As cinco operações, e que alterar ou excluir um produto não afeta o outro |
| `alterarInexistente` e `alterarSemId` | Alterar não cadastra um produto novo |
| `excluirDuasVezes` | Excluir de novo não causa erro |
| `codigoRepetidoNaoAtrapalhaOProximoCadastro` | O código repetido é recusado, e o cadastro seguinte funciona |

### Os testes encontram erros?

Para conferir, alterei o código de propósito e desfiz cada alteração depois:

| Alteração | Testes que falham |
|---|---|
| `cadastrar` sem o `persist` | 8 |
| `alterar` sem o `merge` | 1 |
| `excluir` sem conferir se o produto existe | 1 |
| Lista na ordem contrária | 1 |
| `Produto` sem `unique = true` | 1 |

## Melhorias aplicadas

Em relação à proposta da atividade:

| Melhoria | Antes | Agora |
|---|---|---|
| Iniciar a JPA | Uma `EntityManagerFactory` nova a cada operação | Uma só para o programa todo |
| Tempo dos testes | Cerca de 9 segundos, com 7 testes | Cerca de 3 segundos, com 9 |
| Erro no meio da operação | O `EntityManager` ficava aberto e a transação, pendente | A transação é desfeita e tudo é fechado |
| Alterar um produto que não existe | O `merge` cadastrava um produto novo, sem avisar | `IllegalArgumentException` |
| Excluir um produto que não existe | O Hibernate gravava o produto de novo para depois apagar | Não faz nada |
| Abrir e fechar a JPA | Repetido nos cinco métodos | Escrito uma vez, no método `executar` |
| Endereço e usuário do banco | Só no `persistence.xml` | Também podem vir de variáveis de ambiente |

## Ambiente

| Item | Versão |
|---|---|
| Java (JDK) | 11 ou superior |
| JDK usado nos testes | 21.0.13, com o código compilado também em modo de compatibilidade com o Java 11 (`--release 11`) |
| Hibernate | 5.6.5.Final |
| PostgreSQL | 19 |
| Driver JDBC do PostgreSQL | 42.7.15 |
| JUnit | 4.13.2, com o Hamcrest Core 1.3 |

Os 19 arquivos necessários já estão na pasta `lib/`. A partir do Hibernate 6, o pacote passa a ser `jakarta.persistence`, e este código não compila sem mudanças.

## Instalação

```powershell
git clone https://github.com/MontenegroEngComp/Tarefa_JPA_Mod32.git
cd Tarefa_JPA_Mod32
```

### Preparar o banco, uma única vez

O Hibernate cria as tabelas, mas não cria o banco. No pgAdmin, clique no banco `postgres`, abra **Tools > Query Tool** e execute **um comando por vez**:

1. O usuário do projeto, só se ele ainda não existir (é o mesmo dos Módulos 29 e 30):

```sql
CREATE ROLE ebac LOGIN PASSWORD 'ebac';
```

2. O banco. `OWNER ebac` é o que permite ao Hibernate criar a tabela com esse usuário:

```sql
CREATE DATABASE vendas_jpa OWNER ebac;
```

A senha do `ebac` está no projeto porque só serve para este exercício, em um banco local. A senha do `postgres` não é usada nem deve ser escrita aqui.

### Usar outro banco

| Variável de ambiente | Valor no `persistence.xml` |
|---|---|
| `BANCO_URL` | `jdbc:postgresql://localhost:5432/vendas_jpa` |
| `BANCO_USUARIO` | `ebac` |
| `BANCO_SENHA` | `ebac` |

## Como rodar os testes

**No VS Code**, com a extensão Extension Pack for Java: abra a pasta do projeto, clique na aba **Testing** (ícone de béquer) e execute `ProdutoTest`. As pastas e as bibliotecas já estão configuradas em `.vscode/settings.json`.

**No terminal**, na raiz do projeto:

```powershell
javac -encoding UTF-8 -cp "lib/*" -d out -sourcepath "src/main/java;src/test/java" src/test/java/br/com/cmontenegro/ProdutoTest.java
java -cp "out;src/main/java;lib/*" org.junit.runner.JUnitCore br.com.cmontenegro.ProdutoTest
```

A pasta `src/main/java` aparece no segundo comando porque é nela que está o `META-INF/persistence.xml`. No Linux ou no macOS, troque `;` por `:` nos dois comandos.

O console mostra o SQL gerado e mensagens do Hibernate. Uma delas é o erro de código repetido, que um dos testes provoca de propósito. O resultado esperado termina com:

```text
OK (9 tests)
```

### Se algo der errado

| Mensagem | O que verificar |
|---|---|
| `No Persistence provider for EntityManager named ExemploJPA` | O `persistence.xml` não foi encontrado. No VS Code, execute **Java: Clean Java Language Server Workspace** |
| `password authentication failed for user "ebac"` | O usuário ainda não foi criado |
| `database "vendas_jpa" does not exist` | O banco ainda não foi criado |
| `permission denied for schema public` | O banco foi criado sem `OWNER ebac` |
| `Connection refused` | O PostgreSQL está parado ou usa outra porta |

As mensagens podem aparecer em português, conforme o idioma do PostgreSQL.

## Organização do código

```text
lib/                        Hibernate, driver do PostgreSQL e JUnit
src/main/java/
├── META-INF/               persistence.xml
└── br/com/cmontenegro/
    ├── dao/                IProdutoDao, ProdutoDao e JpaUtil
    └── domain/             Produto
src/test/java/br/com/cmontenegro/
└── ProdutoTest
```

## Limites do projeto

- A opção `update` cria o que falta, mas não altera uma coluna que já existe. Mudar `length` ou `nullable` exige apagar a tabela.
- O conjunto de conexões usado é o que vem com o Hibernate, indicado só para estudo.
- O valor não tem regra: um produto com valor negativo é aceito.
