# Merjane - traitement des commandes

Cette API Spring Boot traite les commandes et met à jour la disponibilité des
produits. Le refactoring sépare le traitement HTTP, l'orchestration d'une
commande et les règles propres à chaque type de produit.

## Flux de traitement

L'endpoint de traitement est `POST /api/orders/{orderId}/processOrder`.

1. Le contrôleur reçoit l'identifiant de la commande et délègue au service.
2. `OrderProcessingService` charge la commande via `OrderRepository`. Si elle
   n'existe pas, le traitement échoue avec `EntityNotFoundException`.
3. Chaque produit de la commande est transmis à `ProductService`.
4. `ProductService` convertit la valeur persistée du type en `ProductType`, puis
   sélectionne la stratégie qui prend en charge ce type.
5. La stratégie met à jour le produit si nécessaire et déclenche la notification
   correspondante.
6. Le service retourne un `ProcessOrderResponse` contenant l'identifiant de la
   commande.

Le champ `Product.type` reste une chaîne dans le modèle de persistance. La
conversion est faite à la frontière du traitement avec `ProductType.from`.
Cela évite de modifier le schéma ou les migrations de la base de données. Les
valeurs acceptées sont `NORMAL`, `SEASONAL` et `EXPIRABLE` ; elles sont sensibles
à la casse.

## Organisation du code

- **Contrôleur de commande** : adapte la requête HTTP et délègue le travail ; il
  ne contient pas les règles de stock.
- **`OrderProcessingService`** : charge la commande, traite ses produits et
  construit la réponse.
- **`ProductService`** : convertit le type et délègue le traitement à la
  stratégie correspondante.
- **`ProductProcessingStrategy`** : contrat partagé par les traitements
  spécifiques à chaque type.
- **Stratégies `Normal`, `Seasonal` et `Expirable`** : portent chacune les
  décisions métier de leur type.
- **`AbstractProductProcessingStrategy`** : partage les opérations communes de
  sauvegarde, de décrément du stock et d'envoi des notifications.

Le pattern **Strategy** évite de concentrer les branches métier dans le
contrôleur. Pour ajouter un type, il faut ajouter sa valeur à `ProductType` puis
créer un bean Spring qui implémente `ProductProcessingStrategy` et retourne ce
type dans `supports()`. `ProductService` reçoit les stratégies disponibles sans
avoir à connaître leurs classes concrètes.
