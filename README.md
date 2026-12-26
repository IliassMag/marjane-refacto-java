# Merjane : traitement des commandes

API REST qui traite une commande et met à jour le stock de chaque produit selon son type : `NORMAL`, `SEASONAL` ou `EXPIRABLE`.

## Stack

Java 17, Spring Boot 2.6.9, Spring Data JPA, H2 en mémoire, Liquibase, Lombok, Maven.

## Lancer l'application

Depuis le dossier `api` (sous Windows, remplacer `./mvnw` par `mvnw.cmd`) :

```bash
./mvnw spring-boot:run
```

Au démarrage, Liquibase crée les tables. Si aucune commande n'existe, 10 produits et 4 commandes de démonstration sont insérés.

## Utiliser l'API

```bash
curl -X POST http://localhost:8080/api/orders/1/processOrder
```

Réponse :

```json
{ "id": 1 }
```

Console H2 : `http://localhost:8080/api/h2-console` (URL JDBC `jdbc:h2:mem:testdb`, utilisateur `sa`, mot de passe `password`).

## Tests

Depuis le dossier `api` :

| Commande | Portée |
|---|---|
| `./mvnw test` | Tests unitaires |
| `./mvnw integration-test` | Tests d'intégration |
| `./mvnw verify` | Tous les tests |

## Structure

Sous `api/src/main/java/com/nimbleways/springboilerplate` :

```text
contollers/    OrderProcessingController
services/
  implementations/  OrderProcessingService, ProductService, NotificationService
  strategies/       ProductProcessingStrategy, AbstractProductProcessingStrategy,
                    NormalProductProcessingStrategy,
                    SeasonalProductProcessingStrategy,
                    ExpirableProductProcessingStrategy
repositories/  OrderRepository, ProductRepository
entities/      Order, Product
enums/         ProductType
dto/product/   ProcessOrderResponse
Application    point d'entrée et données de démonstration
```

## Fonctionnement

1. `OrderProcessingController` reçoit la requête.
2. `OrderProcessingService` charge la commande.
3. `ProductService` choisit, pour chaque produit, la stratégie correspondant à son type.
4. La stratégie met à jour le produit et appelle `NotificationService` si nécessaire.

## Ajouter un type de produit

1. Ajouter la valeur dans `ProductType`.
2. Créer un bean qui implémente `ProductProcessingStrategy` (ou étend `AbstractProductProcessingStrategy`, dans le même package).
3. Retourner le nouveau type dans `supports()` et ajouter les tests.

## Limites connues

- Le traitement d'une commande n'est pas transactionnel.
- Retraiter une commande décrémente à nouveau le stock.
- Les accès concurrents au stock ne sont pas protégés.
- `NotificationService` est vide : aucune notification n'est envoyée.
