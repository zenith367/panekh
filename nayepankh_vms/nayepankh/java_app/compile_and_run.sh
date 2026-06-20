#!/bin/bash
# NayePankh Foundation — Java App Build Script
echo "🕊️  NayePankh Foundation — Volunteer Management System (Java)"
echo "─────────────────────────────────────────────────────────────"
echo "Compiling…"
javac VolunteerManagementSystem.java
if [ $? -eq 0 ]; then
    echo "✅ Compilation successful!"
    echo "Launching application…"
    java VolunteerManagementSystem
else
    echo "❌ Compilation failed. Ensure JDK 11+ is installed."
fi
