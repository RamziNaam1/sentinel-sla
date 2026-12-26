# SentinelSLA — Plateforme Microservices de Monitoring d'APIs, Gestion SLA & Alerting

> Mini-projet **Spring Boot 4.2.0** / **Spring Cloud 2026.0.1** (5ème GL — EPI-Polytec Sousse, AU 2026/2027) conçu pour allier rigueur académique et valeur portfolio Backend / DevOps.

SentinelSLA surveille des APIs, détecte les pannes et les lenteurs par rapport à des règles SLA, enregistre les incidents et alerte l'équipe par email.

## Architecture globale

```mermaid
flowchart LR
    Client["Dashboard Next.js :3000\n(+ Swagger / Postman)"] --> GW["api-gateway :8080\n(Routage dynamique Eureka + CORS)"]

    subgraph Infra["Services techniques"]
        CFG["config-server :8888\n(native config-repo)"]
        EUR["discovery-server :8761\n(Eureka)"]
    end

    subgraph Services["Microservices métier"]
        AUTH["auth-service :8081\n(JWT HS256 / BCrypt)"]
        MON["monitor-service :8082\n(SlaPolicy & MonitoredService)"]
        INC["incident-service :8083\n(HealthCheckLog & Incident)"]
        NOTIF["notification-service :8084\n(NotificationRecord + SMTP)"]
        DEMO["demo-target-app :8090\n(UP / SLOW / DOWN)"]
    end

    MYSQL[("MySQL (XAMPP :3306)\n4 bases isolées + Flyway")]
    MQ[("RabbitMQ :5672\nTopicExchange + DLQ")]
    SMTP[("Mailpit SMTP :1025\nWeb UI :8025")]

    GW --> AUTH & MON & INC & NOTIF & DEMO
    INC -- "Sync (OpenFeign + JWT)" --> MON
    INC -- "Sonde HTTP (RestClient)" --> DEMO
    INC -- "Async (RabbitMQ JSON)" --> MQ
    MQ --> NOTIF
    NOTIF --> SMTP
    AUTH & MON & INC & NOTIF --- MYSQL
```

## Stack technique

| Composant | Technologie |
|---|---|
| Langage & Build | Java 21, Maven multi-modules |
| Framework | **Spring Boot `4.2.0`**, **Spring Cloud `2026.0.1`** |
| Frontend | **Next.js** + React |
| Config / Discovery / Gateway | Config Server (native), Eureka, Gateway WebFlux (**routage dynamique**) |
| Base de données & Migrations | **MySQL (XAMPP)** — 1 base par service, **Flyway** (`V1__init.sql`) |
| Sécurité | **Spring Security + OAuth2 Resource Server** (JWT HS256 émis par `auth-service`, `BCrypt`) |
| Communication synchrone | **Spring Cloud OpenFeign** avec propagation du token JWT + `RestClient` |
| Communication asynchrone | **RabbitMQ** (`spring-boot-starter-rabbitmq` AMQP 0-9-1, TopicExchange + **DLX/DLQ**) |
| Notifications réelles | **JavaMailSender** (email HTML via **Mailpit**) + persistance MySQL idempotente |
| Documentation API | **Swagger / OpenAPI 3** (`springdoc-openapi-starter-webmvc-ui`) + Collection Postman |

## Démarrage rapide (Windows + XAMPP)

**Prérequis :** JDK 21, Maven, XAMPP, Docker Desktop, Node.js LTS.

1. **XAMPP** : démarrer **MySQL** (port `3306`, utilisateur `root`, mot de passe vide par défaut).
   *(Optionnel : importer `sql/init-xampp.sql` dans phpMyAdmin pour créer les 4 bases en `utf8mb4`.)*
2. **Infrastructure RabbitMQ + Mailpit** :
   ```bash
   docker compose up -d
   ```
3. **Compilation** :
   ```bash
   mvn clean package -DskipTests
   ```
4. **Lancement de tous les services** :
   - Windows PowerShell : `.\scripts\start-all.ps1`
   - Linux / macOS : `./scripts/start-all.sh`
5. **Lancement du dashboard** :
   ```bash
   cd frontend
   npm install
   npm run dev
   ```

## Interfaces clés

| Interface | URL |
|---|---|
| Dashboard Web | http://localhost:3000 |
| Eureka Discovery | http://localhost:8761 |
| API Gateway (routage dynamique) | http://localhost:8080 |
| RabbitMQ Management (`guest`/`guest`) | http://localhost:15672 |
| Mailpit (boîte mail locale) | http://localhost:8025 |
| Swagger Auth Service | http://localhost:8081/swagger-ui.html |
| Swagger Monitor Service | http://localhost:8082/swagger-ui.html |
| Swagger Incident Service | http://localhost:8083/swagger-ui.html |
| Swagger Notification Service | http://localhost:8084/swagger-ui.html |
| Swagger Demo Target | http://localhost:8090/swagger-ui.html |

## Interface web

- Connexion sécurisée par JWT
- Vue d'ensemble : APIs surveillées, incidents ouverts, règles SLA
- Vérification d'une API et statistiques (disponibilité, latence, respect du SLA)
- Suivi des incidents : acquittement, résolution, historique
- Simulateur de panne (normal, lent, en panne)

## Captures d'écran

![Connexion](screenshots/login.png)
![Vue d'ensemble](screenshots/dashboard.png)
![APIs surveillées](screenshots/apis.png)
![Incidents](screenshots/incidents.png)
![Ajouter une API](screenshots/ajouter-api.png)
![Nouvelle règle SLA](screenshots/ajouter-sla.png)

## Parcours de démonstration

1. Créer un compte avec `POST /api/auth/signup` (Swagger Auth Service), puis se connecter au dashboard.
2. Créer une règle SLA (600 ms), puis ajouter l'API `http://localhost:8090/api/demo/probe`.
3. **Vérifier** : l'API est saine.
4. Passer en **Lent**, puis **Vérifier** : incident `WARNING`. Le **Résoudre**.
5. Passer **En panne**, puis **Vérifier** : incident `CRITICAL`.
6. Revenir à **Normal**, puis **Vérifier** : l'incident est résolu automatiquement.
7. Consulter les emails dans Mailpit.

La collection `postman/SentinelSLA.postman_collection.json` permet de tester directement les APIs.

## Roadmap (évolution portfolio)

- [x] Dashboard web (Next.js) connecté à la Gateway
- [ ] Scheduler automatique (`@Scheduled`) pour exécuter les sondes selon `intervalSeconds`
- [ ] Historique graphique persistant de l'uptime et de la latence
- [ ] Dockerfiles multi-stages + pipeline GitHub Actions CI