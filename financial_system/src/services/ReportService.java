package src.services;

import src.dao.CustomerDAO;
import src.dao.ProductDAO;
import src.dao.OrderDAO;
import src.dao.InventoryDAO;
import java.sql.*;
import java.util.List;
import java.util.Scanner;

/**
 * Service layer for reporting and analytics
 */
public class ReportService {
    private CustomerDAO customerDAO;
    private ProductDAO productDAO;
    private OrderDAO orderDAO;
    private InventoryDAO inventoryDAO;
    private Scanner scanner;
    
    public ReportService(Connection connection) {
        this.customerDAO = new CustomerDAO(connection);
        this.productDAO = new ProductDAO(connection);
        this.orderDAO = new OrderDAO(connection);
        this.inventoryDAO = new InventoryDAO(connection);
        this.scanner = new Scanner(System.in);
    }
    
    /**
     * Generate comprehensive business report
     */
    public void generateBusinessReport() {
        try {
            System.out.println("\n" + "=".repeat(80));
            System.out.println("COMPREHENSIVE BUSINESS REPORT");
            System.out.println("=".repeat(80));
            
            // Customer Statistics
            System.out.println("\n1. CUSTOMER OVERVIEW");
            System.out.println("-".repeat(80));
            String customerStats = customerDAO.getCustomerRiskDistribution();
            System.out.println(customerStats);
            
            // Product Statistics
            System.out.println("\n2. PRODUCT OVERVIEW");
            System.out.println("-".repeat(80));
            System.out.println(productDAO.getProductStatistics());
            
            // Order Statistics
            System.out.println("\n3. SALES OVERVIEW");
            System.out.println("-".repeat(80));
            System.out.println(orderDAO.getOrderStatistics());
            
            // Inventory Statistics
            System.out.println("\n4. INVENTORY OVERVIEW");
            System.out.println("-".repeat(80));
            System.out.println(inventoryDAO.getInventoryStatistics());
            
            // Risk Analysis
            System.out.println("\n5. RISK ANALYSIS");
            System.out.println("-".repeat(80));
            generateRiskAnalysis();
            
            // Performance Metrics
            System.out.println("\n6. PERFORMANCE METRICS");
            System.out.println("-".repeat(80));
            generatePerformanceMetrics();
            
            System.out.println("\n" + "=".repeat(80));
            System.out.println("END OF REPORT");
            System.out.println("=".repeat(80));
            
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    /**
     * Generate risk analysis report
     */
    private void generateRiskAnalysis() throws SQLException {
        // Product risk distribution
        System.out.println("Product Risk Distribution:");
        productDAO.displayRiskDistribution();
        
        System.out.println("\nCustomer Risk Exposure:");
        String sql = "SELECT c.risk_tolerance, " +
                    "COUNT(DISTINCT c.customer_id) as customer_count, " +
                    "COUNT(DISTINCT o.order_id) as order_count, " +
                    "SUM(o.total_amount) as total_spent " +
                    "FROM CUSTOMERS c " +
                    "LEFT JOIN ORDER_TABLE o ON c.customer_id = o.customer_id " +
                    "GROUP BY c.risk_tolerance " +
                    "ORDER BY c.risk_tolerance";
        
        try (Statement stmt = customerDAO.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            System.out.printf("%-15s %-15s %-15s %-20s\n", 
                "Risk Tolerance", "Customers", "Orders", "Total Spent");
            System.out.println("-".repeat(65));
            
            while (rs.next()) {
                System.out.printf("%-15s %-15d %-15d $%-19.2f\n",
                    rs.getString("risk_tolerance"),
                    rs.getInt("customer_count"),
                    rs.getInt("order_count"),
                    rs.getBigDecimal("total_spent"));
            }
        }
        
        // Risk compliance check
        System.out.println("\nRisk Compliance Status:");
        sql = "SELECT " +
              "SUM(CASE WHEN c.risk_tolerance = 'LOW' AND p.risk_level != 'LOW' THEN 1 ELSE 0 END) as low_violations, " +
              "SUM(CASE WHEN c.risk_tolerance = 'MEDIUM' AND p.risk_level = 'HIGH' THEN 1 ELSE 0 END) as medium_violations, " +
              "COUNT(*) as total_transactions " +
              "FROM ORDER_DETAIL od " +
              "JOIN ORDER_TABLE o ON od.order_id = o.order_id " +
              "JOIN CUSTOMERS c ON o.customer_id = c.customer_id " +
              "JOIN FINANCIALPRODUCT p ON od.product_id = p.product_id";
        
        try (Statement stmt = customerDAO.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                int lowViolations = rs.getInt("low_violations");
                int mediumViolations = rs.getInt("medium_violations");
                int totalTransactions = rs.getInt("total_transactions");
                int violations = lowViolations + mediumViolations;
                
                System.out.println("Total Transactions: " + totalTransactions);
                System.out.println("Risk Violations: " + violations + " (" + 
                    String.format("%.1f", violations * 100.0 / totalTransactions) + "%)");
                System.out.println("  - Low risk customer violations: " + lowViolations);
                System.out.println("  - Medium risk customer violations: " + mediumViolations);
                System.out.println("Compliance Rate: " + 
                    String.format("%.1f", (totalTransactions - violations) * 100.0 / totalTransactions) + "%");
            }
        }
    }
    
    /**
     * Generate performance metrics
     */
    private void generatePerformanceMetrics() throws SQLException {
        // Customer acquisition metrics
        String sql = "SELECT " +
                    "(SELECT COUNT(*) FROM CUSTOMERS) as total_customers, " +
                    "(SELECT COUNT(DISTINCT customer_id) FROM ORDER_TABLE) as active_customers, " +
                    "ROUND((SELECT COUNT(DISTINCT customer_id) FROM ORDER_TABLE) * 100.0 / " +
                    "NULLIF((SELECT COUNT(*) FROM CUSTOMERS), 0), 2) as activation_rate, " +
                    "(SELECT AVG(total_amount) FROM ORDER_TABLE WHERE total_amount > 0) as avg_order_value, " +
                    "(SELECT COUNT(*) / NULLIF(COUNT(DISTINCT customer_id), 0) FROM ORDER_TABLE) as avg_orders_per_customer " +
                    "FROM DUAL";
        
        try (Statement stmt = customerDAO.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                System.out.println("Customer Metrics:");
                System.out.printf("%-30s: %d\n", "Total Customers", rs.getInt("total_customers"));
                System.out.printf("%-30s: %d\n", "Active Customers", rs.getInt("active_customers"));
                System.out.printf("%-30s: %.1f%%\n", "Activation Rate", rs.getDouble("activation_rate"));
                System.out.printf("%-30s: $%.2f\n", "Average Order Value", rs.getBigDecimal("avg_order_value"));
                System.out.printf("%-30s: %.1f\n", "Average Orders per Customer", rs.getDouble("avg_orders_per_customer"));
            }
        }
        
        // Inventory metrics
        System.out.println("\nInventory Metrics:");
        inventoryDAO.displayInventoryByRisk();
        
        // Sales trends (last 3 months)
        System.out.println("\nRecent Sales Trend (Last 3 Months):");
        sql = "SELECT TO_CHAR(order_date, 'YYYY-MM') as month, " +
              "COUNT(*) as orders, " +
              "SUM(total_amount) as revenue " +
              "FROM ORDER_TABLE " +
              "WHERE order_date >= ADD_MONTHS(SYSDATE, -3) " +
              "GROUP BY TO_CHAR(order_date, 'YYYY-MM') " +
              "ORDER BY month";
        
        try (Statement stmt = customerDAO.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            System.out.printf("%-10s %-15s %-20s\n", "Month", "Orders", "Revenue");
            System.out.println("-".repeat(45));
            
            while (rs.next()) {
                System.out.printf("%-10s %-15d $%-19.2f\n",
                    rs.getString("month"),
                    rs.getInt("orders"),
                    rs.getBigDecimal("revenue"));
            }
        }
    }
    
    /**
     * Generate customer segmentation report
     */
    public void generateCustomerSegmentation() {
        try {
            System.out.println("\n" + "=".repeat(70));
            System.out.println("CUSTOMER SEGMENTATION REPORT");
            System.out.println("=".repeat(70));
            
            String sql = "SELECT " +
                        "CASE " +
                        "  WHEN total_spent = 0 THEN 'Inactive' " +
                        "  WHEN total_spent < 1000 THEN 'Small Spender (<$1k)' " +
                        "  WHEN total_spent < 5000 THEN 'Medium Spender ($1k-$5k)' " +
                        "  WHEN total_spent < 20000 THEN 'Large Spender ($5k-$20k)' " +
                        "  ELSE 'VIP Spender (>$20k)' " +
                        "END as segment, " +
                        "COUNT(*) as customer_count, " +
                        "SUM(total_spent) as segment_revenue, " +
                        "AVG(order_count) as avg_orders, " +
                        "AVG(total_spent) as avg_spent " +
                        "FROM (" +
                        "  SELECT c.customer_id, " +
                        "         COALESCE(SUM(o.total_amount), 0) as total_spent, " +
                        "         COUNT(o.order_id) as order_count " +
                        "  FROM CUSTOMERS c " +
                        "  LEFT JOIN ORDER_TABLE o ON c.customer_id = o.customer_id " +
                        "  GROUP BY c.customer_id" +
                        ") " +
                        "GROUP BY CASE " +
                        "  WHEN total_spent = 0 THEN 'Inactive' " +
                        "  WHEN total_spent < 1000 THEN 'Small Spender (<$1k)' " +
                        "  WHEN total_spent < 5000 THEN 'Medium Spender ($1k-$5k)' " +
                        "  WHEN total_spent < 20000 THEN 'Large Spender ($5k-$20k)' " +
                        "  ELSE 'VIP Spender (>$20k)' " +
                        "END " +
                        "ORDER BY segment_revenue DESC";
            
            try (Statement stmt = customerDAO.getConnection().createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                
                System.out.printf("%-25s %-15s %-20s %-15s %-15s\n", 
                    "Segment", "Customers", "Revenue", "Avg Orders", "Avg Spent");
                System.out.println("-".repeat(90));
                
                int totalCustomers = 0;
                java.math.BigDecimal totalRevenue = java.math.BigDecimal.ZERO;
                
                while (rs.next()) {
                    String segment = rs.getString("segment");
                    int customers = rs.getInt("customer_count");
                    java.math.BigDecimal revenue = rs.getBigDecimal("segment_revenue");
                    double avgOrders = rs.getDouble("avg_orders");
                    double avgSpent = rs.getDouble("avg_spent");
                    
                    System.out.printf("%-25s %-15d $%-19.2f %-15.1f $%-14.2f\n",
                        segment, customers, revenue, avgOrders, avgSpent);
                    
                    totalCustomers += customers;
                    totalRevenue = totalRevenue.add(revenue);
                }
                
                System.out.println("-".repeat(90));
                System.out.printf("TOTAL: %d customers, $%.2f revenue\n", totalCustomers, totalRevenue);
            }
            
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    /**
     * Generate product performance report
     */
    public void generateProductPerformance() {
        try {
            System.out.println("\n" + "=".repeat(90));
            System.out.println("PRODUCT PERFORMANCE REPORT");
            System.out.println("=".repeat(90));
            
            // Get product sales summary
            orderDAO.displayProductSalesSummary();
            
            // Get inventory status
            System.out.println("\n" + "=".repeat(90));
            System.out.println("INVENTORY STATUS");
            System.out.println("=".repeat(90));
            inventoryDAO.displayAllInventory();
            
            // Low stock alert
            System.out.println("\n" + "=".repeat(90));
            System.out.println("LOW STOCK ALERT");
            System.out.println("=".repeat(90));
            inventoryDAO.displayLowStockAlert(10);
            
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    /**
     * Generate financial summary
     */
    public void generateFinancialSummary() {
        try {
            System.out.println("\n" + "=".repeat(80));
            System.out.println("FINANCIAL SUMMARY");
            System.out.println("=".repeat(80));
            
            // Get all financial data
            String sql = "SELECT " +
                        "(SELECT SUM(total_amount) FROM ORDER_TABLE) as total_revenue, " +
                        "(SELECT SUM(p.current_price * COALESCE(i.available_quantity, 0)) " +
                        " FROM FINANCIALPRODUCT p " +
                        " LEFT JOIN PRODUCTINVENTORY i ON p.product_id = i.product_id) as inventory_value, " +
                        "(SELECT COUNT(*) FROM CUSTOMERS) as customer_count, " +
                        "(SELECT COUNT(*) FROM ORDER_TABLE) as order_count, " +
                        "(SELECT AVG(total_amount) FROM ORDER_TABLE WHERE total_amount > 0) as avg_order_value, " +
                        "(SELECT MAX(total_amount) FROM ORDER_TABLE) as largest_order " +
                        "FROM DUAL";
            
            try (Statement stmt = customerDAO.getConnection().createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                
                if (rs.next()) {
                    java.math.BigDecimal totalRevenue = rs.getBigDecimal("total_revenue");
                    java.math.BigDecimal inventoryValue = rs.getBigDecimal("inventory_value");
                    int customerCount = rs.getInt("customer_count");
                    int orderCount = rs.getInt("order_count");
                    java.math.BigDecimal avgOrderValue = rs.getBigDecimal("avg_order_value");
                    java.math.BigDecimal largestOrder = rs.getBigDecimal("largest_order");
                    
                    System.out.println("Financial Overview:");
                    System.out.println("-".repeat(80));
                    System.out.printf("%-30s: $%.2f\n", "Total Revenue", totalRevenue);
                    System.out.printf("%-30s: $%.2f\n", "Inventory Value", inventoryValue);
                    System.out.printf("%-30s: $%.2f\n", "Total Assets (Revenue + Inventory)", 
                        totalRevenue.add(inventoryValue));
                    System.out.printf("%-30s: %d\n", "Customer Base", customerCount);
                    System.out.printf("%-30s: %d\n", "Total Orders", orderCount);
                    System.out.printf("%-30s: $%.2f\n", "Average Order Value", avgOrderValue);
                    System.out.printf("%-30s: $%.2f\n", "Largest Single Order", largestOrder);
                    System.out.printf("%-30s: $%.2f\n", "Revenue per Customer", 
                        totalRevenue.divide(java.math.BigDecimal.valueOf(customerCount), 2, java.math.BigDecimal.ROUND_HALF_UP));
                    System.out.printf("%-30s: %.1f\n", "Orders per Customer", 
                        orderCount * 1.0 / customerCount);
                    
                    // Calculate growth metrics if we have historical data
                    System.out.println("\nPerformance Metrics:");
                    System.out.println("-".repeat(80));
                    
                    // Monthly growth
                    sql = "SELECT " +
                         "TO_CHAR(order_date, 'YYYY-MM') as current_month, " +
                         "SUM(total_amount) as current_revenue, " +
                         "LAG(SUM(total_amount)) OVER (ORDER BY TO_CHAR(order_date, 'YYYY-MM')) as previous_revenue " +
                         "FROM ORDER_TABLE " +
                         "GROUP BY TO_CHAR(order_date, 'YYYY-MM') " +
                         "ORDER BY current_month DESC " +
                         "FETCH FIRST 1 ROWS ONLY";
                    
                    try (Statement stmt2 = customerDAO.getConnection().createStatement();
                         ResultSet rs2 = stmt2.executeQuery(sql)) {
                        
                        if (rs2.next()) {
                            java.math.BigDecimal currentRevenue = rs2.getBigDecimal("current_revenue");
                            java.math.BigDecimal previousRevenue = rs2.getBigDecimal("previous_revenue");
                            
                            if (previousRevenue != null && previousRevenue.compareTo(java.math.BigDecimal.ZERO) > 0) {
                                double growthRate = (currentRevenue.doubleValue() - previousRevenue.doubleValue()) * 100.0 / previousRevenue.doubleValue();
                                System.out.printf("%-30s: %.1f%%\n", "Monthly Growth Rate", growthRate);
                            }
                        }
                    }
                }
            }
            
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    /**
     * Generate custom report based on user input
     */
    public void generateCustomReport() {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("CUSTOM REPORT GENERATOR");
        System.out.println("=".repeat(70));
        
        System.out.println("\nSelect report type:");
        System.out.println("1. Customer Analysis Report");
        System.out.println("2. Product Performance Report");
        System.out.println("3. Sales Trend Analysis");
        System.out.println("4. Inventory Analysis Report");
        System.out.println("5. Risk Assessment Report");
        System.out.print("Enter your choice: ");
        
        try {
            int choice = Integer.parseInt(scanner.nextLine().trim());
            
            switch (choice) {
                case 1:
                    generateCustomerSegmentation();
                    break;
                case 2:
                    generateProductPerformance();
                    break;
                case 3:
                    try { orderDAO.displayMonthlySalesReport(); } catch (SQLException e) { System.err.println("显示月度销售报告时出错: " + e.getMessage()); }
                    break;
                case 4:
                    try { inventoryDAO.displayAllInventory(); } catch (SQLException e) { System.err.println("显示库存时出错: " + e.getMessage()); }
                    try { inventoryDAO.displayLowStockAlert(10); } catch (SQLException e) { System.err.println("显示低库存警报时出错: " + e.getMessage()); }
                    break;
                case 5:
                    try {
                        generateRiskAnalysis();
                    } catch (SQLException e) {
                        System.out.println("Database error: " + e.getMessage());
                    }
                    break;
                default:
                    System.out.println("✗ Invalid choice.");
            }
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid input. Please enter a number.");
        }
    }
    
    /**
     * Display report service menu
     */
    public void displayMenu() {
        boolean inMenu = true;
        
        while (inMenu) {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("REPORTS & ANALYTICS");
            System.out.println("=".repeat(50));
            System.out.println("1. Generate Business Report");
            System.out.println("2. Customer Segmentation Report");
            System.out.println("3. Product Performance Report");
            System.out.println("4. Financial Summary");
            System.out.println("5. Custom Report");
            System.out.println("6. Back to Main Menu");
            System.out.print("Enter your choice: ");
            
            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());
                
                switch (choice) {
                    case 1:
                        generateBusinessReport();
                        break;
                    case 2:
                        generateCustomerSegmentation();
                        break;
                    case 3:
                        generateProductPerformance();
                        break;
                    case 4:
                        generateFinancialSummary();
                        break;
                    case 5:
                        generateCustomReport();
                        break;
                    case 6:
                        inMenu = false;
                        System.out.println("Returning to main menu...");
                        break;
                    default:
                        System.out.println("✗ Invalid choice. Please enter 1-6.");
                }
            } catch (NumberFormatException e) {
                System.out.println("✗ Invalid input. Please enter a number.");
            }
        }
    }
}