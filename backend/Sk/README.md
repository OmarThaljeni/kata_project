# FT Backend - Hexagonal Auction System

Backend de gestion d'enchères en temps réel conçu avec une **Architecture Hexagonale (Ports & Adapters)**.

Ce projet met l'accent sur la propreté du code (Clean Code), la séparation des responsabilités et l'efficacité des notifications temps réel via **Server-Sent Events (SSE)**.

---

##  Architecture & Design

Le projet respecte strictement le principe d'inversion de dépendance. Le "Cœur" (Domaine) ne dépend de rien, c'est l'Infrastructure qui dépend du Domaine.

### 1. 🟢 Domain (`com.java.kata.ft.domain`)
Le cœur de l'application. Il contient la logique métier pure et les états.
* **Models** : `Auction`, `Customer`, `Bet`.
* **Ports** : Interfaces définissant les contrats (ex: `AuctionRepositoryPort`, `AuctionNotificationPort`).
* **Règle d'or** : 0 Framework, 100% Java pur.

### 2. 🔵 Application (`com.java.kata.ft.application`)
La couche d'orchestration.
* **Services** : `BiddingService`, `AuctionService`.
* Implémente les cas d'utilisation (Use Cases) et dirige le flux de données.

### 3. 🔴 Infrastructure (`com.java.kata.ft.infrastructure`)
Les détails techniques (Frameworks, I/O).
* **Input (Primary)** : REST Controllers (`AuctionController`, `SseController`).
* **Output (Secondary)** :
    * **Persistence** : H2 Database (Mode fichier) via Spring Data JPA.
    * **Notification** : Server-Sent Events (SSE) pour le push temps réel.
* **Config** : Configuration Spring, CORS, Swagger.

---

## Choix Techniques

### Pourquoi Server-Sent Events (SSE) au lieu de WebSockets ?
Pour ce cas d'usage (Mise à jour unilatérale Serveur vers Client), **SSE** a été privilégié car :
* Plus léger et natif au protocole HTTP (pas de handshakes complexes).
* Parfaitement adapté aux flux de mises à jour (Prix, Statut).
* Traverse mieux les pare-feux d'entreprise que les WebSockets.

### Pourquoi un traitement Synchrone (vs RabbitMQ) ?
L'architecture a été simplifiée pour privilégier le retour immédiat à l'utilisateur :
* **Feedback instantané** : Si une règle métier bloque (ex: "Vous menez déjà l'enchère"), l'utilisateur reçoit une erreur `400` immédiate.
* **Simplicité** : Suppression de la complexité infrastructurelle (pas de conteneur Docker requis pour lancer le projet).

---

## Prérequis

* **Java 21** (JDK)
* **Maven** 3.8+

Aucune base de données externe n'est requise (H2 Embedded est utilisé).

---

## Installation & Démarrage

### 1. Cloner et compiler
```bash
git clone <url-du-repo>
cd ft-backend-hexagonal
mvn clean install


#Lancer l'application
mvn spring-boot:run

#API & Documentation
Une fois l'application lancée, vous pouvez accéder à :

Documentation Swagger UI : http://localhost:8080/swagger-ui.html

Console H2 Database : http://localhost:8080/h2-console
