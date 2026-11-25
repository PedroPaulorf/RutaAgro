# RutaAgro

API REST em Java para prestadores de serviços agrícolas organizarem clientes, propriedades, ordens de serviço, a agenda dos tratores e as horas trabalhadas.

**Status:** em desenvolvimento, como projeto de aprendizado e portfólio. A primeira versão (V1) será testada com prestadores de Russas e do Vale do Jaguaribe.

## O problema

Prestadores de serviços agrícolas costumam controlar clientes, agenda dos tratores e horas trabalhadas em cadernos ou mensagens soltas. O RutaAgro centraliza esse fluxo numa API simples.

A V1 segue a ordem **cliente → propriedade → ordem de serviço → agendamento → horas realizadas**. Cobrança fica para uma versão futura: o foco atual é a mecânica do software, sem valores.

## Tecnologias

- Java 25 e Spring Boot 4.1.2
- Spring Web MVC, Spring Data JPA / Hibernate e Jakarta Validation
- PostgreSQL e migrações Flyway
- Maven, JUnit 5 e Spring Boot Test
- SQLite: dependência presente, sem uso — reservada para a futura persistência offline

## Estado atual

**Funciona:**

- **CRUD completo de tratores** em `/tractors`: cadastrar, listar, buscar por id, atualizar (modelo e status) e excluir.
  - A exclusão é lógica (soft delete): o trator some das consultas, mas continua no banco.
  - Trator novo começa com status `AWAITING_MISSION`.
- **Tratamento global de erros** com respostas `ProblemDetail`:
  - 404 para id inexistente;
  - 400 para JSON malformado, UUID inválido ou campos obrigatórios vazios;
  - 409 para conflito de versão (edição simultânea).
- **20 testes passando** — controller, service, repository e contexto.

**Em construção:**

- **Clientes** em `/clients` (nome, telefone e CPF único): entidade, migração `V2`, DTOs, service e controller escritos; testes ainda pendentes. CPF repetido retorna 409.

**Ainda não existe:** propriedades, ordens de serviço, agendamento e horas realizadas. `Mission` existe apenas como entidade.

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/tractors` | Cadastra um trator (201 + header `Location`) |
| `GET` | `/tractors` | Lista os tratores ativos |
| `GET` | `/tractors/{id}` | Busca um trator |
| `PUT` | `/tractors/{id}` | Atualiza modelo e status |
| `DELETE` | `/tractors/{id}` | Exclusão lógica (204) |
| `POST` `GET` `PUT` `DELETE` | `/clients`, `/clients/{id}` | Mesmo padrão, para clientes (em construção) |

Exemplo:

```http
POST /tractors
Content-Type: application/json

{ "model": "Massey Ferguson 275" }
```

## Arquitetura

```text
Cliente HTTP → Controller → Service → Repository → PostgreSQL
```

- **Controller:** recebe a requisição HTTP, valida o corpo e devolve o status certo.
- **Service:** aplica as regras de negócio (ex.: status inicial, CPF único).
- **Repository:** conversa com o banco via Spring Data JPA.
- **DTOs** (`record`) separam o que a API recebe e devolve das entidades do banco.
- Todas as entidades herdam de `BaseEntity`: id UUID, `createdAt`/`updatedAt`, `@Version` e `deleted`.

## Executar localmente

Requisitos: JDK 25, Maven e PostgreSQL em execução na porta 5432.

1. Crie um banco chamado `rutaagro` no PostgreSQL.
2. Abra o PowerShell na raiz deste repositório e configure as credenciais:

```powershell
$env:RUTAAGRO_DB_USERNAME = 'seu_usuario'
$env:RUTAAGRO_DB_PASSWORD = 'sua_senha'
cd RutaAgro/rutaagro
mvn spring-boot:run
```

O Flyway aplica as migrações ao iniciar e o Hibernate valida as tabelas. O servidor usa a porta 8080.

## Compilar e testar

Na pasta `RutaAgro/rutaagro`:

```powershell
mvn compile
mvn test
```

Os testes com perfil `test` usam o banco separado `rutaagro_test`. Crie esse banco e configure as mesmas variáveis de credenciais antes de executá-los.

## Estrutura

```text
RutaAgro/rutaagro/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/rutaagro/
    │   │   ├── controller/
    │   │   ├── dto/
    │   │   ├── enums/
    │   │   ├── exception/
    │   │   ├── model/
    │   │   ├── repository/
    │   │   └── service/
    │   └── resources/
    │       ├── application.properties
    │       └── db/migration/
    └── test/
```

## Próximas entregas (V1)

- [x] CRUD de tratores e tratamento global de erros.
- [ ] Clientes (falta concluir os testes).
- [ ] Propriedades ligadas ao cliente (localização simples, sem mapas).
- [ ] Ordens de serviço: cliente + propriedade + tipo de serviço.
- [ ] Agendamento do trator sem conflito de horário.
- [ ] Registro das horas realizadas na ordem.

**Ideias futuras:** cobrança, persistência offline com SQLite e sincronização, telemetria, mapas, autenticação e resumo pelo WhatsApp.

## Contribuição

Veja [CONTRIBUTING.md](CONTRIBUTING.md) para organização das alterações e verificações.

## Autor

[Pedro Paulo](https://github.com/PedroPaulorf) · [LinkedIn](https://www.linkedin.com/in/pedro-paulo-ba5735179/)
