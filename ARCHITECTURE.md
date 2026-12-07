# Architecture technique et diagramme de classes

## 1. Vue technique

La solution est organisée en microservices Spring Boot indépendants. Les opérations d'écriture suivent **CQRS + Event Sourcing** : une commande est validée par un agrégat Axon, qui émet un événement conservé dans Axon Server. Les projections relationnelles sont ensuite mises à jour par les handlers d'événements. Les lectures interrogent exclusivement ces projections.

```mermaid
flowchart LR
    Client[Client Web / mobile\nAngular ou React] -->|HTTPS / REST| Gateway[API Gateway\nSpring Cloud Gateway réactif]
    Gateway -->|découverte Eureka| BeneficiaryAPI[Microservice Bénéficiaires\ncommand-side + query-side]
    Gateway -->|découverte Eureka| TransferAPI[Microservice Virements\ncommand-side + query-side]
    Gateway -->|découverte Eureka| ChatAPI[Assistant conversationnel\nAPI du chatbot]
    Eureka[Discovery Service\nEureka Server] -. enregistrement .-> Gateway
    BeneficiaryAPI <-->|commandes, événements, requêtes Axon| Axon[Axon Server\nEvent Store + message routing]
    TransferAPI <-->|commandes, événements, requêtes Axon| Axon
    BeneficiaryAPI --> BeneficiaryDB[(PostgreSQL / H2\nprojections bénéficiaires)]
    TransferAPI --> TransferDB[(PostgreSQL / H2\nprojections virements)]
    ChatAPI -->|MCP en lecture seule| BeneficiaryAPI
    ChatAPI -->|MCP en lecture seule| TransferAPI
    Shared[common-api\ncontrats et enums partagés] -. dépendance Maven .-> BeneficiaryAPI
    Shared -. dépendance Maven .-> TransferAPI
    Shared -. dépendance Maven .-> ChatAPI
```

### Responsabilités et flux

| Composant | Responsabilité |
|---|---|
| Frontend Angular ou React | Authentification côté client et parcours de consultation, gestion des bénéficiaires et des virements. |
| API Gateway | Point d'entrée HTTP, routage vers les services découverts par Eureka. |
| Discovery Service | Enregistrement et découverte des instances Spring Boot. |
| `common-api` | Contrats Java partagés : commandes, événements, requêtes, DTO et enums. Aucun accès aux bases de données. |
| Bénéficiaires | Écriture événementielle des bénéficiaires et projection de lecture dédiée. |
| Virements | Écriture événementielle des virements et projection de lecture dédiée. |
| Axon Server | Routage des commandes/requêtes Axon et stockage des événements des agrégats. |
| PostgreSQL ou H2 | Stockage des projections de lecture, dans une base ou un schéma propre à chaque service métier. |
| Assistant conversationnel | Expose le chatbot et des outils MCP qui appellent les API de lecture des services métier. Il ne modifie pas les agrégats. |

**Création d'un bénéficiaire :** le frontend envoie une commande via la Gateway ; le command-side valide et persiste `BeneficiaryCreated` dans Axon Server ; le query-side consomme l'événement et met à jour la projection. Les consultations REST lisent cette projection.

**Création et évolution d'un virement :** la commande `CreateTransferCommand` déclenche `TransferCreated` avec l'état initial `PENDING`. Les commandes d'exécution, de rejet ou d'annulation produisent respectivement `TransferExecuted`, `TransferRejected` ou `TransferCanceled`. Les événements mettent à jour la projection de lecture. La règle de transition d'état est portée par l'agrégat et non par le contrôleur ni par la base de projection.

Les écritures et les lectures sont séparées : aucun endpoint de lecture ne reconstruit un agrégat, et aucune projection n'est la source de vérité des commandes. La cohérence entre événement et projection est asynchrone ; l'interface doit tolérer un court délai de propagation.

### Structure Maven cible

Les dossiers ci-dessous sont une cible d'organisation ; les modules seront ajoutés progressivement.

```text
banking-cqrs-poc/
├── pom.xml                         # parent Maven et versions communes
├── common-api/                     # contrats partagés
├── beneficiary-service/
│   ├── command-side/               # agrégat, handlers et gateway de commandes
│   └── query-side/                 # entités, repositories, handlers et gateway de lecture
├── transfer-service/
│   ├── command-side/
│   └── query-side/
├── api-gateway/
├── discovery-service/
├── chatbot-service/                # outils MCP en lecture seule
└── docker-compose.yml              # infrastructure locale et services
```

Chaque application Spring Boot est déployable indépendamment. Les modules `command-side` et `query-side` d'un même service métier partagent leurs contrats via `common-api`, mais gardent leurs responsabilités et leurs modèles séparés. Les projections des deux domaines n'utilisent pas le même schéma.

## 2. Diagramme de classes global

Ce diagramme décrit les principaux contrats et composants métier. Les commandes sont des demandes ; les événements sont les faits persistés par Axon Server ; les DTO de projection servent uniquement aux lectures.

```mermaid
classDiagram
    direction LR

    class PersonType {
      <<enumeration>>
      PHYSICAL
      LEGAL
    }
    class TransferType {
      <<enumeration>>
      NORMAL
      INSTANT
    }
    class TransferStatus {
      <<enumeration>>
      PENDING
      EXECUTED
      REJECTED
      CANCELED
    }

    class CreateBeneficiaryCommand {
      +UUID beneficiaryId
      +String firstName
      +String lastName
      +String rib
      +PersonType personType
    }
    class UpdateBeneficiaryCommand {
      +UUID beneficiaryId
      +String firstName
      +String lastName
      +String rib
      +PersonType personType
    }
    class DeleteBeneficiaryCommand {
      +UUID beneficiaryId
    }
    class BeneficiaryCreatedEvent {
      +UUID beneficiaryId
      +String firstName
      +String lastName
      +String rib
      +PersonType personType
    }
    class BeneficiaryUpdatedEvent {
      +UUID beneficiaryId
      +String firstName
      +String lastName
      +String rib
      +PersonType personType
    }
    class BeneficiaryDeletedEvent {
      +UUID beneficiaryId
    }
    class BeneficiaryAggregate {
      +UUID id
      +create(command)
      +update(command)
      +delete(command)
      +apply(event)
    }
    class BeneficiaryProjection {
      +UUID id
      +String firstName
      +String lastName
      +String rib
      +PersonType personType
    }
    class BeneficiaryRepository {
      <<interface>>
      +save(projection)
      +findById(id)
      +findAll()
      +deleteById(id)
    }
    class BeneficiaryEventHandler {
      +on(BeneficiaryCreatedEvent)
      +on(BeneficiaryUpdatedEvent)
      +on(BeneficiaryDeletedEvent)
    }
    class BeneficiaryQuery {
      +UUID beneficiaryId
    }

    class CreateTransferCommand {
      +UUID transferId
      +UUID beneficiaryId
      +String debitAccountRib
      +BigDecimal amount
      +String description
      +LocalDateTime date
      +TransferType type
    }
    class ExecuteTransferCommand {
      +UUID transferId
    }
    class RejectTransferCommand {
      +UUID transferId
      +String reason
    }
    class CancelTransferCommand {
      +UUID transferId
    }
    class TransferCreatedEvent {
      +UUID transferId
      +UUID beneficiaryId
      +String debitAccountRib
      +BigDecimal amount
      +String description
      +LocalDateTime date
      +TransferType type
      +TransferStatus status
    }
    class TransferExecutedEvent {
      +UUID transferId
      +LocalDateTime executedAt
    }
    class TransferRejectedEvent {
      +UUID transferId
      +String reason
      +LocalDateTime rejectedAt
    }
    class TransferCanceledEvent {
      +UUID transferId
      +LocalDateTime canceledAt
    }
    class TransferAggregate {
      +UUID id
      +TransferStatus status
      +create(command)
      +execute(command)
      +reject(command)
      +cancel(command)
      +apply(event)
    }
    class TransferProjection {
      +UUID id
      +UUID beneficiaryId
      +String debitAccountRib
      +BigDecimal amount
      +String description
      +LocalDateTime date
      +TransferType type
      +TransferStatus status
    }
    class TransferRepository {
      <<interface>>
      +save(projection)
      +findById(id)
      +findAll()
      +findByBeneficiaryId(id)
    }
    class TransferEventHandler {
      +on(TransferCreatedEvent)
      +on(TransferExecutedEvent)
      +on(TransferRejectedEvent)
      +on(TransferCanceledEvent)
    }
    class TransferQuery {
      +UUID transferId
      +UUID beneficiaryId
      +TransferStatus status
    }

    class CommandGateway {
      <<Axon>>
      +send(command)
    }
    class QueryGateway {
      <<Axon>>
      +query(query, responseType)
    }
    class MCPReadTools {
      +getBeneficiary(id)
      +listBeneficiaries()
      +getTransfer(id)
      +listTransfers(filters)
    }

    CreateBeneficiaryCommand --> BeneficiaryAggregate : CommandGateway
    UpdateBeneficiaryCommand --> BeneficiaryAggregate : CommandGateway
    DeleteBeneficiaryCommand --> BeneficiaryAggregate : CommandGateway
    BeneficiaryAggregate ..> BeneficiaryCreatedEvent : emits
    BeneficiaryAggregate ..> BeneficiaryUpdatedEvent : emits
    BeneficiaryAggregate ..> BeneficiaryDeletedEvent : emits
    BeneficiaryEventHandler --> BeneficiaryRepository : updates
    BeneficiaryEventHandler --> BeneficiaryProjection : builds
    BeneficiaryRepository o-- BeneficiaryProjection
    BeneficiaryQuery --> BeneficiaryRepository : QueryGateway
    BeneficiaryProjection --> PersonType

    CreateTransferCommand --> TransferAggregate : CommandGateway
    ExecuteTransferCommand --> TransferAggregate : CommandGateway
    RejectTransferCommand --> TransferAggregate : CommandGateway
    CancelTransferCommand --> TransferAggregate : CommandGateway
    TransferAggregate ..> TransferCreatedEvent : emits
    TransferAggregate ..> TransferExecutedEvent : emits
    TransferAggregate ..> TransferRejectedEvent : emits
    TransferAggregate ..> TransferCanceledEvent : emits
    TransferEventHandler --> TransferRepository : updates
    TransferEventHandler --> TransferProjection : builds
    TransferRepository o-- TransferProjection
    TransferQuery --> TransferRepository : QueryGateway
    TransferProjection --> TransferType
    TransferProjection --> TransferStatus

    MCPReadTools --> BeneficiaryQuery : MCP / QueryGateway
    MCPReadTools --> TransferQuery : MCP / QueryGateway
```

### Règles métier visibles dans le modèle

- Un bénéficiaire possède un RIB et un type de personne (`PHYSICAL` ou `LEGAL`).
- Un virement référence un bénéficiaire par son identifiant et contient le RIB du compte débité, un montant strictement positif, une description, une date et un type (`NORMAL` ou `INSTANT`).
- Un virement est créé à l'état `PENDING`. L'agrégat n'autorise que des transitions prévues depuis cet état ; une opération terminale ne peut pas être exécutée une seconde fois.
- La commande d'exécution, de rejet ou d'annulation constitue un événement distinct. Les refus de commande ne sont pas enregistrés comme états réussis de l'agrégat.
- Les outils MCP exposent des consultations et n'envoient aucune commande métier.

Les noms de classes peuvent être ajustés lors de la création des services ; ce diagramme fixe le découpage et les responsabilités de la POC.
