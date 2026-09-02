<div align="center">

# 🔥 SWGOH Comlink Java Client

**Outil Java de suivi de guilde et de joueurs Star Wars: Galaxy of Heroes**
via l'API locale [swgoh-comlink](https://github.com/swgoh-utils/swgoh-comlink)

![Status](https://img.shields.io/badge/Status-Active-success)
![Java](https://img.shields.io/badge/Java-21-orange)
![MySQL](https://img.shields.io/badge/MySQL-Docker-blue)
![SWGOH](https://img.shields.io/badge/SWGOH-Comlink-purple)
</div>

---

## 🔐 Configuration universelle

Les paramètres d'infrastructure et le Guild ID ne sont plus stockés dans les classes Java.

Le client lit désormais :

```text
DB_HOST
DB_PORT
DB_NAME
DB_USER
DB_PASSWORD
COMLINK_URL
SWGOH_GUILD_ID
APP_TIMEZONE
```

dans cet ordre :

```text
propriété JVM → variable d'environnement → fichier .env → valeur par défaut non sensible
```

Un exemple est fourni dans :

```text
.env.example
```

Lorsque `comlink` est utilisé comme dépendance de **SWGOH Manager**, le Guild ID actif est
injecté automatiquement par l'application web via la propriété JVM `SWGOH_GUILD_ID`.

Les classes Omicron utilisent également le vrai `baseId` issu de `definitionId` pour
enregistrer le personnage, plutôt qu'un libellé maison. Cela permet ensuite à SWGOH Manager
de retrouver proprement les traductions françaises.


## 📌 En un coup d'œil

| | |
|---|---|
| 🧬 | Vérifie les **omicrons** de personnages clés (Boss Nass, Great Mothers…) |
| 📊 | Génère un export **CSV des Omicrons détectés** compatible Excel / LibreOffice |
| 💎 | Calcule le **matériel de relique** requis (R0 → R9), multi-personnages |
| 🗃️ | **Historise** la progression des joueurs, rosters et omicrons en base MySQL |
| 📸 | Effectue des **captures complètes de roster** avec suivi des extractions |
| 🔄 | Met à jour automatiquement les x membres d'une guilde via Comlink |
| 🏗️ | Architecture DAO pour la gestion des données |
| ⚡ | Traitements **parallélisés** sur l'ensemble de la guilde |

> 📄 Pour le détail complet des exigences et de l'architecture, voir la **[Spécification Fonctionnelle Détaillée (SFD)](./SFD_SWGOH_Comlink_Java_Client.docx)**.

---

## 📑 Sommaire

- [⚙️ Installation & Prérequis](#️-installation--prérequis)
  - [🔌 Serveur swgoh-comlink](#-serveur-swgoh-comlink)
  - [🐳 Base de données MySQL avec Docker](#-base-de-données-mysql-avec-docker)
- [🗂️ Structure du code](#️-structure-du-code)
- [💎 Comptage matériel de relique](#-comptage-niveaux-relique)
- [🚀 Batch Omicron & Export CSV](#-batch-omicron--export-csv)
- [🗄️ Suivi des joueurs & Omicrons](#️-suivi-des-joueurs--omicrons)
- [📎 Référence technique](#-référence-technique)
  - [🧪 Tester l'API avec Postman](#-tester-lapi-avec-postman)
  - [📚 Requêtes SQL utiles](#-quelques-requêtes-sql)

---

## ⚙️ Installation & Prérequis

Deux briques à avoir démarrées avant de lancer l'application : le serveur **swgoh-comlink** (accès aux données du jeu) et la base **MySQL** (stockage/suivi).

### 🔌 Serveur swgoh-comlink

Deux méthodes possibles pour faire tourner le serveur en local. La méthode Docker est recommandée : plus stable, elle évite les soucis rencontrés avec certains builds de l'exécutable `pkg` (ex. erreur `V8 rejected the bytecode cache`).

#### 🐳 Option recommandée — Docker

1. Installez [Docker Desktop](https://www.docker.com/products/docker-desktop/) (active WSL2 si demandé lors de l'installation, sous Windows).
2. Récupérez l'image :

```bash
docker pull ghcr.io/swgoh-utils/swgoh-comlink:latest
```

3. Lancez le conteneur :

```bash
docker run --name swgoh-comlink -d --restart always -e APP_NAME=APIswgoh -p 3000:3000 ghcr.io/swgoh-utils/swgoh-comlink:latest
```

4. Vérifiez que ça tourne :

```bash
docker ps
```

Le serveur écoute alors sur `http://localhost:3000`, exactement comme avec l'exécutable — rien à changer côté client Java.

<details>
<summary>▶️ Commandes Docker utiles</summary>

```bash
docker stop swgoh-comlink      # arrêter le serveur
docker start swgoh-comlink     # le redémarrer
docker logs swgoh-comlink      # voir les logs en cas de problème
docker rm -f swgoh-comlink     # supprimer le conteneur (repartir de zéro)
```

</details>

#### 💾 Option alternative — exécutable Windows

1. Téléchargez `swgoh-comlink-x.x.x.exe` → [releases GitHub](https://github.com/swgoh-utils/swgoh-comlink/releases)
2. Lancez le serveur local :

```bash
swgoh-comlink-3.2.0.exe --name APIswgoh --port 3000
```

> ⚠️ Si vous rencontrez une erreur du type `V8 rejected the bytecode cache` au lancement, re-téléchargez l'exécutable (fichier potentiellement corrompu) ou basculez sur l'option Docker ci-dessus.

Dans les deux cas, le serveur écoute sur `http://localhost:3000` et fait le lien avec les serveurs du jeu.

### 🐳 Base de données MySQL avec Docker

Afin de rendre le projet entièrement portable, la base de données MySQL est exécutée dans un conteneur Docker accompagné de phpMyAdmin.

**Prérequis :** Docker Desktop installé, Docker Engine démarré.

**docker-compose.yml**

```yaml
services:
  mysql:
    image: mysql:8.4
    container_name: swgoh_mysql
    restart: unless-stopped

    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD}
      MYSQL_DATABASE: swgoh
      # Selon l'utilisation mais peu importe
      # MYSQL_USER: swgoh
      # MYSQL_PASSWORD: swgoh

    ports:
      - "3333:3306"

    volumes:
      - mysql_data:/var/lib/mysql

  phpmyadmin:
    image: phpmyadmin:latest
    container_name: swgoh_phpmyadmin
    restart: unless-stopped

    depends_on:
      - mysql

    environment:
      PMA_HOST: mysql
      PMA_PORT: 3306

    ports:
      - "8080:80"

volumes:
  mysql_data:
```

**Premier démarrage**, depuis le dossier contenant le fichier `docker-compose.yml` :

```bash
docker compose up -d
```

Vérifier que les conteneurs sont bien démarrés :

```bash
docker ps
```

Vous devez obtenir au minimum :

```text
swgoh_mysql
swgoh_phpmyadmin
```

**Accès à phpMyAdmin** — ouvrir `http://localhost:8080`. Connexion :

| Champ | Valeur |
|-------|--------|
| Serveur | mysql |
| Utilisateur | `swgoh` (ou la valeur de `DB_USER`) |
| Mot de passe | défini dans `.env` |

ou

| Champ | Valeur |
|-------|--------|
| Serveur | mysql |
| Utilisateur | swgoh |
| Mot de passe | swgoh |

**Connexion depuis Java**

```text
URL          : jdbc:mysql://127.0.0.1:3333/swgoh?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true
Utilisateur  : swgoh
Mot de passe : défini dans .env
```

> Depuis la configuration universelle, `DatabaseManager` lit `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` et `DB_PASSWORD` depuis l'environnement ou le fichier `.env`. Aucun identifiant MySQL n'est stocké dans le code.

<details>
<summary>▶️ Commandes Docker utiles</summary>

```bash
docker compose up -d          # démarrer
docker compose stop           # arrêter
docker compose start          # redémarrer
docker compose down           # supprimer les conteneurs
docker compose down -v        # supprimer également les données
docker logs swgoh_mysql       # consulter les logs MySQL
docker ps                     # voir les conteneurs actifs
```

</details>

> 💡 Les données sont conservées dans un volume Docker (`mysql_data`). Elles persistent même après un redémarrage du PC ou un `docker compose down`.

---

## 🗂️ Structure du code

```text
src/main/java/
├── lancement/            🚀 Menu principal & points d'entrée
├── personnageOmicron/    🧬 Vérification des omicrons, un fichier par personnage
├── dao/                  🗄️ Accès base de données (joueurs, personnages, omicrons)
├── utils/                🛠️ Batch (BatchStep, ConsoleUtils) & init BDD
├── export/               📤 Export CSV des omicrons
├── relique/              💎 Calcul du matériel de relique
└── swgoh/comlink/        🔌 Client de communication avec le serveur Comlink
```

### 🚀 Package `lancement`

| Classe | Rôle |
|---|---|
| `MainApplication.java` | Menu principal de l'application |
| `ComptageNiveauxRelique.java` | Calcule le matériel requis pour monter en relique |
| `ComptageOmicrons.java` | Vérifie les omicrons — liste obligatoire |
| `ComptageOmicronListe2.java` | Vérifie les omicrons — liste secondaire |
| `ListeMembresGuilde.java` | Affiche les membres d'une guilde + `playerId` |
| `UpdateAllRosters.java` | Lance une extraction complète des rosters de tous les joueurs suivis |
| `LancementBatchOmicron.java` | Lance le batch complet de vérification des omicrons + export CSV |

### 🧬 Package `personnageOmicron`

Une classe par personnage suivi (`AbilitiesBossNass`, `AbilitiesCalKestis`, `AbilitiesGreatMothers`, `AbilitiesSabine`, `AbilitiesDroideka`, `AbilitiesFulcrum`, `AbilitiesJuhani`, `AbilitiesKelleranBeq`, `AbilitiesMaraJade`, `AbilitiesMasterQuiGon`, `AbilitiesSyndulla`, `AbilitiesTrench`, `AbilitiesWampa`, …), chacune indiquant si les compétences importantes (leaderskill, uniqueskill…) sont au niveau attendu (tier 6 en général).

### 🔌 Package `swgoh.comlink`

| Classe | Rôle |
|---|---|
| `ClientComlink.java` | Connexion utilitaire à l'API locale |
| `ComlinkGuilde.java` | Appels `/guild` → données de guilde |
| `JoueursGuilde.java` | Récupère les `playerId` des membres |
| `PseudosGuilde.java` | Associe pseudos ↔ `playerId` |
| `Omicron.java` | Modèle représentant le résultat d'une vérification d'omicron |
| `RosterImporter.java` | Import du roster joueur vers MySQL avec rattachement à une extraction |

### 🗄️ Package `dao`

La couche DAO sépare la logique métier de l'accès aux données.

| Classe | Rôle |
|---|---|
| `DatabaseManager` | Gestion des connexions MySQL |
| `JoueurDAO` | Gestion des joueurs |
| `PersonnageDAO` | Gestion des personnages |
| `OmicronDAO` | Gestion des Omicrons (insertion/upsert, suppression, lecture par joueur ou globale) |
| `ExtractionDAO` | Gestion des campagnes d'extraction (début, fin, historique) |

### 🛠️ Package `utils`

| Classe | Rôle |
|---|---|
| `BatchStep.java` | Représente une étape nommée du batch (nom + action `Runnable`) |
| `ConsoleUtils.java` | Exécute un `BatchStep` en affichant `[n/total] Nom...` / `terminé.`, tout en masquant temporairement les logs internes de l'étape |
| `DatabaseInitializer.java` | Crée automatiquement la table `omicron` au démarrage si elle n'existe pas (`CREATE TABLE IF NOT EXISTS`) |

### 📤 Package `export`

| Classe | Rôle |
|---|---|
| `CsvExport.java` | Exporte l'ensemble des omicrons enregistrés (`OmicronDAO.findAll()`) vers `Omicrons.csv`, au format point-virgule (`;`), compatible Excel FR |

### ✅ Ce que le projet permet de faire

- Lister tous les membres d'une guilde avec `playerId` et pseudos
- Analyser les compétences d'un personnage précis pour tous les membres
- Vérifier si les omicrons sont bien appliqués, et les historiser en base
- Exporter les résultats en CSV pour Excel / LibreOffice / Google Sheets
- Exécuter les vérifications **en parallèle** pour accélérer le traitement

---

## 💎 Comptage Niveaux Relique

Calcule le **matériel nécessaire** pour faire évoluer un personnage de **R0 à R9**, avec cumul possible sur plusieurs personnages.

**Compiler puis lancer :**

```bash
javac src/main/java/relique/*.java src/main/java/ComptageNiveauxRelique.java
java -cp src/main/java ComptageNiveauxRelique
```

<details>
<summary>▶️ Exemple — un seul personnage</summary>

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
```

</details>

<details>
<summary>▶️ Exemple — plusieurs personnages cumulés</summary>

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

</details>

---

## 🚀 Batch Omicron & Export CSV

Le batch Omicron permet d'automatiser la récupération des omicrons de l'ensemble des joueurs suivis.

Le traitement réalise, dans l'ordre :

1. Connexion à l'API locale SWGOH Comlink
2. Récupération des joueurs de la guilde
3. Analyse des capacités omicron disponibles
4. Enregistrement dans la base MySQL
5. Génération d'un fichier CSV exploitable

### Architecture du batch

Le lancement est centralisé dans :

```text
lancement/
└── LancementBatchOmicron.java
```

Chaque traitement omicron est encapsulé dans un `utils.BatchStep` (nom + action), exécuté via `utils.ConsoleUtils.executerBatchStep()` :

```text
BatchStep
├── Boss Nass
├── Sabine
├── Syndulla
├── Great Mothers
├── Hera
├── Wampa
└── ...
```

`ConsoleUtils` masque temporairement les logs internes de chaque étape (`System.out` coupé pendant l'exécution) pour n'afficher que la progression `[n/total] Nom... terminé.` — l'export final passe par `export.CsvExport`, qui lit tous les omicrons enregistrés via `OmicronDAO.findAll()`.

Cette approche permet :
- d'ajouter facilement de nouveaux personnages ;
- d'afficher une progression propre du batch, sans bruit de logs ;
- de garder l'export découplé du reste (un seul point d'accès en base via le DAO).

<details>
<summary>▶️ Exemple d'exécution</summary>

```text
================================
Batch Omicron

Connexion à Comlink...
Obtention des omicrons...

[1/25] Boss Nass...
[1/25] Boss Nass terminé.

[2/25] Sabine...
[2/25] Sabine terminé.

Export du CSV...

================================
Batch terminé !
Le fichier Omicrons.csv a été créé.
```

</details>

### 📄 Export CSV

Après exécution du batch (ou à l'appel de `CsvExport.exporter()`), un fichier `Omicrons.csv` est généré à la racine du projet, au format **point-virgule** (`;` — compatible Excel FR par défaut) :

```text
Nom Joueur;Personnage;Type capacité;Actif
```

Compatible avec Microsoft Excel, LibreOffice Calc et Google Sheets.

**Exemple de données exportées :**

| Nom Joueur | Personnage | Type capacité | Actif |
|---|---|---|---|
| Joueur1 | Boss Nass | LEADER | Oui |
| Joueur2 | Hera | UNIQUE | Oui |

---

## 🗄️ Suivi des joueurs & Omicrons

## 🗄️ Suivi des joueurs, rosters & Omicrons

Le projet permet maintenant de réaliser des **captures complètes de progression** des joueurs.

Une extraction correspond à un instant donné :

1. Création d'une extraction
2. Récupération de la liste des joueurs suivis
3. Appel Comlink `/player` pour chaque joueur
4. Import complet du roster
5. Association de chaque personnage à cette extraction
6. Fermeture de l'extraction

Cela permet de comparer l'évolution des joueurs dans le temps :
- montée en relique
- évolution gear
- nouveaux personnages
- progression vers des objectifs de guilde


### 🚀 Classe `UpdateAllRosters`

Point d'entrée pour effectuer une capture complète :

```text
lancement/
└── UpdateAllRosters.java
Création extraction
        |
        v
Récupération joueurs MySQL
        |
        v
Pour chaque joueur :
        |
        +--> Appel Comlink /player
        |
        +--> Analyse rosterUnit
        |
        +--> Insertion personnage
                |
                +--> extraction_id
                +--> joueur_id
                +--> stats personnage
        |
        v
Fin extraction
```
Exemple dans la console :

```🚀 Extraction démarrée : 16

Nombre de joueurs à traiter : 50

Traitement joueur 1/50 :
4LzDsp2vTnq3SAU1ME3pEA

Roster reçu : true
Nombre de personnages trouvés : 400

✅ Joueur 1 : 400 personnages insérés

...

✅ Extraction terminée
```



### Structure de la BDD

**Table `joueur`**

| Colonne | Type | Description |
|---|---|---|
| `id` | INT | Identifiant auto-increment |
| `player_id` | VARCHAR(50) | Identifiant Comlink du joueur |
| `nom` | VARCHAR(100) | Pseudo du joueur |
| `ally_code` | VARCHAR(20) | Code allié |
| `guilde` | VARCHAR(100) | Nom de la guilde |

**Table `personnage`**

| Colonne | Type | Description |
|---|---|---|
| `id` | INT | Identifiant auto-increment |
| `extraction_id` | INT | Référence vers `extraction.id` |
| `joueur_id` | INT | Référence vers `joueur.id` |
| `nom` | VARCHAR(100) | Nom complet (`definitionId`) |
| `base_id` | VARCHAR(100) | ID du personnage (`DISGUISEDCLONETROOPER`, etc.) |
| `etoiles` | INT | Nombre d'étoiles |
| `niveau` | INT | Niveau du personnage |
| `gear` | INT | Gear Tier |
| `relic` | INT | Niveau de relique si Gear 13 |
| `date_maj` / `date_capture` | DATETIME | Timestamp de l'insertion |

**Table `omicron`**

> ⚙️ Cette table est créée **automatiquement au démarrage** de l'application par `DatabaseInitializer.initialiser()` (`CREATE TABLE IF NOT EXISTS`) — pas besoin de la créer manuellement.

| Colonne | Type | Description |
|---|---|---|
| `id` | INT | Identifiant auto-increment |
| `joueur_id` | VARCHAR(100) | Identifiant Comlink du joueur |
| `nom_joueur` | VARCHAR(100) | Pseudo du joueur (dénormalisé pour lecture rapide) |
| `personnage` | VARCHAR(100) | Personnage concerné (ex. `MASTERQUIGON`) |
| `type_capacite` | ENUM | `LEADER`, `UNIQUE`, `SPECIALE`, `SPECIALE_1` ou `SPECIALE_2` (plusieurs valeurs pour les personnages ayant plus d'une capacité spéciale à omicron) |
| `actif` | BOOLEAN | Omicron au niveau attendu (tier 6) ou non |
| `date_maj` | DATETIME | Timestamp de la dernière mise à jour |

Contrainte `UNIQUE KEY (joueur_id, personnage, type_capacite)` : permet l'upsert (`INSERT ... ON DUPLICATE KEY UPDATE`) utilisé par `OmicronDAOImpl`, pour ne jamais dupliquer une ligne joueur/personnage/capacité.

> 🔧 MySQL doit être accessible sur le port `3333` (voir section Installation ci-dessus). Base `swgoh`, tables `joueur`, `personnage` (à créer manuellement, voir ci-dessous) et `omicron` (auto-créée).

<details>
<summary>▶️ Création des tables <code>joueur</code> et <code>personnage</code></summary>

```sql
-- Table joueur
CREATE TABLE joueur (
    id INT AUTO_INCREMENT PRIMARY KEY,
    player_id VARCHAR(50) UNIQUE NOT NULL,
    nom VARCHAR(100) NOT NULL,
    ally_code VARCHAR(20),
    guilde VARCHAR(100)
);
```

```sql
-- Table personnage
CREATE TABLE personnage (
    id INT AUTO_INCREMENT PRIMARY KEY,

    extraction_id INT NOT NULL,
    joueur_id INT NOT NULL,

    base_id VARCHAR(100) NOT NULL,
    nom VARCHAR(100) NOT NULL,

    etoiles INT NOT NULL,
    niveau INT NOT NULL,
    gear INT NOT NULL,
    relic INT DEFAULT 0,

    date_capture DATETIME DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (joueur_id)
        REFERENCES joueur(id),

    FOREIGN KEY (extraction_id)
        REFERENCES extraction(id)
);
```

<details>
<summary>▶️ Schéma exact généré par <code>DatabaseInitializer</code> pour <code>omicron</code> (référence)</summary>

```sql
CREATE TABLE IF NOT EXISTS omicron (
    id INT AUTO_INCREMENT PRIMARY KEY,
    joueur_id VARCHAR(100) NOT NULL,
    nom_joueur VARCHAR(100),
    personnage VARCHAR(100),
    type_capacite ENUM('LEADER','UNIQUE','SPECIALE','SPECIALE_1','SPECIALE_2'),
    actif BOOLEAN,
    date_maj DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_omicron (joueur_id, personnage, type_capacite)
);
```
```sql
CREATE TABLE extraction (
    id INT AUTO_INCREMENT PRIMARY KEY,
    date_debut DATETIME DEFAULT CURRENT_TIMESTAMP,
    date_fin DATETIME NULL
);
```

</details>

</details>

---

## 📎 Référence technique

### 🧪 Tester l'API avec Postman

#### 1️⃣ Requêtes `guild`

| | |
|---|---|
| **URL** | `POST http://localhost:3000/guild` |
| **Header** | `Content-Type: application/json` |
| **Body** | `{ "payload": { "guildId": "TON_GUILD_ID" } }` |

#### 2️⃣ Requêtes `player`

| | |
|---|---|
| **URL** | `POST http://localhost:3000/player` |
| **Header** | `Content-Type: application/json` |
| **Body** | `{ "payload": { "playerId": "fQN_PbPgT5-FTTRzzK0nvQ" }, "enums": false }` |

La réponse contient : `name`, `rosterUnit` (liste des persos), `skill` (niveau des compétences), `guildName`, `allyCode`, etc.

<details>
<summary>▶️ Exemple de réponse <code>/player</code></summary>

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

</details>

<details>
<summary>▶️ Exemple en Java — récupérer les <code>playerId</code> d'une guilde</summary>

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

</details>

<details>
<summary>▶️ Exemple en Java — récupérer le pseudo d'un joueur</summary>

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

</details>

### 📚 Quelques requêtes SQL

<details>
<summary>▶️ Voir toutes les requêtes utiles</summary>

```sql
-- Check d'inventaire pour un joueur sur une liste de toons
SELECT j.nom, p.base_id, p.etoiles, p.gear, p.relic, p.date_maj
FROM personnage p
JOIN joueur j ON p.joueur_id = j.id
WHERE j.id = 36
  AND p.base_id IN ('OPERATIVE', 'DISGUISEDCLONETROOPER', 'SCORCH', 'APPO');
```

```sql
-- Check de perso JMMW r5
SELECT j.nom, p.base_id, p.etoiles, p.gear, p.relic, p.date_maj
FROM personnage p JOIN joueur j ON p.joueur_id = j.id
WHERE p.base_id IN ('OPERATIVE', 'DISGUISEDCLONETROOPER', 'SCORCH', 'APPO', 'VANGUARDTEMPLEGUARD', 'DEPABILLABA', 'JEDIMASTERMACEWINDU') AND relic => 5;
```

```sql
-- Check pré-requis guilde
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
-- Check d'évolution clone DS (comparaison entre deux dates de capture)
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
-- Check du up récent en relique (gear 13 nouvellement atteint)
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

</details>

---

<div align="center">

📄 **Documentation complète :** [Spécification Fonctionnelle Détaillée](./SFD_SWGOH_Comlink_Java_Client.docx)

</div>