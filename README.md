# 🏠 Système de Gestion Immobilière

Projet de Master en Sécurité Informatique - Université de Tunis El Manar.

## 📝 Présentation du Projet
Cette application est une plateforme complète de gestion immobilière permettant la mise en relation entre agents immobiliers et clients potentiels. Ce projet met l'accent sur le développement Full-Stack avec Spring Boot et l'intégration de mesures de sécurité robustes.

## 🚀 Fonctionnalités Principales

### 👥 Gestion des Utilisateurs
- **Profil Agent :** Publication d'annonces, gestion dynamique des photos, modification des articles et suivi des rendez-vous.
- **Profil Client :** Consultation des biens, messagerie intégrée pour contacter les agents et prise de rendez-vous.

### 🖼️ Gestion Multimédia
- Upload sécurisé de photos pour chaque bien immobilier.
- Association dynamique entre les fichiers images et les annonces en base de données.

### 💬 Communication & Planning
- **Messagerie Interne :** Système de discussion sécurisé entre clients et agents.
- **Rendez-vous :** Workflow de demande, validation et gestion des visites.

## 🔒 Sécurité (Points Clés du Master)
- **Authentification & Autorisation :** Implémentation de **Spring Security**.
- **Protection des Mots de Passe :** Utilisation de l'algorithme **BCrypt** avec salage (Salt) automatique.
- **Contrôle d'Accès :** Vérification de la propriété des objets (Ownership check) pour empêcher la modification d'annonces par des tiers.
- **Intégrité des données :** Protection contre les injections SQL via Spring Data JPA et protection contre les failles XSS.

## 🛠️ Stack Technique
- **Backend :** Java 17, Spring Boot (Data JPA, Security)
- **Frontend :** Thymeleaf, HTML5, CSS3, JavaScript
- **Base de données :** MySQL
- **Gestionnaire de dépendances :** Maven
- **Versionnage :** Git / GitHub

## ⚙️ Installation
1. Clonez le dépôt : `git clone https://github.com/linabenh/agence-immobiliere.git`
2. Configurez votre base de données dans le fichier `src/main/resources/application.properties`.
3. Compilez et lancez : `mvn spring-boot:run`
