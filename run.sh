#!/bin/bash
# SDISS - Quick Start Script for Linux/Mac
# Compiles and runs the SDISS project

echo ""
echo "═══════════════════════════════════════════════════════════"
echo "   SDISS - Silent Distress & Intent Signaling System"
echo "═══════════════════════════════════════════════════════════"
echo ""

# Check if bin directory exists, create if not
if [ ! -d "bin" ]; then
    echo "Creating bin directory..."
    mkdir bin
fi

echo "Compiling Java source files..."
javac -d bin src/sdiss/*.java src/sdiss/model/*.java src/sdiss/parser/*.java src/sdiss/evaluator/*.java src/sdiss/ui/*.java

if [ $? -ne 0 ]; then
    echo ""
    echo "❌ Compilation failed! Please check for errors."
    exit 1
fi

echo "✓ Compilation successful!"
echo ""
echo "Starting SWW..."
echo "TIP: Select option 2 to use keyboard input (press spacebar!)"
echo "───────────────────────────────────────────────────────────"
echo ""

java -cp bin sdiss.Main

echo ""
echo "═══════════════════════════════════════════════════════════"
echo "   Thanks for using SWW!"
echo "═══════════════════════════════════════════════════════════"

