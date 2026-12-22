# Scénario de démonstration en présentiel (5 minutes)

## Préparation avant de passer devant le jury
1. MySQL démarré dans **XAMPP** + onglet **phpMyAdmin** ouvert (`sentinel_auth_db`, `sentinel_monitor_db`, `sentinel_incident_db`, `sentinel_notification_db`).
2. `docker compose up -d` lancé + onglets ouverts :
   - **Eureka** : `http://localhost:8761`
   - **RabbitMQ** : `http://localhost:15672` (`guest` / `guest`) → onglet *Queues*
   - **Mailpit** : `http://localhost:8025`
3. Tous les services démarrés (`.\scripts\start-all.ps1`).
4. **Postman** ouvert avec la collection `SentinelSLA.postman_collection.json`.

## Déroulé pas à pas
1. **Architecture dynamique (30 s)** : montrer **Eureka** avec les 7 services enregistrés (`API-GATEWAY`, `AUTH-SERVICE`, `MONITOR-SERVICE`, `INCIDENT-SERVICE`, `NOTIFICATION-SERVICE`, `DEMO-TARGET-APP`). Montrer `config-repo/api-gateway.yml` : **aucune route statique**, uniquement `discovery.locator.enabled: true`.
2. **Sécurité JWT (45 s)** :
   - Appeler `GET /monitor-service/api/monitors` **sans token** → **HTTP 401 Unauthorized**.
   - Appeler `POST /auth-service/api/auth/signup` (ou `signin`) → montrer le JWT retourné et `GET /auth-service/api/auth/me`.
   - Montrer dans phpMyAdmin la table `user_accounts` : mot de passe haché en **BCrypt**.
3. **Flyway & Pattern DTO (30 s)** :
   - Montrer la table `flyway_schema_history` dans phpMyAdmin.
   - Montrer `Gold API SLA` déjà insérée par `V1__init.sql`.
   - Créer une politique SLA puis enregistrer `http://localhost:8090/api/demo/probe`.
4. **Communication Synchrone + Asynchrone + Email réel (2 min)** :
   - Lancer `Check nominal` → `outcome: "HEALTHY"` *(appel OpenFeign sync vers `monitor-service` avec propagation JWT)*.
   - Appeler `POST /demo-target-app/api/demo/simulate-slow?delayMs=1500` puis relancer le check → `INCIDENT_OPENED_LATENCY_SLA` (`WARNING`).
   - Appeler `POST /demo-target-app/api/demo/simulate-down` puis relancer le check → panne HTTP 503.
   - **Ouvrir Mailpit (`http://localhost:8025`)** : montrer l'email HTML d'alerte reçu !
   - **Ouvrir RabbitMQ (`http://localhost:15672`)** : montrer l'exchange `sentinel.incidents.exchange`, la queue `sentinel.notifications.queue` et la **DLQ** `sentinel.notifications.dlq`.
   - Appeler `GET /notification-service/api/notifications` : montrer l'historique persisté en BD (`status: SENT`).
   - Appeler `POST /demo-target-app/api/demo/simulate-up` puis relancer le check → `INCIDENT_AUTO_RESOLVED` → second email vert `[RÉSOLU]` dans Mailpit !
5. **Statistiques SLA (30 s)** :
   - Appeler `GET /incident-service/api/incidents/stats/{{monitorId}}` → uptime %, latence moyenne, `slaCompliant`.
