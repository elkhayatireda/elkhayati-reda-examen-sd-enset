# Banking CQRS Event Sourcing POC

Socle Maven du projet académique de gestion des bénéficiaires et des virements bancaires.

## État actuel

Le parent Maven, le module partagé `common-api` et le service bénéficiaires sont en place. Le service bénéficiaires sépare les commandes et la projection de lecture en deux applications indépendantes.

## Architecture cible

- `common-api` : contrats partagés (commandes, événements, requêtes, DTO et enums).
- Bénéficiaires : `command-side` (agrégat Axon, commandes REST, contrôle du RIB simulant un service REST) et `query-side` (handlers d'événements, projection JPA/H2 et lectures).
- Virements : modules `command-side` et `query-side`.
- Services techniques : API Gateway réactive, Discovery Service et chatbot MCP.
- Axon Server : bus événementiel et Event Store ; PostgreSQL ou H2 pour les projections.
- Frontend : Angular ou React, selon le choix demandé dans la suite de l'examen.

Chaque microservice métier conservera ses propres modèles de commande et de lecture. Les projections seront mises à jour à partir des événements, conformément à CQRS et Event Sourcing.

## Prérequis

- JDK 21
- Maven 3.9+

## Vérification du parent

```bash
mvn validate
```

Les versions Spring Boot et Spring Cloud sont définies dans le parent afin de garder une combinaison cohérente pour les futurs modules.

## Tests du service bénéficiaires

```bash
mvn -pl beneficiary-service/command-side,beneficiary-service/query-side -am test
```

Les tests couvrent les événements de création/modification/suppression, les validations métier, la simulation du contrôle du RIB et la projection H2.
