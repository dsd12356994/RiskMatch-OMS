-- ================================================================
-- COMP2411 Financial System - Database Cleanup Script
-- ================================================================
-- This script removes all project tables and data
-- Use this to reset the database for a fresh start
-- ================================================================

SET SERVEROUTPUT ON;
SET FEEDBACK ON;
SET VERIFY OFF;

PROMPT ============================================
PROMPT Financial System - Database Cleanup
PROMPT ============================================

-- Confirm with user
ACCEPT cleanup_confirm CHAR PROMPT 'Are you sure you want to delete all project data? (YES/NO): '

DECLARE
    v_confirm VARCHAR2(10) := UPPER('&cleanup_confirm');
    v_count NUMBER;
BEGIN
    IF v_confirm != 'YES' THEN
        DBMS_OUTPUT.PUT_LINE('Cleanup cancelled by user.');
        RETURN;
    END IF;
    
    DBMS_OUTPUT.PUT_LINE('Starting database cleanup...');
    DBMS_OUTPUT.PUT_LINE('=============================');
    
    -- Drop tables in correct order (respecting foreign keys)
    FOR table_rec IN (
        SELECT table_name 
        FROM user_tables 
        WHERE table_name IN (
            'ORDER_DETAIL', 'ORDER_TABLE', 'PRODUCTINVENTORY', 
            'FINANCIALPRODUCT', 'CUSTOMERS'
        )
        ORDER BY CASE table_name
            WHEN 'ORDER_DETAIL' THEN 1
            WHEN 'ORDER_TABLE' THEN 2
            WHEN 'PRODUCTINVENTORY' THEN 3
            WHEN 'FINANCIALPRODUCT' THEN 4
            WHEN 'CUSTOMERS' THEN 5
            ELSE 6
        END
    ) LOOP
        BEGIN
            EXECUTE IMMEDIATE 'DROP TABLE ' || table_rec.table_name || ' CASCADE CONSTRAINTS';
            DBMS_OUTPUT.PUT_LINE('✓ Dropped table: ' || table_rec.table_name);
        EXCEPTION
            WHEN OTHERS THEN
                DBMS_OUTPUT.PUT_LINE('✗ Error dropping ' || table_rec.table_name || ': ' || SQLERRM);
        END;
    END LOOP;
    
    -- Drop sequences
    FOR seq_rec IN (
        SELECT sequence_name 
        FROM user_sequences 
        WHERE sequence_name LIKE '%_SEQ'
    ) LOOP
        BEGIN
            EXECUTE IMMEDIATE 'DROP SEQUENCE ' || seq_rec.sequence_name;
            DBMS_OUTPUT.PUT_LINE('✓ Dropped sequence: ' || seq_rec.sequence_name);
        EXCEPTION
            WHEN OTHERS THEN
                DBMS_OUTPUT.PUT_LINE('✗ Error dropping sequence ' || seq_rec.sequence_name || ': ' || SQLERRM);
        END;
    END LOOP;
    
    -- Drop indexes
    FOR idx_rec IN (
        SELECT index_name 
        FROM user_indexes 
        WHERE table_name IN ('CUSTOMERS', 'FINANCIALPRODUCT', 'PRODUCTINVENTORY', 'ORDER_TABLE', 'ORDER_DETAIL')
        AND index_name NOT LIKE 'SYS_%'
    ) LOOP
        BEGIN
            EXECUTE IMMEDIATE 'DROP INDEX ' || idx_rec.index_name;
            DBMS_OUTPUT.PUT_LINE('✓ Dropped index: ' || idx_rec.index_name);
        EXCEPTION
            WHEN OTHERS THEN
                DBMS_OUTPUT.PUT_LINE('✗ Error dropping index ' || idx_rec.index_name || ': ' || SQLERRM);
        END;
    END LOOP;
    
    -- Check what's left
    DBMS_OUTPUT.PUT_LINE('');
    DBMS_OUTPUT.PUT_LINE('Remaining user tables:');
    SELECT COUNT(*) INTO v_count FROM user_tables;
    
    IF v_count = 0 THEN
        DBMS_OUTPUT.PUT_LINE('✓ No user tables remaining.');
    ELSE
        FOR tab IN (SELECT table_name FROM user_tables ORDER BY table_name) LOOP
            DBMS_OUTPUT.PUT_LINE('  - ' || tab.table_name);
        END LOOP;
    END IF;
    
    DBMS_OUTPUT.PUT_LINE('');
    DBMS_OUTPUT.PUT_LINE('=============================');
    DBMS_OUTPUT.PUT_LINE('Cleanup completed successfully!');
    DBMS_OUTPUT.PUT_LINE('You can now run 02_create_tables.sql to recreate the schema.');
    
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('Error during cleanup: ' || SQLERRM);
        DBMS_OUTPUT.PUT_LINE('Please check foreign key constraints and try again.');
END;
/

-- Display final status
PROMPT 
PROMPT ============================================
PROMPT Final Database Status
PROMPT ============================================

COLUMN "Table Name" FORMAT A30
COLUMN "Status" FORMAT A20

SELECT 
    table_name as "Table Name",
    CASE 
        WHEN table_name IN ('CUSTOMERS', 'FINANCIALPRODUCT', 'PRODUCTINVENTORY', 'ORDER_TABLE', 'ORDER_DETAIL')
        THEN 'SHOULD BE DROPPED'
        ELSE 'OTHER TABLE'
    END as "Status"
FROM user_tables
ORDER BY "Status", table_name;

-- Check for orphaned sequences
PROMPT 
PROMPT Checking for sequences...
SELECT 
    sequence_name as "Sequence Name",
    'ORPHANED' as "Status"
FROM user_sequences
WHERE sequence_name LIKE '%_SEQ';

PROMPT 
PROMPT ============================================
PROMPT To recreate the database:
PROMPT 1. Run 02_create_tables.sql
PROMPT 2. Run 03_insert_data.sql
PROMPT 3. Run 04_demo_queries.sql for testing
PROMPT ============================================

-- Clean up SQL*Plus settings
SET FEEDBACK ON;
SET VERIFY ON;