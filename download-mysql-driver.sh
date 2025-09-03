#!/bin/bash

# Script pour télécharger le driver MySQL Connector/J

echo "📥 Téléchargement du driver MySQL Connector/J..."

# Créer le répertoire lib s'il n'existe pas
mkdir -p lib

# URL de téléchargement du driver MySQL 8.0.33
MYSQL_DRIVER_URL="https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.0.33/mysql-connector-j-8.0.33.jar"
MYSQL_DRIVER_FILE="lib/mysql-connector-java-8.0.33.jar"

# Télécharger le driver
if [ ! -f "$MYSQL_DRIVER_FILE" ]; then
    echo "🔽 Téléchargement de $MYSQL_DRIVER_URL..."
    curl -o "$MYSQL_DRIVER_FILE" "$MYSQL_DRIVER_URL"
    
    if [ $? -eq 0 ]; then
        echo "✅ Driver MySQL téléchargé avec succès dans $MYSQL_DRIVER_FILE"
    else
        echo "❌ Erreur lors du téléchargement du driver MySQL"
        exit 1
    fi
else
    echo "✅ Driver MySQL déjà présent dans $MYSQL_DRIVER_FILE"
fi

echo "🎯 Le driver MySQL est prêt à être utilisé!"
echo "📍 N'oubliez pas d'inclure le fichier JAR dans le classpath lors de la compilation et de l'exécution"