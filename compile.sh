#!/bin/bash
echo "Compilation..."
find src -name "*.java" -exec javac -d build {} +
if [ $? -eq 0 ]; then
    echo "SUCCES"
else
    echo "ERREUR"
fi