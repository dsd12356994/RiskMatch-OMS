package src.models;

import java.sql.Date;

/**
 * Customer model representing CUSTOMERS table
 */
public class Customer {
    private int customerId;
    private String customerName;
    private String riskTolerance;
    private Date registrationDate;
    
    // Constructors
    public Customer() {}
    
    public Customer(int customerId, String customerName, String riskTolerance) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.riskTolerance = riskTolerance;
    }
    
    // Getters and Setters
    public int getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }
    
    public String getCustomerName() {
        return customerName;
    }
    
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
    
    public String getRiskTolerance() {
        return riskTolerance;
    }
    
    public void setRiskTolerance(String riskTolerance) {
        this.riskTolerance = riskTolerance;
    }
    
    public Date getRegistrationDate() {
        return registrationDate;
    }
    
    public void setRegistrationDate(Date registrationDate) {
        this.registrationDate = registrationDate;
    }
    
    // Business logic methods
    public boolean canPurchaseHighRisk() {
        return "HIGH".equals(riskTolerance);
    }
    
    public boolean canPurchaseMediumRisk() {
        return "MEDIUM".equals(riskTolerance) || "HIGH".equals(riskTolerance);
    }
    
    public boolean canPurchaseLowRisk() {
        return true; // All customers can purchase low risk products
    }
    
    /**
     * Check if customer can purchase a product with given risk level
     */
    public boolean canPurchaseProduct(String productRiskLevel) {
        switch (riskTolerance) {
            case "LOW":
                return "LOW".equals(productRiskLevel);
            case "MEDIUM":
                return "LOW".equals(productRiskLevel) || "MEDIUM".equals(productRiskLevel);
            case "HIGH":
                return true; // Can purchase any risk level
            default:
                return false;
        }
    }
    
    @Override
    public String toString() {
        return String.format("Customer[ID=%d, Name='%s', Risk='%s']", 
            customerId, customerName, riskTolerance);
    }
    
    /**
     * Display formatted customer information
     */
    public void display() {
        System.out.println("\n" + "=".repeat(40));
        System.out.println("CUSTOMER INFORMATION");
        System.out.println("=".repeat(40));
        System.out.printf("%-20s: %d\n", "Customer ID", customerId);
        System.out.printf("%-20s: %s\n", "Customer Name", customerName);
        System.out.printf("%-20s: %s\n", "Risk Tolerance", riskTolerance);
        if (registrationDate != null) {
            System.out.printf("%-20s: %s\n", "Registration Date", registrationDate);
        }
        System.out.println("=".repeat(40));
    }
}