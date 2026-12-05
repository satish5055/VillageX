-- Non-destructive, idempotent migration for existing villagex_db installations (MySQL Community 8.0+).
-- Preserves all existing records in villages, users, businesses, products, customer_orders, and order_items.
USE villagex_db;

DELIMITER $$
DROP PROCEDURE IF EXISTS villagex_add_col$$
CREATE PROCEDURE villagex_add_col(IN p_table VARCHAR(64), IN p_col VARCHAR(64), IN p_def VARCHAR(255))
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = p_table AND COLUMN_NAME = p_col
    ) THEN
        SET @ddl = CONCAT('ALTER TABLE `', p_table, '` ADD COLUMN `', p_col, '` ', p_def);
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

CALL villagex_add_col('villages', 'active', 'TINYINT(1) DEFAULT 1');
CALL villagex_add_col('villages', 'created_at', 'DATETIME DEFAULT CURRENT_TIMESTAMP');
UPDATE villages SET active = 1 WHERE active IS NULL;

ALTER TABLE users MODIFY COLUMN role VARCHAR(30) NOT NULL DEFAULT 'CUSTOMER';
CALL villagex_add_col('users', 'mobile_number', 'VARCHAR(20)');
CALL villagex_add_col('users', 'status', 'VARCHAR(20) DEFAULT ''ACTIVE''');
CALL villagex_add_col('users', 'reset_token_hash', 'VARCHAR(128)');
CALL villagex_add_col('users', 'reset_token_expires_at', 'DATETIME');
CALL villagex_add_col('users', 'created_at', 'DATETIME DEFAULT CURRENT_TIMESTAMP');
CALL villagex_add_col('users', 'updated_at', 'DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP');
UPDATE users SET status = 'ACTIVE' WHERE status IS NULL OR status = '';

CALL villagex_add_col('businesses', 'ecosystem_category', 'VARCHAR(40) DEFAULT ''GENERAL''');
CALL villagex_add_col('businesses', 'village_id', 'BIGINT');
CALL villagex_add_col('businesses', 'district', 'VARCHAR(100)');
CALL villagex_add_col('businesses', 'state', 'VARCHAR(100)');
CALL villagex_add_col('businesses', 'business_address', 'VARCHAR(500)');
CALL villagex_add_col('businesses', 'contact_phone', 'VARCHAR(20)');
CALL villagex_add_col('businesses', 'document_path', 'VARCHAR(255)');
CALL villagex_add_col('businesses', 'rejection_reason', 'VARCHAR(500)');
CALL villagex_add_col('businesses', 'reviewed_by', 'BIGINT');
CALL villagex_add_col('businesses', 'reviewed_at', 'DATETIME');
CALL villagex_add_col('businesses', 'created_at', 'DATETIME DEFAULT CURRENT_TIMESTAMP');
CALL villagex_add_col('businesses', 'updated_at', 'DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP');
UPDATE businesses SET ecosystem_category = 'GENERAL' WHERE ecosystem_category IS NULL;

CALL villagex_add_col('products', 'discount_percent', 'DECIMAL(5, 2) DEFAULT 0.00');
CALL villagex_add_col('products', 'unit_label', 'VARCHAR(50) DEFAULT ''1 unit''');
CALL villagex_add_col('products', 'category_id', 'BIGINT');
CALL villagex_add_col('products', 'ecosystem_section', 'VARCHAR(40) DEFAULT ''GENERAL''');
CALL villagex_add_col('products', 'product_status', 'VARCHAR(30) DEFAULT ''ACTIVE''');
CALL villagex_add_col('products', 'primary_image_path', 'VARCHAR(255)');
CALL villagex_add_col('products', 'created_at', 'DATETIME DEFAULT CURRENT_TIMESTAMP');
CALL villagex_add_col('products', 'updated_at', 'DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP');

CALL villagex_add_col('customer_orders', 'order_number', 'VARCHAR(40)');
CALL villagex_add_col('customer_orders', 'checkout_reference', 'VARCHAR(40)');
CALL villagex_add_col('customer_orders', 'business_id', 'BIGINT');
CALL villagex_add_col('customer_orders', 'subtotal_amount', 'DECIMAL(10, 2) DEFAULT 0.00');
CALL villagex_add_col('customer_orders', 'delivery_fee', 'DECIMAL(10, 2) DEFAULT 0.00');
CALL villagex_add_col('customer_orders', 'discount_amount', 'DECIMAL(10, 2) DEFAULT 0.00');
CALL villagex_add_col('customer_orders', 'payment_method', 'VARCHAR(30) DEFAULT ''COD''');
CALL villagex_add_col('customer_orders', 'payment_status', 'VARCHAR(30) DEFAULT ''PENDING''');
CALL villagex_add_col('customer_orders', 'recipient_name', 'VARCHAR(100)');
CALL villagex_add_col('customer_orders', 'recipient_phone', 'VARCHAR(20)');
CALL villagex_add_col('customer_orders', 'cancellation_reason', 'VARCHAR(500)');
CALL villagex_add_col('customer_orders', 'updated_at', 'DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP');
UPDATE customer_orders SET order_number = CONCAT('VX-LEGACY-', order_id) WHERE order_number IS NULL;

CALL villagex_add_col('order_items', 'product_name_snapshot', 'VARCHAR(150)');
CALL villagex_add_col('order_items', 'discount_amount', 'DECIMAL(10, 2) DEFAULT 0.00');
CALL villagex_add_col('order_items', 'line_total', 'DECIMAL(10, 2)');

DROP PROCEDURE IF EXISTS villagex_add_col;
