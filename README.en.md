# Health management system

[Português](README.md) · **English**

A system for managing health professionals, appointments, prescriptions and exams. An academic project that covers the full development cycle: code, tests, containers and CI/CD. The interface is in Portuguese.

![Java 17](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?logo=springboot&logoColor=white)
![React 18](https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=black)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)

> **Status:** the last GitHub Actions pipeline run, in June 2026, failed. Deployment to AWS depends on credentials that need to be configured in the repository.

## Features

- Registration of doctors, physiotherapists and psychologists
- Appointment scheduling, with a video call link
- Prescriptions validated by category: medication for doctors, physical activity for physiotherapists and mental activity for psychologists
- Exam records for each appointment
- API documentation with Swagger

## Tech stack

| Layer | Choice |
|---|---|
| Back end | Java 17, Spring Boot 3.2 and Spring Data JPA |
| Interface | React 18 and React Router |
| Database | PostgreSQL 15 |
| Tests | JUnit 5, Mockito, JaCoCo and Jest |
| Infrastructure | Docker Compose, GitHub Actions and AWS (ECR and ECS) |

## Getting started

```bash
git clone https://github.com/maria-brito15/full-flow-assessment.git
cd full-flow-assessment
```

```bash
docker compose up -d
```

| Service | Address |
|---|---|
| Interface | `http://localhost:3000` |
| API | `http://localhost:8080/api` |
| Swagger | `http://localhost:8080/swagger-ui.html` |

## Project structure

```
backend/src/main/java/com/saude/
├── controller/            # professionals, appointments and exams
├── model/                 # entities and categories
└── repository/            # database access
frontend/src/
├── components/            # forms and lists
└── services/api.js        # API calls
.github/workflows/         # tests, build and deployment
docker-compose.yml         # database, API and interface
```

## API

| Resource | Route | Operations |
|---|---|---|
| Professionals | `/api/profissionais` | CRUD, search and filter by category |
| Appointments | `/api/atendimentos` | CRUD, filter by date and by professional |
| Prescriptions | `/api/atendimentos/{id}/receitas` | Added to an appointment |
| Exams | `/api/atendimentos/{id}/exames` and `/api/exames` | Create, read, update and delete |

## Tests

```bash
cd backend && mvn test      # JUnit 5 and Mockito
cd frontend && npm test     # Jest
```

## Reference

Project based on the professor's example: [agenda-web](https://github.com/sandrolaudaresfapetec/agenda-web).

---

Developed by [Maria Brito](https://mariabdev.netlify.app/)
