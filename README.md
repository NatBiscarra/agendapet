# AgendaPet — Sistema de Cadastro e Agendamento Veterinário

Sistema composto por dois microsserviços independentes desenvolvidos em **Java 25** e **Quarkus 3.39.3**, com persistência em **PostgreSQL**, autenticação/autorização via **JWT** e comunicação síncrona entre serviços via **MicroProfile REST Client**.


---
### Arquitetura e Portas

| Módulo (Pasta) | Responsabilidade | Porta | Banco de Dados |
| :--- | :--- | :--- | :--- |
| `cadastro` | Autenticação JWT, gestão de Tutores e Pets | `8082` | `cadastro` |
| `agendamento` | Gestão de Veterinários, Disponibilidades e Consultas | `8081` | `agendamento` |

---
### Pré-requisitos na Máquina

Para executar o projeto localmente (sem necessidade de construir imagens Docker), são necessários:

1. **JDK 25** instalado e configurado na variável de ambiente `JAVA_HOME`.
2. **PostgreSQL** rodando localmente na porta padrão `5432`, com dois bancos criados previamente:
   * `cadastro`
   * `agendamento`
   *(O projeto já inclui o Maven Wrapper `./mvnw` / `.\mvnw.cmd`, portanto não é obrigatório ter o Maven instalado globalmente).*

> **Observação sobre o PostgreSQL:** Caso não tenha o PostgreSQL instalado localmente, mas possua o **Docker Desktop** em execução, é possível utilizar o **Quarkus Dev Services** para subir os bancos automaticamente removendo as flags `-Dquarkus.datasource...` nos comandos de inicialização abaixo.

---
### Como Executar os Serviços

Abra **dois terminais** na raiz do repositório (um para cada micro serviço) e execute os comandos abaixo ajustando `username` e `password` conforme a configuração do seu PostgreSQL local:

#### Terminal 1 — Serviço `cadastro` (Porta `8082`)
**Windows (PowerShell):**
```powershell
cd cadastro
.\mvnw.cmd quarkus:dev "-Dquarkus.datasource.devservices.enabled=false" "-Dquarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/cadastro" "-Dquarkus.datasource.username=postgres" "-Dquarkus.datasource.password=12345"
```

#### Terminal 2 — Serviço `agendamento` (Porta `8081`)
**Windows (PowerShell):**
```powershell
cd agendamento
.\mvnw.cmd quarkus:dev "-Dquarkus.datasource.devservices.enabled=false" "-Dquarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/agendamento" "-Dquarkus.datasource.username=postgres" "-Dquarkus.datasource.password=12345"
```

#### Outros comandos e URLs úteis

- **Swagger UI:** `http://localhost:8082/q/swagger-ui` e `http://localhost:8081/q/swagger-ui`

- **Health Checks:** `/q/health`, `/q/health/live`, `/q/health/ready`

- **Métricas:** `/q/metrics`

- **Testes automatizados:** `./mvnw test` em cada pasta (pare o `quarkus:dev` daquele serviço antes, ou pressione `r` no próprio modo dev)


**Usuários de demonstração:** `admin` / `admin123` (perfil `admin`) e `recepcao` / `recepcao123` (perfil `recepcao`).

### Endpoints
Todos os endpoints exigem `Authorization: Bearer <token>`, exceto `/api/auth/login` e `/q/*`.
#### Cadastro (:8082)

| **Método e caminho**               | **Perfil**          | **Descrição**                                      | **Erros comuns**    |
| ---------------------------------- | ------------------- | -------------------------------------------------- | ------------------- |
| `POST /api/auth/login`             | público             | Login e geração do token JWT                       | `401`               |
| `POST /api/tutores`                | `admin`, `recepcao` | Cadastrar tutor                                    | `400`, `409`        |
| `GET /api/tutores?nome=`           | `admin`, `recepcao` | Listar/pesquisar tutores                           | —                   |
| `GET /api/tutores/{id}`            | `admin`, `recepcao` | Consultar tutor                                    | `404`               |
| `PUT /api/tutores/{id}`            | `admin`, `recepcao` | Atualizar tutor                                    | `400`, `404`, `409` |
| `PATCH /api/tutores/{id}/inativar` | `admin`             | Exclusão lógica do tutor                           | `403`, `404`        |
| `POST /api/tutores/{id}/pets`      | `admin`, `recepcao` | Cadastrar pet do tutor                             | `400`, `404`, `422` |
| `GET /api/tutores/{id}/pets`       | `admin`, `recepcao` | Listar pets do tutor                               | `404`               |
| `GET /api/pets/{id}`               | `admin`, `recepcao` | Consultar pet e tutor (consumido pelo Agendamento) | `404`               |
| `PUT /api/pets/{id}`               | `admin`, `recepcao` | Atualizar pet                                      | `400`, `404`        |
| `PATCH /api/pets/{id}/inativar`    | `admin`             | Inativar pet                                       | `404`               |
#### Agendamento (:8081)

|**Método e caminho**|**Perfil**|**Descrição**|**Erros comuns**|
|---|---|---|---|
|`POST /api/veterinarios`|`admin`|Cadastrar veterinário|`400`, `403`|
|`GET /api/veterinarios`|`admin`, `recepcao`|Listar veterinários|—|
|`GET /api/veterinarios/{id}`|`admin`, `recepcao`|Consultar veterinário|`404`|
|`PATCH /api/veterinarios/{id}/inativar`|`admin`|Inativar veterinário|`403`, `404`|
|`POST /api/veterinarios/{id}/disponibilidades`|`admin`|Definir horário regular|`400`, `404`, `409`, `422`|
|`GET /api/veterinarios/{id}/disponibilidades`|`admin`, `recepcao`|Listar horários regulares|`404`|
|`GET /api/veterinarios/{id}/horarios?data=AAAA-MM-DD`|`admin`, `recepcao`|Horários livres na data|`400`, `404`|
|`POST /api/consultas`|`admin`, `recepcao`|Agendar (valida pet/tutor no Cadastro)|`400`, `404`, `409`, `422`, `503`|
|`GET /api/consultas/{id}`|`admin`, `recepcao`|Detalhes da consulta|`404`|
|`GET /api/consultas?data=AAAA-MM-DD&veterinarioId=`|`admin`, `recepcao`|Consultas do dia|`400`|
|`PUT /api/consultas/{id}/reagendar`|`admin`, `recepcao`|Reagendar consulta|`404`, `409`, `422`, `503`|
|`PATCH /api/consultas/{id}/cancelar`|`admin`, `recepcao`|Cancelar consulta (mantém histórico)|`404`, `409`|
### Roteiro de Testes Ponta a Ponta

#### 1. Autenticação (Serviço `cadastro` — `8082`)

1. Acesse `http://localhost:8082/q/swagger-ui` e execute **`POST /api/auth/login`**:
```JSON
{
  "login": "admin",
  "senha": "admin123"
}
```

_(Alternativa com perfil de recepção: `"login": "recepcao"` e `"senha": "recepcao123"`)._

2. Copie o **token JWT** retornado.

3. Clique em **Authorize** no Swagger UI tanto do `cadastro` (`8082`) quanto do `agendamento` (`8081`) e cole o token.


#### 2. Cadastrar Tutor e Pet (Serviço `cadastro` — `8082`)

1. **Criar Tutor (`POST /api/tutores`):**
```JSON
{
  "nome": "Mariana Silva",
  "telefone": "51999998888",
  "email": "mariana@email.com"
}
```

_(Anote o `id` do tutor retornado, ex.: `1`)._

2. **Criar Pet vinculado ao Tutor (`POST /api/tutores/{id}/pets`):**
```JSON
{
  "nome": "Thor",
  "especie": "Cachorro",
  "raca": "Golden Retriever",
  "dataNascimento": "2022-03-10"
}
```

_(Anote o `id` do pet retornado, ex.: `1`)._

#### 3. Cadastrar Veterinário e Disponibilidade (Serviço `agendamento` — `8081`)
Acesse `http://localhost:8081/q/swagger-ui` (com o token aplicado em **Authorize**):

1. **Criar Veterinário (`POST /api/veterinarios`):**
```JSON
{
  "nome": "Dr. Carlos Mendes",
  "especialidade": "Clínica Geral"
}
```

_(Anote o `id` do veterinário retornado, ex.: `1`)._

2. **Definir Disponibilidade (`POST /api/veterinarios/{id}/disponibilidades`):**
```JSON
{
  "diaSemana": "MONDAY",
  "horaInicio": "08:00:00",
  "horaFim": "12:00:00"
}
```

#### 4. Agendar Consulta e Validar Regras de Negócio (`8081`)

1. **Agendar Consulta (`POST /api/consultas`):**    
    Use uma data futura correspondente ao dia da semana e horário configurados (ex.: `2026-12-14` é uma segunda-feira / `MONDAY`):    
```JSON
{
  "petId": 1,
  "tutorId": 1,
  "veterinarioId": 1,
  "inicio": "2026-12-14T09:00:00",
  "motivo": "Consulta de rotina"
}
```

- **Resultado esperado:** `201 Created` (o `agendamento` valida tutor/pet no `cadastro` via REST Client propagando o JWT).


2. **Testar Bloqueio de Conflito (`POST /api/consultas`):**    
	Reenvie a mesma requisição no mesmo horário (`2026-12-14T09:00:00`).
- **Resultado esperado:** `409 Conflict`.


3. **Listar Agenda do Dia (`GET /api/consultas?data=2026-12-14`):**
- **Resultado esperado:** `200 OK` com a consulta listada (também aceita `veterinarioId` opcional).


4. **Reagendar Consulta (`PUT /api/consultas/{id}/reagendar`):**
```JSON
{
  "inicio": "2026-12-14T10:00:00"
}
```

- **Resultado esperado:** `200 OK` com o horário atualizado.    

5. **Cancelar Consulta (`PATCH /api/consultas/{id}/cancelar`):**
- **Resultado esperado:** `200 OK` com status `CANCELADA` e registro preservado no histórico.
   
### Requisitos Não Funcionais e Estrutura

|**Conceito**|**Organização no Projeto**|
|---|---|
|Persistência (Hibernate ORM + Panache, um banco por serviço)|`*/model/`, `application.properties`|
|REST, validação e tratamento de erros|`*/web/`, `*/payload/`, `*/erro/`|
|REST Client com propagação de JWT|`agendamento/.../client/`|
|Autenticação e perfis (`@RolesAllowed`)|`cadastro/.../`, endpoints protegidos|
|Resiliência / tolerância a falhas|`agendamento/.../service/`|
|Health checks e métricas|`*/health/`, `/q/health`, `/q/metrics`|
|Documentação interativa|`/q/swagger-ui`|