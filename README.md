# MapApplication

Une application Android pour le suivi de localisation en temps réel utilisant **OSMDroid** et un backend **PHP/MySQL**.

## 📱 Démo

<img src="demo/demo.gif" alt="Démo de l'application" width="400" height="500" />


## 🚀 Fonctionnalités
- **Suivi en temps réel** : Récupère la position GPS (latitude, longitude, altitude) à intervalles réguliers.
- **Envoi au serveur** : Transmet les coordonnées et l'identifiant de l'appareil à une base de données distante via une API PHP.
- **Visualisation sur carte** : Affiche les positions enregistrées sur une carte interactive OpenStreetMap.
- **Marqueurs personnalisés** : Utilise des icônes personnalisées pour marquer les emplacements sur la carte.

## 🛠️ Technologies utilisées
- **Android SDK** (Java)
- **OSMDroid** : Pour l'affichage des cartes OpenStreetMap.
- **Volley** : Pour la gestion des requêtes HTTP (GET/POST).
- **Backend** : Scripts PHP et base de données MySQL.

## ⚙️ Configuration
### Prérequis
- Android Studio Jellyfish ou plus récent.
- Un serveur local (ex: XAMPP/WAMP) pour héberger les scripts PHP.

### Installation du Backend
1. Placez vos scripts PHP (`createPosition.php`, `getPosition.php`) dans votre dossier `htdocs`.
2. Assurez-vous que l'URL dans `MainActivity.java` et `GoogleMapActivity.java` pointe vers l'adresse IP correcte de votre serveur (par défaut `10.0.2.2` pour l'émulateur Android).

## 🔒 Permissions
L'application nécessite les permissions suivantes :
- `ACCESS_FINE_LOCATION`
- `INTERNET`
- `READ_PHONE_STATE`

---
*Projet développé dans le cadre d'un apprentissage sur la géolocalisation Android.*
