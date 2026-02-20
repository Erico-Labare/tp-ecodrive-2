# Projet 2 "Eco-Drive" : Cas pratique pour tester MongoDB

## Contexte

Cette application permet de mettre en pratique les fonctionnalités principales de MongoDB.
L'application est réalisé avec le cas pratique suivant en contexte : \
L'entreprise "EcoDrive" souhaite lancer une application pour gérer sa flotte de
véhicules électriques, ses stations de recharge et les sessions de charge de ses
utilisateurs.

---

## Partie du TP réalisé

✅ Partie 1 : Performance & Analyse Massive (1h30) \
✅ Partie 2 : Le "Data Hub" REST en Java (1h30) \
❌ Partie 3 : Portail Public PHP/Symfony (3h)
1. ✅ Configuration Docker
2. ✅ Modélisation ODM
3. ❌ Dashboard "Green Impact"
4. ❌ Interaction \

❌ Partie 4 : Synthèse & Interopérabilité (1h)

---

## Prérequis

- Java 17 ou supérieur
- Maven pour compiler et exécuter le projet
- Docker pour utiliser l'image MongoDB (ou MongoDB installé localement) et l'image PHP
- Mongo Express pour visualiser les données avec l'url : [http://localhost:8081](http://localhost:8081)
- le port local 8082 pour faire des requète type CRUD  sur la base de donnée
- le port local 8089 pour visualiser le frontend HP (la page d'accueil seulement pour l'instant).

---

## Fonctionnement

- L’application `src/main/java/fr/dawan/formation/DBTest/App.java` fournit un menu interactif dans le terminal permettant de monter et interragir avec une base de donnée basique MondoDB.
- L'application `src/main/java/fr/dawan/formation/SpringBoot/AppSpring.java` permet de lancer un serveur Spring sur le port 8082 qui permet des interaction de type CRUD sur l'url http://localhost:8082.
- L'url http://localhost:8089 permet de se connecter à la page d'acceuil Symphony si le serveur Spring est lancé

---
## Installation

- Lancer le fichier ``docker-compose.yml``. Les fichiers ``docker-compose.yml`` et ``Dockerfile-php`` sont consus pour être utilisé dans un dossier surjacent à ce dossier (>tp-eocdrive-2).
- Activer vos conter docker avec par exemple la commande :
```
docker compose up -d
```

- Lancer le fichier ``src/main/java/fr/dawan/formation/SpringBoot/AppSping.java`` pour lancer le serveur Backend Java Spring

- Aller sur l'url http://localhost:8089/ pour accèder à la page en Frontend

- Utiliser ces commandes pour renter dans le container PHP de docker et rendre le directory Symphony editable :
```
docker exec -it php-app bash
chown -R www-data:www-data var
chmod -R 775 var
```

---

## Auteurs

_*Abel CORREIA*_ et _*Uly AUSTRIE*_





