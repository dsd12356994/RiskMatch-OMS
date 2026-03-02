-- Create standardized tables for Financial System
-- Based on your existing table structures

-- Create sequences for ID generation
CREATE SEQUENCE customer_seq START WITH 1001 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE product_seq START WITH 2001 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE order_seq START WITH 3001 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE detail_seq START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

-- CUSTOMERS table (using your existing structure)
CREATE TABLE CUSTOMERS (
    customer_id NUMBER PRIMARY KEY,
    customer_name VARCHAR2(100) NOT NULL,
    risk_tolerance VARCHAR2(20) CHECK (risk_tolerance IN ('LOW', 'MEDIUM', 'HIGH'))
);

-- FINANCIALPRODUCT table (using your existing structure)
CREATE TABLE FINANCIALPRODUCT (
    product_id NUMBER PRIMARY KEY,
    product_name VARCHAR2(100) NOT NULL,
    risk_level VARCHAR2(20) CHECK (risk_level IN ('LOW', 'MEDIUM', 'HIGH')),
    current_price NUMBER(10,2) DEFAULT 0.00
);

-- PRODUCTINVENTORY table
CREATE TABLE PRODUCTINVENTORY (
    product_id NUMBER PRIMARY KEY,
    available_quantity NUMBER DEFAULT 0 CHECK (available_quantity >= 0),
    CONSTRAINT fk_inventory_product FOREIGN KEY (product_id) 
        REFERENCES FINANCIALPRODUCT(product_id) ON DELETE CASCADE
);

-- ORDER_TABLE table
CREATE TABLE ORDER_TABLE (
    order_id NUMBER PRIMARY KEY,
    customer_id NUMBER NOT NULL,
    order_date DATE DEFAULT SYSDATE,
    total_amount NUMBER(10,2) DEFAULT 0.00,
    order_type VARCHAR2(20) DEFAULT 'STANDARD',
    CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) 
        REFERENCES CUSTOMERS(customer_id) ON DELETE CASCADE
);

-- ORDER_DETAIL table
CREATE TABLE ORDER_DETAIL (
    detail_id NUMBER PRIMARY KEY,
    order_id NUMBER NOT NULL,
    product_id NUMBER NOT NULL,
    quantity NUMBER NOT NULL CHECK (quantity > 0),
    unit_price NUMBER(10,2) NOT NULL,
    CONSTRAINT fk_detail_order FOREIGN KEY (order_id) 
        REFERENCES ORDER_TABLE(order_id) ON DELETE CASCADE,
    CONSTRAINT fk_detail_product FOREIGN KEY (product_id) 
        REFERENCES FINANCIALPRODUCT(product_id)
);

-- Create indexes for better performance
CREATE INDEX idx_customers_risk ON CUSTOMERS(risk_tolerance);
CREATE INDEX idx_products_risk ON FINANCIALPRODUCT(risk_level);
CREATE INDEX idx_orders_date ON ORDER_TABLE(order_date);
CREATE INDEX idx_orders_customer ON ORDER_TABLE(customer_id);
CREATE INDEX idx_details_order ON ORDER_DETAIL(order_id);
CREATE INDEX idx_details_product ON ORDER_DETAIL(product_id);

-- Display table information
SELECT table_name, num_rows 
FROM user_tables 
WHERE table_name IN ('CUSTOMERS', 'FINANCIALPRODUCT', 'PRODUCTINVENTORY', 'ORDER_TABLE', 'ORDER_DETAIL')
ORDER BY table_name;