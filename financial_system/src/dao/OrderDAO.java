package src.dao;

import src.models.Order;
import src.models.OrderDetail;
import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for ORDER_TABLE and ORDER_DETAIL tables
 */
public class OrderDAO {
    // 添加 getConnection() 方法
    public Connection getConnection() {
        return this.connection;
    }
    private Connection connection;
    
    public OrderDAO(Connection connection) {
        this.connection = connection;
    }
    
    /**
     * Create a new order
     */
    public boolean createOrder(Order order) throws SQLException {
        String orderSql = "INSERT INTO ORDER_TABLE (order_id, customer_id, order_date, total_amount, order_type) " +
                         "VALUES (order_seq.NEXTVAL, ?, SYSDATE, ?, ?)";
        
        try (PreparedStatement orderPstmt = connection.prepareStatement(orderSql, new String[]{"order_id"})) {
            orderPstmt.setInt(1, order.getCustomerId());
            orderPstmt.setBigDecimal(2, order.getTotalAmount());
            orderPstmt.setString(3, order.getOrderType());
            
            int rowsAffected = orderPstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Get the generated order_id
                ResultSet rs = orderPstmt.getGeneratedKeys();
                if (rs.next()) {
                    int orderId = rs.getInt(1);
                    order.setOrderId(orderId);
                    
                    // Insert order details
                    if (order.getOrderDetails() != null && !order.getOrderDetails().isEmpty()) {
                        insertOrderDetails(orderId, order.getOrderDetails());
                    }
                    
                    return true;
                }
            }
            return false;
        }
    }
    
    /**
     * Insert order details for an order
     */
    private void insertOrderDetails(int orderId, List<OrderDetail> details) throws SQLException {
        String detailSql = "INSERT INTO ORDER_DETAIL (detail_id, order_id, product_id, quantity, unit_price) " +
                          "VALUES (detail_seq.NEXTVAL, ?, ?, ?, ?)";
        
        try (PreparedStatement detailPstmt = connection.prepareStatement(detailSql)) {
            for (OrderDetail detail : details) {
                detailPstmt.setInt(1, orderId);
                detailPstmt.setInt(2, detail.getProductId());
                detailPstmt.setInt(3, detail.getQuantity());
                detailPstmt.setBigDecimal(4, detail.getUnitPrice());
                detailPstmt.addBatch();
            }
            detailPstmt.executeBatch();
        }
    }
    
    /**
     * Get order by ID with details
     */
    public Order getOrderById(int orderId) throws SQLException {
        String sql = "SELECT o.order_id, o.customer_id, o.order_date, o.total_amount, o.order_type, " +
                    "c.customer_name " +
                    "FROM ORDER_TABLE o " +
                    "LEFT JOIN CUSTOMERS c ON o.customer_id = c.customer_id " +
                    "WHERE o.order_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Order order = mapResultSetToOrder(rs);
                    order.setOrderDetails(getOrderDetails(orderId));
                    return order;
                }
                return null;
            }
        }
    }
    
    /**
     * Get order details for an order
     */
    public List<OrderDetail> getOrderDetails(int orderId) throws SQLException {
        List<OrderDetail> details = new ArrayList<>();
        String sql = "SELECT d.detail_id, d.order_id, d.product_id, d.quantity, d.unit_price, " +
                    "p.product_name, p.risk_level " +
                    "FROM ORDER_DETAIL d " +
                    "LEFT JOIN FINANCIALPRODUCT p ON d.product_id = p.product_id " +
                    "WHERE d.order_id = ? " +
                    "ORDER BY d.detail_id";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    details.add(mapResultSetToOrderDetail(rs));
                }
            }
        }
        return details;
    }
    
    /**
     * Get all orders
     */
    public List<Order> getAllOrders() throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.order_id, o.customer_id, o.order_date, o.total_amount, o.order_type, " +
                    "c.customer_name " +
                    "FROM ORDER_TABLE o " +
                    "LEFT JOIN CUSTOMERS c ON o.customer_id = c.customer_id " +
                    "ORDER BY o.order_date DESC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Order order = mapResultSetToOrder(rs);
                orders.add(order);
            }
        }
        return orders;
    }
    
    /**
     * Get orders by customer ID
     */
    public List<Order> getOrdersByCustomer(int customerId) throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.order_id, o.customer_id, o.order_date, o.total_amount, o.order_type, " +
                    "c.customer_name " +
                    "FROM ORDER_TABLE o " +
                    "LEFT JOIN CUSTOMERS c ON o.customer_id = c.customer_id " +
                    "WHERE o.customer_id = ? " +
                    "ORDER BY o.order_date DESC";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, customerId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Order order = mapResultSetToOrder(rs);
                    orders.add(order);
                }
            }
        }
        return orders;
    }
    
    /**
     * Get orders by date range
     */
    public List<Order> getOrdersByDateRange(Date startDate, Date endDate) throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.order_id, o.customer_id, o.order_date, o.total_amount, o.order_type, " +
                    "c.customer_name " +
                    "FROM ORDER_TABLE o " +
                    "LEFT JOIN CUSTOMERS c ON o.customer_id = c.customer_id " +
                    "WHERE o.order_date BETWEEN ? AND ? " +
                    "ORDER BY o.order_date DESC";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDate(1, startDate);
            pstmt.setDate(2, endDate);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Order order = mapResultSetToOrder(rs);
                    orders.add(order);
                }
            }
        }
        return orders;
    }
    
    /**
     * Update order total amount
     */
    public boolean updateOrderTotal(int orderId, BigDecimal totalAmount) throws SQLException {
        String sql = "UPDATE ORDER_TABLE SET total_amount = ? WHERE order_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setBigDecimal(1, totalAmount);
            pstmt.setInt(2, orderId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Delete order by ID (cascades to order details)
     */
    public boolean deleteOrder(int orderId) throws SQLException {
        String sql = "DELETE FROM ORDER_TABLE WHERE order_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Add detail to existing order
     */
    public boolean addOrderDetail(OrderDetail detail) throws SQLException {
        String sql = "INSERT INTO ORDER_DETAIL (detail_id, order_id, product_id, quantity, unit_price) " +
                    "VALUES (detail_seq.NEXTVAL, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, detail.getOrderId());
            pstmt.setInt(2, detail.getProductId());
            pstmt.setInt(3, detail.getQuantity());
            pstmt.setBigDecimal(4, detail.getUnitPrice());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Remove detail from order
     */
    public boolean removeOrderDetail(int detailId) throws SQLException {
        String sql = "DELETE FROM ORDER_DETAIL WHERE detail_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, detailId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Get order statistics
     */
    public String getOrderStatistics() throws SQLException {
        StringBuilder stats = new StringBuilder();
        String sql = "SELECT " +
                    "COUNT(*) as total_orders, " +
                    "COUNT(DISTINCT customer_id) as unique_customers, " +
                    "SUM(total_amount) as total_revenue, " +
                    "AVG(total_amount) as avg_order_value, " +
                    "MIN(total_amount) as min_order, " +
                    "MAX(total_amount) as max_order, " +
                    "MIN(order_date) as first_order_date, " +
                    "MAX(order_date) as last_order_date " +
                    "FROM ORDER_TABLE";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                stats.append("\n" + "=".repeat(50) + "\n");
                stats.append("ORDER STATISTICS\n");
                stats.append("=".repeat(50) + "\n");
                stats.append(String.format("%-25s: %d\n", "Total Orders", rs.getInt("total_orders")));
                stats.append(String.format("%-25s: %d\n", "Unique Customers", rs.getInt("unique_customers")));
                stats.append(String.format("%-25s: $%.2f\n", "Total Revenue", rs.getBigDecimal("total_revenue")));
                stats.append(String.format("%-25s: $%.2f\n", "Average Order Value", rs.getBigDecimal("avg_order_value")));
                stats.append(String.format("%-25s: $%.2f\n", "Smallest Order", rs.getBigDecimal("min_order")));
                stats.append(String.format("%-25s: $%.2f\n", "Largest Order", rs.getBigDecimal("max_order")));
                stats.append(String.format("%-25s: %s\n", "First Order Date", rs.getDate("first_order_date")));
                stats.append(String.format("%-25s: %s\n", "Last Order Date", rs.getDate("last_order_date")));
                stats.append("=".repeat(50) + "\n");
            }
        }
        return stats.toString();
    }
    
    /**
     * Get monthly sales report
     */
    public List<Object[]> getMonthlySalesReport() throws SQLException {
        List<Object[]> report = new ArrayList<>();
        String sql = "SELECT " +
                    "TO_CHAR(order_date, 'YYYY-MM') as month, " +
                    "TO_CHAR(order_date, 'Month YYYY') as month_name, " +
                    "COUNT(*) as order_count, " +
                    "COUNT(DISTINCT customer_id) as customer_count, " +
                    "SUM(total_amount) as total_revenue, " +
                    "AVG(total_amount) as avg_order_value " +
                    "FROM ORDER_TABLE " +
                    "GROUP BY TO_CHAR(order_date, 'YYYY-MM'), TO_CHAR(order_date, 'Month YYYY') " +
                    "ORDER BY month DESC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Object[] row = new Object[6];
                row[0] = rs.getString("month");
                row[1] = rs.getString("month_name");
                row[2] = rs.getInt("order_count");
                row[3] = rs.getInt("customer_count");
                row[4] = rs.getBigDecimal("total_revenue");
                row[5] = rs.getBigDecimal("avg_order_value");
                report.add(row);
            }
        }
        return report;
    }
    
    /**
     * Get top N customers by order value
     */
    public List<Object[]> getTopCustomersByOrders(int limit) throws SQLException {
        List<Object[]> results = new ArrayList<>();
        String sql = "SELECT c.customer_id, c.customer_name, c.risk_tolerance, " +
                    "COUNT(o.order_id) as order_count, " +
                    "SUM(o.total_amount) as total_spent, " +
                    "AVG(o.total_amount) as avg_order_value " +
                    "FROM CUSTOMERS c " +
                    "LEFT JOIN ORDER_TABLE o ON c.customer_id = o.customer_id " +
                    "GROUP BY c.customer_id, c.customer_name, c.risk_tolerance " +
                    "HAVING COUNT(o.order_id) > 0 " +
                    "ORDER BY total_spent DESC " +
                    "FETCH FIRST ? ROWS ONLY";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Object[] row = new Object[6];
                    row[0] = rs.getInt("customer_id");
                    row[1] = rs.getString("customer_name");
                    row[2] = rs.getString("risk_tolerance");
                    row[3] = rs.getInt("order_count");
                    row[4] = rs.getBigDecimal("total_spent");
                    row[5] = rs.getBigDecimal("avg_order_value");
                    results.add(row);
                }
            }
        }
        return results;
    }
    
    /**
     * Get product sales summary
     */
    public List<Object[]> getProductSalesSummary() throws SQLException {
        List<Object[]> summary = new ArrayList<>();
        String sql = "SELECT p.product_id, p.product_name, p.risk_level, " +
                    "COUNT(DISTINCT o.order_id) as order_count, " +
                    "COUNT(DISTINCT o.customer_id) as customer_count, " +
                    "SUM(d.quantity) as total_quantity, " +
                    "SUM(d.quantity * d.unit_price) as total_revenue, " +
                    "AVG(d.unit_price) as avg_selling_price " +
                    "FROM FINANCIALPRODUCT p " +
                    "LEFT JOIN ORDER_DETAIL d ON p.product_id = d.product_id " +
                    "LEFT JOIN ORDER_TABLE o ON d.order_id = o.order_id " +
                    "GROUP BY p.product_id, p.product_name, p.risk_level " +
                    "ORDER BY total_revenue DESC NULLS LAST";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Object[] row = new Object[8];
                row[0] = rs.getInt("product_id");
                row[1] = rs.getString("product_name");
                row[2] = rs.getString("risk_level");
                row[3] = rs.getInt("order_count");
                row[4] = rs.getInt("customer_count");
                row[5] = rs.getInt("total_quantity");
                row[6] = rs.getBigDecimal("total_revenue");
                row[7] = rs.getBigDecimal("avg_selling_price");
                summary.add(row);
            }
        }
        return summary;
    }
    
    /**
     * Helper method to map ResultSet to Order object
     */
    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setOrderId(rs.getInt("order_id"));
        order.setCustomerId(rs.getInt("customer_id"));
        order.setOrderDate(rs.getDate("order_date"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setOrderType(rs.getString("order_type"));
        order.setCustomerName(rs.getString("customer_name"));
        return order;
    }
    
    /**
     * Helper method to map ResultSet to OrderDetail object
     */
    private OrderDetail mapResultSetToOrderDetail(ResultSet rs) throws SQLException {
        OrderDetail detail = new OrderDetail();
        detail.setDetailId(rs.getInt("detail_id"));
        detail.setOrderId(rs.getInt("order_id"));
        detail.setProductId(rs.getInt("product_id"));
        detail.setQuantity(rs.getInt("quantity"));
        detail.setUnitPrice(rs.getBigDecimal("unit_price"));
        detail.setProductName(rs.getString("product_name"));
        detail.setProductRiskLevel(rs.getString("risk_level"));
        return detail;
    }
    
    /**
     * Display all orders in formatted table
     */
    public void displayAllOrders() throws SQLException {
        List<Order> orders = getAllOrders();
        
        System.out.println("\n" + "=".repeat(100));
        System.out.println("ALL ORDERS");
        System.out.println("=".repeat(100));
        System.out.printf("%-10s %-12s %-20s %-25s %-15s %-15s\n", 
            "Order ID", "Date", "Customer", "Order Type", "Items", "Total Amount");
        System.out.println("-".repeat(100));
        
        for (Order order : orders) {
            int itemCount = getOrderDetails(order.getOrderId()).size();
            System.out.printf("%-10d %-12s %-20s %-25s %-15d $%-14.2f\n",
                order.getOrderId(),
                order.getOrderDate().toString(),
                order.getCustomerName() != null ? 
                    (order.getCustomerName().length() > 20 ? 
                     order.getCustomerName().substring(0, 17) + "..." : 
                     order.getCustomerName()) : 
                    "ID:" + order.getCustomerId(),
                order.getOrderType(),
                itemCount,
                order.getTotalAmount());
        }
        
        System.out.println("=".repeat(100));
        System.out.println("Total orders: " + orders.size());
    }
    
    /**
     * Display monthly sales report
     */
    public void displayMonthlySalesReport() throws SQLException {
        List<Object[]> report = getMonthlySalesReport();
        
        System.out.println("\n" + "=".repeat(90));
        System.out.println("MONTHLY SALES REPORT");
        System.out.println("=".repeat(90));
        System.out.printf("%-10s %-20s %-12s %-12s %-20s %-15s\n", 
            "Month", "Month Name", "Orders", "Customers", "Total Revenue", "Avg Order");
        System.out.println("-".repeat(90));
        
        BigDecimal grandTotal = BigDecimal.ZERO;
        int totalOrders = 0;
        int totalCustomers = 0;
        
        for (Object[] row : report) {
            String month = (String) row[0];
            String monthName = (String) row[1];
            int orderCount = (int) row[2];
            int customerCount = (int) row[3];
            BigDecimal revenue = (BigDecimal) row[4];
            BigDecimal avgOrder = (BigDecimal) row[5];
            
            System.out.printf("%-10s %-20s %-12d %-12d $%-19.2f $%-14.2f\n",
                month, monthName, orderCount, customerCount, revenue, avgOrder);
            
            totalOrders += orderCount;
            totalCustomers += customerCount;
            grandTotal = grandTotal.add(revenue);
        }
        
        System.out.println("=".repeat(90));
        System.out.printf("TOTALS: %d orders, %d customers, $%.2f revenue\n", 
            totalOrders, totalCustomers, grandTotal);
    }
    
    /**
     * Display product sales summary
     */
    public void displayProductSalesSummary() throws SQLException {
        List<Object[]> summary = getProductSalesSummary();
        
        System.out.println("\n" + "=".repeat(110));
        System.out.println("PRODUCT SALES SUMMARY");
        System.out.println("=".repeat(110));
        System.out.printf("%-10s %-25s %-10s %-10s %-10s %-15s %-20s %-10s\n", 
            "Product ID", "Product Name", "Risk", "Orders", "Customers", "Quantity", "Revenue", "Avg Price");
        System.out.println("-".repeat(110));
        
        BigDecimal totalRevenue = BigDecimal.ZERO;
        int totalQuantity = 0;
        
        for (Object[] row : summary) {
            int productId = (int) row[0];
            String productName = (String) row[1];
            String riskLevel = (String) row[2];
            int orderCount = (int) row[3];
            int customerCount = (int) row[4];
            int quantity = (int) row[5];
            BigDecimal revenue = (BigDecimal) row[6];
            BigDecimal avgPrice = (BigDecimal) row[7];
            
            // Truncate long product names
            if (productName.length() > 25) {
                productName = productName.substring(0, 22) + "...";
            }
            
            System.out.printf("%-10d %-25s %-10s %-10d %-10d %-15d $%-19.2f $%-9.2f\n",
                productId, productName, riskLevel, orderCount, customerCount, 
                quantity, revenue, avgPrice);
            
            totalRevenue = totalRevenue.add(revenue);
            totalQuantity += quantity;
        }
        
        System.out.println("=".repeat(110));
        System.out.printf("TOTALS: %d items sold, $%.2f total revenue\n", totalQuantity, totalRevenue);
    }
}