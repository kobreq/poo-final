# Ponto de Encontro — Fórum

Um fórum pequeno para compartilhar assuntos e conversar. Este projeto foi feito como um MVP de Programação Orientada a Objetos e segue as entidades principais do projeto: usuário, categoria, discussão e resposta.

## O que dá para fazer

- Criar conta, entrar e sair; a senha fica salva com hash BCrypt.
- Ver discussões por categoria sem precisar entrar.
- Criar, editar e apagar as próprias discussões (precisa de uma conta).
- Responder uma discussão com uma conta ou anonimamente.
- Ao responder anonimamente, a sessão recebe um número aleatório entre 100 e 999. O número continua igual nas respostas daquela sessão e não é ligado a uma conta.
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

Os testes unitários cobrem a permanência do número anônimo na sessão, a publicação de respostas anônimas e o cadastro com senha criptografada. Não é necessário subir o PostgreSQL para executá-los.

## Histórias de usuário

1. **Como visitante**, quero ver discussões e filtrar por assunto para encontrar conversas interessantes.<br>**Aceite:** a página inicial lista as discussões mais recentes; selecionar um assunto filtra a lista.
2. **Como visitante**, quero responder sem criar conta para participar sem compartilhar meu perfil.<br>**Aceite:** a resposta aparece como `Anônimo #n`; respostas da mesma sessão usam o mesmo número.
3. **Como membro**, quero criar uma conta e entrar para publicar discussões com meu nome.<br>**Aceite:** nome de usuário e e-mail não podem se repetir; a senha é salva como hash.
4. **Como membro**, quero criar uma discussão em uma categoria para iniciar uma conversa.<br>**Aceite:** título, conteúdo e categoria são obrigatórios; só um usuário autenticado consegue publicar.
5. **Como autor**, quero editar ou apagar minha discussão para corrigir ou retirar o que publiquei.<br>**Aceite:** membros diferentes do autor não podem editar nem apagar a discussão.
6. **Como membro**, quero ter um perfil público para encontrar minhas discussões.<br>**Aceite:** o perfil mostra o nome, a data de entrada e suas discussões.

## Diagramas UML

Os blocos PlantUML abaixo podem ser copiados para um renderizador PlantUML.

### Diagrama de classes

```plantuml
@startuml
skinparam classAttributeIconSize 0

class User {
  - id: Long
  - username: String
  - email: String
  - passwordHash: String
  - createdAt: LocalDateTime
  + register()
  + createThread()
  + reply()
}

class Category {
  - id: Long
  - name: String
  - slug: String
  - description: String
}

class Thread {
  - id: Long
  - title: String
  - content: String
  - createdAt: LocalDateTime
  - updatedAt: LocalDateTime
  + updateContent()
}

class Reply {
  - id: Long
  - content: String
  - anonymousNumber: Integer
  - createdAt: LocalDateTime
  - updatedAt: LocalDateTime
  + updateContent()
  + getAuthorName(): String
}

class AnonymousNumberService {
  + getNumber(session): int
}
class UserService {
  + register(username, email, password): User
  + findByLogin(login): User
  + loadUserByUsername(login): UserDetails
}
class ThreadService {
  + findAll(categorySlug): List<Thread>
  + create(title, content, categoryId, user): Thread
  + update(id, title, content, categoryId, user)
  + delete(id, user)
}
class ReplyService {
  + findByThread(threadId): List<Reply>
  + create(threadId, content, user, anonymousNumber): Reply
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
interface UserRepository
interface CategoryRepository
interface ThreadRepository
interface ReplyRepository

User "1" -- "0..*" Thread : cria
Category "1" -- "0..*" Thread : organiza
User "0..1" -- "0..*" Reply : escreve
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
@enduml
```

### Diagrama de usuário (fluxo de navegação)

```plantuml
@startuml
start
:Abre a página inicial;
:Vê discussões e categorias;
if (Quer criar uma discussão?) then (sim)
  if (Está com a conta conectada?) then (sim)
    :Escolhe categoria e escreve;
    :Publica a discussão;
  else (não)
    :Cria conta ou entra;
    :Escolhe categoria e escreve;
    :Publica a discussão;
  endif
else (não)
  :Abre uma discussão;
endif
if (Quer responder?) then (sim)
  if (Está com a conta conectada?) then (sim)
    :Responde com o perfil;
  else (não)
    :Recebe o número anônimo da sessão;
    :Responde sem entrar;
  endif
endif
stop
@enduml
```

### Diagrama de casos de uso

```plantuml
@startuml
left to right direction
actor Visitante
actor Membro
Membro --|> Visitante

rectangle "Ponto de Encontro" {
  usecase "Ver discussões" as UC1
  usecase "Filtrar por categoria" as UC2
  usecase "Ver respostas" as UC3
  usecase "Responder anonimamente" as UC4
  usecase "Criar conta" as UC5
  usecase "Entrar / sair" as UC6
  usecase "Criar discussão" as UC7
  usecase "Editar própria discussão" as UC8
  usecase "Excluir própria discussão" as UC9
  usecase "Ver perfil" as UC10
  usecase "Responder como membro" as UC11
}

Visitante --> UC1
Visitante --> UC2
Visitante --> UC3
Visitante --> UC4
Visitante --> UC5
Visitante --> UC10
Membro --> UC6
Membro --> UC7
Membro --> UC8
Membro --> UC9
Membro --> UC11
@enduml
```

### Diagrama de sequência — resposta anônima

```plantuml
@startuml
actor Visitante
participant "HTML estático + app.js" as Frontend
participant "ThreadController (API)" as Controller
participant "AnonymousNumberService" as NumberService
participant "ReplyService" as ReplyService
participant "ThreadRepository" as ThreadRepository
participant "ReplyRepository" as ReplyRepository
database PostgreSQL

Visitante -> Frontend: envia resposta
Frontend -> Controller: POST /api/threads/{id}/replies
Controller -> NumberService: getNumber(sessão)
alt sessão ainda sem número
  NumberService -> NumberService: sorteia número (100..999)
  NumberService -> Controller: guarda e devolve número
else sessão já tem número
  NumberService -> Controller: devolve número existente
end
Controller -> ReplyService: create(discussão, texto, null, número)
ReplyService -> ThreadRepository: findById(id)
ThreadRepository -> PostgreSQL: busca discussão
PostgreSQL --> ThreadRepository: discussão
ThreadRepository --> ReplyService: discussão
ReplyService -> ReplyRepository: save(resposta)
ReplyRepository -> PostgreSQL: INSERT em replies
PostgreSQL --> ReplyRepository: resposta salva
ReplyRepository --> ReplyService: resposta
ReplyService --> Controller: resposta criada
Controller --> Frontend: resposta criada (JSON)
Frontend --> Visitante: mostra a resposta com o número da sessão
@enduml
```
