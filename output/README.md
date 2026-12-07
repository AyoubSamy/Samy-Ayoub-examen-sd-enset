# Examen Systèmes Distribués Agentiques

## Question 3 — Service de gestion des bénéficiaires

La création passe par `CommandGateway`. L’agrégat vérifie le nom, le prénom, le type de personne et le RIB avant d’appliquer `BeneficiaireCreeEvent`. La simulation privée de validation du RIB contrôle son format numérique de 24 chiffres. Axon Server conserve les événements, et la projection H2 alimente les consultations via `QueryGateway`.

```mermaid
flowchart LR
    POST["POST /commands/beneficiaires/add"] --> C[CommandGateway]
    C --> A[BeneficiaireAggregate]
    A --> E["BeneficiaireCreeEvent · Axon Server"]
    E --> P[BeneficiaireEventHandler]
    P --> H[(H2)]
    GET["GET /query/beneficiaires/all"] --> Q[QueryGateway]
    Q --> RH[BeneficiaireQueryHandler]
    RH --> H
```

### Lancer le service

Démarrer Axon Server avec la même image et le même mode autonome que dans le TP de référence. Si Axon Server écoute déjà sur les ports 8024 et 8124, réutiliser cette instance.

```powershell
docker run --rm --name axon-enset -e AXONIQ_AXONSERVER_STANDALONE=TRUE -p 127.0.0.1:8024:8024 -p 127.0.0.1:8124:8124 axoniq/axonserver:latest
```

Dans un autre terminal, depuis la racine du dépôt, démarrer le module avec Java 21 et Maven.

```powershell
cd beneficiaire-service
mvn spring-boot:run
```

### Scénarios à capturer dans Swagger UI

Ouvrir [Swagger UI](http://localhost:8081/swagger-ui/index.html). Pour chaque scénario, déplier l’opération, cliquer sur **Try it out**, renseigner les champs nécessaires et cliquer sur **Execute**. Créer le dossier `output/docs/screenshots/` et y enregistrer les captures. Chaque capture doit montrer la méthode, l’URL et la réponse dans **Server response**. La [spécification OpenAPI JSON](http://localhost:8081/v3/api-docs) décrit les opérations.

1. **Création** — Exécuter `POST /commands/beneficiaires/add` avec le corps JSON ci-dessous. Capturer la réponse `201 Created` et l’identifiant retourné. Nom du fichier `q3-01-creation.png`.

   ```json
   {"nom":"Test","prenom":"POC","rib":"001234567890123456789012","type":"PHYSIQUE"}
   ```

   > Emplacement de la capture `q3-01-creation.png`. Après capture, insérer `![Création du bénéficiaire](docs/screenshots/q3-01-creation.png)`.

2. **Lecture** — Envoyer `GET /query/beneficiaires/all` après la création. Attendre la projection asynchrone, puis capturer la réponse `200 OK` où figure le même identifiant. La consultation individuelle est accessible via `GET /query/beneficiaires/{id}`. Nom du fichier `q3-02-projection.png`.

   > Emplacement de la capture `q3-02-projection.png`. Après capture, insérer `![Projection H2 du bénéficiaire](docs/screenshots/q3-02-projection.png)`.

3. **Événement** — Envoyer `GET /commands/beneficiaires/events/{id}` avec l’identifiant retourné à l’étape 1. Capturer la réponse `200 OK` et les données de l’événement de création. Nom du fichier `q3-03-event-store.png`.

   > Emplacement de la capture `q3-03-event-store.png`. Après capture, insérer `![Événement de création dans l’Event Store](docs/screenshots/q3-03-event-store.png)`.

4. **Rejet du RIB** — Reprendre le `POST` et remplacer le RIB par `123`. Capturer la réponse `400 Bad Request` et le message de validation. Relancer ensuite le `GET /query/beneficiaires/all` pour vérifier que la liste est identique. Nom du fichier `q3-04-rib-invalide.png`.

   > Emplacement de la capture `q3-04-rib-invalide.png`. Après capture, insérer `![Rejet du RIB invalide](docs/screenshots/q3-04-rib-invalide.png)`.

### Résultats vérifiés

| Vérification | Résultat |
| --- | --- |
| Test Maven de démarrage, avec H2 en mémoire | 1 test réussi |
| Création d’un bénéficiaire de chaque type avec Axon Server | HTTP 201 et un événement par création |
| Consultation individuelle et liste | HTTP 200, données projetées dans H2 |
| RIB trop court, non numérique ou absent et autres champs invalides | 7 réponses HTTP 400, liste inchangée |
| Identifiant inconnu | HTTP 404 |
| Rejeu des événements depuis Axon Server | Les deux bénéficiaires réapparaissent dans une base H2 neuve |

[Méthodologie du TP CQRS et Event Sourcing avec Axon](https://github.com/AyoubSamy/Activit-Pratique-N-4---CQRS-et-Event-Sourcing-avec-AXON-et-Spring-Cloud)
