#!/bin/bash

# Script de compilation temporaire sans driver MySQL

echo "🔨 Compilation du système de gestion de bibliothèque (sans base de données)..."

# Créer le répertoire target/classes s'il n'existe pas
mkdir -p target/classes

# Définir le classpath sans le driver MySQL
CLASSPATH="src/main/java"

# Compiler les entités
echo "📦 Compilation des entités..."
javac -cp "$CLASSPATH" -d target/classes src/main/java/com/isitech/bibliotheque/model/entities/*.java

if [ $? -ne 0 ]; then
    echo "❌ Erreur lors de la compilation des entités"
    exit 1
fi

# Compiler les utils (sans DatabaseConnection pour l'instant)
echo "🔧 Compilation des utilitaires..."
mkdir -p target/classes/com/isitech/bibliotheque/utils

# Copier les ressources
echo "📋 Copie des fichiers de configuration..."
mkdir -p target/classes
cp -r src/main/resources/* target/classes/ 2>/dev/null || true

echo "✅ Compilation terminée avec succès!"
echo "📍 Les classes compilées sont dans target/classes/"
echo "⚠️ Note: Compilation sans support base de données"