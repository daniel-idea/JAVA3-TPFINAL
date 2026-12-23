# JAVA3-TPFINAL

# Mattricule :2155061
# Nom: Rotaru Daniel

# TP FINAL


## Compilation

Pour compiler et exécuter il faut le JDK 25 et Maven, ensuite à la racine du projet: 

- mvn clean compile
- mvn exec:java "-Dexec.mainClass=cal.hautlesbas.Main" 

Ou on appuie sur le logo mavne en haut à droite, ensuite sur "LyfeCycle" et "install", pour lancer on peut aller dans la class main et lunch avec les flèches vertes.

Le serveur démarre sur:  http://localhost:8000
La base de donnée est créer au premier lancement dans le dossier /data

## Exemples de requêtes: 


### Ajout d'une chausette: 

POST http://localhost:8000/chaussettes

```
{ "taille": "petit", "couleur": "vert", "tissu": "laine", "prix": 6.50 }
```

Réponse attendue : 201

```
{ "id": 1, "taille": "petit", "couleur": "vert", "tissu": "laine", "prix": 6.5 }
```

### Créer une vente: 

POST http://localhost:8000/ventes

```
{ "client": "Mr. Bean", "chaussettes": [{ "id": 1 }] }
```

Réponse attendue : 201 

```
{
  "id": 1,
  "date": "2026-12-23",
  "client": "Mr. Bean",
  "total": 6.5,
  "chaussettes": [
    { "id": 1, "taille": "petit", "couleur": "vert", "tissu": "laine", "prix": 6.5 }
  ]
}
```

### err : chaussette déjà vendue

POST http://localhost:8000/ventes

```
{ "client": "The Grinch", "chaussettes": [{ "id": 1 }] }
```

Réponse attendue : 409

```
"La chaussette id=1 n'existe pas ou est déjà vendue."
```


### err : taille invalide

POST http://localhost:8000/chaussettes

```
{ "taille": "géant", "couleur": "rose", "tissu": "coton", "prix": 8.99 }
```

Réponse attendue : 400

```
"Le JSON ou une de ses valeurs est invalide"
```


### err : vente introuvable

DELETE http://localhost:8000/ventes/99

Réponse attendue : 404

```
"La vente id 99 n'existe pas."
```


### LE diagramme est disponible en .png dans le dossier .zip