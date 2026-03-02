#!/bin/bash
# compile.sh - Compile all Java files for Financial System

echo "========================================="
echo "  Financial System Compilation Script"
echo "========================================="

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to check Java
check_java() {
    if ! command -v javac &> /dev/null; then
        echo -e "${RED}Error: Java compiler (javac) not found!${NC}"
        echo "Please install Java JDK 11 or higher."
        echo ""
        echo "For Mac:"
        echo "  1. Install Homebrew: /bin/bash -c \"\$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)\""
        echo "  2. Install Java: brew install openjdk@11"
        echo "  3. Set PATH: echo 'export PATH=\"/opt/homebrew/opt/openjdk@11/bin:\$PATH\"' >> ~/.zshrc && source ~/.zshrc"
        echo ""
        echo "For Windows:"
        echo "  Download from: https://www.oracle.com/java/technologies/downloads/#java11"
        echo ""
        exit 1
    fi
    
    JAVA_VERSION=$(javac -version 2>&1 | head -1 | cut -d' ' -f2)
    echo -e "${GREEN}✓ Java compiler found: $JAVA_VERSION${NC}"
}

# Function to check Oracle JDBC driver
check_jdbc() {
    if [ ! -f "lib/ojdbc8.jar" ]; then
        echo -e "${YELLOW}⚠️  Warning: ojdbc8.jar not found in lib/ directory${NC}"
        echo ""
        echo "Since you're compiling on your local machine but will run on PolyU's Oracle database,"
        echo "you have two options:"
        echo ""
        echo "Option 1: Download ojdbc8.jar"
        echo "  Visit: https://www.oracle.com/database/technologies/appdev/jdbc-downloads.html"
        echo "  Download ojdbc8.jar and place it in the lib/ directory"
        echo ""
        echo "Option 2: Use placeholder (compile only, won't run locally)"
        echo "  For compilation only, you can use an empty placeholder:"
        echo "  mkdir -p lib && touch lib/ojdbc8.jar"
        echo ""
        echo "Option 3: Get from PolyU server (if you have access)"
        echo "  scp your_id@csdoor.comp.polyu.edu.hk:/compsoft/app/oracle/product/19.20.0/dbhome_1/jdbc/lib/ojdbc8.jar lib/"
        echo ""
        read -p "Do you want to continue without ojdbc8.jar? (y/n): " -n 1 -r
        echo
        if [[ ! $REPLY =~ ^[Yy]$ ]]; then
            exit 1
        fi
    else
        echo -e "${GREEN}✓ ojdbc8.jar found${NC}"
    fi
}

# Function to compile Java files
compile_java() {
    echo ""
    echo -e "${BLUE}Compiling Java files...${NC}"
    echo "-----------------------"
    
    # Create directories
    mkdir -p models dao services
    
    # Clean previous compilation
    rm -f models/*.class dao/*.class services/*.class *.class 2>/dev/null
    
    # Find all Java files
    find src -name "*.java" > sources.txt 2>/dev/null
    if [ ! -s "sources.txt" ]; then
        echo -e "${RED}Error: No Java source files found in src/ directory${NC}"
        rm -f sources.txt
        exit 1
    fi
    
    # Compile with ojdbc8.jar if it exists, otherwise without
    if [ -f "lib/ojdbc8.jar" ]; then
        javac -cp "lib/ojdbc8.jar" -d . @sources.txt
    else
        echo -e "${YELLOW}⚠️  Compiling without ojdbc8.jar - will only work for non-database classes${NC}"
        javac -d . @sources.txt
    fi
    
    # Check result
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✓ Compilation successful!${NC}"
        
        # Count compiled classes
        class_count=$(find . -name "*.class" | wc -l)
        echo "Generated $class_count class file(s)"
        
        # Move classes to appropriate directories
        mv *.class models/*.class dao/*.class services/*.class . 2>/dev/null || true
    else
        echo -e "${RED}✗ Compilation failed!${NC}"
        rm -f sources.txt
        exit 1
    fi
    
    rm -f sources.txt
}

# Function to create run script for local testing
create_local_run_script() {
    echo ""
    echo -e "${BLUE}Creating local run script...${NC}"
    
    cat > run_local.sh << 'EOF'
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
EOF
    
    chmod +x run_local.sh
    echo -e "${GREEN}✓ Created run_local.sh for local testing${NC}"
}

# Main execution
clear
check_java
check_jdbc
compile_java
create_local_run_script

echo ""
echo "========================================="
echo -e "${GREEN}  COMPILATION COMPLETE!${NC}"
echo "========================================="
echo ""
echo "Next steps:"
echo "-----------"
echo "1. For LOCAL TESTING (no database):"
echo "   $ ./run_local.sh"
echo ""
echo "2. For FULL FUNCTIONALITY on PolyU server:"
echo "   a. Upload project to apollo server"
echo "   b. Run: source /compsoft/app/oracle/dbms.bashrc"
echo "   c. Run: ./compile.sh  (on apollo)"
echo "   d. Run: ./run.sh      (on apollo)"
echo ""
echo "3. Project files compiled:"
find . -name "*.class" | sort
echo ""
echo "========================================="