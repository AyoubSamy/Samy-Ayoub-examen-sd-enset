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

## Question 4 — Service de gestion des virements

Le `CommandGateway` transmet les commandes à l’agrégat. La création et les changements d’état produisent des événements stockés dans Axon Server. La projection H2 applique les événements dans l’ordre et expose les virements via le `QueryGateway`.

```mermaid
flowchart LR
    POST["POST création / PATCH état"] --> CG[CommandGateway]
    CG --> A[VirementAggregate]
    A --> S[(Axon Server)]
    S --> P[VirementEventHandler]
    P --> H[(H2)]
    GET["GET liste / détail"] --> Q[QueryGateway]
    Q --> RH[VirementQueryHandler]
    RH --> H
```

### Règles du POC

- Le montant doit être strictement supérieur à **100 DH**. Une méthode privée simule le solde de chaque compte source à **1 000 DH**. Un montant égal au solde est accepté.
- La date est renseignée à la création et l’état initial est `PENDING`.
- Les seules transitions autorisées sont `PENDING → EXECUTED`, `PENDING → REJECTED` et `PENDING → CANCELED`. Les trois états d’arrivée sont terminaux. Une transition interdite renvoie `409 Conflict`.

### Lancer le service

Réutiliser l’instance locale d’Axon Server utilisée à la question 3. Depuis la racine du dépôt, lancer le module.

```powershell
cd virement-service
mvn spring-boot:run
```

### Scénarios à capturer dans Swagger UI

Ouvrir [Swagger UI](http://localhost:8082/swagger-ui/index.html). Déplier chaque opération et cliquer sur **Try it out**, puis sur **Execute**. Enregistrer les images dans `output/docs/screenshots/`. Chaque capture doit montrer la méthode, l’URL et la section **Server response**.

1. **Création** — Exécuter `POST /commands/virements/add` avec le JSON ci-dessous. Remplacer `ID_BENEFICIAIRE` par l’identifiant créé à la question 3. Capturer le `201` et noter l’identifiant du **virement** retourné.

   ```json
   {
     "beneficiaireId": "ID_BENEFICIAIRE",
     "ribCompteDebite": "001234567890123456789012",
     "montant": 250.50,
     "description": "Virement de test",
     "type": "NORMAL"
   }
   ```

   > Emplacement de `q4-01-creation.png`. Insérer `![Création du virement](docs/screenshots/q4-01-creation.png)`.

2. **Seuil** — Renvoyer le même `POST` avec `"montant": 100`. Capturer le `400` et le message sur le seuil.

   > Emplacement de `q4-02-seuil.png`. Insérer `![Refus du montant égal à 100 DH](docs/screenshots/q4-02-seuil.png)`.

3. **Solde** — Renvoyer le `POST` avec `"montant": 1000.01`. Capturer le `400` et le message de solde insuffisant.

   > Emplacement de `q4-03-solde.png`. Insérer `![Refus pour solde insuffisant](docs/screenshots/q4-03-solde.png)`.

4. **Transition autorisée** — Exécuter `PATCH /commands/virements/{id}/etat` avec l’identifiant du virement et `{"etat":"EXECUTED"}`. Vérifier le `204` puis exécuter `GET /query/virements/{id}`. Si la projection affiche encore `PENDING`, renvoyer le `GET` après une seconde. Capturer le `200` où apparaît `EXECUTED`.

   > Emplacement de `q4-04-projection-executee.png`. Insérer `![Virement exécuté dans la projection](docs/screenshots/q4-04-projection-executee.png)`.

5. **Transition interdite** — Exécuter le même `PATCH` avec `{"etat":"CANCELED"}`. Capturer le `409` et le refus de passer de `EXECUTED` à `CANCELED`.

   > Emplacement de `q4-05-transition-interdite.png`. Insérer `![Refus du changement depuis un état terminal](docs/screenshots/q4-05-transition-interdite.png)`.

6. **Historique** — Exécuter `GET /commands/virements/events/{id}` avec le même identifiant. Capturer le `200` et les deux événements `VirementCreeEvent` et `EtatVirementChangeEvent`.

   > Emplacement de `q4-06-evenements.png`. Insérer `![Historique des événements Axon](docs/screenshots/q4-06-evenements.png)`.

### Résultats vérifiés

| Vérification | Résultat |
| --- | --- |
| Test Maven de démarrage sur H2 en mémoire | 1 test réussi |
| Création entre les bornes et au solde exact de 1 000 DH | HTTP 201, état initial `PENDING` |
| Montant inférieur ou égal à 100 DH, manquant ou supérieur à 1 000 DH | HTTP 400 |
| Passage de `PENDING` à chacun des trois états terminaux | HTTP 204 et état projeté dans H2 |
| Retour à `PENDING`, répétition ou changement d’un état terminal | HTTP 409, aucun événement en plus |
| Lecture ou mise à jour d’un identifiant inconnu | HTTP 404 |
| Rejeu depuis Axon Server dans une base H2 neuve | Les trois virements sont reconstruits avec leurs états finaux |
