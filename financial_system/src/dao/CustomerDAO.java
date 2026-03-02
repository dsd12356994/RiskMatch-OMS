package src.dao;

import src.models.Customer;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for CUSTOMERS table
 */
public class CustomerDAO {
    // 添加 getConnection() 方法
    public Connection getConnection() {
        return this.connection;
    }
    private Connection connection;
    
    public CustomerDAO(Connection connection) {
        this.connection = connection;
    }
    
    /**
     * Create a new customer
     */
    public boolean createCustomer(Customer customer) throws SQLException {
        String sql = "INSERT INTO CUSTOMERS (customer_id, customer_name, risk_tolerance) " +
                    "VALUES (customer_seq.NEXTVAL, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql, new String[]{"customer_id"})) {
            pstmt.setString(1, customer.getCustomerName());
            pstmt.setString(2, customer.getRiskTolerance());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Get the generated customer_id
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    customer.setCustomerId(rs.getInt(1));
                }
                return true;
            }
            return false;
        }
    }
    
    /**
     * Get customer by ID
     */
    public Customer getCustomerById(int customerId) throws SQLException {
        String sql = "SELECT customer_id, customer_name, risk_tolerance " +
                    "FROM CUSTOMERS WHERE customer_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, customerId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCustomer(rs);
                }
                return null;
            }
        }
    }
    
    /**
     * Get all customers
     */
    public List<Customer> getAllCustomers() throws SQLException {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT customer_id, customer_name, risk_tolerance FROM CUSTOMERS ORDER BY customer_id";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                customers.add(mapResultSetToCustomer(rs));
            }
        }
        return customers;
    }
    
    /**
     * Get customers by risk tolerance
     */
    public List<Customer> getCustomersByRisk(String riskTolerance) throws SQLException {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT customer_id, customer_name, risk_tolerance " +
                    "FROM CUSTOMERS WHERE risk_tolerance = ? ORDER BY customer_id";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, riskTolerance);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    customers.add(mapResultSetToCustomer(rs));
                }
            }
        }
        return customers;
    }
    
    /**
     * Update customer information
     */
    public boolean updateCustomer(Customer customer) throws SQLException {
        String sql = "UPDATE CUSTOMERS SET customer_name = ?, risk_tolerance = ? " +
                    "WHERE customer_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, customer.getCustomerName());
            pstmt.setString(2, customer.getRiskTolerance());
            pstmt.setInt(3, customer.getCustomerId());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Delete customer by ID
     */
    public boolean deleteCustomer(int customerId) throws SQLException {
        String sql = "DELETE FROM CUSTOMERS WHERE customer_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, customerId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Search customers by name (partial match)
     */
    public List<Customer> searchCustomersByName(String namePattern) throws SQLException {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT customer_id, customer_name, risk_tolerance " +
                    "FROM CUSTOMERS WHERE UPPER(customer_name) LIKE UPPER(?) " +
                    "ORDER BY customer_name";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, "%" + namePattern + "%");
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    customers.add(mapResultSetToCustomer(rs));
                }
            }
        }
        return customers;
    }
    
    /**
     * Get customer count by risk category
     */
    public String getCustomerRiskDistribution() throws SQLException {
        StringBuilder distribution = new StringBuilder();
        String sql = "SELECT risk_tolerance, COUNT(*) as count " +
                    "FROM CUSTOMERS GROUP BY risk_tolerance " +
                    "ORDER BY risk_tolerance";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            distribution.append("Customer Risk Distribution:\n");
            distribution.append("-".repeat(40)).append("\n");
            
            int total = 0;
            while (rs.next()) {
                String risk = rs.getString("risk_tolerance");
                int count = rs.getInt("count");
                total += count;
                
                distribution.append(String.format("%-10s: %3d customers\n", risk, count));
            }
            
            distribution.append("-".repeat(40)).append("\n");
            distribution.append(String.format("Total: %d customers\n", total));
        }
        return distribution.toString();
    }
    
    /**
     * Get customers with their total investment
     */
    public List<Object[]> getCustomersWithInvestment() throws SQLException {
        List<Object[]> results = new ArrayList<>();
        String sql = "SELECT c.customer_id, c.customer_name, c.risk_tolerance, " +
                    "COALESCE(SUM(od.quantity * od.unit_price), 0) as total_investment " +
                    "FROM CUSTOMERS c " +
                    "LEFT JOIN ORDER_TABLE o ON c.customer_id = o.customer_id " +
                    "LEFT JOIN ORDER_DETAIL od ON o.order_id = od.order_id " +
                    "GROUP BY c.customer_id, c.customer_name, c.risk_tolerance " +
                    "ORDER BY total_investment DESC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Object[] row = new Object[4];
                row[0] = rs.getInt("customer_id");
                row[1] = rs.getString("customer_name");
                row[2] = rs.getString("risk_tolerance");
                row[3] = rs.getBigDecimal("total_investment");
                results.add(row);
            }
        }
        return results;
    }
    
    /**
     * Helper method to map ResultSet to Customer object
     */
    private Customer mapResultSetToCustomer(ResultSet rs) throws SQLException {
        Customer customer = new Customer();
        customer.setCustomerId(rs.getInt("customer_id"));
        customer.setCustomerName(rs.getString("customer_name"));
        customer.setRiskTolerance(rs.getString("risk_tolerance"));
        return customer;
    }
    
    /**
     * Display all customers in formatted table
     */
    public void displayAllCustomers() throws SQLException {
        List<Customer> customers = getAllCustomers();
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("CUSTOMER LIST");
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
        System.out.println("Total customers: " + customers.size());
    }
    
    /**
     * Display customer statistics
     */
    public void displayCustomerStats() throws SQLException {
        String sql = "SELECT " +
                    "COUNT(*) as total_customers, " +
                    "COUNT(DISTINCT risk_tolerance) as risk_categories, " +
                    "(SELECT COUNT(*) FROM CUSTOMERS WHERE risk_tolerance = 'LOW') as low_risk, " +
                    "(SELECT COUNT(*) FROM CUSTOMERS WHERE risk_tolerance = 'MEDIUM') as medium_risk, " +
                    "(SELECT COUNT(*) FROM CUSTOMERS WHERE risk_tolerance = 'HIGH') as high_risk " +
                    "FROM CUSTOMERS";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                System.out.println("\n" + "=".repeat(50));
                System.out.println("CUSTOMER STATISTICS");
                System.out.println("=".repeat(50));
                System.out.printf("%-30s: %d\n", "Total Customers", rs.getInt("total_customers"));
                System.out.printf("%-30s: %d\n", "Risk Categories", rs.getInt("risk_categories"));
                System.out.println("-".repeat(50));
                System.out.printf("%-30s: %d (%.1f%%)\n", "Low Risk Customers", 
                    rs.getInt("low_risk"), 
                    rs.getInt("low_risk") * 100.0 / rs.getInt("total_customers"));
                System.out.printf("%-30s: %d (%.1f%%)\n", "Medium Risk Customers", 
                    rs.getInt("medium_risk"), 
                    rs.getInt("medium_risk") * 100.0 / rs.getInt("total_customers"));
                System.out.printf("%-30s: %d (%.1f%%)\n", "High Risk Customers", 
                    rs.getInt("high_risk"), 
                    rs.getInt("high_risk") * 100.0 / rs.getInt("total_customers"));
                System.out.println("=".repeat(50));
            }
        }
    }
}