#!/bin/bash

# Script de compilation pour le système de gestion de bibliothèque

echo "🔨 Compilation du système de gestion de bibliothèque..."

# Créer le répertoire target/classes s'il n'existe pas
mkdir -p target/classes

# Vérifier la présence du driver MySQL
MYSQL_JAR=""
if [ -f "lib/mysql-connector-j-8.0.33.jar" ]; then
    MYSQL_JAR="lib/mysql-connector-j-8.0.33.jar"
    echo "✅ Driver MySQL trouvé: $MYSQL_JAR"
elif [ -f "lib/mysql-connector-java-8.0.33.jar" ]; then
    MYSQL_JAR="lib/mysql-connector-java-8.0.33.jar"
    echo "✅ Driver MySQL trouvé: $MYSQL_JAR"
else
    echo "❌ Driver MySQL non trouvé dans lib/"
    echo "📋 Veuillez télécharger mysql-connector-j-8.0.33.jar dans le dossier lib/"
    exit 1
fi
MYSQL_JAR="lib/mysql-connector-j-8.0.33.jar"

# Définir le classpath avec le driver MySQL
CLASSPATH="src/main/java:$MYSQL_JAR"

# Compiler les entités
echo "📦 Compilation des entités..."
javac -cp "$CLASSPATH" -d target/classes src/com/isitech/bibliotheque/model/entities/*.java

if [ $? -ne 0 ]; then
    echo "❌ Erreur lors de la compilation des entités"
    exit 1
fi

# Compiler les utils
echo "🔧 Compilation des utilitaires..."
javac -cp "$CLASSPATH:target/classes" -d target/classes src/com/isitech/bibliotheque/utils/*.java

if [ $? -ne 0 ]; then
    echo "❌ Erreur lors de la compilation des utilitaires"
    exit 1
fi

# Compiler les DAO
echo "🗄️ Compilation des DAO..."
javac -cp "$CLASSPATH:target/classes" -d target/classes src/com/isitech/bibliotheque/model/dao/*.java

if [ $? -ne 0 ]; then
    echo "❌ Erreur lors de la compilation des DAO"
    exit 1
fi

# Compiler les vues/panels
echo "🖥️ Compilation des panels..."
javac -cp "$CLASSPATH:target/classes" -d target/classes src/com/isitech/bibliotheque/view/panels/*.java

if [ $? -ne 0 ]; then
    echo "❌ Erreur lors de la compilation des panels"
    exit 1
fi

# Compiler la vue principale
echo "🏠 Compilation de la vue principale..."
javac -cp "$CLASSPATH:target/classes" -d target/classes src/com/isitech/bibliotheque/view/*.java

if [ $? -ne 0 ]; then
    echo "❌ Erreur lors de la compilation de la vue principale"
    exit 1
fi

# Compiler la classe principale
echo "🚀 Compilation de la classe principale..."
javac -cp "$CLASSPATH:target/classes" -d target/classes src/com/isitech/bibliotheque/main/*.java

if [ $? -ne 0 ]; then
    echo "❌ Erreur lors de la compilation de la classe principale"
    exit 1
fi

# Compiler les tests
echo "🧪 Compilation des tests..."
javac -cp "$CLASSPATH:target/classes" -d target/classes src/com/isitech/bibliotheque/test/*.java

if [ $? -ne 0 ]; then
    echo "❌ Erreur lors de la compilation des tests"
    exit 1
fi

# Copier les ressources
echo "📋 Copie des fichiers de configuration..."
mkdir -p target/classes
cp -r src/main/resources/* target/classes/ 2>/dev/null || true

echo "✅ Compilation terminée avec succès!"
echo "📍 Les classes compilées sont dans target/classes/"
echo "🎯 Pour lancer l'application : ./run.sh"
echo "🧪 Pour tester la connexion : ./test-connection.sh"