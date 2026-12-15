# Sistema de gestão de saúde

**Português** · [English](README.en.md)

Sistema para gerenciar profissionais de saúde, atendimentos, receitas e exames. Projeto acadêmico que percorre o ciclo completo de desenvolvimento: código, testes, containers e CI/CD.

![Java 17](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?logo=springboot&logoColor=white)
![React 18](https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=black)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)

> **Status:** a última execução do pipeline no GitHub Actions, em junho de 2026, falhou. A publicação na AWS depende de credenciais que precisam ser configuradas no repositório.

## Funcionalidades

- Cadastro de médicos, fisioterapeutas e psicólogos
- Agendamento de atendimentos, com link de videoconferência
- Receitas validadas pela categoria: remédio para médicos, atividade física para fisioterapeutas e atividade mental para psicólogos
- Registro de exames por atendimento
- Documentação da API com Swagger

## Tecnologias

| Camada | Escolha |
|---|---|
| Back-end | Java 17, Spring Boot 3.2 e Spring Data JPA |
| Interface | React 18 e React Router |
| Banco de dados | PostgreSQL 15 |
| Testes | JUnit 5, Mockito, JaCoCo e Jest |
| Infraestrutura | Docker Compose, GitHub Actions e AWS (ECR e ECS) |

## Como executar

```bash
git clone https://github.com/maria-brito15/full-flow-assessment.git
cd full-flow-assessment
```

```bash
docker compose up -d
```

| Serviço | Endereço |
|---|---|
| Interface | `http://localhost:3000` |
| API | `http://localhost:8080/api` |
| Swagger | `http://localhost:8080/swagger-ui.html` |

## Estrutura do projeto

```
backend/src/main/java/com/saude/
├── controller/            # profissionais, atendimentos e exames
├── model/                 # entidades e categorias
└── repository/            # acesso ao banco
frontend/src/
├── components/            # formulários e listas
└── services/api.js        # chamadas à API
.github/workflows/         # testes, build e publicação
docker-compose.yml         # banco, API e interface
```

## API

| Recurso | Rota | Operações |
|---|---|---|
| Profissionais | `/api/profissionais` | CRUD, busca e filtro por categoria |
| Atendimentos | `/api/atendimentos` | CRUD, filtro por data e por profissional |
| Receitas | `/api/atendimentos/{id}/receitas` | Inclusão em um atendimento |
| Exames | `/api/atendimentos/{id}/exames` e `/api/exames` | Inclusão, consulta, edição e exclusão |

## Testes

```bash
cd backend && mvn test      # JUnit 5 e Mockito
cd frontend && npm test     # Jest
```

## Referência

Projeto baseado no exemplo do professor: [agenda-web](https://github.com/sandrolaudaresfapetec/agenda-web).

---

Desenvolvido por [Maria Brito](https://mariabdev.netlify.app/)
