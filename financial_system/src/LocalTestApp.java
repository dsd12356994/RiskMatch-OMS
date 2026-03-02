// LocalTestApp.java - 用于本地测试的简化版本
public class LocalTestApp {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  FINANCIAL SYSTEM - LOCAL TEST MODE");
        System.out.println("========================================");
        System.out.println();
        System.out.println("⚠️  This is a local test version.");
        System.out.println("   Database functionality is simulated.");
        System.out.println();
        System.out.println("Available test features:");
        System.out.println("1. Customer data model validation");
        System.out.println("2. Product data model validation");
        System.out.println("3. Order calculation logic");
        System.out.println("4. Risk validation rules");
        System.out.println("5. Exit");
        System.out.println();
        
        java.util.Scanner scanner = new java.util.Scanner(System.in);
        
        while (true) {
            System.out.print("Enter choice (1-5): ");
            String input = scanner.nextLine();
            
            switch (input) {
                case "1":
                    testCustomerModel();
                    break;
                case "2":
                    testProductModel();
                    break;
                case "3":
                    testOrderCalculations();
                    break;
                case "4":
                    testRiskValidation();
                    break;
                case "5":
                    System.out.println("Goodbye!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
    
    private static void testCustomerModel() {
        System.out.println("\n=== Customer Model Test ===");
        
        // Test data
        String[] names = {"Alice Johnson", "Bob Smith", "Charlie Brown"};
        String[] risks = {"LOW", "MEDIUM", "HIGH"};
        
        System.out.printf("%-20s %-15s %-20s %-20s\n", 
            "Name", "Risk", "Can Buy High Risk", "Can Buy Medium Risk");
        System.out.println("-".repeat(75));
        
        for (int i = 0; i < names.length; i++) {
            boolean canBuyHigh = risks[i].equals("HIGH");
            boolean canBuyMedium = !risks[i].equals("LOW");
            
            System.out.printf("%-20s %-15s %-20s %-20s\n",
                names[i], risks[i], canBuyHigh, canBuyMedium);
        }
        System.out.println();
    }
    
    private static void testProductModel() {
        System.out.println("\n=== Product Model Test ===");
        
        Object[][] products = {
            {"Tech Fund", "HIGH", 150.75},
            {"Gov Bonds", "LOW", 100.00},
            {"Stocks", "MEDIUM", 85.50}
        };
        
        System.out.printf("%-15s %-10s %-10s %-15s\n", 
            "Product", "Risk", "Price", "Value for 10 units");
        System.out.println("-".repeat(50));
        
        for (Object[] product : products) {
            String name = (String) product[0];
            String risk = (String) product[1];
            double price = (double) product[2];
            double total = price * 10;
            
            System.out.printf("%-15s %-10s $%-9.2f $%-14.2f\n",
                name, risk, price, total);
        }
        System.out.println();
    }
    
    private static void testOrderCalculations() {
        System.out.println("\n=== Order Calculation Test ===");
        
        // Simulate an order with 3 items
        Object[][] items = {
            {"Tech Fund", 5, 150.75},
            {"Gov Bonds", 10, 100.00},
            {"Stocks", 8, 85.50}
        };
        
        System.out.printf("%-15s %-10s %-10s %-15s\n", 
            "Product", "Quantity", "Unit Price", "Subtotal");
        System.out.println("-".repeat(50));
        
        double total = 0;
        for (Object[] item : items) {
            String name = (String) item[0];
            int qty = (int) item[1];
            double price = (double) item[2];
            double subtotal = qty * price;
            total += subtotal;
            
            System.out.printf("%-15s %-10d $%-9.2f $%-14.2f\n",
                name, qty, price, subtotal);
        }
        
        System.out.println("-".repeat(50));
        System.out.printf("TOTAL: $%.2f\n", total);
        System.out.printf("AVG ITEM PRICE: $%.2f\n", total / 3);
        System.out.println();
    }
    
    private static void testRiskValidation() {
        System.out.println("\n=== Risk Validation Test ===");
        
        String[][] testCases = {
            // Customer Risk, Product Risk, Allowed
            {"LOW", "LOW", "YES"},
            {"LOW", "MEDIUM", "NO"},
            {"LOW", "HIGH", "NO"},
            {"MEDIUM", "LOW", "YES"},
            {"MEDIUM", "MEDIUM", "YES"},
            {"MEDIUM", "HIGH", "NO"},
            {"HIGH", "LOW", "YES"},
            {"HIGH", "MEDIUM", "YES"},
            {"HIGH", "HIGH", "YES"}
        };
        
        System.out.printf("%-15s %-15s %-10s\n", 
            "Customer Risk", "Product Risk", "Allowed");
        System.out.println("-".repeat(40));
        
        for (String[] testCase : testCases) {
            System.out.printf("%-15s %-15s %-10s\n",
                testCase[0], testCase[1], testCase[2]);
        }
        System.out.println();
    }
}