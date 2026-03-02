package src.dao;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for PRODUCTINVENTORY table
 */
public class InventoryDAO {
    private Connection connection;
    
    public InventoryDAO(Connection connection) {
        this.connection = connection;
    }
    
    /**
     * Add or update inventory for a product
     */
    public boolean updateInventory(int productId, int quantity) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM PRODUCTINVENTORY WHERE product_id = ?";
        String updateSql = "UPDATE PRODUCTINVENTORY SET available_quantity = ? WHERE product_id = ?";
        String insertSql = "INSERT INTO PRODUCTINVENTORY (product_id, available_quantity) VALUES (?, ?)";
        
        try (PreparedStatement checkStmt = connection.prepareStatement(checkSql)) {
            checkStmt.setInt(1, productId);
            
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    // Update existing record
                    try (PreparedStatement updateStmt = connection.prepareStatement(updateSql)) {
                        updateStmt.setInt(1, quantity);
                        updateStmt.setInt(2, productId);
                        return updateStmt.executeUpdate() > 0;
                    }
                } else {
                    // Insert new record
                    try (PreparedStatement insertStmt = connection.prepareStatement(insertSql)) {
                        insertStmt.setInt(1, productId);
                        insertStmt.setInt(2, quantity);
                        return insertStmt.executeUpdate() > 0;
                    }
                }
            }
        }
    }
    
    /**
     * Get inventory for a product
     */
    public Integer getInventory(int productId) throws SQLException {
        String sql = "SELECT available_quantity FROM PRODUCTINVENTORY WHERE product_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("available_quantity");
                }
                return 0; // Return 0 if no inventory record exists
            }
        }
    }
    
    /**
     * Increase inventory quantity
     */
    public boolean increaseInventory(int productId, int quantity) throws SQLException {
        String sql = "UPDATE PRODUCTINVENTORY SET available_quantity = available_quantity + ? " +
                    "WHERE product_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, quantity);
            pstmt.setInt(2, productId);
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected == 0) {
                // No existing record, create one
                return updateInventory(productId, quantity);
            }
            return rowsAffected > 0;
        }
    }
    
    /**
     * Decrease inventory quantity (with check)
     */
    public boolean decreaseInventory(int productId, int quantity) throws SQLException {
        // First check if enough inventory exists
        int currentStock = getInventory(productId);
        if (currentStock < quantity) {
            throw new SQLException("Insufficient inventory. Available: " + currentStock + ", Requested: " + quantity);
        }
        
        String sql = "UPDATE PRODUCTINVENTORY SET available_quantity = available_quantity - ? " +
                    "WHERE product_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, quantity);
            pstmt.setInt(2, productId);
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Check if product has sufficient inventory
     */
    public boolean hasSufficientInventory(int productId, int requestedQuantity) throws SQLException {
        int available = getInventory(productId);
        return available >= requestedQuantity;
    }
    
    /**
     * Get all inventory items
     */
    public List<Object[]> getAllInventory() throws SQLException {
        List<Object[]> inventory = new ArrayList<>();
        String sql = "SELECT p.product_id, p.product_name, p.risk_level, p.current_price, " +
                    "COALESCE(i.available_quantity, 0) as available_quantity, " +
                    "(p.current_price * COALESCE(i.available_quantity, 0)) as inventory_value " +
                    "FROM FINANCIALPRODUCT p " +
                    "LEFT JOIN PRODUCTINVENTORY i ON p.product_id = i.product_id " +
                    "ORDER BY p.product_id";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Object[] row = new Object[6];
                row[0] = rs.getInt("product_id");
                row[1] = rs.getString("product_name");
                row[2] = rs.getString("risk_level");
                row[3] = rs.getBigDecimal("current_price");
                row[4] = rs.getInt("available_quantity");
                row[5] = rs.getBigDecimal("inventory_value");
                inventory.add(row);
            }
        }
        return inventory;
    }
    
    /**
     * Get low stock items (below threshold)
     */
    public List<Object[]> getLowStockItems(int threshold) throws SQLException {
        List<Object[]> lowStock = new ArrayList<>();
        String sql = "SELECT p.product_id, p.product_name, p.risk_level, p.current_price, " +
                    "i.available_quantity, " +
                    "(p.current_price * i.available_quantity) as inventory_value " +
                    "FROM FINANCIALPRODUCT p " +
                    "JOIN PRODUCTINVENTORY i ON p.product_id = i.product_id " +
                    "WHERE i.available_quantity <= ? " +
                    "ORDER BY i.available_quantity";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, threshold);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Object[] row = new Object[6];
                    row[0] = rs.getInt("product_id");
                    row[1] = rs.getString("product_name");
                    row[2] = rs.getString("risk_level");
                    row[3] = rs.getBigDecimal("current_price");
                    row[4] = rs.getInt("available_quantity");
                    row[5] = rs.getBigDecimal("inventory_value");
                    lowStock.add(row);
                }
            }
        }
        return lowStock;
    }
    
    /**
     * Get out of stock items
     */
    public List<Object[]> getOutOfStockItems() throws SQLException {
        return getLowStockItems(0);
    }
    
    /**
     * Get inventory statistics
     */
    public String getInventoryStatistics() throws SQLException {
        StringBuilder stats = new StringBuilder();
        String sql = "SELECT " +
                    "COUNT(*) as total_products, " +
                    "COUNT(i.product_id) as stocked_products, " +
                    "SUM(i.available_quantity) as total_units, " +
                    "SUM(p.current_price * COALESCE(i.available_quantity, 0)) as total_value, " +
                    "AVG(i.available_quantity) as avg_stock_level, " +
                    "MIN(i.available_quantity) as min_stock, " +
                    "MAX(i.available_quantity) as max_stock " +
                    "FROM FINANCIALPRODUCT p " +
                    "LEFT JOIN PRODUCTINVENTORY i ON p.product_id = i.product_id";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                stats.append("\n" + "=".repeat(50) + "\n");
                stats.append("INVENTORY STATISTICS\n");
                stats.append("=".repeat(50) + "\n");
                stats.append(String.format("%-25s: %d\n", "Total Products", rs.getInt("total_products")));
                stats.append(String.format("%-25s: %d\n", "Products in Stock", rs.getInt("stocked_products")));
                stats.append(String.format("%-25s: %d units\n", "Total Units", rs.getInt("total_units")));
                stats.append(String.format("%-25s: $%.2f\n", "Total Inventory Value", rs.getBigDecimal("total_value")));
                stats.append(String.format("%-25s: %.1f units\n", "Average Stock Level", rs.getDouble("avg_stock_level")));
                stats.append(String.format("%-25s: %d units\n", "Minimum Stock", rs.getInt("min_stock")));
                stats.append(String.format("%-25s: %d units\n", "Maximum Stock", rs.getInt("max_stock")));
                stats.append("=".repeat(50) + "\n");
            }
        }
        return stats.toString();
    }
    
    /**
     * Get inventory value by risk level
     */
    public List<Object[]> getInventoryValueByRisk() throws SQLException {
        List<Object[]> results = new ArrayList<>();
        String sql = "SELECT p.risk_level, " +
                    "COUNT(p.product_id) as product_count, " +
                    "SUM(COALESCE(i.available_quantity, 0)) as total_units, " +
                    "SUM(p.current_price * COALESCE(i.available_quantity, 0)) as total_value, " +
                    "AVG(COALESCE(i.available_quantity, 0)) as avg_stock_per_product " +
                    "FROM FINANCIALPRODUCT p " +
                    "LEFT JOIN PRODUCTINVENTORY i ON p.product_id = i.product_id " +
                    "GROUP BY p.risk_level " +
                    "ORDER BY p.risk_level";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Object[] row = new Object[5];
                row[0] = rs.getString("risk_level");
                row[1] = rs.getInt("product_count");
                row[2] = rs.getInt("total_units");
                row[3] = rs.getBigDecimal("total_value");
                row[4] = rs.getDouble("avg_stock_per_product");
                results.add(row);
            }
        }
        return results;
    }
    
    /**
     * Get inventory turnover rate (simplified)
     */
    public List<Object[]> getInventoryTurnover() throws SQLException {
        List<Object[]> turnover = new ArrayList<>();
        String sql = "SELECT p.product_id, p.product_name, p.risk_level, " +
                    "COALESCE(i.available_quantity, 0) as current_stock, " +
                    "(SELECT COALESCE(SUM(d.quantity), 0) " +
                    " FROM ORDER_DETAIL d " +
                    " JOIN ORDER_TABLE o ON d.order_id = o.order_id " +
                    " WHERE d.product_id = p.product_id " +
                    " AND o.order_date >= ADD_MONTHS(SYSDATE, -1)) as last_month_sales " +
                    "FROM FINANCIALPRODUCT p " +
                    "LEFT JOIN PRODUCTINVENTORY i ON p.product_id = i.product_id " +
                    "WHERE COALESCE(i.available_quantity, 0) > 0 " +
                    "ORDER BY (SELECT COALESCE(SUM(d.quantity), 0) " +
                    "         FROM ORDER_DETAIL d " +
                    "         JOIN ORDER_TABLE o ON d.order_id = o.order_id " +
                    "         WHERE d.product_id = p.product_id " +
                    "         AND o.order_date >= ADD_MONTHS(SYSDATE, -1)) DESC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Object[] row = new Object[5];
                row[0] = rs.getInt("product_id");
                row[1] = rs.getString("product_name");
                row[2] = rs.getString("risk_level");
                row[3] = rs.getInt("current_stock");
                row[4] = rs.getInt("last_month_sales");
                turnover.add(row);
            }
        }
        return turnover;
    }
    
    /**
     * Display all inventory in formatted table
     */
    public void displayAllInventory() throws SQLException {
        List<Object[]> inventory = getAllInventory();
        
        System.out.println("\n" + "=".repeat(100));
        System.out.println("INVENTORY REPORT");
        System.out.println("=".repeat(100));
        System.out.printf("%-10s %-25s %-10s %-15s %-15s %-20s\n", 
            "Product ID", "Product Name", "Risk", "Price", "Quantity", "Inventory Value");
        System.out.println("-".repeat(100));
        
        BigDecimal totalValue = BigDecimal.ZERO;
        int totalQuantity = 0;
        
        for (Object[] row : inventory) {
            int productId = (int) row[0];
            String productName = (String) row[1];
            String riskLevel = (String) row[2];
            BigDecimal price = (BigDecimal) row[3];
            int quantity = (int) row[4];
            BigDecimal value = (BigDecimal) row[5];
            
            // Truncate long product names
            if (productName.length() > 25) {
                productName = productName.substring(0, 22) + "...";
            }
            
            System.out.printf("%-10d %-25s %-10s $%-14.2f %-15d $%-19.2f\n",
                productId, productName, riskLevel, price, quantity, value);
            
            totalValue = totalValue.add(value);
            totalQuantity += quantity;
        }
        
        System.out.println("=".repeat(100));
        System.out.printf("TOTAL: %d units worth $%.2f\n", totalQuantity, totalValue);
    }
    
    /**
     * Display low stock alert
     */
    public void displayLowStockAlert(int threshold) throws SQLException {
        List<Object[]> lowStock = getLowStockItems(threshold);
        
        if (lowStock.isEmpty()) {
            System.out.println("\n✓ All products have sufficient stock (above " + threshold + " units)");
            return;
        }
        
        System.out.println("\n" + "!".repeat(60));
        System.out.println("LOW STOCK ALERT - Products below " + threshold + " units");
        System.out.println("!".repeat(60));
        System.out.printf("%-10s %-25s %-10s %-15s %-15s %-10s\n", 
            "Product ID", "Product Name", "Risk", "Price", "Quantity", "Status");
        System.out.println("-".repeat(60));
        
        for (Object[] row : lowStock) {
            int productId = (int) row[0];
            String productName = (String) row[1];
            String riskLevel = (String) row[2];
            BigDecimal price = (BigDecimal) row[3];
            int quantity = (int) row[4];
            
            String status;
            if (quantity == 0) {
                status = "OUT OF STOCK!";
            } else if (quantity <= 5) {
                status = "CRITICAL";
            } else {
                status = "LOW";
            }
            
            // Truncate long product names
            if (productName.length() > 25) {
                productName = productName.substring(0, 22) + "...";
            }
            
            System.out.printf("%-10d %-25s %-10s $%-14.2f %-15d %-10s\n",
                productId, productName, riskLevel, price, quantity, status);
        }
        
        System.out.println("!".repeat(60));
        System.out.println("Action required: Please restock these products.");
    }
    
    /**
     * Display inventory value by risk level
     */
    public void displayInventoryByRisk() throws SQLException {
        List<Object[]> byRisk = getInventoryValueByRisk();
        
        System.out.println("\n" + "=".repeat(80));
        System.out.println("INVENTORY VALUE BY RISK LEVEL");
        System.out.println("=".repeat(80));
        System.out.printf("%-15s %-15s %-15s %-20s %-15s\n", 
            "Risk Level", "Products", "Total Units", "Total Value", "Avg Stock/Prod");
        System.out.println("-".repeat(80));
        
        BigDecimal grandTotal = BigDecimal.ZERO;
        int totalProducts = 0;
        int totalUnits = 0;
        
        for (Object[] row : byRisk) {
            String riskLevel = (String) row[0];
            int productCount = (int) row[1];
            int totalUnitsRisk = (int) row[2];
            BigDecimal totalValue = (BigDecimal) row[3];
            double avgStock = (double) row[4];
            
            System.out.printf("%-15s %-15d %-15d $%-19.2f %-15.1f\n",
                riskLevel, productCount, totalUnitsRisk, totalValue, avgStock);
            
            grandTotal = grandTotal.add(totalValue);
            totalProducts += productCount;
            totalUnits += totalUnitsRisk;
        }
        
        System.out.println("=".repeat(80));
        System.out.printf("TOTAL: %d products, %d units, $%.2f value\n", 
            totalProducts, totalUnits, grandTotal);
    }
}