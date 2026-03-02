package src.models;

import java.math.BigDecimal;

/**
 * Order Detail model representing ORDER_DETAIL table
 */
public class OrderDetail {
    private int detailId;
    private int orderId;
    private int productId;
    private int quantity;
    private BigDecimal unitPrice;
    
    // Additional information (not directly from table)
    private String productName;
    private String productRiskLevel;
    private BigDecimal subtotal;
    
    // Constructors
    public OrderDetail() {}
    
    public OrderDetail(int detailId, int orderId, int productId, int quantity, BigDecimal unitPrice) {
        this.detailId = detailId;
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        calculateSubtotal();
    }
    
    // Getters and Setters
    public int getDetailId() {
        return detailId;
    }
    
    public void setDetailId(int detailId) {
        this.detailId = detailId;
    }
    
    public int getOrderId() {
        return orderId;
    }
    
    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }
    
    public int getProductId() {
        return productId;
    }
    
    public void setProductId(int productId) {
        this.productId = productId;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        calculateSubtotal();
    }
    
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        calculateSubtotal();
    }
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public String getProductRiskLevel() {
        return productRiskLevel;
    }
    
    public void setProductRiskLevel(String productRiskLevel) {
        this.productRiskLevel = productRiskLevel;
    }
    
    public BigDecimal getSubtotal() {
        if (subtotal == null) {
            calculateSubtotal();
        }
        return subtotal;
    }
    
    // Business logic methods
    private void calculateSubtotal() {
        if (unitPrice != null && quantity > 0) {
            subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        } else {
            subtotal = BigDecimal.ZERO;
        }
    }
    
    /**
     * Check if this detail is for a high-risk product
     */
    public boolean isHighRisk() {
        return "HIGH".equals(productRiskLevel);
    }
    
    /**
     * Check if quantity is valid (positive)
     */
    public boolean isValidQuantity() {
        return quantity > 0;
    }
    
    /**
     * Check if unit price is valid (non-negative)
     */
    public boolean isValidPrice() {
        return unitPrice != null && unitPrice.compareTo(BigDecimal.ZERO) >= 0;
    }
    
    @Override
    public String toString() {
        return String.format("OrderDetail[ID=%d, Order=%d, Product=%d, Qty=%d, Price=%.2f]", 
            detailId, orderId, productId, quantity, unitPrice);
    }
    
    /**
     * Display formatted order detail information
     */
    public void display() {
        System.out.println("\n" + "-".repeat(40));
        System.out.println("ORDER DETAIL INFORMATION");
        System.out.println("-".repeat(40));
        System.out.printf("%-20s: %d\n", "Detail ID", detailId);
        System.out.printf("%-20s: %d\n", "Order ID", orderId);
        System.out.printf("%-20s: %d\n", "Product ID", productId);
        if (productName != null) {
            System.out.printf("%-20s: %s\n", "Product Name", productName);
        }
        if (productRiskLevel != null) {
            System.out.printf("%-20s: %s\n", "Risk Level", productRiskLevel);
        }
        System.out.printf("%-20s: %d\n", "Quantity", quantity);
        System.out.printf("%-20s: $%.2f\n", "Unit Price", unitPrice);
        System.out.printf("%-20s: $%.2f\n", "Subtotal", getSubtotal());
        System.out.println("-".repeat(40));
    }
    
    /**
     * Display order detail in compact format for listings
     */
    public void displayCompact() {
        String prodName = productName != null ? productName : "Product#" + productId;
        String riskInfo = productRiskLevel != null ? productRiskLevel : "?";
        
        System.out.printf("%6d %-30s $%-10.2f $%-12.2f %-8s\n",
            quantity, 
            prodName.length() > 30 ? prodName.substring(0, 27) + "..." : prodName,
            unitPrice,
            getSubtotal(),
            riskInfo);
    }
}