# Saúde - Sistema de Gestão de Saúde

Sistema de gestão para profissionais de saúde, atendimentos, receitas e exames laboratoriais – demonstração do ciclo completo de desenvolvimento de software.

## Tecnologias

| Camada         | Tecnologia                  |
| -------------- | --------------------------- |
| Backend        | Java 17 + Spring Boot 3.2   |
| Frontend       | React 18 + React Router     |
| Banco de Dados | PostgreSQL 15               |
| Build Backend  | Maven                       |
| Build Frontend | Node.js 20 + npm            |
| Versionamento  | Git + GitHub                |
| CI/CD          | GitHub Actions              |
| Containers     | Docker + Docker Compose     |
| Produção       | AWS (ECS + RDS + ECR + ALB) |

## Estrutura do Projeto

```
└── 📁es2-fluxo-completo
    └── 📁.github
        └── 📁workflows
            ├── ci-cd.yml
    └── 📁backend
        └── 📁main
            └── 📁java
                └── 📁com
                    └── 📁saude
                        └── 📁controller
                            ├── AtendimentoController.java
                            ├── ExameController.java
                            ├── ProfissionalController.java
                        └── 📁model
                            ├── Atendimento.java
                            ├── CategoriaProfissional.java
                            ├── ExameLaboratorio.java
                            ├── ProfissionalSaude.java
                            ├── Receita.java
                            ├── TipoReceita.java
                        └── 📁repository
                            ├── AtendimentoRepository.java
                            ├── ExameRepository.java
                            ├── ProfissionalRepository.java
                        ├── SaudeApplication.java
            └── 📁resources
                ├── application.properties
                ├── application.properties.example
        └── 📁test
            └── 📁java
                └── 📁com
                    └── 📁saude
                        └── 📁controller
                            ├── AtendimentoControllerTest.java
                            ├── ExameControllerTest.java
                            ├── ProfissionalControllerTest.java
                        ├── IntegracaoTest.java
            └── 📁resources
                ├── application-test.properties
                ├── application-test.properties.example
        ├── Dockerfile
        ├── pom.xml
    └── 📁frontend
        └── 📁public
            ├── index.html
            ├── manifest.json
        └── 📁src
            └── 📁components
                ├── AtendimentoForm.js
                ├── AtendimentoList.js
                ├── ExameForm.js
                ├── ExameList.js
                ├── ProfissionalForm.js
                ├── ProfissionalList.js
            └── 📁services
                ├── api.js
            ├── App.css
            ├── App.js
            ├── index.css
            ├── index.js
        ├── Dockerfile
        ├── nginx.conf
        ├── package-lock.json
        ├── package.json
    ├── .gitignore
    ├── docker-compose.yml
    ├── README.md
    └── render.yaml
```

## Como Executar (Desenvolvimento)

```bash
# Usando Docker Compose
docker-compose up -d

# Backend disponível em: http://localhost:8080
# Frontend disponível em: http://localhost:3000
```

## Como Executar Testes

```bash
# Backend (JUnit 5 + Mockito)
cd backend
mvn test

# Frontend (Jest)
cd frontend
npm test
```

## Divisão de Trabalho

- **DEV- Maria Eduarda:** Desenvolvimento completo do sistema, incluindo backend (controllers, models, repositories), frontend (componentes React e serviços) e integração com banco de dados PostgreSQL.

---

## Modelo de Dados

- **ProfissionalSaúde**: `id`, `nome`, `telefone`, `endereço`, `categoria` (Médico, Fisioterapeuta, Psicólogo)
- **Atendimento**: `id`, `data`, `horário`, `título`, `linkVideoConferencia`, `profissional` (FK)
- **Receita**: `id`, `tipo` (Remédio, Atividade Física, Atividade Mental), `descrição`, `atendimento` (FK)
- **ExameLaboratório**: `id`, `descrição`, `posologia`, `atendimento` (FK)

## Referência

Projeto baseado no exemplo do professor: [agenda-web](https://github.com/sandrolaudaresfapetec/agenda-web)
