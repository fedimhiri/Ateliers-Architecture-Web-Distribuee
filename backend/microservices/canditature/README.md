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

- [Tableau de bord Eureka](captures/eureka.jpg)
- [Création HTTP 201](captures/post-201.jpg)
- [Doublon HTTP 409](captures/post-409.jpg)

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

- [Eureka avec deux instances CANDIDAT](captures/bonus-eureka.jpg)
- [Alternance, fallback 503 et erreurs 404](captures/bonus-tests.jpg)
