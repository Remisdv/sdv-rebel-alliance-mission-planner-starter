# Rebel Alliance Mission Planner · Starter

Point de départ du TP du module M1. L'énoncé est fourni à part (TP jour 1, 2 et 3).

## Technologies

- Java 25
- Spring Boot 4.2
- Maven (wrapper fourni)

## Lancer

Depuis IntelliJ IDEA (classe `RebelAllianceMissionPlannerApplication`), ou en ligne de commande :

```bash
mvnw.cmd spring-boot:run
mvnw.cmd clean test
```

## Ce que le starter fournit

Le **catalogue écrit en dur** du jour 1, réparti selon les couches vues en cours :

| Type (`model`) | Contrat (`repository`) | Implémentation en dur (`repository`) |
|---|---|---|
| `Vaisseau` (id, nom, capacité de passagers) | `VaisseauRepository` | `VaisseauRepositoryInMemory` |
| `Planete` (id, nom) | `PlaneteRepository` | `PlaneteRepositoryInMemory` |
| `Personnage` (id, nom) | `PersonnageRepository` | `PersonnageRepositoryInMemory` |

Les identifiants sont ceux de [SWAPI](https://swapi.dev). Les implémentations sont des beans Spring (`@Repository`) : il suffit de demander le contrat dans un constructeur.

> Les noms des classes, des attributs, des méthodes et des packages **ne sont pas imposés** : renommez, déplacez, complétez librement.

Tout le reste (missions, règles métier, API, persistance, client SWAPI) est à écrire.

## API REST

L'application écoute sur `http://localhost:8080`. Les erreurs sont renvoyées au format standard `ProblemDetail` (`application/problem+json`) avec un message lisible dans `detail`.

### Routes

| Verbe | URL | Rôle | Succès | Erreurs |
|---|---|---|---|---|
| `GET` | `/vaisseaux` | Liste des vaisseaux | 200 | |
| `GET` | `/vaisseaux/{id}` | Détail d'un vaisseau (avec ses pilotes) | 200 | 404 |
| `GET` | `/planetes` | Liste des planètes | 200 | |
| `GET` | `/planetes/{id}` | Détail d'une planète | 200 | 404 |
| `GET` | `/personnages` | Liste des personnages | 200 | |
| `GET` | `/personnages/{id}` | Détail d'un personnage | 200 | 404 |
| `GET` | `/missions` | Liste des missions (avec les noms) | 200 | |
| `GET` | `/missions/{id}` | Détail d'une mission : planète, vaisseau et équipage avec leurs noms | 200 | 404 |
| `POST` | `/missions` | Créer une mission (statut `PLANIFIEE`) | 201 + `Location` | 400, 404, 409, 422 |
| `PUT` | `/missions/{id}` | Remplacer une mission | 200 | 400, 404, 409, 422 |
| `DELETE` | `/missions/{id}` | Supprimer une mission | 204 | 404 |
| `POST` | `/missions/{id}/terminer` | Terminer une mission (R5), libère son vaisseau | 200 | 404, 409 |

Corps attendu pour `POST /missions` et `PUT /missions/{id}` :

```json
{ "nom": "Évacuation de Yavin", "idPlanete": 3, "idVaisseau": 10, "equipage": [14, 13, 5] }
```

Réponse d'une mission :

```json
{
  "id": 1,
  "nom": "Évacuation de Yavin",
  "statut": "PLANIFIEE",
  "planete": { "id": 3, "nom": "Yavin IV" },
  "vaisseau": { "id": 10, "nom": "Millennium Falcon", "capacitePassagers": 6, "pilotes": [13, 14, 25, 31] },
  "equipage": [ { "id": 14, "nom": "Han Solo" }, { "id": 13, "nom": "Chewbacca" }, { "id": 5, "nom": "Leia Organa" } ]
}
```

### Codes d'erreur

| Situation | Code |
|---|---|
| Corps illisible, nom vide, équipage absent | 400 |
| Mission, vaisseau, planète ou personnage introuvable | 404 |
| Vaisseau déjà engagé (R3), mission déjà terminée (R5), plus de 4 missions en cours (R6) | 409 |
| Équipage trop nombreux (R2), aucun pilote du vaisseau dans l'équipage (R4) | 422 |

Pour R6, la réponse indique aussi la limite dans le champ `limiteMissionsEnCours` :

```json
{ "title": "Trop de missions en cours", "status": 409, "limiteMissionsEnCours": 4,
  "detail": "On ne peut pas avoir plus de 4 missions en cours en même temps : terminez-en une avant d'en créer une nouvelle" }
```

### Scénario avec curl

Les mêmes requêtes sont dans [missions.http](missions.http) (client HTTP d'IntelliJ ou extension REST Client de VS Code).

```bash
# Consulter le catalogue
curl -i localhost:8080/vaisseaux
curl -i localhost:8080/planetes
curl -i localhost:8080/personnages

# Créer une mission : 201 + Location: http://localhost:8080/missions/1
curl -i -X POST localhost:8080/missions -H "Content-Type: application/json" \
     -d '{"nom":"Évacuation de Yavin","idPlanete":3,"idVaisseau":10,"equipage":[14,13,5]}'

# La consulter, avec les noms
curl -i localhost:8080/missions/1

# Le Falcon est déjà engagé : 409
curl -i -X POST localhost:8080/missions -H "Content-Type: application/json" \
     -d '{"nom":"Bespin","idPlanete":1,"idVaisseau":10,"equipage":[25]}'

# Terminer la mission : 200, puis 409 si on recommence
curl -i -X POST localhost:8080/missions/1/terminer

# Le Falcon est libéré : il peut être réengagé, 201
curl -i -X POST localhost:8080/missions -H "Content-Type: application/json" \
     -d '{"nom":"Bespin","idPlanete":1,"idVaisseau":10,"equipage":[25]}'

# Équipage trop nombreux pour un X-wing : 422
curl -i -X POST localhost:8080/missions -H "Content-Type: application/json" \
     -d '{"nom":"Patrouille","idPlanete":1,"idVaisseau":12,"equipage":[18,9]}'

# Mission inconnue : 404
curl -i localhost:8080/missions/42

# Lister les missions
curl -i localhost:8080/missions
```

Documentation OpenAPI générée : `http://localhost:8080/swagger-ui.html`.
