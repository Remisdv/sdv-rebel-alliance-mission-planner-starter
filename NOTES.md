# Notes de conception

## 1. Où vit chaque règle ?

Les invariants d'une mission (nom et équipage non vides) sont vérifiés dans le constructeur du record `Mission`, comme ça on ne peut jamais créer une mission invalide.

R1 et R2 ne portent que sur une mission, mais il faut le catalogue pour les vérifier (capacité du vaisseau, personnages). Comme `Mission` ne garde que des ids et ne doit pas dépendre d'un repository, on les a mises dans le service (`MissionServiceImpl.verifierRegles`).

R3 a besoin de regarder toutes les missions, donc elle ne peut être que dans le service, qui passe par `getMissionByIdVaisseau`.

Le service n'a pas d'annotation Spring (le bean est créé dans `config/MissionConfig`), ce qui permet de le tester avec un simple `new`.

## 2. Qui génère l'identifiant d'une mission ?

C'est le stockage (`MissionRepository.createMission`), qui renvoie la mission avec son id. C'est lui qui sait quels ids sont déjà utilisés : un compteur en mémoire pour l'instant, le fichier au jour 3, sûrement une séquence en base plus tard.

Si c'était l'appelant, deux appelants pourraient choisir le même id. Si c'était le service, il faudrait qu'il relise tout le stockage, et il dépendrait de la façon dont les données sont rangées.

## Bonus : stocker les noms ou seulement les identifiants ?

On ne stocke que les ids (planète, vaisseau, équipage). Le catalogue reste la seule source pour les noms, donc si un nom change (par exemple quand on passera sur SWAPI au jour 3), les missions n'ont pas besoin d'être mises à jour. Ça coûte une lecture de plus à l'affichage, mais ici ce n'est pas un problème.

## 3. Pourquoi 409 pour un vaisseau déjà engagé, et 422 pour un équipage trop nombreux ?

On renvoie 409 quand la requête est correcte mais qu'elle entre en conflit avec l'état actuel. Un vaisseau déjà pris (R3) ou une mission déjà terminée (R5), ça dépend des autres missions : la même requête aurait marché avant et remarchera quand le vaisseau sera libre. Le client n'a pas à changer sa requête, il doit changer l'état (terminer l'autre mission par exemple).

Le 422 sert quand la requête est bien formée mais que son contenu ne respecte pas une règle métier, peu importe l'état du reste. Un équipage plus grand que la capacité du vaisseau (R2) sera toujours refusé, c'est donc la requête qu'il faut corriger.

À côté, on garde 400 pour une requête mal formée (JSON invalide, champ manquant) et 404 quand la ressource n'existe pas. Chaque code dit au client ce qu'il doit corriger.

## 4. Pourquoi une action « terminer » plutôt qu'une modification du statut par le client ?

Le statut suit un cycle de vie avec des transitions précises (PLANIFIÉE vers TERMINÉE, jamais l'inverse, cf. R5). Si le client pouvait modifier le statut directement avec un `PUT` ou un `PATCH`, il pourrait faire n'importe quelle transition et le serveur devrait deviner ce qu'il voulait faire.

Avec `POST /missions/{id}/terminer`, l'intention est claire. Le serveur vérifie que la transition est possible (409 si la mission est déjà terminée) et gère les conséquences au même endroit : le vaisseau redevient disponible pour R3 et la mission ne compte plus dans la limite de R6.

Tout reste donc dans le service. Le client n'a pas besoin de connaître les valeurs du statut, et on pourra ajouter d'autres actions plus tard (démarrer, annuler...) sans casser ce qui existe.
