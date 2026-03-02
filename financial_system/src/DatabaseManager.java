package src;

import java.sql.*;
import java.io.Console;

/**
 * Database connection manager for Oracle database
 * Handles connection, disconnection, and basic database operations
 */
public class DatabaseManager {
    private static Connection connection = null;
    private static String currentUser = null;
    
    /**
     * Establish connection to Oracle database
     * @return Connection object or null if failed
     */
    public static Connection connect() {
        if (connection != null) {
            return connection;
        }
        
        try {
            Console console = System.console();
            if (console == null) {
                System.out.println("Error: No console available");
                return null;
            }
            
            System.out.println("\n" + "=".repeat(50));
            System.out.println("  FINANCIAL ORDER MANAGEMENT SYSTEM");
            System.out.println("  Database Connection Setup");
            System.out.println("=".repeat(50));
            
            // Get credentials
            System.out.print("\nEnter Oracle username (e.g., \"24103355d\"@dbms): ");
            String username = console.readLine().trim();
            
            System.out.print("Enter password: ");
            char[] passwordChars = console.readPassword();
            String password = new String(passwordChars);
            
            currentUser = username.replace("@dbms", "").replace("\"", "");
            
            // Load Oracle JDBC driver
            Class.forName("oracle.jdbc.driver.OracleDriver");
            
            // Connection URL for PolyU Oracle
            String url = "jdbc:oracle:thin:@studora.comp.polyu.edu.hk:1521:dbms";
            
            // Establish connection
            connection = DriverManager.getConnection(url, username, password);
            
            // Test connection
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT 'Connected successfully' as status FROM DUAL");
            if (rs.next()) {
                System.out.println("\n✓ Database connected successfully!");
                System.out.println("User: " + currentUser);
                System.out.println("Server: studora.comp.polyu.edu.hk");
            }
            
            rs.close();
            stmt.close();
            
            // Set connection properties
            connection.setAutoCommit(false); // We'll manage transactions manually
            
            return connection;
            
        } catch (ClassNotFoundException e) {
            System.out.println("\n✗ Oracle JDBC Driver not found!");
            System.out.println("Please ensure ojdbc8.jar is in the lib/ directory");
            return null;
        } catch (SQLException e) {
            System.out.println("\n✗ Database connection failed!");
            System.out.println("Error: " + e.getMessage());
            System.out.println("Error Code: " + e.getErrorCode());
            return null;
        }
    }
    
    /**
     * Get current database connection
     */
    public static Connection getConnection() {
        if (connection == null) {
            System.out.println("No active connection. Please connect first.");
        }
        return connection;
    }
    
    /**
     * Get current username
     */
    public static String getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Commit current transaction
     */
    public static void commit() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.commit();
                System.out.println("✓ Transaction committed successfully");
            }
        } catch (SQLException e) {
            System.out.println("Error committing transaction: " + e.getMessage());
        }
    }
    
    /**
     * Rollback current transaction
     */
    public static void rollback() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.rollback();
                System.out.println("✓ Transaction rolled back");
            }
        } catch (SQLException e) {
            System.out.println("Error rolling back transaction: " + e.getMessage());
        }
    }
    
    /**
     * Close database connection
     */
    public static void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                // Commit any pending changes
                if (!connection.getAutoCommit()) {
                    connection.commit();
                }
                connection.close();
                System.out.println("\n✓ Database connection closed");
                connection = null;
                currentUser = null;
            }
        } catch (SQLException e) {
            System.out.println("Error closing connection: " + e.getMessage());
        }
    }
    
    /**
     * Check if connection is active
     */
    public static boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
    
    /**
     * Execute a simple query (for testing)
     */
    public static void testConnection() {
        if (!isConnected()) {
            System.out.println("Not connected to database");
            return;
        }
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(
                "SELECT TO_CHAR(SYSDATE, 'YYYY-MM-DD HH24:MI:SS') as current_time, " +
                "USER as current_user FROM DUAL"
            );
            
            if (rs.next()) {
                System.out.println("\nDatabase Status:");
                System.out.println("Current Time: " + rs.getString("current_time"));
                System.out.println("Current User: " + rs.getString("current_user"));
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            System.out.println("Test query failed: " + e.getMessage());
        }
    }
    
    /**
     * Check if required tables exist
     */
    public static boolean checkTablesExist() {
        if (!isConnected()) {
            return false;
        }
        
        String[] requiredTables = {"CUSTOMERS", "FINANCIALPRODUCT", "PRODUCTINVENTORY", "ORDER_TABLE", "ORDER_DETAIL"};
        int foundCount = 0;
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(
                "SELECT table_name FROM user_tables " +
                "WHERE table_name IN ('CUSTOMERS', 'FINANCIALPRODUCT', 'PRODUCTINVENTORY', 'ORDER_TABLE', 'ORDER_DETAIL')"
            );
            
            System.out.println("\nChecking database tables...");
            while (rs.next()) {
                System.out.println("✓ Found table: " + rs.getString("table_name"));
                foundCount++;
            }
            
            rs.close();
            stmt.close();
            
            if (foundCount == requiredTables.length) {
                System.out.println("✓ All required tables exist");
                return true;
            } else {
                System.out.println("✗ Missing " + (requiredTables.length - foundCount) + " table(s)");
                System.out.println("Please run the SQL scripts to create tables");
                return false;
            }
            
        } catch (SQLException e) {
            System.out.println("Error checking tables: " + e.getMessage());
            return false;
        }
    }
}