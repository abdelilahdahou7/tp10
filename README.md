# TP 10: Client Mobile Android pour Microservices

![App Screenshot](capture.png)

Application Android native développée pour consommer les services REST de gestion de comptes bancaires (TP8).

## Fonctionnalités
- Architecture **MVVM** (Model-View-ViewModel) simplifiée.
- Appel API REST avec **Retrofit 2**.
- Support multi-format : **JSON** (GSON) et **XML** (SimpleXML).
- Affichage dynamique via **RecyclerView**.
- Opérations **CRUD** complètes :
    - Liste des comptes (GET)
    - Ajout de compte (POST)
    - Modification de compte (PUT)
    - Suppression de compte (DELETE)
- Interface de configuration (Choix du format JSON/XML).

## Prérequis Backend
Le service `bank-account-service` doit être lancé sur le port **8080**.
L'application Android est configurée pour attaquer `http://10.0.2.2:8080` (alias localhost de l'émulateur).

## Configuration
Le projet utilise :
- `Retrofit` pour le networking.
- `GSON` pour la sérialisation JSON.
- `SimpleXML` pour la sérialisation XML.
- `RecyclerView` pour l'affichage des listes.

## Installation
Ouvrir le projet dans **Android Studio** et laisser Gradle se synchroniser.
Lancer sur un émulateur Android (API 24+ recommandé).
