-- Clean up duplicate tables
-- Run this first to avoid conflicts

BEGIN
    -- Drop duplicate tables (keep the ones we'll use)
    FOR table_rec IN (SELECT table_name FROM user_tables 
                      WHERE table_name IN ('CUSTOMER', 'PRODUCT', 'ORDERS', 'ORDERDETAIL'))
    LOOP
        EXECUTE IMMEDIATE 'DROP TABLE ' || table_rec.table_name || ' CASCADE CONSTRAINTS';
        DBMS_OUTPUT.PUT_LINE('Dropped table: ' || table_rec.table_name);
    END LOOP;
    
    -- Drop sequences if they exist
    FOR seq_rec IN (SELECT sequence_name FROM user_sequences 
                    WHERE sequence_name LIKE '%_SEQ')
    LOOP
        EXECUTE IMMEDIATE 'DROP SEQUENCE ' || seq_rec.sequence_name;
        DBMS_OUTPUT.PUT_LINE('Dropped sequence: ' || seq_rec.sequence_name);
    END LOOP;
    
    DBMS_OUTPUT.PUT_LINE('Cleanup completed.');
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('Error: ' || SQLERRM);
END;
/