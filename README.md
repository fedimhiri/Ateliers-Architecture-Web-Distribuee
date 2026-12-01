# Architecture Web Distribuée — Ateliers 1 et 2

**Établissement :** ESPRIT  
**Année universitaire :** 2026–2027  
**Matière :** Architecture Web Distribuée

## Membres de l'équipe

- Mohamed Fedi Mhiri
- Mohamed Aziz Bougacha
- Yosr Kobbi
- Yassmine Rahmouni

---

## Présentation du projet

Ce projet regroupe les travaux réalisés dans le cadre de deux ateliers d'Architecture Web Distribuée :

- **Atelier 1 :** Implémentation d'un serveur Eureka.
- **Atelier 2 :** Observabilité des microservices avec Spring Boot Actuator.

L'objectif est de mettre en place une architecture microservices permettant l'enregistrement et la découverte des services, puis de surveiller leur état de santé et de détecter les éventuelles pannes.

## Architecture des microservices

Le projet contient les microservices suivants :

| Microservice | Technologie | Base de données | Port |
|---|---|---|---|
| Discovery | Spring Boot / Eureka Server | — | 8761 |
| Candidat | Spring Boot | H2 | 8082, 8087 |
| Job | Spring Boot | MySQL | 8086 |
| Meeting | Node.js / Express | — | 8088 |
| Notification | Python / FastAPI | — | 8089, 8091 |

Les microservices sont enregistrés dans le serveur Eureka, accessible à l'adresse `http://localhost:8761`.

---

# Atelier 1 — Implémentation Eureka Server

## Objectif

L'objectif de ce premier atelier est de mettre en place un serveur de découverte Eureka permettant aux microservices de s'enregistrer automatiquement et de communiquer dans une architecture distribuée.

## Travail réalisé

### 1. Configuration du serveur Eureka

Nous avons configuré un serveur Eureka avec Spring Boot et Spring Cloud Netflix Eureka Server.

Le serveur démarre sur le port **8761** et fournit un dashboard permettant de visualiser les microservices enregistrés.

### 2. Enregistrement des microservices

Nous avons configuré les clients Eureka pour les microservices :

- Candidat (Spring Boot)
- Job (Spring Boot)
- Meeting (Node.js)
- Notification (Python)

Chaque microservice s'enregistre auprès d'Eureka et apparaît dans le dashboard.

### 3. Création de plusieurs instances

Nous avons lancé plusieurs instances de certains microservices pour vérifier qu'Eureka peut gérer plusieurs instances d'une même application.

| Microservice | Nombre d'instances | Ports |
|---|---|---|
| CANDIDAT | 2 | 8082, 8087 |
| JOB | 1 | 8086 |
| MEETING | 1 | 8088 |
| NOTIFICATION | 2 | 8089, 8091 |
| **Total** | **6** | |

### 4. Résultat — Dashboard Eureka

La capture suivante présente le dashboard Eureka avec les quatre microservices et leurs six instances enregistrées.

Toutes les instances affichent le statut **UP**, ce qui confirme leur enregistrement dans Eureka.

![Dashboard Eureka - Atelier 1](documentation/captures/atelier1_eureka.png)

**Résultat :** Nous avons réussi à configurer le serveur Eureka, à enregistrer les microservices et à lancer plusieurs instances pour Candidat et Notification.

---

# Atelier 2 — Observabilité avec Spring Boot Actuator

## Objectif

L'objectif de ce deuxième atelier est de surveiller l'état de santé des microservices, de consulter leurs métriques et de détecter les pannes.

Pour cela, nous avons utilisé Spring Boot Actuator pour les services Java et ajouté des endpoints de santé aux services Node.js et Python.

## Partie 1 — Mise en place de Spring Boot Actuator

Nous avons ajouté la dépendance `spring-boot-starter-actuator` aux microservices Candidat et Job.

Nous avons ensuite configuré les endpoints suivants :

| Endpoint | Fonction |
|---|---|
| `/actuator/health` | Vérifier l'état de santé du microservice |
| `/actuator/info` | Afficher les informations de l'application |
| `/actuator/metrics` | Consulter les métriques disponibles |

Nous avons également activé la transmission de l'état de santé vers Eureka avec la propriété :

`eureka.client.healthcheck.enabled=true`

## Partie 2 — Vérification de l'état de santé

Nous avons testé l'endpoint `/actuator/health` des microservices Candidat et Job.

Les résultats ont confirmé que :

- Le microservice Candidat fonctionne avec sa base H2.
- Le microservice Job fonctionne avec sa base MySQL.
- Actuator permet d'afficher l'état des différents composants.

## Partie 3 — Simulation d'une panne MySQL

Nous avons simulé une panne en arrêtant MySQL depuis XAMPP, tout en laissant le microservice Job en cours d'exécution.

**Résultats observés :**

1. Avant la panne, le microservice Job avait le statut `UP`.
2. Après l'arrêt de MySQL, Actuator a détecté la perte de connexion et affiché `DOWN`.
3. Le statut `DOWN` a également été transmis au dashboard Eureka.
4. Après le redémarrage de MySQL, le microservice Job a retrouvé le statut `UP`.

Cette expérience montre l'intérêt de relier Spring Boot Actuator à Eureka afin de surveiller la santé réelle des microservices.

## Partie 4 — Consultation des informations et métriques

Nous avons utilisé les endpoints `/actuator/info` et `/actuator/metrics` du microservice Candidat.

Les métriques consultées comprennent notamment :

- `jvm.memory.used` : mémoire utilisée par la JVM.
- `http.server.requests` : statistiques des requêtes HTTP.
- `COUNT` : nombre de requêtes.
- `TOTAL_TIME` : durée cumulée des requêtes.
- `MAX` : durée maximale mesurée.

Ces informations permettent de mieux comprendre le fonctionnement et les performances du microservice.

## Partie 5 — Santé des services Node.js et Python

### Microservice Meeting — Node.js / Express

Nous avons ajouté deux endpoints :

- `GET /health` : retourne `{"status":"UP"}`.
- `GET /info` : retourne le nom et la version du service.

Nous avons également configuré `healthCheckUrl` et `statusPageUrl` dans le client Eureka.

**Endpoints :**

- `http://localhost:8088/health`
- `http://localhost:8088/info`

### Microservice Notification — Python / FastAPI

Nous avons ajouté les endpoints :

- `GET /health` : vérifie la disponibilité du microservice.
- `GET /info` : affiche le nom et la version du service.

Nous avons configuré les paramètres `health_check_url` et `status_page_url` lors de l'enregistrement du microservice dans Eureka.

**Endpoints :**

- `http://localhost:8089/health`
- `http://localhost:8089/info`

Nous avons ensuite vérifié les URL enregistrées dans Eureka à l'adresse :

`http://localhost:8761/eureka/apps/NOTIFICATION`

Le registre Eureka confirme que le microservice Notification est enregistré avec le statut `UP` et les bonnes URL de santé et d'information.

---

## Rapport et captures de l'atelier 2

Le compte rendu détaillé contient les captures des tests, les résultats obtenus et les explications des différentes étapes.

**[Consulter le rapport complet de l'atelier 2 (PDF)](documentation/atelier2_actuator.pdf)**

---

## Technologies utilisées

- Java
- Spring Boot
- Spring Cloud Netflix Eureka
- Spring Boot Actuator
- Node.js et Express
- Python et FastAPI
- MySQL et H2
- Maven
- IntelliJ IDEA
- Git et GitHub

## Conclusion générale

Ces deux ateliers nous ont permis de mettre en place et de superviser une architecture microservices.

Le premier atelier nous a permis de comprendre le fonctionnement d'Eureka et de la découverte des services.

Le deuxième atelier nous a montré comment surveiller l'état de santé des microservices, consulter leurs métriques et détecter les pannes grâce à Spring Boot Actuator et aux endpoints de santé personnalisés.

Nous avons ainsi pu observer le fonctionnement d'une architecture distribuée et l'importance de la supervision des services.

---

# Atelier 3 — Communication synchrone avec Eureka et OpenFeign

Le microservice `CANDITATURE` (port 8085) appelle `CANDIDAT` et `JOB` avec OpenFeign. Eureka fournit les instances et Spring Cloud LoadBalancer choisit l’instance à joindre. Les deux clients utilisent les noms Eureka. Le chemin de CANDIDAT dans ce dépôt est `/api/candidates/{id}`. Les candidatures sont enregistrées dans la base H2 locale `./data/candidature`.

## Démarrage

Depuis `backend/microservices`, démarrer les composants dans cet ordre, chacun dans son propre terminal.

1. Démarrer MySQL sur le port 3306. Sur une base de travail neuve, importer `job/database/job_db.sql`. Ce script recrée les tables JOB et CATEGORY.
2. Dans `discovery`, exécuter `./mvnw.cmd spring-boot:run` sous PowerShell. Tableau de bord sur <http://localhost:8761>.
3. Dans `candidat`, exécuter `./mvnw.cmd spring-boot:run` (port 8082). Dans `job`, exécuter `mvn spring-boot:run` (port 8086).
4. Dans `canditature`, exécuter `./mvnw.cmd spring-boot:run` (port 8085). Attendre que CANDIDAT, JOB et CANDITATURE soient visibles dans Eureka. Swagger est accessible sur <http://localhost:8085/swagger-ui/index.html>.

## API

| Méthode | Route sous `/mic3/candidature` | Résultat attendu |
| --- | --- | --- |
| GET | `/candidat/{id}` | Détail du candidat, avec son adresse si elle existe |
| GET | `/applications?candidateId=1&jobId=1` | Liste, avec deux filtres facultatifs |
| GET | `/applications/{id}` | Candidature enrichie avec le candidat et l’offre |
| POST | `/applications` | Création avec réponse 201 et en-tête Location |
| PUT | `/applications/{id}` | Modification de la motivation et/ou de la date |
| DELETE | `/applications/{id}` | Retrait avec réponse 204 |

## Vérification

Choisir les identifiants existants via <http://localhost:8082/api/candidates> et <http://localhost:8086/api/jobs>. Si la liste des candidats est vide, créer un candidat dans le Swagger du service.

```powershell
$url = 'http://localhost:8085/mic3/candidature/applications'
$body = '{"candidateId":1,"jobId":1,"motivation":"Je souhaite rejoindre votre équipe."}'
Invoke-WebRequest -UseBasicParsing -Uri $url -Method Post -ContentType 'application/json; charset=utf-8' -Body ([Text.Encoding]::UTF8.GetBytes($body))
```

La date du jour est utilisée quand `applicationDate` est omise. Une date future ou une motivation vide donne 400. Rejouer le POST donne 409. Pour vérifier le cas d’une offre fermée, fermer une offre via `PATCH http://localhost:8086/api/jobs/{id}/availability?available=false` puis tenter de postuler. Un identifiant distant inconnu donne 404. Arrêter CANDIDAT et attendre le rafraîchissement du registre pour vérifier le 503. Une réponse distante illisible donne 502.

## Résultats vérifiés

Les trois services ont été enregistrés dans Eureka. Le test de bout en bout a vérifié la création (201), le doublon et l’offre fermée (409), le candidat introuvable (404), la date future (400) et l’absence de CANDIDAT (503). La liste filtrée, le détail enrichi, la mise à jour et la suppression ont aussi été vérifiés. Les logs ont confirmé les appels Feign vers CANDIDAT et JOB. Les quatre tests automatisés ont réussi, dont le scénario de décodage distant en erreur (502).

- [Tableau de bord Eureka](backend/microservices/canditature/captures/eureka.jpg)
- [Création HTTP 201](backend/microservices/canditature/captures/post-201.jpg)
- [Doublon HTTP 409](backend/microservices/canditature/captures/post-409.jpg)

## Bonus

### Répartition des appels entre deux instances de CANDIDAT

Spring Cloud LoadBalancer répartit les appels Feign entre les instances découvertes dans Eureka. Pour reproduire la démonstration, démarrer deux instances depuis le dossier `candidat`, dans deux consoles PowerShell.

```powershell
# Console 1
./mvnw.cmd spring-boot:run '-Dspring-boot.run.arguments=--server.port=18082'

# Console 2
./mvnw.cmd spring-boot:run '-Dspring-boot.run.arguments=--server.port=8091'
```

Le port 18082 a été utilisé pour cette vérification, car le port 8081 était déjà occupé. Créer un candidat de test dans chaque instance H2 neuve avec le même identifiant et deux prénoms différents, par exemple « Instance 18082 » et « Instance 8091 ». Attendre que les deux instances soient UP dans Eureka et que le cache du client soit rafraîchi, puis lancer les appels suivants.

```powershell
1..6 | ForEach-Object {
    (Invoke-RestMethod 'http://localhost:8085/mic3/candidature/candidat/1').firstname
}
```

Les six appels de validation ont alterné entre 18082 et 8091 et ont tous renvoyé HTTP 200. Les deux bases H2 sont indépendantes dans cette démonstration.

### Fallback Resilience4j et ErrorDecoder Feign

- Quand JOB est arrêté, le fallback du client Feign répond avec HTTP 503 et le message « Service JOB indisponible. Réessayez plus tard. » Tester avec un candidat existant et une candidature qui requiert un appel à JOB.
- Le décodeur transforme un HTTP 404 distant en exception métier. Tester un candidat introuvable avec `GET /mic3/candidature/candidat/999999`, puis un job introuvable avec `POST /mic3/candidature/applications` et un `jobId` inexistant. Les deux scénarios ont renvoyé HTTP 404 lors du test de bout en bout.

- [Eureka avec deux instances CANDIDAT](backend/microservices/canditature/captures/bonus-eureka.jpg)
- [Alternance, fallback 503 et erreurs 404](backend/microservices/canditature/captures/bonus-tests.jpg)
