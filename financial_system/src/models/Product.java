package src.models;

import java.math.BigDecimal;

/**
 * Financial Product model representing FINANCIALPRODUCT table
 */
public class Product {
    private int productId;
    private String productName;
    private String riskLevel;
    private BigDecimal currentPrice;
    private String productType;
    private String description;
    
    // Constructors
    public Product() {}
    
    public Product(int productId, String productName, String riskLevel, BigDecimal currentPrice) {
        this.productId = productId;
        this.productName = productName;
        this.riskLevel = riskLevel;
        this.currentPrice = currentPrice;
    }
    
    // Getters and Setters
    public int getProductId() {
        return productId;
    }
    
    public void setProductId(int productId) {
        this.productId = productId;
    }
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public String getRiskLevel() {
        return riskLevel;
    }
    
    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }
    
    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }
    
    public void setCurrentPrice(BigDecimal currentPrice) {
        this.currentPrice = currentPrice;
    }
    
    public String getProductType() {
        return productType;
    }
    
    public void setProductType(String productType) {
        this.productType = productType;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    // Business logic methods
    public boolean isHighRisk() {
        return "HIGH".equals(riskLevel);
    }
    
    public boolean isMediumRisk() {
        return "MEDIUM".equals(riskLevel);
    }
    
    public boolean isLowRisk() {
        return "LOW".equals(riskLevel);
    }
    
    /**
     * Calculate total value for given quantity
     */
    public BigDecimal calculateTotal(int quantity) {
        return currentPrice.multiply(BigDecimal.valueOf(quantity));
    }
    
    /**
     * Get risk level as numeric value for calculations
     */
    public int getRiskNumeric() {
        switch (riskLevel) {
            case "LOW": return 1;
            case "MEDIUM": return 2;
            case "HIGH": return 3;
            default: return 0;
        }
    }
    
    @Override
    public String toString() {
        return String.format("Product[ID=%d, Name='%s', Risk='%s', Price=%.2f]", 
            productId, productName, riskLevel, currentPrice);
    }
    
    /**
     * Display formatted product information
     */
    public void display() {
        System.out.println("\n" + "=".repeat(40));
        System.out.println("PRODUCT INFORMATION");
        System.out.println("=".repeat(40));
        System.out.printf("%-20s: %d\n", "Product ID", productId);
        System.out.printf("%-20s: %s\n", "Product Name", productName);
        System.out.printf("%-20s: %s\n", "Risk Level", riskLevel);
        System.out.printf("%-20s: $%.2f\n", "Current Price", currentPrice);
        if (productType != null) {
            System.out.printf("%-20s: %s\n", "Product Type", productType);
        }
        if (description != null && !description.isEmpty()) {
            System.out.printf("%-20s: %s\n", "Description", description);
        }
        System.out.println("=".repeat(40));
    }
    
    /**
     * Display product in compact format for listings
     */
    public void displayCompact() {
        System.out.printf("ID: %-6d | %-30s | Risk: %-8s | Price: $%-10.2f\n",
            productId, productName, riskLevel, currentPrice);
    }
}