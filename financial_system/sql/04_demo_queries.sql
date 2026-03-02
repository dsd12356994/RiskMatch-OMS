-- ================================================================
-- COMP2411 Financial System - Demonstration Queries
-- ================================================================
-- This file contains all demonstration queries for the project
-- These queries will be used in the video demonstration
-- ================================================================

-- Query 1: Customer Portfolio Summary
-- Shows each customer's investment profile
SELECT 
    c.customer_id,
    c.customer_name,
    c.risk_tolerance,
    COUNT(DISTINCT o.order_id) as total_orders,
    COUNT(DISTINCT od.product_id) as unique_products,
    SUM(od.quantity * od.unit_price) as total_investment,
    ROUND(AVG(od.unit_price), 2) as avg_product_price
FROM CUSTOMERS c
LEFT JOIN ORDER_TABLE o ON c.customer_id = o.customer_id
LEFT JOIN ORDER_DETAIL od ON o.order_id = od.order_id
GROUP BY c.customer_id, c.customer_name, c.risk_tolerance
ORDER BY total_investment DESC NULLS LAST;

-- Query 2: High-Risk Product Sales Analysis
-- Analyzes sales of high-risk products
SELECT 
    p.product_id,
    p.product_name,
    p.risk_level,
    p.current_price,
    COUNT(DISTINCT o.customer_id) as customer_count,
    SUM(od.quantity) as total_units_sold,
    SUM(od.quantity * od.unit_price) as total_revenue,
    ROUND(AVG(od.unit_price), 2) as avg_selling_price
FROM FINANCIALPRODUCT p
JOIN ORDER_DETAIL od ON p.product_id = od.product_id
JOIN ORDER_TABLE o ON od.order_id = o.order_id
WHERE p.risk_level = 'HIGH'
GROUP BY p.product_id, p.product_name, p.risk_level, p.current_price
ORDER BY total_revenue DESC;

-- Query 3: Risk Compliance Report
-- Checks if customers are buying appropriate risk-level products
SELECT 
    c.customer_id,
    c.customer_name,
    c.risk_tolerance,
    p.product_name,
    p.risk_level as product_risk,
    od.quantity,
    od.unit_price,
    CASE 
        WHEN c.risk_tolerance = 'LOW' AND p.risk_level != 'LOW' THEN 'VIOLATION - Low risk customer buying medium/high risk'
        WHEN c.risk_tolerance = 'MEDIUM' AND p.risk_level = 'HIGH' THEN 'VIOLATION - Medium risk customer buying high risk'
        ELSE 'COMPLIANT'
    END as compliance_status,
    CASE 
        WHEN c.risk_tolerance = 'LOW' AND p.risk_level != 'LOW' THEN 'CRITICAL'
        WHEN c.risk_tolerance = 'MEDIUM' AND p.risk_level = 'HIGH' THEN 'WARNING'
        ELSE 'OK'
    END as severity
FROM CUSTOMERS c
JOIN ORDER_TABLE o ON c.customer_id = o.customer_id
JOIN ORDER_DETAIL od ON o.order_id = od.order_id
JOIN FINANCIALPRODUCT p ON od.product_id = p.product_id
ORDER BY severity DESC, c.customer_id;

-- Query 4: Monthly Sales Performance
-- Shows sales trends by month
SELECT 
    TO_CHAR(o.order_date, 'YYYY-MM') as month,
    TO_CHAR(o.order_date, 'Month YYYY') as month_name,
    COUNT(DISTINCT o.order_id) as total_orders,
    COUNT(DISTINCT o.customer_id) as unique_customers,
    SUM(od.quantity) as total_units_sold,
    SUM(od.quantity * od.unit_price) as total_revenue,
    ROUND(AVG(od.quantity * od.unit_price), 2) as avg_order_value,
    ROUND(SUM(od.quantity * od.unit_price) / COUNT(DISTINCT o.customer_id), 2) as revenue_per_customer
FROM ORDER_TABLE o
JOIN ORDER_DETAIL od ON o.order_id = od.order_id
GROUP BY TO_CHAR(o.order_date, 'YYYY-MM'), TO_CHAR(o.order_date, 'Month YYYY')
ORDER BY month;

-- Query 5: Inventory Status & Alert
-- Shows current inventory levels with alerts
SELECT 
    p.product_id,
    p.product_name,
    p.risk_level,
    p.current_price,
    i.available_quantity,
    -- Calculate monthly sales rate
    (SELECT COALESCE(SUM(od2.quantity), 0)
     FROM ORDER_DETAIL od2
     JOIN ORDER_TABLE ot2 ON od2.order_id = ot2.order_id
     WHERE od2.product_id = p.product_id
     AND ot2.order_date >= ADD_MONTHS(SYSDATE, -1)) as last_month_sales,
    
    -- Stock status classification
    CASE 
        WHEN i.available_quantity = 0 THEN 'OUT OF STOCK'
        WHEN i.available_quantity < 10 THEN 'CRITICAL'
        WHEN i.available_quantity < 50 THEN 'LOW'
        WHEN i.available_quantity < 100 THEN 'WARNING'
        ELSE 'GOOD'
    END as stock_status,
    
    -- Estimated months of supply
    CASE 
        WHEN (SELECT COALESCE(SUM(od2.quantity), 0)
              FROM ORDER_DETAIL od2
              JOIN ORDER_TABLE ot2 ON od2.order_id = ot2.order_id
              WHERE od2.product_id = p.product_id
              AND ot2.order_date >= ADD_MONTHS(SYSDATE, -1)) > 0
        THEN ROUND(i.available_quantity / 
              (SELECT COALESCE(SUM(od2.quantity), 1)
               FROM ORDER_DETAIL od2
               JOIN ORDER_TABLE ot2 ON od2.order_id = ot2.order_id
               WHERE od2.product_id = p.product_id
               AND ot2.order_date >= ADD_MONTHS(SYSDATE, -1)), 1)
        ELSE 999 -- No sales in last month, plenty of stock
    END as estimated_months_supply
    
FROM FINANCIALPRODUCT p
JOIN PRODUCTINVENTORY i ON p.product_id = i.product_id
ORDER BY 
    CASE stock_status
        WHEN 'OUT OF STOCK' THEN 1
        WHEN 'CRITICAL' THEN 2
        WHEN 'LOW' THEN 3
        WHEN 'WARNING' THEN 4
        ELSE 5
    END,
    estimated_months_supply;

-- Query 6: Customer Segmentation by Risk & Spending
-- Segments customers based on risk tolerance and spending
SELECT 
    risk_segment,
    customer_count,
    total_customers,
    ROUND((customer_count * 100.0 / total_customers), 2) as percentage,
    avg_investment,
    avg_orders
FROM (
    SELECT 
        CASE 
            WHEN c.risk_tolerance = 'LOW' AND total_investment < 5000 THEN 'Low Risk - Small Investor'
            WHEN c.risk_tolerance = 'LOW' AND total_investment >= 5000 THEN 'Low Risk - Large Investor'
            WHEN c.risk_tolerance = 'MEDIUM' AND total_investment < 10000 THEN 'Medium Risk - Small Investor'
            WHEN c.risk_tolerance = 'MEDIUM' AND total_investment >= 10000 THEN 'Medium Risk - Large Investor'
            WHEN c.risk_tolerance = 'HIGH' AND total_investment < 20000 THEN 'High Risk - Small Investor'
            ELSE 'High Risk - Large Investor'
        END as risk_segment,
        COUNT(*) as customer_count,
        SUM(total_investment) as segment_investment,
        ROUND(AVG(total_investment), 2) as avg_investment,
        ROUND(AVG(order_count), 2) as avg_orders,
        (SELECT COUNT(*) FROM CUSTOMERS) as total_customers
    FROM (
        SELECT 
            c.customer_id,
            c.risk_tolerance,
            COALESCE(SUM(od.quantity * od.unit_price), 0) as total_investment,
            COUNT(DISTINCT o.order_id) as order_count
        FROM CUSTOMERS c
        LEFT JOIN ORDER_TABLE o ON c.customer_id = o.customer_id
        LEFT JOIN ORDER_DETAIL od ON o.order_id = od.order_id
        GROUP BY c.customer_id, c.risk_tolerance
    ) customer_stats
    JOIN CUSTOMERS c ON customer_stats.customer_id = c.customer_id
    GROUP BY 
        CASE 
            WHEN c.risk_tolerance = 'LOW' AND total_investment < 5000 THEN 'Low Risk - Small Investor'
            WHEN c.risk_tolerance = 'LOW' AND total_investment >= 5000 THEN 'Low Risk - Large Investor'
            WHEN c.risk_tolerance = 'MEDIUM' AND total_investment < 10000 THEN 'Medium Risk - Small Investor'
            WHEN c.risk_tolerance = 'MEDIUM' AND total_investment >= 10000 THEN 'Medium Risk - Large Investor'
            WHEN c.risk_tolerance = 'HIGH' AND total_investment < 20000 THEN 'High Risk - Small Investor'
            ELSE 'High Risk - Large Investor'
        END
)
ORDER BY 
    CASE risk_segment
        WHEN 'Low Risk - Small Investor' THEN 1
        WHEN 'Low Risk - Large Investor' THEN 2
        WHEN 'Medium Risk - Small Investor' THEN 3
        WHEN 'Medium Risk - Large Investor' THEN 4
        WHEN 'High Risk - Small Investor' THEN 5
        ELSE 6
    END;

-- Query 7: Product Performance by Risk Level
-- Shows which products are most popular with each risk group
SELECT 
    p.product_name,
    p.risk_level as product_risk,
    p.current_price,
    SUM(od.quantity) as total_units_sold,
    SUM(od.quantity * od.unit_price) as total_revenue,
    -- Customer count by risk tolerance
    COUNT(DISTINCT CASE WHEN c.risk_tolerance = 'LOW' THEN o.customer_id END) as low_risk_customers,
    COUNT(DISTINCT CASE WHEN c.risk_tolerance = 'MEDIUM' THEN o.customer_id END) as medium_risk_customers,
    COUNT(DISTINCT CASE WHEN c.risk_tolerance = 'HIGH' THEN o.customer_id END) as high_risk_customers,
    COUNT(DISTINCT o.customer_id) as total_customers,
    -- Calculate market share within risk group
    ROUND(
        COUNT(DISTINCT CASE WHEN c.risk_tolerance = p.risk_level THEN o.customer_id END) * 100.0 /
        NULLIF(COUNT(DISTINCT o.customer_id), 0), 2
    ) as risk_group_market_share
FROM FINANCIALPRODUCT p
JOIN ORDER_DETAIL od ON p.product_id = od.product_id
JOIN ORDER_TABLE o ON od.order_id = o.order_id
JOIN CUSTOMERS c ON o.customer_id = c.customer_id
GROUP BY p.product_id, p.product_name, p.risk_level, p.current_price
ORDER BY total_revenue DESC;

-- Query 8: Top 10 Customers Leaderboard
-- Shows top customers by various metrics
SELECT 
    rank,
    customer_id,
    customer_name,
    risk_tolerance,
    total_investment,
    order_count,
    ROUND(total_investment / NULLIF(order_count, 0), 2) as avg_order_value,
    last_order_date
FROM (
    SELECT 
        ROWNUM as rank,
        customer_id,
        customer_name,
        risk_tolerance,
        total_investment,
        order_count,
        last_order_date
    FROM (
        SELECT 
            c.customer_id,
            c.customer_name,
            c.risk_tolerance,
            COALESCE(SUM(od.quantity * od.unit_price), 0) as total_investment,
            COUNT(DISTINCT o.order_id) as order_count,
            MAX(o.order_date) as last_order_date
        FROM CUSTOMERS c
        LEFT JOIN ORDER_TABLE o ON c.customer_id = o.customer_id
        LEFT JOIN ORDER_DETAIL od ON o.order_id = od.order_id
        GROUP BY c.customer_id, c.customer_name, c.risk_tolerance
        ORDER BY total_investment DESC
    )
    WHERE ROWNUM <= 10
);

-- Query 9: Sales Trend Analysis (Last 90 Days)
-- Shows daily sales trends for the last 90 days
SELECT 
    TRUNC(o.order_date) as sale_date,
    TO_CHAR(TRUNC(o.order_date), 'Day') as day_name,
    COUNT(DISTINCT o.order_id) as daily_orders,
    COUNT(DISTINCT o.customer_id) as daily_customers,
    SUM(od.quantity) as daily_units,
    SUM(od.quantity * od.unit_price) as daily_revenue,
    -- 7-day moving average
    ROUND(AVG(SUM(od.quantity * od.unit_price)) OVER (
        ORDER BY TRUNC(o.order_date)
        ROWS BETWEEN 6 PRECEDING AND CURRENT ROW
    ), 2) as revenue_7day_ma
FROM ORDER_TABLE o
JOIN ORDER_DETAIL od ON o.order_id = od.order_id
WHERE o.order_date >= SYSDATE - 90
GROUP BY TRUNC(o.order_date)
ORDER BY sale_date;

-- Query 10: Product Cross-Selling Analysis
-- Shows which products are often bought together
SELECT 
    p1.product_name as product_a,
    p2.product_name as product_b,
    COUNT(DISTINCT o.order_id) as times_bought_together,
    COUNT(DISTINCT o.customer_id) as unique_customers,
    ROUND(AVG(p1.current_price + p2.current_price), 2) as avg_combined_price
FROM ORDER_DETAIL od1
JOIN ORDER_DETAIL od2 ON od1.order_id = od2.order_id AND od1.product_id < od2.product_id
JOIN ORDER_TABLE o ON od1.order_id = o.order_id
JOIN FINANCIALPRODUCT p1 ON od1.product_id = p1.product_id
JOIN FINANCIALPRODUCT p2 ON od2.product_id = p2.product_id
GROUP BY p1.product_name, p2.product_name
HAVING COUNT(DISTINCT o.order_id) >= 2
ORDER BY times_bought_together DESC, unique_customers DESC
FETCH FIRST 10 ROWS ONLY;

-- Query 11: Risk Exposure Report
-- Shows each customer's exposure to different risk levels
SELECT 
    c.customer_id,
    c.customer_name,
    c.risk_tolerance,
    -- Investment by risk level
    COALESCE(SUM(CASE WHEN p.risk_level = 'LOW' THEN od.quantity * od.unit_price END), 0) as low_risk_investment,
    COALESCE(SUM(CASE WHEN p.risk_level = 'MEDIUM' THEN od.quantity * od.unit_price END), 0) as medium_risk_investment,
    COALESCE(SUM(CASE WHEN p.risk_level = 'HIGH' THEN od.quantity * od.unit_price END), 0) as high_risk_investment,
    COALESCE(SUM(od.quantity * od.unit_price), 0) as total_investment,
    -- Percentage breakdown
    ROUND(
        COALESCE(SUM(CASE WHEN p.risk_level = 'LOW' THEN od.quantity * od.unit_price END), 0) * 100.0 /
        NULLIF(COALESCE(SUM(od.quantity * od.unit_price), 1), 0), 2
    ) as low_risk_percentage,
    ROUND(
        COALESCE(SUM(CASE WHEN p.risk_level = 'MEDIUM' THEN od.quantity * od.unit_price END), 0) * 100.0 /
        NULLIF(COALESCE(SUM(od.quantity * od.unit_price), 1), 0), 2
    ) as medium_risk_percentage,
    ROUND(
        COALESCE(SUM(CASE WHEN p.risk_level = 'HIGH' THEN od.quantity * od.unit_price END), 0) * 100.0 /
        NULLIF(COALESCE(SUM(od.quantity * od.unit_price), 1), 0), 2
    ) as high_risk_percentage,
    -- Risk score (higher = more risky)
    ROUND(
        (COALESCE(SUM(CASE WHEN p.risk_level = 'LOW' THEN od.quantity * od.unit_price END), 0) * 1 +
         COALESCE(SUM(CASE WHEN p.risk_level = 'MEDIUM' THEN od.quantity * od.unit_price END), 0) * 2 +
         COALESCE(SUM(CASE WHEN p.risk_level = 'HIGH' THEN od.quantity * od.unit_price END), 0) * 3) /
        NULLIF(COALESCE(SUM(od.quantity * od.unit_price), 1), 0), 2
    ) as weighted_risk_score
FROM CUSTOMERS c
LEFT JOIN ORDER_TABLE o ON c.customer_id = o.customer_id
LEFT JOIN ORDER_DETAIL od ON o.order_id = od.order_id
LEFT JOIN FINANCIALPRODUCT p ON od.product_id = p.product_id
GROUP BY c.customer_id, c.customer_name, c.risk_tolerance
ORDER BY weighted_risk_score DESC, total_investment DESC;

-- Query 12: Monthly Growth Metrics
-- Shows month-over-month growth rates
WITH monthly_stats AS (
    SELECT 
        TO_CHAR(order_date, 'YYYY-MM') as month,
        TO_CHAR(order_date, 'Month YYYY') as month_name,
        COUNT(DISTINCT order_id) as orders,
        COUNT(DISTINCT customer_id) as customers,
        SUM(total_amount) as revenue
    FROM ORDER_TABLE
    GROUP BY TO_CHAR(order_date, 'YYYY-MM'), TO_CHAR(order_date, 'Month YYYY')
)
SELECT 
    month,
    month_name,
    orders,
    customers,
    revenue,
    LAG(orders) OVER (ORDER BY month) as prev_month_orders,
    LAG(customers) OVER (ORDER BY month) as prev_month_customers,
    LAG(revenue) OVER (ORDER BY month) as prev_month_revenue,
    ROUND(
        (orders - LAG(orders) OVER (ORDER BY month)) * 100.0 /
        NULLIF(LAG(orders) OVER (ORDER BY month), 0), 2
    ) as order_growth_pct,
    ROUND(
        (customers - LAG(customers) OVER (ORDER BY month)) * 100.0 /
        NULLIF(LAG(customers) OVER (ORDER BY month), 0), 2
    ) as customer_growth_pct,
    ROUND(
        (revenue - LAG(revenue) OVER (ORDER BY month)) * 100.0 /
        NULLIF(LAG(revenue) OVER (ORDER BY month), 0), 2
    ) as revenue_growth_pct
FROM monthly_stats
ORDER BY month;

-- Query 13: Customer Retention Analysis
-- Shows repeat customer behavior
SELECT 
    customer_segment,
    customer_count,
    total_orders,
    ROUND(total_orders * 1.0 / customer_count, 2) as avg_orders_per_customer,
    total_revenue,
    ROUND(total_revenue / customer_count, 2) as avg_revenue_per_customer,
    ROUND(customer_count * 100.0 / (SELECT COUNT(*) FROM CUSTOMERS), 2) as segment_percentage
FROM (
    SELECT 
        CASE 
            WHEN order_count = 1 THEN 'One-time Buyer'
            WHEN order_count BETWEEN 2 AND 3 THEN 'Occasional Buyer (2-3 orders)'
            WHEN order_count BETWEEN 4 AND 6 THEN 'Regular Buyer (4-6 orders)'
            ELSE 'Frequent Buyer (7+ orders)'
        END as customer_segment,
        COUNT(*) as customer_count,
        SUM(order_count) as total_orders,
        SUM(total_spent) as total_revenue
    FROM (
        SELECT 
            c.customer_id,
            COUNT(DISTINCT o.order_id) as order_count,
            COALESCE(SUM(od.quantity * od.unit_price), 0) as total_spent
        FROM CUSTOMERS c
        LEFT JOIN ORDER_TABLE o ON c.customer_id = o.customer_id
        LEFT JOIN ORDER_DETAIL od ON o.order_id = od.order_id
        GROUP BY c.customer_id
    )
    GROUP BY 
        CASE 
            WHEN order_count = 1 THEN 'One-time Buyer'
            WHEN order_count BETWEEN 2 AND 3 THEN 'Occasional Buyer (2-3 orders)'
            WHEN order_count BETWEEN 4 AND 6 THEN 'Regular Buyer (4-6 orders)'
            ELSE 'Frequent Buyer (7+ orders)'
        END
)
ORDER BY 
    CASE customer_segment
        WHEN 'Frequent Buyer (7+ orders)' THEN 1
        WHEN 'Regular Buyer (4-6 orders)' THEN 2
        WHEN 'Occasional Buyer (2-3 orders)' THEN 3
        ELSE 4
    END;

-- Query 14: Time-of-Day Sales Analysis
-- Shows when orders are typically placed
SELECT 
    EXTRACT(HOUR FROM o.order_date) as hour_of_day,
    COUNT(DISTINCT o.order_id) as total_orders,
    COUNT(DISTINCT o.customer_id) as unique_customers,
    SUM(od.quantity) as total_units,
    SUM(od.quantity * od.unit_price) as total_revenue,
    ROUND(AVG(od.quantity * od.unit_price), 2) as avg_order_value,
    -- Calculate percentage of daily total
    ROUND(
        COUNT(DISTINCT o.order_id) * 100.0 /
        (SELECT COUNT(*) FROM ORDER_TABLE), 2
    ) as percentage_of_all_orders
FROM ORDER_TABLE o
JOIN ORDER_DETAIL od ON o.order_id = od.order_id
GROUP BY EXTRACT(HOUR FROM o.order_date)
ORDER BY hour_of_day;

-- Query 15: Comprehensive Business Summary
-- One comprehensive query showing all key metrics
SELECT 
    -- Customer metrics
    (SELECT COUNT(*) FROM CUSTOMERS) as total_customers,
    (SELECT COUNT(DISTINCT customer_id) FROM ORDER_TABLE) as active_customers,
    ROUND(
        (SELECT COUNT(DISTINCT customer_id) FROM ORDER_TABLE) * 100.0 /
        NULLIF((SELECT COUNT(*) FROM CUSTOMERS), 0), 2
    ) as customer_activation_rate,
    
    -- Order metrics
    (SELECT COUNT(*) FROM ORDER_TABLE) as total_orders,
    (SELECT AVG(total_amount) FROM ORDER_TABLE WHERE total_amount > 0) as avg_order_value,
    (SELECT MAX(total_amount) FROM ORDER_TABLE) as largest_order,
    
    -- Product metrics
    (SELECT COUNT(*) FROM FINANCIALPRODUCT) as total_products,
    (SELECT COUNT(*) FROM PRODUCTINVENTORY WHERE available_quantity > 0) as in_stock_products,
    (SELECT COUNT(*) FROM PRODUCTINVENTORY WHERE available_quantity = 0) as out_of_stock_products,
    
    -- Revenue metrics
    (SELECT COALESCE(SUM(total_amount), 0) FROM ORDER_TABLE) as total_revenue,
    (SELECT COALESCE(SUM(od.quantity * od.unit_price), 0) 
     FROM ORDER_DETAIL od
     JOIN ORDER_TABLE o ON od.order_id = o.order_id
     WHERE o.order_date >= TRUNC(SYSDATE, 'MM')) as current_month_revenue,
    (SELECT COALESCE(SUM(od.quantity * od.unit_price), 0) 
     FROM ORDER_DETAIL od
     JOIN ORDER_TABLE o ON od.order_id = o.order_id
     WHERE o.order_date >= TRUNC(SYSDATE, 'YYYY')) as ytd_revenue,
    
    -- Risk distribution
    (SELECT COUNT(*) FROM CUSTOMERS WHERE risk_tolerance = 'LOW') as low_risk_customers,
    (SELECT COUNT(*) FROM CUSTOMERS WHERE risk_tolerance = 'MEDIUM') as medium_risk_customers,
    (SELECT COUNT(*) FROM CUSTOMERS WHERE risk_tolerance = 'HIGH') as high_risk_customers,
    
    -- Inventory value
    (SELECT SUM(p.current_price * i.available_quantity)
     FROM FINANCIALPRODUCT p
     JOIN PRODUCTINVENTORY i ON p.product_id = i.product_id) as total_inventory_value
FROM DUAL;

-- ================================================================
-- END OF DEMONSTRATION QUERIES
-- ================================================================