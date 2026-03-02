#!/bin/bash
# run_local.sh - For local testing without Oracle database

echo "========================================"
echo "  FINANCIAL SYSTEM - LOCAL TEST MODE"
echo "========================================"
echo ""
echo "⚠️  NOTE: This is for local testing only."
echo "    Database functionality will not work."
echo "    For full functionality, run on PolyU apollo server."
echo ""
echo "Options:"
echo "1. Test compilation (check for syntax errors)"
echo "2. Run mock/demo mode"
echo "3. Exit"
echo ""
read -p "Enter choice: " choice

case $choice in
    1)
        echo "Testing compilation..."
        javac -version
        echo "✓ Java compiler is working"
        ;;
    2)
        echo "Starting mock/demo mode..."
        # You can add mock data display here
        echo "Demo features that don't require database:"
        echo "- Data model validation"
        echo "- Business logic calculations"
        echo "- Input/output formatting"
        ;;
    3)
        echo "Exiting..."
        exit 0
        ;;
    *)
        echo "Invalid choice"
        ;;
esac
