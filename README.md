# 📚 Système de Gestion de Bibliothèque ISITECH

Application Java Swing pour la gestion d'une bibliothèque universitaire développée dans le cadre du TP Swing + JDBC.

## 🎯 Fonctionnalités

### ✅ Fonctionnalités Implémentées
- **📖 Gestion des Livres** : CRUD complet, recherche par titre/auteur/genre
- **👥 Gestion des Étudiants** : CRUD complet, recherche par nom/prénom, gestion des niveaux
- **📚 Gestion des Emprunts** : Système d'emprunt/retour, suivi des statuts
- **🔍 Recherche** : Recherche intégrée dans tous les modules
- **✅ Validation** : Validation des formulaires avec messages d'erreur
- **🎨 Interface** : Interface utilisateur moderne avec onglets

### 📊 Données de Test Incluses
- **5 Livres** : Effective Java, Clean Code, Design Patterns, Java Complete Reference, Spring in Action
- **5 Étudiants** : Pierre Dupont, Marie Martin, Paul Durand, Sophie Leroy, Thomas Moreau
- **3 Emprunts** : Exemples avec différents statuts (en cours, en retard, retourné)

## 🏗️ Architecture

```
src/main/java/com/com.isitech/com.isitech.bibliotheque/
├── model/
│   ├── entities/          # Classes métier (Livre, Etudiant, Emprunt)
│   └── dao/              # Couche d'accès aux données (avec données hardcodées)
├── view/
│   ├── MainWindow.java   # Fenêtre principale
│   └── panels/           # Panneaux d'interface (LivrePanel, EtudiantPanel, EmpruntPanel)
└── main/
    └── BibliothequeMain.java  # Point d'entrée de l'application
```

## 🚀 Installation et Lancement

### Prérequis
- Java 8 ou supérieur
- Système d'exploitation : macOS, Linux, Windows

### Compilation et Lancement

#### Option 1 : Scripts Automatiques (Recommandé)

```bash
# Compiler le projet
./compile.sh

# Lancer l'application
./run.sh

# Nettoyer le projet (optionnel)
./clean.sh
```

#### Option 2 : Commandes Manuelles

```bash
# Créer le dossier de compilation
mkdir -p target/classes

# Compiler les classes dans l'ordre
javac -cp src/main/java -d target/classes src/main/java/com/com.isitech/com.isitech.bibliotheque/model/entities/*.java
javac -cp src/main/java:target/classes -d target/classes src/main/java/com/com.isitech/com.isitech.bibliotheque/model/dao/*.java
javac -cp src/main/java:target/classes -d target/classes src/main/java/com/com.isitech/com.isitech.bibliotheque/view/panels/*.java
javac -cp src/main/java:target/classes -d target/classes src/main/java/com/com.isitech/com.isitech.bibliotheque/view/*.java
javac -cp src/main/java:target/classes -d target/classes src/main/java/com/com.isitech/com.isitech.bibliotheque/main/*.java

# Lancer l'application
java -cp target/classes com.com.isitech.com.isitech.bibliotheque.main.BibliothequeMain
```

## 💻 Utilisation

### Interface Principale
L'application s'ouvre avec une fenêtre à onglets contenant :
- **📚 Livres** : Gestion de la collection de livres
- **👥 Étudiants** : Gestion des étudiants inscrits  
- **📖 Emprunts** : Gestion des emprunts et retours

### Gestion des Livres
- **Ajouter** : Remplir le formulaire et cliquer "Ajouter"
- **Modifier** : Sélectionner une ligne dans le tableau, modifier et cliquer "Modifier"
- **Supprimer** : Sélectionner une ligne et cliquer "Supprimer"
- **Rechercher** : Utiliser le champ de recherche avec filtre par type

### Gestion des Étudiants
- **Ajouter** : Remplir les informations obligatoires (numéro, nom, prénom, email, niveau)
- **Modifier/Supprimer** : Même principe que pour les livres
- **Recherche** : Par nom ou prénom

### Gestion des Emprunts
- **Emprunter** : Sélectionner un livre disponible et un étudiant
- **Retourner** : Sélectionner un emprunt en cours dans le tableau et cliquer "Retourner"
- **Suivi** : Visualisation des statuts et dates

## 🔧 Résolution de Problème

### Le problème principal était :
**Erreur UIManager** : `cannot find symbol: method getSystemLookAndFeel()`
- **Cause** : Mauvais nom de méthode
- **Solution** : Remplacer par `getSystemLookAndFeelClassName()`

### Autres problèmes potentiels :
Si vous rencontrez l'erreur `cannot find symbol` :
1. Vérifiez que vous êtes dans le bon répertoire
2. Utilisez le script `./compile.sh` qui gère l'ordre de compilation
3. Nettoyez avec `./clean.sh` puis recompilez

### Problème de Lancement
Si l'application ne se lance pas :
1. Vérifiez que Java est installé : `java -version`
2. Vérifiez que les classes sont compilées : `ls target/classes/`
3. Utilisez le script `./run.sh`

## 📋 Spécifications Techniques

- **Langage** : Java 8+
- **Interface** : Java Swing
- **Architecture** : Pattern MVC
- **Données** : Stockage en mémoire (hardcodé)
- **Validation** : Côté client avec messages d'erreur
- **Look & Feel** : Système natif (adaptatif selon l'OS)

## 🔄 Évolutions Futures

L'architecture actuelle est prête pour intégrer :
- **Base de données** : Remplacement des DAO hardcodés par JDBC
- **Système d'authentification** : Gestion des utilisateurs
- **Rapports** : Export PDF/Excel
- **Notifications** : Rappels de retard
- **API REST** : Interface web

## 👨‍🎓 Contexte Pédagogique

Ce projet a été développé dans le cadre du :
- **Formation** : RPI (Responsable de Projets Informatiques)
- **École** : ISITECH Lyon
- **Module** : TP Swing + JDBC (Jour 3/4)
- **Objectif** : Maîtrise des interfaces graphiques Java et du pattern MVC

---

**🎉 Bonne utilisation du système de gestion de bibliothèque !**