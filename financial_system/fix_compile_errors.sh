#!/bin/bash
echo "修复编译错误..."
echo "================"

echo "1. 修复 OrderDAO.java..."
cd src/dao

# 备份原文件
cp OrderDAO.java OrderDAO.java.backup

# 在 OrderDAO 类末尾添加 getConnection() 方法
cat > OrderDAO.java.fixed << 'EOF2'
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
    private Connection connection;
    
    public OrderDAO(Connection connection) {
        this.connection = connection;
    }
    
    // 添加 getConnection() 方法
    public Connection getConnection() {
        return this.connection;
    }
    
    /**
     * Create a new order
     */
    public boolean createOrder(Order order) throws SQLException {
        // ... 保持原有代码不变 ...
EOF2

# 由于文件很大，我们用 sed 来添加方法
sed -i '' '/public class OrderDAO {/a\
    // 添加 getConnection() 方法\
    public Connection getConnection() {\
        return this.connection;\
    }\
' OrderDAO.java

echo "✅ OrderDAO.java 已修复"

echo "2. 修复 CustomerDAO.java..."
# 备份原文件
cp CustomerDAO.java CustomerDAO.java.backup

# 用 sed 添加方法
sed -i '' '/public class CustomerDAO {/a\
    // 添加 getConnection() 方法\
    public Connection getConnection() {\
        return this.connection;\
    }\
' CustomerDAO.java

echo "✅ CustomerDAO.java 已修复"

cd ../..

echo "3. 重新编译..."
./compile.sh
