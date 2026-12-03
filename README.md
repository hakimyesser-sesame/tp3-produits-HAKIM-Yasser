# TP3 — Persistance et validation : catalogue de produits

**Nom :** Yasser Hakim  
**Groupe :** INGTA3-SE-A

## Description

Cette application Spring Boot gère un catalogue de produits enregistré dans une base de données H2 en mémoire grâce à Spring Data JPA.
Les données reçues par l'API REST sont validées (Bean Validation) et, en cas d'erreur, l'application renvoie un code 400 avec un message clair pour chaque champ invalide.
La base est recréée à chaque démarrage et remplie avec 3 produits de départ.

## Lancement

```bash
./mvnw spring-boot:run
```

L'API est alors disponible sur `http://localhost:8080/api/produits`.
La documentation Swagger est accessible sur `http://localhost:8080/swagger-ui.html`.
La console H2 est accessible sur `http://localhost:8080/h2-console` (URL JDBC : `jdbc:h2:mem:produitsdb`, utilisateur `sa`, mot de passe vide).

## Classes

| Élément | Rôle |
|---|---|
| `application.properties` | Base H2 en mémoire `produitsdb`, console H2 activée, `ddl-auto=update`, affichage des requêtes SQL |
| `Produit` (`@Entity`) | L'entité : `id` (généré par la base), `nom`, `prix`, `stock` + règles de validation |
| `ProduitRepository` | Interface qui hérite de `JpaRepository` + `findByNomContaining` |
| `ProduitController` (`@RestController`) | Les 5 routes de `/api/produits`, reçoit le repository par son constructeur |
| `GestionErreurs` (`@RestControllerAdvice`) | Renvoie 400 avec un JSON `{champ: message}` quand une validation échoue |
| `InitDonnees` (`@Component`) | `CommandLineRunner` qui enregistre Stylo, Cahier et Sac au démarrage |

## Routes

| Opération | Verbe et URL | Corps de la requête | Réponse en cas de succès | Cas d'erreur |
|---|---|---|---|---|
| Lister ou rechercher | `GET /api/produits` ou `GET /api/produits?nom=Sty` | aucun | 200 + la liste (filtrée si `nom` est présent) | — |
| Lire un produit | `GET /api/produits/{id}` | aucun | 200 + le produit | 404 si l'identifiant n'existe pas |
| Créer | `POST /api/produits` | JSON du produit | 201 + le produit créé (id attribué par la base) | 400 si une règle de validation n'est pas respectée |
| Modifier | `PUT /api/produits/{id}` | JSON du produit | 200 + le produit modifié | 404 si l'identifiant n'existe pas ; 400 si données invalides |
| Supprimer | `DELETE /api/produits/{id}` | aucun | 204 sans contenu | 404 si l'identifiant n'existe pas |

Format d'un produit : `{ "id": 1, "nom": "Stylo", "prix": 1.5, "stock": 100 }`

## Règles de validation

| Champ | Annotation | Message d'erreur |
|---|---|---|
| `nom` | `@NotBlank` | Le nom est obligatoire |
| `prix` | `@Positive` | Le prix doit etre positif |
| `stock` | `@PositiveOrZero` | Le stock ne doit pas etre negatif |

La validation se déclenche grâce à `@Valid` placé devant le paramètre `@RequestBody` des méthodes POST et PUT.
Exemple de réponse 400 : `{"nom":"Le nom est obligatoire","prix":"Le prix doit etre positif"}`

## Tests (Swagger)

**Test 1 — `GET /api/produits` → 200 + les 3 produits de départ**  
![Test 1](captures/test1.png)

**Test 2 — `GET /api/produits?nom=Sty` → 200 + 1 produit (Stylo)**  
![Test 2](captures/test2.png)

**Test 3 — `GET /api/produits/1` → 200 + le produit 1**  
![Test 3](captures/test3.png)

**Test 4 — `GET /api/produits/99` → 404**  
![Test 4](captures/test4.png)

**Test 5 — `POST /api/produits` `{"nom":"Gomme","prix":0.8,"stock":200}` → 201 + produit avec id = 4**  
![Test 5](captures/test5.png)

**Test 6 — `POST /api/produits` `{"nom":"","prix":-5,"stock":10}` → 400 + messages d'erreur pour nom et prix**  
![Test 6](captures/test6.png)

**Test 7 — `PUT /api/produits/4` `{"nom":"Gomme blanche","prix":1.0,"stock":150}` → 200 + produit modifié**  
![Test 7](captures/test7.png)

**Test 8 — `DELETE /api/produits/4` → 204 (corps vide)**  
![Test 8](captures/test8.png)

**Console H2 — `SELECT * FROM PRODUIT` après les 8 tests**  
![Console H2](captures/h2-console.png)

## Pourquoi on n'écrit pas le code des méthodes du repository

- `ProduitRepository` est une interface qui hérite de `JpaRepository` : les méthodes `findAll`, `findById`, `save`, `existsById` et `deleteById` sont déjà fournies.
- Au démarrage, Spring Data JPA crée automatiquement une classe qui implémente cette interface et l'enregistre comme bean.
- Pour `findByNomContaining`, Spring lit le nom de la méthode et en déduit la requête (`WHERE nom LIKE '%...%'`).
- C'est Hibernate qui traduit ces appels en requêtes SQL vers la base H2 (on les voit dans la console grâce à `show-sql`).
- On évite ainsi d'écrire du code répétitif et on se concentre sur le contrôleur et les règles métier.
