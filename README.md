# **🔥 SWGOH Comlink Java Client**

Projet Java permettant d’interagir avec l’API **swgoh-comlink** en local.  
L’objectif est de récupérer des informations sur les joueurs, guildes et compétences spécifiques (par ex. Boss Nass, Greatmothers).
Calcul de matos de relique, etc...

---

# **Sommaire**

  * [Structure du code](#structure)
  * [⚙️ Installation et lancement du serveur API](#️-Installation-et-lancement-du-serveur-api)
  * [Comptage matériel de relique](#Comptage-Niveaux-Relique)
  	* [Exemple](#-3.Exemple-dutilisation)
  * [🧪 Tester l’API avec Postman](#️Tester-lapi-avec-postman)
  	* [1️⃣ Les requêtes guild](#Les-requetes-guild)
  	* [2️⃣ Les requêtes player](#Les-requetes-player)
  * [Ajout de suivi des joueurs](#AJOUT-DE-SUIVI-POUR-JOUEURS)
  	* [Base de données](#Structure-de-la-BDD)


# Structure

L’arborescence du projet est organisée en plusieurs packages selon les rôles des classes :

```shell
src/main/java/
├── lancement/
│   ├── MainApplication.java         # Menu principal
│   ├── ComptageNiveauxRelique.java  # Calcul des niveaux de relique
│   ├── ComptageOmicrons.java        # Menu Omicrons Liste 1
│   ├── ComptageOmicronListe2.java   # Menu Omicrons Liste 2
│   ├── ListeMembresGuilde.java      # Liste des membres de la guilde
│   └── UpdateAllRosters.java
│
├── personnageOmicron/
│   ├── AbilitiesBossNass.java
│   ├── AbilitiesCalKestis.java
│   └── ... (autres personnages)
│
├── dao/
│   ├── DatabaseManager.java
│   ├── JoueurDAO.java
│   └── PersonnageDAO.java
│
├── utils/
│   └── HttpUtils.java
│
├── relique/
│   ├── Comptage.java                 # Calcul du matériel requis pour les reliques
│   └── Label.java                    # Contient tous les libellés du matériel
│
└── swgoh/comlink/
    ├── ClientComlink.java
    ├── ComlinkGuilde.java
    ├── JoueursGuilde.java
    └── PseudosGuilde.java

```

## Le Package Lancement

Ce package contient les classes principales pour démarrer l’application :

| Classe                    | Rôle                                                                       |
| ------------------------- | -------------------------------------------------------------------------- |
| `ComptageOmicrons.java`   | Lance la vérification des **omicrons** pour tous les joueurs de la guilde selon la liste obligatoire. |
| `ComptageOmicronListe2.java` | Lance la vérification des **omicrons** pour tous les joueurs de la guilde selon la liste secondaire.|
| `ListeMembresGuilde.java` | Affiche les **membres d’une guilde** ainsi que leurs `playerId`.           |
| `MainApplication.java` | Permet de lancer le programme général      |

## Package personnageOmicron

Ce package regroupe toutes les classes qui vérifient les omicrons de personnages spécifiques.
Chaque classe cible un personnage précis et affiche si ses compétences importantes (leaderskill, uniqueskill, etc.) sont ou non au niveau attendu (souvent tier 6).

Exemples :

AbilitiesBossNass.java → Vérifie Boss Nass (leaderskill).

AbilitiesGreatMothers.java → Vérifie Great Mothers (leaderskill et uniqueskill).

AbilitiesSabine.java → Vérifie Padawan Sabine (skills spécifiques).

… et ainsi de suite pour Cal Kestis, Droideka, Fulcrum, Juhani, Kelleran Beq, Mara Jade, Master Qui-Gon, Syndulla.

## Package swgoh.comlink

Ce package gère la communication avec le serveur swgoh-comlink.
| Classe               | Rôle                                                                  |
| -------------------- | --------------------------------------------------------------------- |
| `ClientComlink.java` | Classe utilitaire de connexion avec l’API locale.                     |
| `ComlinkGuilde.java` | Effectue les appels `/guild` pour récupérer les données d’une guilde. |
| `JoueursGuilde.java` | Récupère les **playerId** des membres d’une guilde.                   |
| `PseudosGuilde.java` | Associe les **pseudos (names)** aux `playerId` récupérés.             |

🚀 Ce que le projet permet de faire

✅ Lister tous les membres d’une guilde avec leurs playerId et pseudos.

✅ Analyser les compétences (skills) d’un personnage précis pour tous les membres (ex : Boss Nass, Great Mothers, etc.).

✅ Vérifier si les omicrons sont bien appliqués sur certaines compétences.

✅ Exécuter les vérifications en parallèle pour accélérer le traitement d’une guilde complète.

## **⚙️ Installation et lancement du serveur API**

Téléchargez `swgoh-comlink-3.2.0.exe` disponible [ici](https://github.com/swgoh-utils/swgoh-comlink/releases). 
Une fois le serveur télécharger, lancez le serveur avec la ligne suivante : 

```bash 
swgoh-comlink-3.2.0.exe --name APIswgoh --port 3000
```

## 🧪 Tester l’API avec Postman

Pour pouvoir effectuer les requêtes via POSTMAN, il va falloir configurer l'URL, le header et le body en JSON. 
Ici, nous avons 2 exemples: 
* [La guilde](#-Les-requetes-guild)
* [Les joueurs](#-Les-requetes-player)

### Les requetes guild

#### a. URL : 

```http
POST http://localhost:3000/guild
```

#### b. Headers : 
```http
Content-Type: application/json
```

#### c. Body (JSON) :
```json
{
  "payload": {
    "guildId": "TON_GUILD_ID"
  }
}
```

### Les requetes player

#### a. URL : 
```http
POST http://localhost:3000/player
```

#### b. Headers : 
```http
Content-Type: application/json
```

#### c. Body (JSON) :
```json
{
  "payload": {
    "playerId": "fQN_PbPgT5-FTTRzzK0nvQ"
  },
  "enums": false
}
```

**La réponse contient toutes les informations du joueur :**

* name (pseudo)
* rosterUnit (liste des persos)
* skill (niveau des compétences)
* guildName, allyCode, etc...

# Exemple 

Voici un type de réponse pour une commande /player :

```json
{
  "name": "DarkVador",
  "level": 85,
  "allyCode": 123456789,
  "playerId": "fQN_PbPgT5-FTTRzzK0nvQ",
  "guildName": "Empire Galactique",
  "rosterUnit": [
    {
      "definitionId": "BOSSNASS",
      "skill": [
        {"id": "leaderskill_BOSSNASS", "tier": 5},
        {"id": "basicskill_BOSSNASS", "tier": 6}
      ]
    },
    {
      "definitionId": "GREATMOTHERS",
      "skill": [
        {"id": "leaderskill_GREATMOTHERS", "tier": 6},
        {"id": "uniqueskill_GREATMOTHERS01", "tier": 5}
      ]
    }
  ]
}
```

# Exemple en java

## Recuperer les playerId d’une guilde

```java
JSONObject payloadGuild = new JSONObject().put("guildId", idGuilde);
JSONObject bodyGuild = new JSONObject().put("payload", payloadGuild);

HttpRequest requeteGuild = HttpRequest.newBuilder()
        .uri(URI.create("http://localhost:3000/guild"))
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString(bodyGuild.toString()))
        .build();

HttpResponse<String> reponseGuild = client.send(requeteGuild, HttpResponse.BodyHandlers.ofString());
JSONArray membres = new JSONObject(reponseGuild.body())
        .getJSONObject("guild")
        .getJSONArray("member");

for (int i = 0; i < membres.length(); i++) {
    String playerId = membres.getJSONObject(i).getString("playerId");
    System.out.println(playerId);
}
```

## Recuperer le pseudo (name) d’un joueur

```java
JSONObject payloadPlayer = new JSONObject().put("playerId", playerId);
JSONObject bodyPlayer = new JSONObject().put("payload", payloadPlayer).put("enums", false);

HttpRequest requetePlayer = HttpRequest.newBuilder()
        .uri(URI.create("http://localhost:3000/player"))
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString(bodyPlayer.toString()))
        .build();

HttpResponse<String> reponsePlayer = client.send(requetePlayer, HttpResponse.BodyHandlers.ofString());
JSONObject jsonPlayer = new JSONObject(reponsePlayer.body());

String pseudo = jsonPlayer.optString("name", "(inconnu)");
System.out.println("Pseudo du joueur : " + pseudo);
```

# Comptage Niveaux Relique

Un petit programme Java permettant de calculer le **matériel nécessaire** pour faire évoluer un personnage de **relique R0 à R9** 

## Fonctionnalités
* Calcul du matériel nécessaire pour passer d’un niveau de relique à un autre.

* Possibilité d’ajouter plusieurs personnages, chacun avec un niveau de départ et d’arrivée différent, et de cumuler automatiquement le matériel nécessaire.

* Affichage des résultats formatés et triés :

  * Matériel de base pour les reliques.

  * Données de signal (Signal Data I, II, III)

* Boucle interactive : possibilité de refaire un calcul sans relancer le programme.

## Exécution

#### 1. Compiler le projet
Depuis la racine du projet :

```bash
javac src/main/java/relique/*.java src/main/java/ComptageNiveauxRelique.java
```

#### 2. Lancer le programme

```bash
java -cp src/main/java ComptageNiveauxRelique
```

#### 3. Exemple d’utilisation

Pour le cas avec un personnage simplement : 

```yaml
Niveau de départ (0-9) : 2
Niveau d'arrivée (0-9) : 5

Matériel nécessaire pour passer de R2 à R5 :

Matériel de base pour les reliques
Circuit imprimé en carbonite : 90
Câblage en bronzium : 120
Transistor en chronium : 90
Dissipateur thermique en aurodium : 20

Données de signal
Signal Data I : 60
Signal Data II : 40

Voulez-vous faire un autre calcul ? (o/n) : n
Fin du programme. À bientôt !
````

Pour plusieurs personnages : 

```yaml
=== Calcul des reliques ===
Niveau de départ (0-9) : 5
Niveau d'arrivée (0-9) : 7
Ajouter un autre personnage ? (o/n) : o

Niveau de départ (0-9) : 3
Niveau d'arrivée (0-9) : 5
Ajouter un autre personnage ? (o/n) : n

Matériel nécessaire pour tous les personnages :

Matériel de base pour les reliques
Circuit imprimé en carbonite : 180
Câblage en bronzium : 220
Transistor en chronium : 150
Dissipateur thermique en aurodium : 50
...

Données de signal
Signal Data I : 120
Signal Data II : 80
Signal Data III : 30

Voulez-vous faire un autre calcul ? (o/n) : n
Fin du programme. À bientôt !
```

# AJOUT DE SUIVI POUR JOUEURS

## Fonctionnalités

* Récupération des joueurs d’une guilde via l’API Comlink.

* Stockage des joueurs dans une BDD MySQL locale.

* Récupération du roster (personnages) pour chaque joueur :

* Nom du personnage (base_id)

* Nombre d’étoiles (currentRarity)

* Niveau (currentLevel)

* Gear (currentTier)

* Niveau de relique (relic)

* Historisation : chaque exécution ajoute un timestamp (date_maj) pour suivre la progression.

* Possibilité de filtrer et d’afficher des personnages spécifiques pour un joueur.

## Structure de la BDD

Table **Joueur**

| Colonne | Type        | Description                |
| ------- | ----------- | -------------------------- |
| id      | INT         | Identifiant auto-increment |
| pseudo  | VARCHAR(50) | Nom du joueur              |

Table **Personnage**

| Colonne    | Type         | Description                                      |
| ---------- | ------------ | ------------------------------------------------ |
| id         | INT          | Identifiant auto-increment                       |
| joueur\_id | INT          | Référence vers `joueur.id`                       |
| nom        | VARCHAR(100) | Nom complet (`definitionId`)                     |
| base\_id   | VARCHAR(100) | ID du personnage (`DISGUISEDCLONETROOPER`, etc.) |
| etoiles    | INT          | Nombre d’étoiles                                 |
| niveau     | INT          | Niveau du personnage                             |
| gear       | INT          | Gear Tier                                        |
| relic      | INT          | Niveau de relique si Gear 13                     |
| date\_maj  | DATETIME     | Timestamp de l’insertion                         |

### Configuration

**Base de données**

MySQL doit être installé et accessible (exemple local sur port 3333).
Créer une base swgoh et les tables joueur et personnage comme indiqué ci-dessus.

### Exemple de requête SQL pour un joueur sur 4 toons 

```sql
SELECT j.nom, p.base_id, p.etoiles, p.gear, p.relic, p.date_maj
FROM personnage p
JOIN joueur j ON p.joueur_id = j.id
WHERE j.id = 36
  AND p.base_id IN ('OPERATIVE', 'DISGUISEDCLONETROOPER', 'SCORCH', 'APPO');
```

### Quelques requête SQL

```sql
SELECT 
    j.nom,
    p250.base_id AS perso_2509,
    p250.relic AS relic_2509,
    p27.base_id AS perso_2709,
    p27.relic AS relic_2709
FROM personnage2709 p27
JOIN joueur j ON p27.joueur_id = j.id
LEFT JOIN personnage2509 p250 
    ON p27.joueur_id = p250.joueur_id
    AND p27.base_id = p250.base_id
WHERE p27.base_id IN ('OPERATIVE', 'DISGUISEDCLONETROOPER', 'SCORCH', 'APPO')
  AND p27.relic >= 9
  AND (p250.relic IS NULL OR p250.relic < 9);
  ```
```sql
-- Création de la table joueur
CREATE TABLE joueur (
    id INT AUTO_INCREMENT PRIMARY KEY,
    player_id VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    ally_code VARCHAR(20),
    guild_name VARCHAR(100)
);
```
```sql
-- Création de la table personnage
CREATE TABLE personnage (
    id INT AUTO_INCREMENT PRIMARY KEY,
    joueur_id INT NOT NULL,
    base_id VARCHAR(100) NOT NULL,   -- ex : DISGUISEDCLONETROOPER
    etoiles INT NOT NULL,            -- currentRarity
    niveau INT NOT NULL,             -- currentLevel
    gear INT NOT NULL,               -- currentTier
    nom VARCHAR(100) NOT NULL,
    relic INT DEFAULT 0,             -- relic.currentTier si gear = 13
    date_capture DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (joueur_id) REFERENCES joueur(id)
);
```
```sql
-- Check de perso JMMW r5
SELECT j.nom, p.base_id, p.etoiles, p.gear, p.relic, p.date_maj
FROM personnage p JOIN joueur j ON p.joueur_id = j.id
WHERE p.base_id IN ('OPERATIVE', 'DISGUISEDCLONETROOPER', 'SCORCH', 'APPO', 'VANGUARDTEMPLEGUARD', 'DEPABILLABA', 'JEDIMASTERMACEWINDU') AND relic => 5;
```
```sql
-- Check d'évolution clone DS
SELECT 
    j.nom,
    p250.base_id AS perso_2509,
    p250.relic AS relic_2509,
    p27.base_id AS perso_2709,
    p27.relic AS relic_2709
FROM personnage2709 p27
JOIN joueur j ON p27.joueur_id = j.id
LEFT JOIN personnage2509 p250 
    ON p27.joueur_id = p250.joueur_id
    AND p27.base_id = p250.base_id
WHERE p27.base_id IN ('OPERATIVE', 'DISGUISEDCLONETROOPER', 'SCORCH', 'APPO')
  AND p27.relic >= 9
  AND (p250.relic IS NULL OR p250.relic < 9);
```
```sql
-- Check d'inventaire
SELECT j.nom, p.base_id, p.etoiles, p.gear, p.relic, p.date_maj
FROM personnage p
JOIN joueur j ON p.joueur_id = j.id
WHERE j.id = 36
  AND p.base_id IN ('liste de perso');
```
```sql
-- Check pour pré requis guilde 
SELECT 
    j.nom,
    p.base_id,
    p.etoiles,
    p.gear,
    p.relic,
    p.date_maj
FROM personnage2709 p
JOIN joueur j ON p.joueur_id = j.id
WHERE j.id = 17   -- ID du joueur
  AND p.base_id IN (
      'OPERATIVE', 
      'DISGUISEDCLONETROOPER', 
      'SCORCH', 
      'APPO', 
      'LORDVADER', 
      'GRANDMOFFTARKIN'
  )
ORDER BY p.base_id;
```
```sql
--Check pour voir le up récent en relique
SELECT 
    j.nom,
    p250.base_id AS perso_2509,
    p250.relic AS relic_2509,
    p06.base_id AS perso_0610,
    p06.relic AS relic_0610
FROM personnage0610 p06
JOIN joueur j ON p06.joueur_id = j.id
LEFT JOIN personnage2509 p250 
    ON p06.joueur_id = p250.joueur_id
    AND p06.base_id = p250.base_id
WHERE p06.gear = 13
  AND (p250.gear IS NULL OR p250.gear < p06.gear);
```
  