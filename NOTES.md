# Notes de conception

## 1. Où vit chaque règle ?

Les invariants d'une mission (nom et équipage non vides) sont vérifiés dans le constructeur du record `Mission`, comme ça on ne peut jamais créer une mission invalide.

R1 et R2 ne portent que sur une mission, mais il faut le catalogue pour les vérifier (capacité du vaisseau, personnages). Comme `Mission` ne garde que des ids et ne doit pas dépendre d'un repository, on les a mises dans le service (`MissionServiceImpl.verifierRegles`).

R3 a besoin de regarder toutes les missions, donc elle ne peut être que dans le service, qui parcourt les missions **non terminées** du stockage (voir R5). Pareil pour R6, qui compte les missions en cours.

Le service n'a pas d'annotation Spring (le bean est créé dans `config/MissionConfig`), ce qui permet de le tester avec un simple `new`.

## 2. Qui génère l'identifiant d'une mission ?

C'est le stockage (`MissionRepository.createMission`), qui renvoie la mission avec son id. C'est lui qui sait quels ids sont déjà utilisés : un compteur en mémoire pour l'instant, le fichier au jour 3, sûrement une séquence en base plus tard.

Si c'était l'appelant, deux appelants pourraient choisir le même id. Si c'était le service, il faudrait qu'il relise tout le stockage, et il dépendrait de la façon dont les données sont rangées.

## Bonus : stocker les noms ou seulement les identifiants ?

On ne stocke que les ids (planète, vaisseau, équipage). Le catalogue reste la seule source pour les noms, donc si un nom change (par exemple quand on passera sur SWAPI au jour 3), les missions n'ont pas besoin d'être mises à jour. Ça coûte une lecture de plus à l'affichage, mais ici ce n'est pas un problème.

## Liste des missions : tableau JSON nu ou objet ?

`GET /missions` renvoie un **tableau JSON nu** (`[ {...}, {...} ]`), comme les listes du catalogue. C'est le plus simple à lire et à consommer aujourd'hui.

La limite : un tableau ne peut rien porter d'autre que ses éléments. Pour ajouter un total ou une pagination, il faudrait passer à un objet du type `{ "missions": [...], "total": 12, "page": 0, "taille": 20 }`. Ça changerait la forme de la réponse et casserait tous les clients qui attendent un tableau (une nouvelle version de l'API serait nécessaire). L'autre solution serait de mettre ces infos dans les en-têtes (`X-Total-Count`, `Link`), ce qui ne casse rien mais se voit moins. Si on savait dès le départ qu'une pagination viendrait, un objet enveloppe aurait été le meilleur choix.

## 3. Pourquoi 409 pour un vaisseau déjà engagé, et 422 pour un équipage trop nombreux ?

On renvoie 409 quand la requête est correcte mais qu'elle entre en conflit avec l'état actuel. Un vaisseau déjà pris (R3) ou une mission déjà terminée (R5), ça dépend des autres missions : la même requête aurait marché avant et remarchera quand le vaisseau sera libre. Le client n'a pas à changer sa requête, il doit changer l'état (terminer l'autre mission par exemple).

Le 422 sert quand la requête est bien formée mais que son contenu ne respecte pas une règle métier, peu importe l'état du reste. Un équipage plus grand que la capacité du vaisseau (R2) sera toujours refusé, c'est donc la requête qu'il faut corriger.

À côté, on garde 400 pour une requête mal formée (JSON invalide, champ manquant) et 404 quand la ressource n'existe pas. Chaque code dit au client ce qu'il doit corriger.

## 4. Pourquoi une action « terminer » plutôt qu'une modification du statut par le client ?

Le statut suit un cycle de vie avec des transitions précises (PLANIFIÉE vers TERMINÉE, jamais l'inverse, cf. R5). Si le client pouvait modifier le statut directement avec un `PUT` ou un `PATCH`, il pourrait faire n'importe quelle transition et le serveur devrait deviner ce qu'il voulait faire.

Avec `POST /missions/{id}/terminer`, l'intention est claire. Le serveur vérifie que la transition est possible (409 si la mission est déjà terminée) et gère les conséquences au même endroit : le vaisseau redevient disponible pour R3 et la mission ne compte plus dans la limite de R6.

Tout reste donc dans le service. Le client n'a pas besoin de connaître les valeurs du statut, et on pourra ajouter d'autres actions plus tard (démarrer, annuler...) sans casser ce qui existe.

## R5 : ce qui a changé dans les règles et les tests d'hier

- `Mission` a une méthode `terminer()` qui refuse une mission déjà terminée (`MissionDejaTermineeException`, 409) et une méthode `estEnCours()`.
- R3 ne regarde plus que les missions non terminées : une mission terminée libère son vaisseau. L'ancienne méthode `getMissionByIdVaisseau` du repository a été supprimée, car elle renvoyait la première mission du vaisseau, même terminée.
- L'ancien `toggleMission` (`PATCH /missions/{id}/statut`) a été supprimé : il permettait de repasser une mission terminée en planifiée. Il est remplacé par l'action `POST /missions/{id}/terminer`.
- Tests d'hier : `ScenarioMissionTest` a été prolongé (terminer l'évacuation, réengager le Falcon pour Bespin, refus d'une seconde terminaison), et `ScenarioMissionSpringTest` a reçu `@DirtiesContext` (voir plus bas). Rien d'autre n'a été modifié. Les nouveaux tests R5 et R6 sont ajoutés dans `MissionServiceImplTest`.

## R6 : limiter le nombre de missions

La limite (`MissionServiceImpl.LIMITE_MISSIONS_EN_COURS = 4`) compte les missions non terminées. Au-delà, `TropDeMissionsPlanifieesException` donne un **409** : comme pour R3, la requête est correcte mais l'état actuel l'empêche, et elle passera dès qu'une mission sera terminée. L'appelant est prévenu de la limite de deux façons : dans le message (`detail`) et dans un champ dédié `limiteMissionsEnCours` du `ProblemDetail`, qu'un programme peut lire sans analyser le texte.

## Erreurs

`GestionnaireErreurs` (`@RestControllerAdvice`) traduit chaque exception métier en `ProblemDetail`, à un seul endroit : 404 pour `ElementIntrouvableException`, 409 pour R3, R5 et R6, 422 pour R2 et R4, 400 pour `IllegalArgumentException` (nom vide, équipage absent). Avec `spring.mvc.problemdetails.enabled`, les erreurs gérées par Spring (JSON illisible) ont le même format. Le client ne reçoit que le message, jamais la trace ni le nom de la classe. Chaque refus est écrit dans les logs en `WARN`.

Pour la création, le corps de requête est un `MissionRequeteDto` sans `id` : c'est le stockage qui génère l'identifiant. Avec Jackson 3 (Spring Boot 4), un `int` absent du JSON est refusé, donc réutiliser `MissionDto` aurait obligé le client à envoyer un `id` qu'il ne connaît pas.

## Tests Spring et contexte partagé

Les missions sont gardées en mémoire dans un bean, et tous les `@SpringBootTest` partagent le même contexte : un test qui crée des missions laisse le vaisseau engagé pour les suivants. Ça poserait aussi problème avec R6, puisqu'on atteint vite 4 missions.

On l'a réglé avec `@DirtiesContext` :
- `MissionControllerTest` (scénario MockMvc et cas d'erreur) : `AFTER_EACH_TEST_METHOD`. Chaque test repart d'un contexte neuf, donc les identifiants commencent à 1 et aucun test ne dépend de l'ordre.
- `ScenarioMissionSpringTest` : `@DirtiesContext` après la classe, pour ne pas laisser ses missions aux autres classes.
- Les tests du catalogue ne modifient rien, ils gardent le contexte en cache.

Recréer le contexte coûte un peu de temps (moins d'une seconde ici). Une autre solution serait de vider le repository dans un `@BeforeEach`, mais il faudrait ajouter une méthode juste pour les tests.


## Vaisseaux SWAPI qui ne rentrent pas dans notre modèle

Toute la conversion se fait dans `VaisseauMapper`, qui transforme un `VaisseauApiDto` (la réponse de SWAPI) en `Vaisseau`. C'est le seul endroit où on traite les bizarreries de SWAPI, le reste de l'application ne les voit jamais.

La capacité, c'est `crew` + `passengers`. SWAPI renvoie ces valeurs sous forme de texte, et pas toujours propres. Pour `"1,000"`, on enlève la virgule. Pour un intervalle comme `"30-165"`, on garde la borne haute, puisque c'est ce que le vaisseau peut porter au maximum.

Pour tout ce qu'on n'arrive pas à lire (`"unknown"`, `"n/a"`, un décimal, une valeur vide ou trop grande), on compte 0. Le vaisseau reste dans le catalogue, mais avec R2 seul un pilote peut monter dedans. On a préféré sous-estimer la capacité : si on l'inventait trop grande, on pourrait accepter un équipage que le vaisseau ne peut pas emmener. Si la somme des deux dépasse la taille d'un `int`, on la bloque au maximum, sinon on se retrouverait avec une capacité négative et le constructeur de `Vaisseau` planterait.

Un vaisseau sans nom, on l'enlève du catalogue : on ne peut pas le montrer à l'utilisateur, et il ferait planter le constructeur. Les ids sont calculés avant de le retirer, donc les autres vaisseaux gardent le même. Une page SWAPI sans `results` est simplement ignorée.

Comme ça, un vaisseau avec des données bizarres ne fait jamais tomber tout le catalogue. Ces cas sont testés dans `VaisseauMapperTest`.
