#!/bin/bash
# run.sh - One-click run script for Financial System

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Print colored message
print_message() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

clear
echo "========================================================"
echo "   FINANCIAL ORDER MANAGEMENT SYSTEM"
echo "  COMP2411 Database Project - Running..."
echo "========================================================"
echo ""

# Check current directory
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" &> /dev/null && pwd )"
cd "$SCRIPT_DIR"

print_message "Running from: $SCRIPT_DIR"

# Step 1: Check for Java
print_message "Checking Java installation..."
if ! command -v java &> /dev/null; then
    print_error "Java not found!"
    echo "Please install Java 11 or higher."
    echo "On PolyU apollo server, try:"
    echo "  module load java/11"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -1 | cut -d'"' -f2)
print_success "Java found: $JAVA_VERSION"

# Step 2: Check Oracle environment (for PolyU)
print_message "Checking Oracle environment..."
if [ -z "$ORACLE_HOME" ]; then
    print_warning "ORACLE_HOME not set. Attempting to set Oracle environment..."
    
    # Try PolyU apollo server paths
    if [ -f "/compsoft/app/oracle/dbms.bashrc" ]; then
        source /compsoft/app/oracle/dbms.bashrc
        print_success "Oracle environment loaded from /compsoft/app/oracle/dbms.bashrc"
    elif [ -f "$HOME/.oracle.env" ]; then
        source $HOME/.oracle.env
        print_success "Oracle environment loaded from ~/.oracle.env"
    else
        print_warning "Could not set Oracle environment automatically."
        print_warning "If connection fails, please run:"
        print_warning "  source /compsoft/app/oracle/dbms.bashrc"
        print_warning "Then run this script again."
    fi
else
    print_success "ORACLE_HOME is set: $ORACLE_HOME"
fi

# Step 3: Check for ojdbc8.jar
print_message "Checking for Oracle JDBC driver..."
if [ ! -f "lib/ojdbc8.jar" ]; then
    print_warning "ojdbc8.jar not found in lib/ directory."
    
    # Try to find and copy ojdbc8.jar
    if [ -f "$ORACLE_HOME/jdbc/lib/ojdbc8.jar" ]; then
        print_message "Found ojdbc8.jar at \$ORACLE_HOME. Copying..."
        mkdir -p lib
        cp "$ORACLE_HOME/jdbc/lib/ojdbc8.jar" lib/
        print_success "Copied ojdbc8.jar to lib/"
    elif [ -f "/compsoft/app/oracle/product/19.20.0/dbhome_1/jdbc/lib/ojdbc8.jar" ]; then
        print_message "Found ojdbc8.jar at Oracle installation. Copying..."
        mkdir -p lib
        cp "/compsoft/app/oracle/product/19.20.0/dbhome_1/jdbc/lib/ojdbc8.jar" lib/
        print_success "Copied ojdbc8.jar to lib/"
    else
        print_error "ojdbc8.jar not found!"
        echo "Please download ojdbc8.jar and place it in the lib/ directory."
        echo "Or copy it from: \$ORACLE_HOME/jdbc/lib/ojdbc8.jar"
        exit 1
    fi
else
    print_success "ojdbc8.jar found in lib/"
fi

# Step 4: Check if compilation is needed
print_message "Checking if compilation is needed..."
if [ ! -f "MainApp.class" ] && [ ! -f "bin/MainApp.class" ]; then
    print_warning "No compiled classes found. Compiling..."
    
    if [ -f "compile.sh" ]; then
        chmod +x compile.sh
        ./compile.sh
        if [ $? -ne 0 ]; then
            print_error "Compilation failed!"
            exit 1
        fi
    else
        print_error "compile.sh not found! Attempting manual compilation..."
        
        # Try manual compilation
        mkdir -p models dao services bin
        
        # Find and compile all Java files
        find src -name "*.java" > sources.txt 2>/dev/null
        if [ -s "sources.txt" ]; then
            javac -cp "lib/ojdbc8.jar" -d . @sources.txt
            if [ $? -eq 0 ]; then
                print_success "Manual compilation successful!"
                mv *.class models/*.class dao/*.class services/*.class bin/ 2>/dev/null || true
            else
                print_error "Manual compilation failed!"
                rm -f sources.txt
                exit 1
            fi
            rm -f sources.txt
        else
            print_error "No Java source files found in src/"
            exit 1
        fi
    fi
else
    print_success "Compiled classes found."
fi

# Step 5: Prepare classpath
print_message "Preparing classpath..."
if [ -d "bin" ] && [ -n "$(ls -A bin/ 2>/dev/null)" ]; then
    # Use bin directory if it has classes
    CLASSPATH="lib/ojdbc8.jar:bin"
elif [ -f "FinancialSystem.jar" ]; then
    # Use JAR file if it exists
    CLASSPATH="lib/ojdbc8.jar:FinancialSystem.jar"
else
    # Use current directory
    CLASSPATH="lib/ojdbc8.jar:."
fi

print_success "Classpath set: $CLASSPATH"

# Step 6: Run the application
echo ""
echo "========================================================"
echo "  STARTING FINANCIAL SYSTEM..."
echo "========================================================"
echo ""
echo "System Information:"
echo "-------------------"
echo "Java Version:    $JAVA_VERSION"
if [ ! -z "$ORACLE_HOME" ]; then
    echo "Oracle Home:     $ORACLE_HOME"
fi
echo "Database Server: studora.comp.polyu.edu.hk:1521:dbms"
echo "Username Format: \"student_id\"@dbms (with double quotes)"
echo ""
echo "=" * 50
echo ""

# Set database connection parameters (for reference)
export DB_URL="jdbc:oracle:thin:@studora.comp.polyu.edu.hk:1521:dbms"
export DB_USER_FORMAT='"\d{8,10}[dD]"@dbms'

echo "Important: When prompted for username, use format: \"24103355d\"@dbms"
echo "           (Include the double quotes around your student ID)"
echo ""
echo "Press Enter to continue or Ctrl+C to cancel..."
read

# Run the application
if [ -f "bin/MainApp.class" ]; then
    java -cp "$CLASSPATH" MainApp
elif [ -f "MainApp.class" ]; then
    java -cp "$CLASSPATH" MainApp
elif [ -f "FinancialSystem.jar" ]; then
    java -cp "$CLASSPATH" MainApp
else
    print_error "Could not find MainApp class to run!"
    echo "Try running: ./compile.sh first"
    exit 1
fi

# Save exit code
EXIT_CODE=$?

echo ""
echo "========================================================"
if [ $EXIT_CODE -eq 0 ]; then
    echo "  System exited successfully. Goodbye! "
else
    echo "  System exited with code: $EXIT_CODE"
fi
echo "========================================================"