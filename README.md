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
Voici des exemples pour les commandes <a name="🎓​ 1. Les requêtes de type /guild">GUILD</a> et PLAYER

### 🎓​ 1. Les requêtes de type /guild

#### 1. URL : 

```bash
POST http://localhost:3000/guild
```

#### 2. Headers : 
```bash
Content-Type: application/json
```

#### 3. Body (JSON) :
```
{
  "payload": {
    "guildId": "TON_GUILD_ID"
  }
}
```

### 🔫​ 2. Les requêtes de type /player

#### 1. URL : 
```bash
POST http://localhost:3000/player
```

#### 2. Headers : 
```bash
Content-Type: application/json
```

#### 3. Body (JSON) :
```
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
