# 🌿 Système Lindenmayer (L-System) - Interpréteur 2D/3D

Projet réalisé dans le cadre du module de Conception Logicielle (S2). 
Cette application permet de générer et de visualiser des structures fractales (plantes, courbes) en utilisant les règles de réécriture de Lindenmayer.

##  L'Équipe (Groupe 1)
* **Amen ATTIOGBE** (@attiogb251) - [Rôle : Moteur de réécriture, ajout des tests, Aide pour le 3D]
* **Mamadou SALIOU** - [Rôle : Moteur de réécriture, Rapport du projet, Document de la présentation, Aide pour le rendu 2D et 3D]
* **Boris AMOUSSOU** - [Rôle : Réalisation de l'interface]
* **Mohamed DIABY** - [Rôle : Réalisation de l'interface]

## 🚀 Fonctionnalités
- **Interpréteur complet** : Gestion des symboles terminaux (`F`, `f`, `+`, `-`, `&`, `^`, `\\`, `/`, `|`, `[`, `]`).
- **Mode 2D et 3D** : Visualisation classique et moteur 3D (JavaFX 3D).
- **Systèmes Stochastiques** : Support des probabilités pour des rendus plus naturels.
- **Lecture de fichiers** : Import de fichiers `.lsys` personnalisés.
- **Export Javadoc** : Documentation technique complète générée automatiquement.

## 🛠️ Installation et Lancement

### Prérequis
* Java 21
* Maven 3.x

### Compiler le projet

mvn clean compile

### Exécuter le projet

mvn javafx:run

### La javadoc

mvn javadoc:javadoc
open target/reports/apidocs/index.html : pour  visualiser la javadoc

### Lancer les tests

mvn test

NB: Pour éxécuter ces commandes, il faut se placer sur la racine du projet