package src.dao;

import src.models.Product;
import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for FINANCIALPRODUCT table
 */
public class ProductDAO {
    private Connection connection;
    
    public ProductDAO(Connection connection) {
        this.connection = connection;
    }
    
    /**
     * Create a new financial product
     */
    public boolean createProduct(Product product) throws SQLException {
        String sql = "INSERT INTO FINANCIALPRODUCT (product_id, product_name, risk_level, current_price) " +
                    "VALUES (product_seq.NEXTVAL, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql, new String[]{"product_id"})) {
            pstmt.setString(1, product.getProductName());
            pstmt.setString(2, product.getRiskLevel());
            pstmt.setBigDecimal(3, product.getCurrentPrice());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Get the generated product_id
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    product.setProductId(rs.getInt(1));
                }
                return true;
            }
            return false;
        }
    }
    
    /**
     * Get product by ID
     */
    public Product getProductById(int productId) throws SQLException {
        String sql = "SELECT product_id, product_name, risk_level, current_price " +
                    "FROM FINANCIALPRODUCT WHERE product_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProduct(rs);
                }
                return null;
            }
        }
    }
    
    /**
     * Get all products
     */
    public List<Product> getAllProducts() throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT product_id, product_name, risk_level, current_price " +
                    "FROM FINANCIALPRODUCT ORDER BY product_id";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        }
        return products;
    }
    
    /**
     * Get products by risk level
     */
    public List<Product> getProductsByRisk(String riskLevel) throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT product_id, product_name, risk_level, current_price " +
                    "FROM FINANCIALPRODUCT WHERE risk_level = ? ORDER BY product_id";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, riskLevel);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
        }
        return products;
    }
    
    /**
     * Get products within price range
     */
    public List<Product> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT product_id, product_name, risk_level, current_price " +
                    "FROM FINANCIALPRODUCT WHERE current_price BETWEEN ? AND ? " +
                    "ORDER BY current_price";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setBigDecimal(1, minPrice);
            pstmt.setBigDecimal(2, maxPrice);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
        }
        return products;
    }
    
    /**
     * Update product information
     */
    public boolean updateProduct(Product product) throws SQLException {
        String sql = "UPDATE FINANCIALPRODUCT SET product_name = ?, risk_level = ?, current_price = ? " +
                    "WHERE product_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, product.getProductName());
            pstmt.setString(2, product.getRiskLevel());
            pstmt.setBigDecimal(3, product.getCurrentPrice());
            pstmt.setInt(4, product.getProductId());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Update product price
     */
    public boolean updateProductPrice(int productId, BigDecimal newPrice) throws SQLException {
        String sql = "UPDATE FINANCIALPRODUCT SET current_price = ? WHERE product_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setBigDecimal(1, newPrice);
            pstmt.setInt(2, productId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Delete product by ID
     */
    public boolean deleteProduct(int productId) throws SQLException {
        String sql = "DELETE FROM FINANCIALPRODUCT WHERE product_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Search products by name (partial match)
     */
    public List<Product> searchProductsByName(String namePattern) throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT product_id, product_name, risk_level, current_price " +
                    "FROM FINANCIALPRODUCT WHERE UPPER(product_name) LIKE UPPER(?) " +
                    "ORDER BY product_name";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, "%" + namePattern + "%");
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
        }
        return products;
    }
    
    /**
     * Get product statistics
     */
    public String getProductStatistics() throws SQLException {
        StringBuilder stats = new StringBuilder();
        String sql = "SELECT " +
                    "COUNT(*) as total_products, " +
                    "COUNT(DISTINCT risk_level) as risk_categories, " +
                    "MIN(current_price) as min_price, " +
                    "MAX(current_price) as max_price, " +
                    "AVG(current_price) as avg_price, " +
                    "SUM(current_price) as total_value " +
                    "FROM FINANCIALPRODUCT";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                stats.append("\n" + "=".repeat(50) + "\n");
                stats.append("PRODUCT STATISTICS\n");
                stats.append("=".repeat(50) + "\n");
                stats.append(String.format("%-25s: %d\n", "Total Products", rs.getInt("total_products")));
                stats.append(String.format("%-25s: %d\n", "Risk Categories", rs.getInt("risk_categories")));
                stats.append(String.format("%-25s: $%.2f\n", "Minimum Price", rs.getBigDecimal("min_price")));
                stats.append(String.format("%-25s: $%.2f\n", "Maximum Price", rs.getBigDecimal("max_price")));
                stats.append(String.format("%-25s: $%.2f\n", "Average Price", rs.getBigDecimal("avg_price")));
                stats.append(String.format("%-25s: $%.2f\n", "Total Portfolio Value", rs.getBigDecimal("total_value")));
                stats.append("=".repeat(50) + "\n");
            }
        }
        return stats.toString();
    }
    
    /**
     * Get product risk distribution
     */
    public List<Object[]> getProductRiskDistribution() throws SQLException {
        List<Object[]> distribution = new ArrayList<>();
        String sql = "SELECT risk_level, COUNT(*) as product_count, " +
                    "AVG(current_price) as avg_price, " +
                    "SUM(current_price) as total_value " +
                    "FROM FINANCIALPRODUCT " +
                    "GROUP BY risk_level " +
                    "ORDER BY risk_level";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Object[] row = new Object[4];
                row[0] = rs.getString("risk_level");
                row[1] = rs.getInt("product_count");
                row[2] = rs.getBigDecimal("avg_price");
                row[3] = rs.getBigDecimal("total_value");
                distribution.add(row);
            }
        }
        return distribution;
    }
    
    /**
     * Get top N products by price
     */
    public List<Product> getTopProductsByPrice(int limit) throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT product_id, product_name, risk_level, current_price " +
                    "FROM FINANCIALPRODUCT ORDER BY current_price DESC FETCH FIRST ? ROWS ONLY";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
        }
        return products;
    }
    
    /**
     * Get products with inventory information
     */
    public List<Object[]> getProductsWithInventory() throws SQLException {
        List<Object[]> results = new ArrayList<>();
        String sql = "SELECT p.product_id, p.product_name, p.risk_level, p.current_price, " +
                    "COALESCE(i.available_quantity, 0) as stock_quantity, " +
                    "(p.current_price * COALESCE(i.available_quantity, 0)) as stock_value " +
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
                row[4] = rs.getInt("stock_quantity");
                row[5] = rs.getBigDecimal("stock_value");
                results.add(row);
            }
        }
        return results;
    }
    
    /**
     * Helper method to map ResultSet to Product object
     */
    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setProductId(rs.getInt("product_id"));
        product.setProductName(rs.getString("product_name"));
        product.setRiskLevel(rs.getString("risk_level"));
        product.setCurrentPrice(rs.getBigDecimal("current_price"));
        return product;
    }
    
    /**
     * Display all products in formatted table
     */
    public void displayAllProducts() throws SQLException {
        List<Product> products = getAllProducts();
        
        System.out.println("\n" + "=".repeat(80));
        System.out.println("FINANCIAL PRODUCTS");
        System.out.println("=".repeat(80));
        System.out.printf("%-10s %-30s %-15s %-15s\n", "ID", "Product Name", "Risk Level", "Current Price");
        System.out.println("-".repeat(80));
        
        for (Product product : products) {
            System.out.printf("%-10d %-30s %-15s $%-14.2f\n",
                product.getProductId(),
                product.getProductName(),
                product.getRiskLevel(),
                product.getCurrentPrice());
        }
        
        System.out.println("=".repeat(80));
        System.out.println("Total products: " + products.size());
    }
    
    /**
     * Display product risk distribution
     */
    public void displayRiskDistribution() throws SQLException {
        List<Object[]> distribution = getProductRiskDistribution();
        
        System.out.println("\n" + "=".repeat(70));
        System.out.println("PRODUCT RISK DISTRIBUTION");
        System.out.println("=".repeat(70));
        System.out.printf("%-15s %-15s %-20s %-20s\n", 
            "Risk Level", "Count", "Average Price", "Total Value");
        System.out.println("-".repeat(70));
        
        BigDecimal grandTotal = BigDecimal.ZERO;
        int totalCount = 0;
        
        for (Object[] row : distribution) {
            String riskLevel = (String) row[0];
            int count = (int) row[1];
            BigDecimal avgPrice = (BigDecimal) row[2];
            BigDecimal totalValue = (BigDecimal) row[3];
            
            System.out.printf("%-15s %-15d $%-19.2f $%-19.2f\n",
                riskLevel, count, avgPrice, totalValue);
            
            totalCount += count;
            grandTotal = grandTotal.add(totalValue);
        }
        
        System.out.println("=".repeat(70));
        System.out.printf("Total: %d products worth $%.2f\n", totalCount, grandTotal);
    }
}