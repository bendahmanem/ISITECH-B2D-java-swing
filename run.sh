#!/bin/bash

# Script de lancement pour le système de gestion de bibliothèque

echo "🚀 Lancement du système de gestion de bibliothèque..."

# Vérifier que les classes sont compilées
if [ ! -d "target/classes" ]; then
    echo "⚠️ Les classes ne sont pas compilées. Lancement de la compilation..."
    ./compile.sh
    if [ $? -ne 0 ]; then
        echo "❌ Erreur lors de la compilation"
        exit 1
    fi
fi

echo "📚 Démarrage de l'application..."
java -cp "target/classes:lib/mariadb-java-client-3.3.2.jar" com.isitech.bibliotheque.main.BibliothequeMain

if [ $? -ne 0 ]; then
    echo "❌ Erreur lors du lancement de l'application"
    exit 1
fi