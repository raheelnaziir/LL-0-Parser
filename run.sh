#!/bin/bash
# ============================================================
# LR(0) Parser Simulator — Build & Run Script (Linux / macOS)
# ============================================================

cd "$(dirname "$0")"

echo "=========================================="
echo "  LR(0) Parser Simulator"
echo "=========================================="

# Check Java
if ! command -v java &> /dev/null; then
    echo "ERROR: Java not found. Please install JDK 11 or later."
    echo "Download from: https://adoptium.net"
    exit 1
fi

JAVA_VER=$(java -version 2>&1 | head -1 | grep -oP '(?<=version ")[^"]+' | cut -d. -f1)
echo "Java version: $(java -version 2>&1 | head -1)"

# Option 1: Run from prebuilt JAR
if [ -f "LR0ParserSimulator.jar" ]; then
    echo "Running from JAR..."
    java -jar LR0ParserSimulator.jar
    exit 0
fi

# Option 2: Compile from source
echo "Compiling from source..."
mkdir -p out

find src -name "*.java" | xargs javac -d out
if [ $? -ne 0 ]; then
    echo "ERROR: Compilation failed."
    exit 1
fi

echo "Compilation successful!"
echo "Launching application..."
java -cp out lr0parser.Main
