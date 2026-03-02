package src.services;

import src.models.Customer;
import src.models.Product;
import src.models.OrderDetail;
import java.math.BigDecimal;

/**
 * Service layer for business rule validation
 */
public class ValidationService {
    
    /**
     * Validate customer risk tolerance
     */
    public static boolean isValidRiskTolerance(String risk) {
        return "LOW".equals(risk) || "MEDIUM".equals(risk) || "HIGH".equals(risk);
    }
    
    /**
     * Validate product risk level
     */
    public static boolean isValidRiskLevel(String risk) {
        return isValidRiskTolerance(risk);
    }
    
    /**
     * Validate if customer can purchase product based on risk
     */
    public static boolean validateRiskCompatibility(Customer customer, Product product) {
        if (customer == null || product == null) {
            return false;
        }
        
        String customerRisk = customer.getRiskTolerance();
        String productRisk = product.getRiskLevel();
        
        switch (customerRisk) {
            case "LOW":
                return "LOW".equals(productRisk);
            case "MEDIUM":
                return "LOW".equals(productRisk) || "MEDIUM".equals(productRisk);
            case "HIGH":
                return true; // Can purchase any risk level
            default:
                return false;
        }
    }
    
    /**
     * Validate order detail quantity
     */
    public static boolean validateQuantity(int quantity) {
        return quantity > 0 && quantity <= 10000; // Reasonable upper limit
    }
    
    /**
     * Validate product price
     */
    public static boolean validatePrice(BigDecimal price) {
        return price != null && 
               price.compareTo(BigDecimal.ZERO) >= 0 && 
               price.compareTo(new BigDecimal("1000000")) <= 0; // $1M upper limit
    }
    
    /**
     * Validate customer name
     */
    public static boolean validateCustomerName(String name) {
        return name != null && 
               name.trim().length() >= 2 && 
               name.trim().length() <= 100 &&
               name.matches("^[a-zA-Z0-9\\s\\-\\.,']+$"); // Basic name validation
    }
    
    /**
     * Validate product name
     */
    public static boolean validateProductName(String name) {
        return name != null && 
               name.trim().length() >= 2 && 
               name.trim().length() <= 100;
    }
    
    /**
     * Validate inventory quantity
     */
    public static boolean validateInventoryQuantity(int quantity) {
        return quantity >= 0 && quantity <= 1000000; // Reasonable inventory limits
    }
    
    /**
     * Validate order total amount
     */
    public static boolean validateOrderTotal(BigDecimal total) {
        return total != null && 
               total.compareTo(BigDecimal.ZERO) >= 0 && 
               total.compareTo(new BigDecimal("1000000")) <= 0; // $1M upper limit
    }
    
    /**
     * Validate all order details
     */
    public static boolean validateOrderDetails(OrderDetail detail) {
        return detail != null &&
               validateQuantity(detail.getQuantity()) &&
               validatePrice(detail.getUnitPrice());
    }
    
    /**
     * Get validation error message
     */
    public static String getValidationError(String field, String value) {
        switch (field.toLowerCase()) {
            case "risk":
                return "Risk must be LOW, MEDIUM, or HIGH. Got: " + value;
            case "quantity":
                return "Quantity must be between 1 and 10,000. Got: " + value;
            case "price":
                return "Price must be between $0 and $1,000,000. Got: " + value;
            case "customername":
                return "Customer name must be 2-100 characters with valid characters only.";
            case "productname":
                return "Product name must be 2-100 characters.";
            case "inventory":
                return "Inventory quantity must be between 0 and 1,000,000. Got: " + value;
            default:
                return "Invalid value for field: " + field;
        }
    }
    
    /**
     * Format price for display
     */
    public static String formatPrice(BigDecimal price) {
        if (price == null) return "$0.00";
        return String.format("$%,.2f", price);
    }
    
    /**
     * Format quantity for display
     */
    public static String formatQuantity(int quantity) {
        return String.format("%,d", quantity);
    }
    
    /**
     * Calculate and validate order subtotal
     */
    public static BigDecimal calculateSubtotal(int quantity, BigDecimal unitPrice) {
        if (!validateQuantity(quantity) || !validatePrice(unitPrice)) {
            return BigDecimal.ZERO;
        }
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}