#!/bin/bash

# Script de nettoyage pour le système de gestion de bibliothèque

echo "🧹 Nettoyage du projet..."

# Supprimer les classes compilées
if [ -d "target" ]; then
    rm -rf target/
    echo "✅ Dossier target/ supprimé"
fi

# Supprimer les fichiers .class éventuels
find . -name "*.class" -delete
echo "✅ Fichiers .class supprimés"

echo "🎉 Nettoyage terminé!"