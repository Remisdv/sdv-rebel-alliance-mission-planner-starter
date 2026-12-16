# Notes de conception

## 1. Où vit chaque règle ?

- **Invariants d'une mission** (nom non vide, équipage non vide) : dans le constructeur du record `Mission`. Une mission invalide ne peut pas exister, quel que soit l'appelant.
- **R1 et R2** ne concernent qu'une mission, mais elles ont besoin du **catalogue** (le vaisseau et sa capacité, les personnages). `Mission` ne connaît que des identifiants et ne doit pas dépendre d'un dépôt. Ces deux règles vivent donc dans le service (`MissionServiceImpl.verifierRegles`).
- **R3** dépend de **toutes** les missions : aucun objet seul ne peut la vérifier. Elle vit forcément dans le service, qui interroge le stockage (`getMissionByIdVaisseau`).
- Le service reste sans Spring (le bean est déclaré dans `config/MissionConfig`), ce qui permet de le tester avec un simple `new`.

## 2. Qui génère l'identifiant d'une mission ?

- Le **stockage** (`MissionRepository.createMission`), qui renvoie la mission enregistrée avec son identifiant.
- C'est lui qui sait quels identifiants sont déjà pris : un compteur en mémoire aujourd'hui, le contenu du fichier au jour 3, une séquence en base plus tard.
- Si l'appelant choisissait l'id, deux appelants pourraient prendre le même. Et si c'était le service, il devrait relire tout le stockage, ce qui dépend de la façon dont les données sont stockées.

## Bonus : stocker les noms ou seulement les identifiants ?

- Une mission ne stocke que les **identifiants** (planète, vaisseau, équipage).
- Le catalogue reste la seule source de vérité : si un nom change (par exemple quand SWAPI devient la source, au jour 3), les missions restent justes sans mise à jour.
- Les noms sont retrouvés à l'affichage par le catalogue. Le coût est une lecture en plus, ce qui est acceptable ici.
