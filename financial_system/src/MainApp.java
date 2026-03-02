package src;

import src.services.CustomerService;
import src.services.OrderService;
import src.services.ReportService;
import src.dao.*;
import java.sql.*;
import java.util.Scanner;

/**
 * Main application class for Financial Order Management System
 */
public class MainApp {
    private static Scanner scanner = new Scanner(System.in);
    private static Connection connection = null;
    private static CustomerService customerService = null;
    private static OrderService orderService = null;
    private static ReportService reportService = null;
    
    public static void main(String[] args) {
        try {
            displayWelcomeMessage();
            
            boolean running = true;
            while (running) {
                if (connection == null || !DatabaseManager.isConnected()) {
                    // Connect to database
                    connection = DatabaseManager.connect();
                    if (connection == null) {
                        System.out.println("Failed to connect to database. Exiting...");
                        break;
                    }
                    
                    // Initialize services
                    customerService = new CustomerService(connection);
                    orderService = new OrderService(connection);
                    reportService = new ReportService(connection);
                    
                    // Check if tables exist
                    if (!DatabaseManager.checkTablesExist()) {
                        System.out.println("\n⚠️  Warning: Some tables may not exist.");
                        System.out.println("Please run the SQL scripts to create tables.");
                        System.out.println("1. sql/01_drop_tables.sql (optional, to clean up)");
                        System.out.println("2. sql/02_create_tables.sql");
                        System.out.println("3. sql/03_insert_data.sql");
                    }
                }
                
                displayMainMenu();
                
                try {
                    int choice = Integer.parseInt(scanner.nextLine().trim());
                    
                    switch (choice) {
                        case 1:
                            customerService.displayMenu();
                            break;
                        case 2:
                            orderService.displayMenu();
                            break;
                        case 3:
                            reportService.displayMenu();
                            break;
                        case 4:
                            runDemoQueries();
                            break;
                        case 5:
                            DatabaseManager.testConnection();
                            break;
                        case 6:
                            System.out.println("\nDisconnecting from database...");
                            DatabaseManager.disconnect();
                            connection = null;
                            System.out.println("Disconnected successfully.");
                            break;
                        case 7:
                            System.out.println("\nExiting Financial System. Goodbye!");
                            running = false;
                            break;
                        default:
                            System.out.println("✗ Invalid choice. Please enter 1-7.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("✗ Invalid input. Please enter a number.");
                }
            }
            
        } catch (Exception e) {
            System.out.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (scanner != null) scanner.close();
            if (connection != null) {
                DatabaseManager.disconnect();
            }
        }
    }
    
    /**
     * Display welcome message
     */
    private static void displayWelcomeMessage() {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("        FINANCIAL ORDER MANAGEMENT SYSTEM");
        System.out.println("        COMP2411 Database Project");
        System.out.println("        Team: DING Ruofan, LIAO Mingtong, LIANG Xinwen, LIU Yubo");
        System.out.println("=".repeat(70));
        System.out.println("A comprehensive system for managing financial products,");
        System.out.println("customer orders, and risk-based portfolio management.");
        System.out.println("=".repeat(70));
    }
    
    /**
     * Display main menu
     */
    private static void displayMainMenu() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("MAIN MENU");
        System.out.println("=".repeat(50));
        System.out.println("1. Customer Management");
        System.out.println("2. Order Management");
        System.out.println("3. Reports & Analytics");
        System.out.println("4. Run Demo Queries");
        System.out.println("5. Test Database Connection");
        System.out.println("6. Disconnect from Database");
        System.out.println("7. Exit System");
        System.out.print("Enter your choice: ");
    }
    
    /**
     * Run demonstration queries
     */
    private static void runDemoQueries() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("DEMONSTRATION QUERIES");
        System.out.println("=".repeat(60));
        
        System.out.println("\nThese queries demonstrate key system functionality:");
        System.out.println("1. Customer Portfolio Analysis");
        System.out.println("2. High-Risk Product Sales");
        System.out.println("3. Monthly Sales Report");
        System.out.println("4. Inventory Status");
        System.out.println("5. Risk Compliance Check");
        System.out.print("\nSelect query to run (1-5, or 0 for all): ");
        
        try {
            int choice = Integer.parseInt(scanner.nextLine().trim());
            
            if (choice == 0) {
                runAllDemoQueries();
            } else {
                runSpecificDemoQuery(choice);
            }
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid input. Please enter a number.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    /**
     * Run all demonstration queries
     */
    private static void runAllDemoQueries() throws SQLException {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("RUNNING ALL DEMONSTRATION QUERIES");
        System.out.println("=".repeat(70));
        
        // Query 1: Customer Portfolio
        System.out.println("\n1. CUSTOMER PORTFOLIO ANALYSIS");
        System.out.println("-".repeat(70));
        runCustomerPortfolioQuery();
        
        // Query 2: High-Risk Products
        System.out.println("\n2. HIGH-RISK PRODUCT SALES");
        System.out.println("-".repeat(70));
        runHighRiskProductsQuery();
        
        // Query 3: Monthly Sales
        System.out.println("\n3. MONTHLY SALES REPORT");
        System.out.println("-".repeat(70));
        runMonthlySalesQuery();
        
        // Query 4: Inventory Status
        System.out.println("\n4. INVENTORY STATUS");
        System.out.println("-".repeat(70));
        runInventoryStatusQuery();
        
        // Query 5: Risk Compliance
        System.out.println("\n5. RISK COMPLIANCE CHECK");
        System.out.println("-".repeat(70));
        runRiskComplianceQuery();
        
        System.out.println("\n" + "=".repeat(70));
        System.out.println("DEMONSTRATION COMPLETE");
        System.out.println("=".repeat(70));
    }
    
    /**
     * Run specific demonstration query
     */
    private static void runSpecificDemoQuery(int queryNumber) throws SQLException {
        switch (queryNumber) {
            case 1:
                runCustomerPortfolioQuery();
                break;
            case 2:
                runHighRiskProductsQuery();
                break;
            case 3:
                runMonthlySalesQuery();
                break;
            case 4:
                runInventoryStatusQuery();
                break;
            case 5:
                runRiskComplianceQuery();
                break;
            default:
                System.out.println("✗ Invalid query number. Please enter 1-5.");
        }
    }
    
    /**
     * Run customer portfolio query
     */
    private static void runCustomerPortfolioQuery() throws SQLException {
        OrderDAO orderDAO = new OrderDAO(connection);
        System.out.println("Showing top 5 customers by investment:");
        System.out.println("-".repeat(80));
        
        var topCustomers = orderDAO.getTopCustomersByOrders(5);
        System.out.printf("%-10s %-20s %-10s %-15s %-15s %-15s\n", 
            "ID", "Name", "Risk", "Orders", "Total Spent", "Avg Order");
        System.out.println("-".repeat(80));
        
        for (var row : topCustomers) {
            System.out.printf("%-10d %-20s %-10s %-15d $%-14.2f $%-14.2f\n",
                (int) row[0],
                ((String) row[1]).length() > 20 ? ((String) row[1]).substring(0, 17) + "..." : (String) row[1],
                (String) row[2],
                (int) row[3],
                (java.math.BigDecimal) row[4],
                (java.math.BigDecimal) row[5]);
        }
    }
    
    /**
     * Run high-risk products query
     */
    private static void runHighRiskProductsQuery() throws SQLException {
        String sql = "SELECT p.product_name, p.risk_level, p.current_price, " +
                    "COUNT(DISTINCT o.customer_id) as customer_count, " +
                    "SUM(od.quantity) as total_units, " +
                    "SUM(od.quantity * od.unit_price) as total_revenue " +
                    "FROM FINANCIALPRODUCT p " +
                    "JOIN ORDER_DETAIL od ON p.product_id = od.product_id " +
                    "JOIN ORDER_TABLE o ON od.order_id = o.order_id " +
                    "WHERE p.risk_level = 'HIGH' " +
                    "GROUP BY p.product_name, p.risk_level, p.current_price " +
                    "ORDER BY total_revenue DESC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            System.out.printf("%-30s %-10s %-15s %-15s %-15s %-15s\n", 
                "Product Name", "Risk", "Price", "Customers", "Units Sold", "Revenue");
            System.out.println("-".repeat(100));
            
            while (rs.next()) {
                System.out.printf("%-30s %-10s $%-14.2f %-15d %-15d $%-14.2f\n",
                    rs.getString("product_name"),
                    rs.getString("risk_level"),
                    rs.getBigDecimal("current_price"),
                    rs.getInt("customer_count"),
                    rs.getInt("total_units"),
                    rs.getBigDecimal("total_revenue"));
            }
        }
    }
    
    /**
     * Run monthly sales query
     */
    private static void runMonthlySalesQuery() throws SQLException {
        OrderDAO orderDAO = new OrderDAO(connection);
        orderDAO.displayMonthlySalesReport();
    }
    
    /**
     * Run inventory status query
     */
    private static void runInventoryStatusQuery() throws SQLException {
        InventoryDAO inventoryDAO = new InventoryDAO(connection);
        inventoryDAO.displayLowStockAlert(20);
    }
    
    /**
     * Run risk compliance query
     */
    private static void runRiskComplianceQuery() throws SQLException {
        String sql = "SELECT " +
                    "c.customer_name, c.risk_tolerance, " +
                    "p.product_name, p.risk_level as product_risk, " +
                    "od.quantity, od.unit_price, " +
                    "CASE " +
                    "  WHEN c.risk_tolerance = 'LOW' AND p.risk_level != 'LOW' THEN 'VIOLATION' " +
                    "  WHEN c.risk_tolerance = 'MEDIUM' AND p.risk_level = 'HIGH' THEN 'VIOLATION' " +
                    "  ELSE 'COMPLIANT' " +
                    "END as status " +
                    "FROM CUSTOMERS c " +
                    "JOIN ORDER_TABLE o ON c.customer_id = o.customer_id " +
                    "JOIN ORDER_DETAIL od ON o.order_id = od.order_id " +
                    "JOIN FINANCIALPRODUCT p ON od.product_id = p.product_id " +
                    "ORDER BY status, c.customer_name";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            System.out.printf("%-20s %-10s %-25s %-10s %-10s %-10s %-10s\n", 
                "Customer", "Cust Risk", "Product", "Prod Risk", "Qty", "Price", "Status");
            System.out.println("-".repeat(105));
            
            int violations = 0;
            int compliant = 0;
            
            while (rs.next()) {
                String status = rs.getString("status");
                if ("VIOLATION".equals(status)) {
                    violations++;
                    System.out.print("⚠️  "); // Warning symbol for violations
                } else {
                    compliant++;
                    System.out.print("   ");
                }
                
                System.out.printf("%-20s %-10s %-25s %-10s %-10d $%-9.2f %-10s\n",
                    rs.getString("customer_name"),
                    rs.getString("risk_tolerance"),
                    rs.getString("product_name"),
                    rs.getString("product_risk"),
                    rs.getInt("quantity"),
                    rs.getBigDecimal("unit_price"),
                    status);
            }
            
            System.out.println("-".repeat(105));
            System.out.println("SUMMARY: " + compliant + " compliant, " + violations + " violations");
            System.out.println("Compliance Rate: " + 
                String.format("%.1f", compliant * 100.0 / (compliant + violations)) + "%");
        }
    }
}