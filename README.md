# Examen Systèmes distribués agentiques

Preuve de concept bancaire : un client gère ses bénéficiaires et ses virements.
Les écritures et les lectures sont séparées (CQRS, Event Sourcing avec Axon).
L'interface React passe par la passerelle.

## Services

| Module | Rôle | Port |
| --- | --- | --- |
| `discovery-service` | Registre Eureka | 8761 |
| `config-service` | Configuration centralisée | 9999 |
| `beneficiaire-service` | Bénéficiaires, serveur MCP | 8081 |
| `virement-service` | Virements, serveur MCP | 8082 |
| `chat-bot-service` | Assistant, client MCP | 8083 |
| `gateway-service` | Passerelle vers les services métier | 8888 |
| `frontend` | Interface React | 5173 |

Axon Server (Docker) écoute le port 8124. Les vues de lecture sont dans H2.

## Prérequis

Java 21, Maven, Node.js et Docker.

## Démarrage

Lancer Axon Server, puis les services dans cet ordre, chacun dans son dossier :

```bash
docker run -d --name axon-server -p 8024:8024 -p 8124:8124 axoniq/axonserver
mvn spring-boot:run
```

1. `discovery-service`
2. `config-service`
3. `beneficiaire-service` et `virement-service`
4. `gateway-service`
5. `chat-bot-service`
6. `frontend` avec `npm install` puis `npm run dev`

La clé OpenAI du chatbot se fournit par la variable `OPENAI_API_KEY`.
Elle n'est pas versionnée.

## Parcours

- Eureka : http://localhost:8761
- Passerelle : http://localhost:8888/query/beneficiaires/all et http://localhost:8888/query/virements/all
- Interface : http://localhost:5173
- Chatbot : `POST http://localhost:8083/chat` avec `{ "question": "..." }`

La passerelle route `/query/beneficiaires` et `/commands/beneficiaires` vers le service bénéficiaires, et les chemins équivalents des virements vers le service virements.
En développement, Vite relaie ces chemins vers le port 8888.
