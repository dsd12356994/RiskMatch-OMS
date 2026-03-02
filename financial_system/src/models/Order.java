package src.models;

import java.sql.Date;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Order model representing ORDER_TABLE
 */
public class Order {
    private int orderId;
    private int customerId;
    private Date orderDate;
    private BigDecimal totalAmount;
    private String orderType;
    private String status;
    
    // Additional information (not directly from table)
    private String customerName;
    private List<OrderDetail> orderDetails;
    
    // Constructors
    public Order() {
        this.orderDetails = new ArrayList<>();
        this.status = "PENDING";
        this.orderType = "STANDARD";
    }
    
    public Order(int orderId, int customerId, Date orderDate, BigDecimal totalAmount) {
        this();
        this.orderId = orderId;
        this.customerId = customerId;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
    }
    
    // Getters and Setters
    public int getOrderId() {
        return orderId;
    }
    
    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }
    
    public int getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }
    
    public Date getOrderDate() {
        return orderDate;
    }
    
    public void setOrderDate(Date orderDate) {
        this.orderDate = orderDate;
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public String getOrderType() {
        return orderType;
    }
    
    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getCustomerName() {
        return customerName;
    }
    
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
    
    public List<OrderDetail> getOrderDetails() {
        return orderDetails;
    }
    
    public void setOrderDetails(List<OrderDetail> orderDetails) {
        this.orderDetails = orderDetails;
    }
    
    public void addOrderDetail(OrderDetail detail) {
        if (orderDetails == null) {
            orderDetails = new ArrayList<>();
        }
        orderDetails.add(detail);
    }
    
    // Business logic methods
    public boolean isPortfolioOrder() {
        return "PORTFOLIO".equals(orderType);
    }
    
    public boolean isStandardOrder() {
        return "STANDARD".equals(orderType);
    }
    
    public boolean isCompleted() {
        return "COMPLETED".equals(status);
    }
    
    public boolean isPending() {
        return "PENDING".equals(status);
    }
    
    public boolean isCancelled() {
        return "CANCELLED".equals(status);
    }
    
    /**
     * Calculate total amount from order details
     */
    public BigDecimal calculateTotal() {
        if (orderDetails == null || orderDetails.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal total = BigDecimal.ZERO;
        for (OrderDetail detail : orderDetails) {
            total = total.add(detail.getSubtotal());
        }
        return total;
    }
    
    /**
     * Get number of items in order
     */
    public int getItemCount() {
        if (orderDetails == null) {
            return 0;
        }
        return orderDetails.size();
    }
    
    /**
     * Get total quantity of all items
     */
    public int getTotalQuantity() {
        if (orderDetails == null) {
            return 0;
        }
        int total = 0;
        for (OrderDetail detail : orderDetails) {
            total += detail.getQuantity();
        }
        return total;
    }
    
    @Override
    public String toString() {
        return String.format("Order[ID=%d, Customer=%d, Date=%s, Total=$%.2f, Type=%s]", 
            orderId, customerId, orderDate, totalAmount, orderType);
    }
    
    /**
     * Display formatted order information
     */
    public void display() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("ORDER INFORMATION");
        System.out.println("=".repeat(50));
        System.out.printf("%-20s: %d\n", "Order ID", orderId);
        System.out.printf("%-20s: %d\n", "Customer ID", customerId);
        if (customerName != null) {
            System.out.printf("%-20s: %s\n", "Customer Name", customerName);
        }
        System.out.printf("%-20s: %s\n", "Order Date", orderDate);
        System.out.printf("%-20s: $%.2f\n", "Total Amount", totalAmount);
        System.out.printf("%-20s: %s\n", "Order Type", orderType);
        System.out.printf("%-20s: %s\n", "Status", status);
        System.out.println("-".repeat(50));
        
        if (orderDetails != null && !orderDetails.isEmpty()) {
            System.out.println("ORDER DETAILS:");
            System.out.println("-".repeat(80));
            System.out.printf("%-6s %-30s %-10s %-12s %-12s\n", 
                "Qty", "Product", "Unit Price", "Subtotal", "Risk");
            System.out.println("-".repeat(80));
            
            for (OrderDetail detail : orderDetails) {
                detail.displayCompact();
            }
            
            System.out.println("-".repeat(80));
            System.out.printf("%68s $%.2f\n", "TOTAL:", calculateTotal());
        } else {
            System.out.println("No order details available.");
        }
        System.out.println("=".repeat(50));
    }
    
    /**
     * Display order in compact format for listings
     */
    public void displayCompact() {
        System.out.printf("Order #%-6d | Date: %-10s | Customer: %-20s | Total: $%-10.2f | %s\n",
            orderId, orderDate, 
            customerName != null ? customerName : "ID:" + customerId,
            totalAmount, status);
    }
}