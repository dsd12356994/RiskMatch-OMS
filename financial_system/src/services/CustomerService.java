package src.services;

import src.dao.CustomerDAO;
import src.models.Customer;
import java.sql.*;
import java.util.List;
import java.util.Scanner;

/**
 * Service layer for customer-related operations
 */
public class CustomerService {
    private CustomerDAO customerDAO;
    private Scanner scanner;
    
    public CustomerService(Connection connection) {
        this.customerDAO = new CustomerDAO(connection);
        this.scanner = new Scanner(System.in);
    }
    
    /**
     * Register a new customer
     */
    public void registerCustomer() {
        try {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("REGISTER NEW CUSTOMER");
            System.out.println("=".repeat(50));
            
            System.out.print("Enter customer name: ");
            String name = scanner.nextLine().trim();
            
            if (name.isEmpty()) {
                System.out.println("✗ Customer name cannot be empty");
                return;
            }
            
            System.out.print("Enter risk tolerance (LOW/MEDIUM/HIGH): ");
            String risk = scanner.nextLine().trim().toUpperCase();
            
            if (!isValidRiskTolerance(risk)) {
                System.out.println("✗ Invalid risk tolerance. Must be LOW, MEDIUM, or HIGH");
                return;
            }
            
            Customer customer = new Customer();
            customer.setCustomerName(name);
            customer.setRiskTolerance(risk);
            
            if (customerDAO.createCustomer(customer)) {
                System.out.println("\n✓ Customer registered successfully!");
                System.out.println("Customer ID: " + customer.getCustomerId());
                System.out.println("Name: " + customer.getCustomerName());
                System.out.println("Risk Tolerance: " + customer.getRiskTolerance());
            } else {
                System.out.println("✗ Failed to register customer");
            }
            
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    /**
     * View customer details
     */
    public void viewCustomer() {
        try {
            System.out.print("\nEnter customer ID: ");
            int customerId = Integer.parseInt(scanner.nextLine().trim());
            
            Customer customer = customerDAO.getCustomerById(customerId);
            if (customer != null) {
                customer.display();
                
                // Show additional customer statistics
                System.out.println("\nAdditional Information:");
                System.out.println("-".repeat(40));
                System.out.println("Can purchase HIGH risk products: " + (customer.canPurchaseHighRisk() ? "YES" : "NO"));
                System.out.println("Can purchase MEDIUM risk products: " + (customer.canPurchaseMediumRisk() ? "YES" : "NO"));
                System.out.println("Can purchase LOW risk products: " + (customer.canPurchaseLowRisk() ? "YES" : "NO"));
                
            } else {
                System.out.println("✗ Customer not found with ID: " + customerId);
            }
            
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid customer ID. Please enter a number.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    /**
     * Search customers by name
     */
    public void searchCustomers() {
        try {
            System.out.print("\nEnter customer name (or part of name): ");
            String searchTerm = scanner.nextLine().trim();
            
            if (searchTerm.isEmpty()) {
                System.out.println("✗ Please enter a search term");
                return;
            }
            
            List<Customer> customers = customerDAO.searchCustomersByName(searchTerm);
            
            if (customers.isEmpty()) {
                System.out.println("✗ No customers found matching: " + searchTerm);
                return;
            }
            
            System.out.println("\n" + "=".repeat(60));
            System.out.println("SEARCH RESULTS (" + customers.size() + " customers found)");
            System.out.println("=".repeat(60));
            System.out.printf("%-10s %-30s %-15s\n", "ID", "Name", "Risk Tolerance");
            System.out.println("-".repeat(60));
            
            for (Customer customer : customers) {
                System.out.printf("%-10d %-30s %-15s\n",
                    customer.getCustomerId(),
                    customer.getCustomerName(),
                    customer.getRiskTolerance());
            }
            System.out.println("=".repeat(60));
            
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    /**
     * Update customer information
     */
    public void updateCustomer() {
        try {
            System.out.print("\nEnter customer ID to update: ");
            int customerId = Integer.parseInt(scanner.nextLine().trim());
            
            Customer customer = customerDAO.getCustomerById(customerId);
            if (customer == null) {
                System.out.println("✗ Customer not found with ID: " + customerId);
                return;
            }
            
            System.out.println("\nCurrent customer information:");
            customer.display();
            
            System.out.println("\nEnter new information (press Enter to keep current value):");
            
            System.out.print("Customer name [" + customer.getCustomerName() + "]: ");
            String newName = scanner.nextLine().trim();
            if (!newName.isEmpty()) {
                customer.setCustomerName(newName);
            }
            
            System.out.print("Risk tolerance [" + customer.getRiskTolerance() + "] (LOW/MEDIUM/HIGH): ");
            String newRisk = scanner.nextLine().trim().toUpperCase();
            if (!newRisk.isEmpty()) {
                if (!isValidRiskTolerance(newRisk)) {
                    System.out.println("✗ Invalid risk tolerance. Keeping current value.");
                } else {
                    customer.setRiskTolerance(newRisk);
                }
            }
            
            if (customerDAO.updateCustomer(customer)) {
                System.out.println("\n✓ Customer updated successfully!");
                customer.display();
            } else {
                System.out.println("✗ Failed to update customer");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid customer ID. Please enter a number.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    /**
     * Delete a customer
     */
    public void deleteCustomer() {
        try {
            System.out.print("\nEnter customer ID to delete: ");
            int customerId = Integer.parseInt(scanner.nextLine().trim());
            
            System.out.print("Are you sure you want to delete customer " + customerId + "? (YES/NO): ");
            String confirmation = scanner.nextLine().trim().toUpperCase();
            
            if (!"YES".equals(confirmation)) {
                System.out.println("Deletion cancelled.");
                return;
            }
            
            // First check if customer has orders
            // (In a real system, you would check for foreign key constraints)
            
            if (customerDAO.deleteCustomer(customerId)) {
                System.out.println("✓ Customer deleted successfully!");
            } else {
                System.out.println("✗ Failed to delete customer. Customer may have existing orders.");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid customer ID. Please enter a number.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            System.out.println("Note: Customer cannot be deleted if they have existing orders.");
        }
    }
    
    /**
     * View all customers
     */
    public void viewAllCustomers() {
        try {
            customerDAO.displayAllCustomers();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    /**
     * View customer statistics
     */
    public void viewCustomerStatistics() {
        try {
            customerDAO.displayCustomerStats();
            
            // Show customers with investment
            System.out.println("\nTop 5 Customers by Investment:");
            System.out.println("-".repeat(70));
            System.out.printf("%-10s %-25s %-15s %-20s\n", 
                "ID", "Name", "Risk", "Total Investment");
            System.out.println("-".repeat(70));
            
            List<Object[]> topCustomers = customerDAO.getCustomersWithInvestment();
            int count = 0;
            for (Object[] row : topCustomers) {
                if (count >= 5) break;
                
                int id = (int) row[0];
                String name = (String) row[1];
                String risk = (String) row[2];
                java.math.BigDecimal investment = (java.math.BigDecimal) row[3];
                
                // Truncate long names
                if (name.length() > 25) {
                    name = name.substring(0, 22) + "...";
                }
                
                System.out.printf("%-10d %-25s %-15s $%-19.2f\n",
                    id, name, risk, investment);
                count++;
            }
            System.out.println("-".repeat(70));
            
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    /**
     * View customers by risk category
     */
    public void viewCustomersByRisk() {
        try {
            System.out.print("\nEnter risk category to filter (LOW/MEDIUM/HIGH/ALL): ");
            String riskCategory = scanner.nextLine().trim().toUpperCase();
            
            if ("ALL".equals(riskCategory)) {
                viewAllCustomers();
                return;
            }
            
            if (!isValidRiskTolerance(riskCategory)) {
                System.out.println("✗ Invalid risk category. Must be LOW, MEDIUM, or HIGH");
                return;
            }
            
            List<Customer> customers = customerDAO.getCustomersByRisk(riskCategory);
            
            System.out.println("\n" + "=".repeat(60));
            System.out.println("CUSTOMERS WITH " + riskCategory + " RISK TOLERANCE");
            System.out.println("=".repeat(60));
            System.out.printf("%-10s %-30s %-15s\n", "ID", "Name", "Risk Tolerance");
            System.out.println("-".repeat(60));
            
            for (Customer customer : customers) {
                System.out.printf("%-10d %-30s %-15s\n",
                    customer.getCustomerId(),
                    customer.getCustomerName(),
                    customer.getRiskTolerance());
            }
            
            System.out.println("=".repeat(60));
            System.out.println("Total: " + customers.size() + " customer(s)");
            
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    /**
     * Validate risk tolerance value
     */
    private boolean isValidRiskTolerance(String risk) {
        return "LOW".equals(risk) || "MEDIUM".equals(risk) || "HIGH".equals(risk);
    }
    
    /**
     * Display customer service menu
     */
    public void displayMenu() {
        boolean inMenu = true;
        
        while (inMenu) {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("CUSTOMER MANAGEMENT");
            System.out.println("=".repeat(50));
            System.out.println("1. Register New Customer");
            System.out.println("2. View Customer Details");
            System.out.println("3. Search Customers by Name");
            System.out.println("4. Update Customer Information");
            System.out.println("5. Delete Customer");
            System.out.println("6. View All Customers");
            System.out.println("7. View Customer Statistics");
            System.out.println("8. View Customers by Risk Category");
            System.out.println("9. Back to Main Menu");
            System.out.print("Enter your choice: ");
            
            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());
                
                switch (choice) {
                    case 1:
                        registerCustomer();
                        break;
                    case 2:
                        viewCustomer();
                        break;
                    case 3:
                        searchCustomers();
                        break;
                    case 4:
                        updateCustomer();
                        break;
                    case 5:
                        deleteCustomer();
                        break;
                    case 6:
                        viewAllCustomers();
                        break;
                    case 7:
                        viewCustomerStatistics();
                        break;
                    case 8:
                        viewCustomersByRisk();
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
}