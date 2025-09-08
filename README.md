# **Sommaire**

* 🔥 SWGOH Comlink Java Client](#-swgoh-comlink-java-client)
  * [⚙️ Installation et lancement du serveur API](#️-installation-et-lancement-du-serveur-api)
  * [🧪 Tester l’API avec Postman](#️-tester-lapi-avec-postman)
    * [1️⃣ Les requêtes guild](#1-les-requetes-guild)
    * [2️⃣ Les requêtes player](#2-les-requetes-player)
  * [✅ Exemple de réponse `/player`](#-exemple-de-réponse-player)
  * [💡 Exemple](#-exemple)


# **🔥 SWGOH Comlink Java Client**

Projet Java permettant d’interagir avec l’API **swgoh-comlink** en local.  
L’objectif est de récupérer des informations sur les joueurs, guildes et compétences spécifiques (par ex. Boss Nass, Greatmothers).

---

## **⚙️ Installation et lancement du serveur API**

Téléchargez `swgoh-comlink-3.2.0.exe` et lancez le serveur avec la ligne suivante :  

```bash 
swgoh-comlink-3.2.0.exe --name APIswgoh --port 3000
```

## 🧪 Tester l’API avec Postman

Pour pouvoir effectuer les requêtes via POSTMAN, il va falloir parametre l'URL, le header et le body en JSON. 
Ici, nous avons 2 exemple : 
* [La guilde](#1-Les-requetes-guild)
* [Les joueurs](#2-Les-requetes-player)

### 1 Les requetes guild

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

### 2 Les requetes player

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


