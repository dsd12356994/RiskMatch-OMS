package src.services;

import src.dao.OrderDAO;
import src.dao.CustomerDAO;
import src.dao.ProductDAO;
import src.dao.InventoryDAO;
import src.models.Order;
import src.models.OrderDetail;
import src.models.Customer;
import src.models.Product;
import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Service layer for order-related operations
 */
public class OrderService {
    private OrderDAO orderDAO;
    private CustomerDAO customerDAO;
    private ProductDAO productDAO;
    private InventoryDAO inventoryDAO;
    private Scanner scanner;
    
    public OrderService(Connection connection) {
        this.orderDAO = new OrderDAO(connection);
        this.customerDAO = new CustomerDAO(connection);
        this.productDAO = new ProductDAO(connection);
        this.inventoryDAO = new InventoryDAO(connection);
        this.scanner = new Scanner(System.in);
    }
    
    /**
     * Create a new order
     */
    public void createOrder() {
        try {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("CREATE NEW ORDER");
            System.out.println("=".repeat(50));
            
            // Step 1: Select customer
            System.out.println("\nStep 1: Select Customer");
            System.out.println("-".repeat(40));
            
            List<Customer> customers = customerDAO.getAllCustomers();
            if (customers.isEmpty()) {
                System.out.println("✗ No customers found. Please register a customer first.");
                return;
            }
            
            System.out.println("Available Customers:");
            for (Customer customer : customers) {
                System.out.printf("ID: %-6d | %-20s | Risk: %s\n",
                    customer.getCustomerId(),
                    customer.getCustomerName(),
                    customer.getRiskTolerance());
            }
            
            System.out.print("\nEnter customer ID: ");
            int customerId = Integer.parseInt(scanner.nextLine().trim());
            
            Customer customer = customerDAO.getCustomerById(customerId);
            if (customer == null) {
                System.out.println("✗ Customer not found with ID: " + customerId);
                return;
            }
            
            System.out.println("Selected customer: " + customer.getCustomerName() + 
                             " (Risk: " + customer.getRiskTolerance() + ")");
            
            // Step 2: Select order type
            System.out.println("\nStep 2: Select Order Type");
            System.out.println("-".repeat(40));
            System.out.println("1. Standard Order");
            System.out.println("2. Portfolio Order (Combined Products)");
            System.out.print("Enter choice: ");
            
            int orderTypeChoice = Integer.parseInt(scanner.nextLine().trim());
            String orderType = (orderTypeChoice == 2) ? "PORTFOLIO" : "STANDARD";
            
            // Step 3: Add products to order
            System.out.println("\nStep 3: Add Products to Order");
            System.out.println("-".repeat(40));
            
            List<OrderDetail> orderDetails = new ArrayList<>();
            boolean addingProducts = true;
            
            while (addingProducts) {
                // Display available products
                System.out.println("\nAvailable Products:");
                List<Product> products = productDAO.getAllProducts();
                
                System.out.printf("%-6s %-25s %-10s %-10s %-10s\n", 
                    "ID", "Product Name", "Risk", "Price", "Stock");
                System.out.println("-".repeat(70));
                
                for (Product product : products) {
                    int stock = inventoryDAO.getInventory(product.getProductId());
                    String stockStatus;
                    if (stock == 0) {
                        stockStatus = "OUT";
                    } else if (stock < 10) {
                        stockStatus = "LOW";
                    } else {
                        stockStatus = String.valueOf(stock);
                    }
                    
                    System.out.printf("%-6d %-25s %-10s $%-9.2f %-10s\n",
                        product.getProductId(),
                        product.getProductName().length() > 25 ? 
                            product.getProductName().substring(0, 22) + "..." : 
                            product.getProductName(),
                        product.getRiskLevel(),
                        product.getCurrentPrice(),
                        stockStatus);
                }
                
                System.out.print("\nEnter product ID (or 0 to finish): ");
                int productId = Integer.parseInt(scanner.nextLine().trim());
                
                if (productId == 0) {
                    if (orderDetails.isEmpty()) {
                        System.out.println("✗ Order must have at least one product.");
                        continue;
                    }
                    addingProducts = false;
                    break;
                }
                
                Product product = productDAO.getProductById(productId);
                if (product == null) {
                    System.out.println("✗ Product not found with ID: " + productId);
                    continue;
                }
                
                // Check risk compatibility
                if (!customer.canPurchaseProduct(product.getRiskLevel())) {
                    System.out.println("✗ Risk violation! Customer with " + customer.getRiskTolerance() + 
                                     " tolerance cannot purchase " + product.getRiskLevel() + " risk product.");
                    System.out.print("Override? (YES/NO): ");
                    String override = scanner.nextLine().trim().toUpperCase();
                    if (!"YES".equals(override)) {
                        continue;
                    }
                }
                
                System.out.print("Enter quantity: ");
                int quantity = Integer.parseInt(scanner.nextLine().trim());
                
                if (quantity <= 0) {
                    System.out.println("✗ Quantity must be greater than 0");
                    continue;
                }
                
                // Check inventory
                if (!inventoryDAO.hasSufficientInventory(productId, quantity)) {
                    int available = inventoryDAO.getInventory(productId);
                    System.out.println("✗ Insufficient inventory. Available: " + available + ", Requested: " + quantity);
                    System.out.print("Continue with available quantity? (YES/NO): ");
                    String continueOption = scanner.nextLine().trim().toUpperCase();
                    if ("YES".equals(continueOption)) {
                        quantity = available;
                        if (quantity == 0) {
                            System.out.println("✗ Product is out of stock.");
                            continue;
                        }
                    } else {
                        continue;
                    }
                }
                
                // Create order detail
                OrderDetail detail = new OrderDetail();
                detail.setProductId(productId);
                detail.setQuantity(quantity);
                detail.setUnitPrice(product.getCurrentPrice());
                detail.setProductName(product.getProductName());
                detail.setProductRiskLevel(product.getRiskLevel());
                
                orderDetails.add(detail);
                System.out.println("✓ Added " + quantity + " x " + product.getProductName() + " to order");
                
                if (orderDetails.size() >= 10) {
                    System.out.println("Maximum 10 products per order reached.");
                    addingProducts = false;
                }
            }
            
            // Step 4: Create order
            System.out.println("\nStep 4: Confirm Order");
            System.out.println("-".repeat(40));
            
            // Calculate totals
            BigDecimal totalAmount = BigDecimal.ZERO;
            int totalQuantity = 0;
            
            System.out.println("\nOrder Summary:");
            System.out.println("-".repeat(80));
            System.out.printf("%-6s %-30s %-10s %-12s %-12s\n", 
                "Qty", "Product", "Risk", "Unit Price", "Subtotal");
            System.out.println("-".repeat(80));
            
            for (OrderDetail detail : orderDetails) {
                BigDecimal subtotal = detail.getSubtotal();
                totalAmount = totalAmount.add(subtotal);
                totalQuantity += detail.getQuantity();
                
                System.out.printf("%6d %-30s %-10s $%-11.2f $%-11.2f\n",
                    detail.getQuantity(),
                    detail.getProductName().length() > 30 ? 
                        detail.getProductName().substring(0, 27) + "..." : 
                        detail.getProductName(),
                    detail.getProductRiskLevel(),
                    detail.getUnitPrice(),
                    subtotal);
            }
            
            System.out.println("-".repeat(80));
            System.out.printf("Total: %d items, $%.2f\n", totalQuantity, totalAmount);
            
            System.out.print("\nConfirm order? (YES/NO): ");
            String confirmation = scanner.nextLine().trim().toUpperCase();
            
            if (!"YES".equals(confirmation)) {
                System.out.println("Order cancelled.");
                return;
            }
            
            // Create the order
            Order order = new Order();
            order.setCustomerId(customerId);
            order.setOrderType(orderType);
            order.setTotalAmount(totalAmount);
            order.setOrderDetails(orderDetails);
            
            // Start transaction
            Connection connection = orderDAO.getConnection();
            connection.setAutoCommit(false);
            
            try {
                // Create order
                if (!orderDAO.createOrder(order)) {
                    throw new SQLException("Failed to create order");
                }
                
                // Update inventory
                for (OrderDetail detail : orderDetails) {
                    inventoryDAO.decreaseInventory(detail.getProductId(), detail.getQuantity());
                }
                
                // Commit transaction
                connection.commit();
                
                System.out.println("\n✓ Order created successfully!");
                System.out.println("Order ID: " + order.getOrderId());
                System.out.println("Order Type: " + order.getOrderType());
                System.out.println("Total Amount: $" + order.getTotalAmount());
                System.out.println("Number of Items: " + orderDetails.size());
                
            } catch (SQLException e) {
                // Rollback on error
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
            
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid input. Please enter a number.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    /**
     * View order details
     */
    public void viewOrder() {
        try {
            System.out.print("\nEnter order ID: ");
            int orderId = Integer.parseInt(scanner.nextLine().trim());
            
            Order order = orderDAO.getOrderById(orderId);
            if (order != null) {
                order.display();
                
                // Show additional information
                System.out.println("\nOrder Analysis:");
                System.out.println("-".repeat(40));
                System.out.println("Order Type: " + (order.isPortfolioOrder() ? "Portfolio" : "Standard"));
                System.out.println("Status: " + order.getStatus());
                System.out.println("Item Count: " + order.getItemCount());
                System.out.println("Total Quantity: " + order.getTotalQuantity());
                System.out.println("Average Item Value: $" + 
                    (order.getItemCount() > 0 ? 
                     order.getTotalAmount().divide(BigDecimal.valueOf(order.getItemCount()), 2, BigDecimal.ROUND_HALF_UP) : 
                     BigDecimal.ZERO));
                
            } else {
                System.out.println("✗ Order not found with ID: " + orderId);
            }
            
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid order ID. Please enter a number.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    /**
     * View orders by customer
     */
    public void viewCustomerOrders() {
        try {
            System.out.print("\nEnter customer ID: ");
            int customerId = Integer.parseInt(scanner.nextLine().trim());
            
            Customer customer = customerDAO.getCustomerById(customerId);
            if (customer == null) {
                System.out.println("✗ Customer not found with ID: " + customerId);
                return;
            }
            
            System.out.println("\nOrders for Customer: " + customer.getCustomerName() + 
                             " (ID: " + customerId + ")");
            System.out.println("-".repeat(80));
            
            List<Order> orders = orderDAO.getOrdersByCustomer(customerId);
            
            if (orders.isEmpty()) {
                System.out.println("No orders found for this customer.");
                return;
            }
            
            System.out.printf("%-10s %-12s %-15s %-20s %-15s\n", 
                "Order ID", "Date", "Order Type", "Items", "Total Amount");
            System.out.println("-".repeat(80));
            
            BigDecimal totalCustomerSpent = BigDecimal.ZERO;
            int totalOrders = 0;
            
            for (Order order : orders) {
                int itemCount = orderDAO.getOrderDetails(order.getOrderId()).size();
                System.out.printf("%-10d %-12s %-15s %-20d $%-14.2f\n",
                    order.getOrderId(),
                    order.getOrderDate().toString(),
                    order.getOrderType(),
                    itemCount,
                    order.getTotalAmount());
                
                totalCustomerSpent = totalCustomerSpent.add(order.getTotalAmount());
                totalOrders++;
            }
            
            System.out.println("-".repeat(80));
            System.out.printf("Total: %d orders, $%.2f spent\n", totalOrders, totalCustomerSpent);
            
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid customer ID. Please enter a number.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    /**
     * View all orders
     */
    public void viewAllOrders() {
        try {
            orderDAO.displayAllOrders();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    /**
     * View order statistics
     */
    public void viewOrderStatistics() {
        try {
            System.out.println(orderDAO.getOrderStatistics());
            
            // Show top customers
            System.out.println("\nTop 5 Customers by Order Value:");
            System.out.println("-".repeat(80));
            System.out.printf("%-10s %-20s %-10s %-15s %-15s %-15s\n", 
                "ID", "Name", "Risk", "Orders", "Total Spent", "Avg Order");
            System.out.println("-".repeat(80));
            
            List<Object[]> topCustomers = orderDAO.getTopCustomersByOrders(5);
            for (Object[] row : topCustomers) {
                int id = (int) row[0];
                String name = (String) row[1];
                String risk = (String) row[2];
                int orderCount = (int) row[3];
                BigDecimal totalSpent = (BigDecimal) row[4];
                BigDecimal avgOrder = (BigDecimal) row[5];
                
                // Truncate long names
                if (name.length() > 20) {
                    name = name.substring(0, 17) + "...";
                }
                
                System.out.printf("%-10d %-20s %-10s %-15d $%-14.2f $%-14.2f\n",
                    id, name, risk, orderCount, totalSpent, avgOrder);
            }
            System.out.println("-".repeat(80));
            
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    /**
     * Cancel an order
     */
    public void cancelOrder() {
        try {
            System.out.print("\nEnter order ID to cancel: ");
            int orderId = Integer.parseInt(scanner.nextLine().trim());
            
            Order order = orderDAO.getOrderById(orderId);
            if (order == null) {
                System.out.println("✗ Order not found with ID: " + orderId);
                return;
            }
            
            if (order.isCancelled()) {
                System.out.println("✗ Order is already cancelled.");
                return;
            }
            
            if (order.isCompleted()) {
                System.out.println("✗ Cannot cancel completed order.");
                return;
            }
            
            System.out.println("\nOrder to cancel:");
            order.display();
            
            System.out.print("\nAre you sure you want to cancel this order? (YES/NO): ");
            String confirmation = scanner.nextLine().trim().toUpperCase();
            
            if (!"YES".equals(confirmation)) {
                System.out.println("Cancellation cancelled.");
                return;
            }
            
            // In a real system, you would update order status to CANCELLED
            // and potentially restore inventory
            System.out.println("✓ Order cancellation logic would be implemented here.");
            System.out.println("(In a real system, inventory would be restored and order status updated)");
            
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid order ID. Please enter a number.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    /**
     * View monthly sales report
     */
    public void viewMonthlySalesReport() {
        try {
            orderDAO.displayMonthlySalesReport();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    /**
     * View product sales summary
     */
    public void viewProductSalesSummary() {
        try {
            orderDAO.displayProductSalesSummary();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    /**
     * Display order service menu
     */
    public void displayMenu() {
        boolean inMenu = true;
        
        while (inMenu) {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("ORDER MANAGEMENT");
            System.out.println("=".repeat(50));
            System.out.println("1. Create New Order");
            System.out.println("2. View Order Details");
            System.out.println("3. View Customer Orders");
            System.out.println("4. View All Orders");
            System.out.println("5. View Order Statistics");
            System.out.println("6. Cancel Order");
            System.out.println("7. View Monthly Sales Report");
            System.out.println("8. View Product Sales Summary");
            System.out.println("9. Back to Main Menu");
            System.out.print("Enter your choice: ");
            
            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());
                
                switch (choice) {
                    case 1:
                        createOrder();
                        break;
                    case 2:
                        viewOrder();
                        break;
                    case 3:
                        viewCustomerOrders();
                        break;
                    case 4:
                        viewAllOrders();
                        break;
                    case 5:
                        viewOrderStatistics();
                        break;
                    case 6:
                        cancelOrder();
                        break;
                    case 7:
                        viewMonthlySalesReport();
                        break;
                    case 8:
                        viewProductSalesSummary();
                        break;
                    case 9:
                        inMenu = false;
                        System.out.println("Returning to main menu...");
                        break;
                    default:
                        System.out.println("✗ Invalid choice. Please enter 1-9.");
                }
            } catch (NumberFormatException e) {
                System.out.println("✗ Invalid input. Please enter a number.");
            }
        }
    }
    
    // Helper method to get connection (for transaction management)
    private Connection getConnection() throws SQLException {
        return orderDAO.getConnection();
    }
}