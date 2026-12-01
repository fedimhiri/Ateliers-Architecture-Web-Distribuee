# AWD — Atelier 3 : Communication synchrone

Java 17, Maven, Spring Boot 3.2.5 / Spring Cloud 2023.0.4 pour Eureka, candidat, job et canditature. Gateway, meeting et notification restent hors périmètre.

## Architecture

```mermaid
flowchart LR
    Client --> C[CANDITATURE :8085]
    C -->|Feign GET| A[CANDIDAT :8089]
    C -->|Feign GET| J[JOB :8082]
    C --> H1[(H2 applications)]
    A --> H2[(H2 candidats)]
    J --> M[(MySQL job_db)]
    C -. découverte .-> E[Eureka :8761]
    A -. inscription .-> E
    J -. inscription .-> E
```

Chaque service possède sa propre base. CANDITATURE stocke uniquement les identifiants distants et ses propres champs. `CandidatClient` et `JobClient` appellent les API par leur nom Eureka ; `ApplicationDetails` agrège les résultats pour le GET enrichi. Le port 8089 correspond aux captures ; le port par défaut du ZIP est 8081. Gateway n'est pas nécessaire pour les appels Feign internes.

## Démarrage avec IntelliJ IDEA

1. Démarrer MySQL sur le port **3307**. Importer `microservices/job/database/job_db.sql` via phpMyAdmin ou MySQL Workbench. Attention : ce script réinitialise les tables job et category. Ne pas l'exécuter sur une base contenant des données à conserver.
2. Ouvrir le backend dans IntelliJ IDEA et charger les modules Maven.
3. Démarrer le module Discovery (Eureka), puis les applications Spring Boot des modules candidat, job et canditature depuis IntelliJ IDEA.
4. Pour reproduire les captures, configurer le port 8089 du service candidat dans sa configuration de lancement IntelliJ (`SERVER_PORT=8089`).

Attendre l'inscription des trois services dans http://localhost:8761. Swagger candidature : http://localhost:8085/swagger-ui.html . Base H2 persistante dans `microservices/canditature/data` si lancé depuis ce dossier. Aucun URL de fournisseur codé en dur dans les clients Feign. Nom `CANDITATURE` conservé pour compatibilité avec Gateway et le sujet.

## API

| Méthode | Chemin (préfixe `/mic3/candidature`) | Résultat |
|---|---|---|
| GET | `/candidat/{id}` | Candidat distant complet |
| GET | `/applications?candidateId=1&jobId=2` | Liste, filtres indépendants ou combinés |
| GET | `/applications/{id}` | Candidature enrichie avec candidat et job |
| POST | `/applications` | 201 + Location |
| PUT | `/applications/{id}` | 200, motivation et/ou date uniquement |
| DELETE | `/applications/{id}` | 204 |

Motivation non vide (maximum 4000 caractères), identifiants positifs. Date ISO `yyyy-MM-dd`, aujourd'hui par défaut, future interdite. Unicité SQL du couple candidat/job. Aucune association JPA interservice. GET liste ne déclenche aucun appel distant. Erreurs JSON ProblemDetail : 400 validation, 404 absent, 409 doublon/offre fermée, 502 décodage/réponse amont inattendue, 503 indisponibilité.

## Exemple de création

`POST http://localhost:8085/mic3/candidature/applications`

```json
{
  "candidateId": 1,
  "jobId": 1,
  "motivation": "Je souhaite rejoindre votre équipe."
}
```

Utiliser des identifiants existants, un job disponible et un couple non encore enregistré. Le service candidat utilise une configuration H2 avec `ddl-auto=create` dans le ZIP : vérifier/recréer les données après redémarrage. Consulter les candidats sur http://localhost:8089/mic1/candidates et les jobs sur http://localhost:8082/api/jobs.

## Tests et captures réelles

| Figure | Test | Observation |
|---|---|---|
| [01](screenshots/01-eureka.png) | Découverte des services | Eureka affiche CANDIDAT (8089), CANDITATURE (8085), JOB (8082) et GATEWAY (8096) au statut UP. L’inscription au registre est confirmée, sans garantir à elle seule la santé des API. |
| [02](screenshots/02-post-201.png) | Création de candidature — HTTP 201 | Le POST avec candidateId=1 et jobId=1 réussit. La candidature reçoit id=1 et la date du jour 2026-12-01, sans date fournie dans la requête. |
| [03](screenshots/03-doublon-409.png) | Candidature en double — HTTP 409 | La répétition du même couple candidat/job est refusée avec Application already exists. La règle d’unicité est respectée. |
| [04](screenshots/04-job-ferme.png) | Fermeture de l’offre n°2 | La consultation du job Angular Developer montre available=false. Cette donnée appartient au service JOB et à sa base MySQL. |
| [05](screenshots/05-job-409.png) | Offre indisponible — HTTP 409 | Le POST est refusé avec Job is closed. CANDITATURE tient compte de la disponibilité retournée par JOB via OpenFeign. |
| [06](screenshots/06-ressource-404.png) | Ressource distante absente — HTTP 404 | La réponse Candidate or job not found confirme la remontée d’une absence distante. Le corps de la requête n’est pas visible : l’identifiant testé ne peut pas être confirmé. |
| [07](screenshots/07-service-503.png) | Service distant indisponible — HTTP 503 | Après l’arrêt de CANDIDAT selon le scénario de test, le POST retourne Remote service unavailable. La capture confirme le code 503. |
| [08](screenshots/08-feign.png) | Communication synchrone OpenFeign | Les derniers appels GET vers CANDIDAT/1 et JOB/3 retournent 200 en 37 ms et 17 ms. Les noms Eureka sont utilisés sans port fixe dans les clients. |
| [09](screenshots/09-get-enrichi.png) | Consultation de candidature enrichie | La réponse contient la candidature n°1, le candidat avec son adresse et le job Java Spring Boot Developer. Les données distantes sont agrégées dans ApplicationDetails. |
| [10](screenshots/10-put-verification.png) | Vérification de la modification | La motivation de la candidature n°1 a changé ; les objets candidate et job restent présents. La capture montre l’état après modification, pas la réponse HTTP du PUT. |
| [11](screenshots/11-delete-verification.png) | Vérification après suppression | La consultation de la candidature n°1 renvoie Application not found (404). Cette absence est cohérente avec la suppression, mais le code 204 du DELETE n’est pas visible. |

Rapport complet : [Rapport PDF](Rapport_Atelier3_OpenFeign.pdf).

## Reproduire les tests

- POST valide : 201 ; répéter le même POST : 409.
- Fermer une offre avec `PATCH /api/jobs/2/availability?available=false`, puis postuler : 409. Réactiver ensuite l'offre avec `available=true`.
- Utiliser un candidat ou un job inexistant : 404.
- Utiliser un couple valide et non utilisé avec une date future : 400.
- Arrêter CANDIDAT, attendre la mise à jour du registre et du cache Eureka, puis postuler : 503. Redémarrer CANDIDAT ensuite.
- Consulter les logs Feign et effectuer GET liste, GET avec filtres, GET par ID enrichi, PUT de la motivation et DELETE par ID.
- Le test 502 nécessite un fournisseur simulé retournant une réponse incompatible.

Les tests automatisés peuvent être lancés depuis la fenêtre Maven d'IntelliJ IDEA, en sélectionnant le module canditature puis **Lifecycle → test**. Les tests manuels se réalisent via Swagger et le navigateur.

## Limites et état de livraison

Les captures attestent les résultats décrits dans le tableau, mais ne montrent pas le code de réponse PUT 200 ni DELETE 204, le test de date future, le 502 ou les filtres GET. Les tests automatisés et la publication GitHub ne sont pas attestés. Les bonus Resilience4j et ErrorDecoder personnalisé ne sont pas inclus. Aucune transaction distribuée ne garantit que l'offre reste ouverte entre sa vérification et l'insertion locale.
