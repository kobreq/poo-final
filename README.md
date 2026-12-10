# Ponto de Encontro — Fórum

Um fórum pequeno para compartilhar assuntos e conversar. Este projeto foi feito como um MVP de Programação Orientada a Objetos e segue as entidades principais do projeto: usuário, categoria, discussão e resposta.

## O que dá para fazer

- Criar conta, entrar e sair; a senha fica salva com hash BCrypt.
- Ver discussões por categoria sem precisar entrar.
- Criar, editar e apagar as próprias discussões (precisa de uma conta).
- Responder uma discussão com uma conta ou anonimamente.
- Ao responder anonimamente, a sessão recebe um número aleatório entre 100 e 999. O número continua igual nas respostas daquela sessão e não é ligado a uma conta.
- Editar ou apagar as próprias respostas de membro. Respostas anônimas podem ser lidas, mas não editadas nem apagadas.
- Buscar discussões por palavras no título ou no conteúdo e combinar a busca com uma categoria.
- Ver o perfil público e as discussões de um membro.

## Tecnologias

- Java 21
- Spring Boot 4.2.0 (release estável)
- Maven
- Spring MVC (API REST), Spring Security e Spring Data JPA
- HTML estático com Tailwind CSS e JavaScript simples para chamar a API
- PostgreSQL
- Docker Compose
- JUnit 5 e Mockito

## Como rodar

Tenha Docker Desktop com o Compose disponível. Na pasta do projeto, rode:

```bash
docker compose up --build
```

Abra <http://localhost:8080>. O Compose sobe o PostgreSQL, espera o banco ficar pronto e depois inicia o fórum. Para parar, use `Ctrl+C`; para remover os containers, rode `docker compose down`. Os dados do banco ficam no volume `dados-forum`.

As telas ficam em `src/main/resources/static`. Não usamos Thymeleaf nem framework de front-end: o navegador abre os arquivos HTML prontos, estilizados com Tailwind CSS, e o JavaScript em `static/js/app.js` só busca e envia dados para a API. O Tailwind Browser CDN precisa de internet no navegador.

Também dá para iniciar só o banco com `docker compose up -d banco` e executar a aplicação pela IDE ou com Maven:

```bash
mvn spring-boot:run
```

Por padrão, o banco usa `forum` como nome, usuário e senha. A porta publicada na máquina é `5433` (o app dentro do Compose conversa com o banco pela porta interna `5432`). Dá para trocar a porta publicada com `POSTGRES_PORT` e as configurações da aplicação com `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` e `SERVER_PORT`. Para iniciar a aplicação pela IDE usando o banco do Compose, use `jdbc:postgresql://localhost:5433/forum`.

> As credenciais padrão são para desenvolvimento local. Troque-as antes de publicar o projeto na internet.

## Testes

```bash
mvn test
```

Os testes unitários cobrem a permanência do número anônimo na sessão, a publicação de respostas anônimas, o gerenciamento de respostas próprias, a proteção das discussões de outros membros, a busca por termo/categoria e o cadastro com senha criptografada. Não é necessário subir o PostgreSQL para executá-los.

## Histórias de usuário

1. **Como visitante**, quero ver discussões e filtrar por assunto para encontrar conversas interessantes.<br>**Aceite:** a página inicial lista as discussões mais recentes; selecionar um assunto filtra a lista.
2. **Como visitante**, quero responder sem criar conta para participar sem compartilhar meu perfil.<br>**Aceite:** a resposta aparece como `Anônimo #n`; respostas da mesma sessão usam o mesmo número.
3. **Como membro**, quero criar uma conta e entrar para publicar discussões com meu nome.<br>**Aceite:** nome de usuário e e-mail não podem se repetir; a senha é salva como hash.
4. **Como membro**, quero criar uma discussão em uma categoria para iniciar uma conversa.<br>**Aceite:** título, conteúdo e categoria são obrigatórios; só um usuário autenticado consegue publicar.
5. **Como autor**, quero editar ou apagar minha discussão para corrigir ou retirar o que publiquei.<br>**Aceite:** membros diferentes do autor não podem editar nem apagar a discussão.
6. **Como membro**, quero ter um perfil público para encontrar minhas discussões.<br>**Aceite:** o perfil mostra o nome, a data de entrada e suas discussões.
7. **Como membro**, quero editar ou apagar minhas respostas para corrigir o que escrevi.<br>**Aceite:** só o autor da resposta consegue alterá-la ou removê-la; respostas anônimas não exibem essas ações.
8. **Como visitante**, quero buscar palavras nas discussões e combinar a busca com uma categoria.<br>**Aceite:** a lista mostra discussões cujo título ou conteúdo corresponde ao termo, respeitando a categoria selecionada.

## Diagramas UML

Os diagramas abaixo usam Mermaid e são renderizados diretamente pelo GitHub.

### Diagrama de classes

```mermaid
classDiagram
    class User {
        -Long id
        -String username
        -String email
        -String passwordHash
        -LocalDateTime createdAt
        +register()
        +createThread()
        +reply()
    }
    class Category {
        -Long id
        -String name
        -String slug
        -String description
    }
    class Thread {
        -Long id
        -String title
        -String content
        -LocalDateTime createdAt
        -LocalDateTime updatedAt
        +updateContent()
    }
    class Reply {
        -Long id
        -String content
        -Integer anonymousNumber
        -LocalDateTime createdAt
        -LocalDateTime updatedAt
        +updateContent()
        +getAuthorName() String
    }
    class AnonymousNumberService {
        +getNumber(session) int
    }
    class UserService {
        +register(username, email, password) User
        +findByLogin(login) User
        +loadUserByUsername(login) UserDetails
    }
    class ThreadService {
        +findAll(categorySlug, searchTerm) List~Thread~
        +create(title, content, categoryId, user) Thread
        +update(id, title, content, categoryId, user)
        +delete(id, user)
    }
    class ReplyService {
        +findByThread(threadId) List~Reply~
        +create(threadId, content, user, anonymousNumber) Reply
        +update(threadId, replyId, content, user) Reply
        +delete(threadId, replyId, user)
    }
    class CategoryService
    class ForumApiController
    class AuthController
    class ThreadController
    class RegistrationForm
    class ThreadForm
    class ReplyForm
    class ThreadResponse
    class ReplyResponse
    class UserResponse
    class UserRepository {
        <<interface>>
    }
    class CategoryRepository {
        <<interface>>
    }
    class ThreadRepository {
        <<interface>>
    }
    class ReplyRepository {
        <<interface>>
    }

    User "1" --> "0..*" Thread : cria
    Category "1" --> "0..*" Thread : organiza
    User "0..1" --> "0..*" Reply : escreve
    Thread "1" *-- "0..*" Reply : respostas
    AnonymousNumberService ..> Reply : identifica sessão anônima
    ForumApiController ..> CategoryService
    ForumApiController ..> ThreadService
    ForumApiController ..> UserService
    AuthController ..> UserService
    AuthController ..> RegistrationForm
    ThreadController ..> ThreadService
    ThreadController ..> ReplyService
    ThreadController ..> AnonymousNumberService
    ThreadController ..> ThreadForm
    ThreadController ..> ReplyForm
    ThreadController ..> ThreadResponse
    ThreadController ..> ReplyResponse
    ForumApiController ..> UserResponse
    UserService ..> UserRepository
    ThreadService ..> ThreadRepository
    ThreadService ..> CategoryRepository
    ReplyService ..> ReplyRepository
    ReplyService ..> ThreadRepository
    CategoryService ..> CategoryRepository
    UserRepository ..> User
    CategoryRepository ..> Category
    ThreadRepository ..> Thread
    ReplyRepository ..> Reply
```

### Diagrama de atores

```mermaid
flowchart LR
    Visitante([Visitante])
    Anonimo([Participante anônimo])
    Membro([Membro cadastrado])

    subgraph Forum["Ponto de Encontro"]
        Ler[Ver discussões e perfis]
        Buscar[Buscar por texto e categoria]
        ResponderAnonimo[Responder sem entrar]
        CriarConta[Criar conta e entrar]
        GerenciarTopicos[Criar, editar e apagar discussões próprias]
        ResponderMembro[Responder com o perfil]
        GerenciarRespostas[Editar e apagar respostas próprias]
    end

    Visitante --> Ler
    Visitante --> Buscar
    Visitante --> CriarConta
    Visitante -->|participa sem conta| Anonimo
    Anonimo --> ResponderAnonimo
    Membro --> Ler
    Membro --> Buscar
    Membro --> GerenciarTopicos
    Membro --> ResponderMembro
    Membro --> GerenciarRespostas
```

### Diagrama de usuário (fluxo de navegação)

```mermaid
flowchart TD
    Inicio([Abre a página inicial]) --> Lista[Vê discussões e categorias]
    Lista --> Criar{Quer criar uma discussão?}
    Criar -- Sim --> Conectado{Está com a conta conectada?}
    Conectado -- Sim --> Escrever[Escolhe categoria e escreve]
    Conectado -- Não --> Entrar[Cria conta ou entra]
    Entrar --> Escrever
    Escrever --> Publicar[Publica a discussão]
    Criar -- Não --> Abrir[Abre uma discussão]
    Publicar --> Responder{Quer responder?}
    Abrir --> Responder
    Responder -- Sim --> ContaResposta{Está com a conta conectada?}
    ContaResposta -- Sim --> Perfil[Responde com o perfil]
    ContaResposta -- Não --> Numero[Recebe o número anônimo da sessão]
    Numero --> Anonima[Responde sem entrar]
    Perfil --> Fim([Fim])
    Anonima --> Fim
    Responder -- Não --> Fim
```

### Diagrama de casos de uso

```mermaid
flowchart LR
    Visitante([Visitante])
    Membro([Membro])
    Membro -->|também pode agir como| Visitante

    subgraph Forum["Ponto de Encontro"]
        UC1([Ver discussões])
        UC2([Filtrar por categoria])
        UC3([Ver respostas])
        UC4([Responder anonimamente])
        UC5([Criar conta])
        UC6([Entrar ou sair])
        UC7([Criar discussão])
        UC8([Editar própria discussão])
        UC9([Excluir própria discussão])
        UC10([Ver perfil])
        UC11([Responder como membro])
        UC12([Editar própria resposta])
        UC13([Excluir própria resposta])
        UC14([Buscar discussões])
    end

    Visitante --> UC1
    Visitante --> UC2
    Visitante --> UC3
    Visitante --> UC4
    Visitante --> UC5
    Visitante --> UC10
    Visitante --> UC14
    Membro --> UC6
    Membro --> UC7
    Membro --> UC8
    Membro --> UC9
    Membro --> UC11
    Membro --> UC12
    Membro --> UC13
```

### Diagrama de sequência — resposta anônima

```mermaid
sequenceDiagram
    actor Visitante
    participant Frontend as HTML estático + app.js
    participant Controller as ThreadController (API)
    participant NumberService as AnonymousNumberService
    participant ReplyService
    participant ThreadRepository
    participant ReplyRepository
    participant PostgreSQL

    Visitante->>Frontend: envia resposta
    Frontend->>Controller: POST /api/threads/{id}/replies
    Controller->>NumberService: getNumber(sessão)
    alt sessão ainda sem número
        NumberService->>NumberService: sorteia número (100..999)
        NumberService-->>Controller: guarda e devolve número
    else sessão já tem número
        NumberService-->>Controller: devolve número existente
    end
    Controller->>ReplyService: create(discussão, texto, null, número)
    ReplyService->>ThreadRepository: findById(id)
    ThreadRepository->>PostgreSQL: busca discussão
    PostgreSQL-->>ThreadRepository: discussão
    ThreadRepository-->>ReplyService: discussão
    ReplyService->>ReplyRepository: save(resposta)
    ReplyRepository->>PostgreSQL: INSERT em replies
    PostgreSQL-->>ReplyRepository: resposta salva
    ReplyRepository-->>ReplyService: resposta
    ReplyService-->>Controller: resposta criada
    Controller-->>Frontend: resposta criada (JSON)
    Frontend-->>Visitante: mostra a resposta com o número da sessão
```
