# Trame complète du rapport explicatif (à exporter en PDF)

> Ce document suit **point par point** toutes les exigences de *Recommandations_pour_le_Mini_Projet.pdf* et *Enoncé_Mini-Projet_CJ.pdf* (EPI-Polytec Sousse — 5ème GL, AU 26/27). Remplace les champs `[...]` et insère tes captures d'écran avant l'export PDF.

---

## Page de garde
- **Établissement** : EPI-Polytec — École Privée Internationale d'Ingénieurs de Sousse
- **Module** : Développement Microservices Spring Boot (Spring Boot `4.2.0`)
- **Titre du projet** : **SentinelSLA — Plateforme Microservices de Monitoring d'APIs, Gestion de SLA & Alerting Intelligent**
- **Nom & Prénom** : `[À compléter]`
- **Groupe** : `[A / B / C]`
- **Année universitaire** : 2026 / 2027
- **Lien GitHub public** : `https://github.com/RamziNaam1/sentinel-sla`

---

## 1. Introduction & choix du sujet
- Problématique : les équipes techniques doivent détecter rapidement les pannes et dégradations de latence sur leurs APIs avant leurs utilisateurs finaux.
- Originalité : sujet orienté **Observabilité / SRE / DevOps**, absent des thèmes classiques bannis.
- Architecture **Spring Boot 4.2.0** + **Spring Cloud 2026.0.1** respectant le principe *Database-per-Service* (MySQL/XAMPP + Flyway).

### Services techniques obligatoires
1. **`config-server` (port 8888)** : centralise les fichiers YAML dans `config-repo/` (mode `native`).
2. **`discovery-server` (port 8761)** : annuaire Netflix Eureka permettant l'enregistrement dynamique.
3. **`api-gateway` (port 8080)** : point d'entrée unique basé sur Spring Cloud Gateway WebFlux avec **routage dynamique** (`spring.cloud.gateway.server.webflux.discovery.locator.enabled: true`) et filtre global `X-Correlation-Id`.

*[Insérer capture : Eureka Dashboard `http://localhost:8761`]*

---

## 2. Modélisation métier, diagramme de classes, Flyway & Pattern DTO

### Diagramme de classes (5 entités réparties par microservice)

```mermaid
classDiagram
    class UserAccount {
        +Long id
        +String email
        +String fullName
        +String passwordHash
        +Role role
        +boolean enabled
        +Instant createdAt
    }

    class SlaPolicy {
        +Long id
        +String name
        +int maxLatencyMs
        +double minUptimePercent
        +int consecutiveFailuresBeforeAlert
        +String escalationEmail
        +Instant createdAt
    }

    class MonitoredService {
        +Long id
        +String ownerEmail
        +String name
        +String targetUrl
        +String httpMethod
        +int intervalSeconds
        +MonitorStatus status
        +Instant createdAt
    }

    class HealthCheckLog {
        +Long id
        +Long monitoredServiceId
        +Integer httpStatus
        +long responseTimeMs
        +boolean healthy
        +boolean slaLatencyViolated
        +String errorMessage
        +Instant checkedAt
    }

    class Incident {
        +Long id
        +Long monitoredServiceId
        +String serviceName
        +String escalationEmail
        +IncidentSeverity severity
        +IncidentStatus status
        +String summary
        +Instant openedAt
        +Instant acknowledgedAt
        +Instant resolvedAt
    }

    class NotificationRecord {
        +Long id
        +String eventId
        +Long incidentId
        +String serviceName
        +String eventType
        +String severity
        +String channel
        +String recipientEmail
        +String subject
        +String body
        +NotificationStatus status
        +String errorMessage
        +Instant sentAt
    }

    SlaPolicy "1" --> "*" MonitoredService : s'applique à
    MonitoredService "1" ..> "*" HealthCheckLog : monitoredServiceId (inter-service)
    MonitoredService "1" ..> "*" Incident : monitoredServiceId (inter-service)
    Incident "1" ..> "*" NotificationRecord : incidentId (async RabbitMQ)
```

### Migrations Flyway
- Chaque microservice fonctionnel intègre `spring-boot-starter-flyway` + `flyway-mysql` + `mysql-connector-j`.
- Mode Hibernate : `ddl-auto: validate` (seul Flyway modifie le schéma SQL via `db/migration/V1__init.sql`).
- Données initiales : la politique SLA `Gold API SLA` est créée automatiquement par la migration de `monitor-service`.

*[Insérer capture : tables et `flyway_schema_history` dans phpMyAdmin]*

### Pattern DTO
- Utilisation de `record` Java immuables validés par Jakarta Validation (`SignupRequest`, `AuthResponse`, `SlaPolicyRequest`, `MonitorRequest`, `MonitorResponse`, `IncidentResponse`, `NotificationResponse`, `SlaStatsResponse`).
- Les entités JPA ne sont jamais exposées directement dans les contrôleurs REST (ex. `passwordHash` n'est jamais retourné par `AuthService`).

---

## 3. Communication synchrone (`incident-service` → `monitor-service`)
- **Contexte** : lorsqu'une sonde HTTP est déclenchée (`POST /api/incidents/checks/{id}/run`) ou lors du calcul des statistiques SLA, `incident-service` doit vérifier que le service cible existe, qu'il est `ACTIVE`, et obtenir son URL cible ainsi que ses seuils SLA (`maxLatencyMs`, `consecutiveFailuresBeforeAlert`, `escalationEmail`).
- **Justification** : besoin d'une **réponse immédiate et cohérente** avant d'exécuter le check (sinon HTTP 404 si l'ID n'existe pas).
- **Implémentation technique** :
  - Dépendance : `spring-cloud-starter-openfeign` (associée à Eureka + `spring-cloud-starter-loadbalancer`).
  - Interface déclarative : `com.sentinelsla.incident.client.MonitorClient` (`@FeignClient(name = "monitor-service")`).
  - Propagation de sécurité : `FeignJwtInterceptorConfig` transfère automatiquement le header `Authorization: Bearer <JWT>` vers `monitor-service`.
  - Gestion des erreurs : `GlobalExceptionHandler` traduit `FeignException.NotFound` en HTTP 404 et les autres erreurs en RFC 7807 `ProblemDetail`.
  - Sondage HTTP de l'API cible : effectué avec `RestClient` (`spring-boot-starter-restclient`) avec timeouts configurés.

*[Insérer capture : exécution d'un check sur Swagger/Postman]*

---

## 4. Communication asynchrone avec RabbitMQ (`incident-service` → `notification-service`)
- **Dépendance utilisée** : **`spring-boot-starter-rabbitmq`** *(point clé Spring Boot 4.2.0 : depuis Boot 4.2, `spring-boot-starter-amqp` cible AMQP 1.0 ; `spring-boot-starter-rabbitmq` garantit le protocole standard AMQP 0-9-1)*.
- **Justification** : l'envoi SMTP est une opération lente pouvant échouer temporairement. Le découplage asynchrone évite de bloquer la détection d'incident et permet la reprise sur erreur.
- **Topologie** :
  - **Topic Exchange** : `sentinel.incidents.exchange`
  - **Queue durable principale** : `sentinel.notifications.queue` (binding `incident.*`)
  - **Dead Letter Exchange / Queue** : `sentinel.incidents.dlx` → `sentinel.notifications.dlq`
- **Producteur** : `IncidentEventProducer` (`incident-service`) sérialise `IncidentEvent` en JSON pur avec Jackson 3 (`JsonMapper`) et publie avec les clés `incident.opened` ou `incident.resolved`.
- **Consommateur** : `IncidentEventConsumer` (`notification-service`, `@RabbitListener`) désérialise explicitement le JSON en `IncidentEvent` (sans couplage de package Java ni désérialisation polymorphique non sécurisée) puis délègue à `NotificationService`.
- **Actions concrètes (pas un simple `println`)** :
  1. Contrôle d'**idempotence** via `event_id` unique en base MySQL.
  2. Envoi d'un **email HTML réel** via `JavaMailSender` vers **Mailpit** (`localhost:1025`, consultable sur `http://localhost:8025`).
  3. Persistance du log dans `notification_records` (`SENT` / `FAILED`).

*[Insérer captures : RabbitMQ Management UI + Email HTML d'alerte et email `[RÉSOLU]` dans Mailpit]*

---

## 5. Stratégie de sécurité JWT (`auth-service` + Resource Servers)
- **Dépendances** : `spring-boot-starter-security`, `spring-boot-starter-oauth2-resource-server`.
- **Entité de sécurité** : `UserAccount` (`id`, `email` unique, `fullName`, `passwordHash` haché en **BCrypt**, `role` [`USER`/`ADMIN`], `enabled`, `createdAt`).
- **Sign up (`POST /api/auth/signup`)** : vérifie l'unicité de l'email, hache le mot de passe via `BCryptPasswordEncoder`, persiste `UserAccount`, puis émet immédiatement un JWT.
- **Sign in (`POST /api/auth/signin`)** : vérifie l'existence du compte et la correspondance BCrypt, puis génère un JWT.
- **Logique de génération du JWT (`JwtService`)** : utilise `NimbusJwtEncoder` (algorithme symétrique **HS256** avec clé secrète injectée via Config Server / variable d'environnement `JWT_SECRET`). Claims : `iss`, `sub` (email), `userId`, `fullName`, `role`, `iat`, `exp` (1h par défaut).
- **Protection des autres microservices** : `monitor-service`, `incident-service` et `notification-service` sont configurés en **stateless Resource Server** (`NimbusJwtDecoder` HS256 + `JwtAuthenticationConverter` mappant `role` → `ROLE_<ROLE>`). Tout accès sans JWT valide renvoie **HTTP 401**.

*[Insérer captures : HTTP 401 sans JWT + HTTP 200 avec JWT]*

---

## 6. Validation & Perspectives
- Résumer le scénario complet vérifié (UP → SLOW/WARNING → DOWN/CRITICAL → email Mailpit → UP/RESOLVED → statistiques SLA).
- Perspectives : ajout d'un **dashboard web** (React/Vite ou Angular), scheduler automatique de sondes et conteneurisation complète CI/CD.
