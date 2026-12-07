# Banking CQRS Event Sourcing POC

Socle Maven du projet académique de gestion des bénéficiaires et des virements bancaires.

## État actuel

Le parent Maven, le module partagé `common-api`, ainsi que les services bénéficiaires et virements sont en place. Chaque domaine sépare ses commandes et sa projection de lecture en deux applications indépendantes.

## Architecture cible

- `common-api` : contrats partagés (commandes, événements, requêtes, DTO et enums).
- Bénéficiaires : `command-side` (agrégat Axon, commandes REST, contrôle du RIB simulant un service REST) et `query-side` (handlers d'événements, projection JPA/H2 et lectures).
- Virements : `command-side` (agrégat Axon, création et transitions d'état, vérification du solde simulée) et `query-side` (projection JPA/H2 et lectures).
- Virements : modules `command-side` et `query-side`.
- Services techniques : API Gateway réactive, Discovery Service et chatbot MCP.
- Discovery Service : serveur Eureka autonome sur le port `8761`.
- Gateway Service : passerelle Spring Cloud Gateway réactive sur le port `8080`, avec routes explicites et résolution `lb://` via Eureka.
- Config Service : serveur Spring Cloud Config sur le port `8888`, avec fichiers centralisés en mode `native` sous `config-service/src/main/resources/config-repo`.
- Axon Server : bus événementiel et Event Store ; PostgreSQL ou H2 pour les projections.
- Frontend : interface Angular simple pour les bénéficiaires, les virements et le chatbot, servie par Nginx et raccordée à la Gateway.

Chaque microservice métier conservera ses propres modèles de commande et de lecture. Les projections seront mises à jour à partir des événements, conformément à CQRS et Event Sourcing.

## Prérequis

- JDK 21
- Maven 3.9+

## Vérification du parent

```bash
mvn validate
```

Les versions Spring Boot et Spring Cloud sont définies dans le parent afin de garder une combinaison cohérente pour les futurs modules.

## Services techniques (étape 1/3) : Discovery Service

Le serveur Eureka est activé par `@EnableEurekaServer`. Pour le démarrer :

```powershell
mvn -pl discovery-service spring-boot:run
```

Console Eureka : <http://localhost:8761>. Les applications métier et le chatbot s'enregistrent comme clients Eureka.

## Services techniques (étape 2/3) : Gateway Service

Les services métier et le chatbot s'enregistrent auprès d'Eureka. Démarre la Gateway après Eureka et les services à router :

```powershell
mvn -pl gateway-service spring-boot:run
```

La Gateway écoute sur le port `8080`. Elle route les requêtes `GET` vers les query-sides, les commandes `POST`, `PUT`, `PATCH` et `DELETE` vers les command-sides, et `/api/chat` vers le chatbot.

## Services techniques (étape 3/3) : Config Service

Le serveur Config charge les fichiers YAML embarqués dans `config-repo`. Démarre-le après Eureka et avant les applications clientes :

```powershell
mvn -pl config-service spring-boot:run
```

Vérifie une configuration avec `http://localhost:8888/gateway-service/default`. La Gateway, le chatbot et les services métier importent leur configuration depuis Config Server de façon optionnelle ; leurs fichiers locaux restent disponibles comme valeurs de repli.

## Tests du service bénéficiaires

```bash
mvn -pl beneficiary-service/command-side,beneficiary-service/query-side -am test
```

Les tests couvrent les événements de création/modification/suppression, les validations métier, la simulation du contrôle du RIB et la projection H2.

## Chatbot MCP

Le `chat-bot-service` utilise Spring AI avec Ollama local et se connecte aux serveurs MCP en lecture seule exposés par les query-sides bénéficiaires (`8082`) et virements (`8084`). Son endpoint est `POST http://localhost:8085/api/chat` avec `{"message":"Liste mes bénéficiaires"}`. Aucune clé API OpenAI n'est requise.

Pour une exécution sans Docker, vérifie qu'Ollama tourne sur ta machine, puis télécharge le modèle :

```powershell
ollama pull qwen:0.5b
mvn -pl chat-bot-service spring-boot:run
```

L'application utilise par défaut Ollama à `http://localhost:11434`. Tu peux remplacer le modèle avec la variable `OLLAMA_MODEL`.

## Pipeline DevOps et déploiement Docker

Le `Dockerfile` racine construit un module Spring Boot par build argument. `docker-compose.yml` orchestre Axon Server, Eureka, Config Server, les services métier, le chatbot, la Gateway et le frontend Angular. Les projections utilisent H2 en mémoire pour cette POC ; Axon Server conserve les événements dans les volumes Docker.

Télécharge le modèle avec l'Ollama installé sur ta machine, puis démarre l'application complète :

```powershell
Copy-Item .env.example .env
ollama pull qwen:0.5b
docker compose config --quiet
docker compose up --build -d
docker compose ps
docker compose logs -f gateway-service
```

Le modèle par défaut est `qwen:0.5b`; tu peux le modifier avec `OLLAMA_MODEL` dans `.env`. Le chatbot conteneurisé joint Ollama sur Windows via `http://host.docker.internal:11434`. Ouvre l'interface Angular sur <http://localhost:4200> ; elle appelle la Gateway par le proxy Nginx. La console Eureka est sur <http://localhost:8761>, le Config Server sur <http://localhost:8888>, Axon Server sur <http://localhost:8024>, et l'API Gateway sur <http://localhost:8080>.

Le workflow `.github/workflows/ci-cd.yml` lance `mvn clean verify` et compile le frontend Angular pour les push et pull requests. Lorsqu'un tag de version `v*.*.*` est poussé après réussite des vérifications, il construit et publie les images des services backend et du frontend dans GitHub Container Registry (GHCR).

```powershell
git tag v1.0.0
git push origin v1.0.0
```

Les images publiées constituent les artefacts de déploiement ; sur le serveur cible, Ollama doit être installé et écouter sur le port `11434`. Configure `OLLAMA_MODEL` dans `.env`, définis `IMAGE_PREFIX` et `IMAGE_TAG`, télécharge le modèle avec `ollama pull qwen:0.5b`, puis déploie avec `docker compose pull` et `docker compose up -d --no-build`. L'adresse du serveur n'étant pas fournie, le workflow ne se connecte pas à un hôte de production.
