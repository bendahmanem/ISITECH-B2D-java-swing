#!/bin/bash

# Script pour tester la connexion à la base de données

echo "🧪 Test de connexion à la base de données..."

# Vérifier que les classes sont compilées
if [ ! -d "target/classes" ]; then
    echo "⚠️ Les classes ne sont pas compilées. Lancement de la compilation..."
    ./compile.sh
    if [ $? -ne 0 ]; then
        echo "❌ Erreur lors de la compilation"
        exit 1
    fi
fi

# Lancer le test de connexion
echo "🔌 Test de connexion en cours..."
java -cp "target/classes:lib/mysql-connector-j-8.0.33.jar" com.isitech.bibliotheque.test.TestConnection

if [ $? -ne 0 ]; then
    echo "❌ Erreur lors du test de connexion"
    exit 1
fi