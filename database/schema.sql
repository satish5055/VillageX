-- VillageX Complete MySQL 8+ Relational Schema
CREATE DATABASE IF NOT EXISTS villagex_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE villagex_db;

CREATE TABLE IF NOT EXISTS villages (
    village_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    village_name VARCHAR(100) NOT NULL,
    district VARCHAR(100),
    state VARCHAR(100),
    pincode VARCHAR(10),
    active TINYINT(1) DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_villages_name (village_name),
    INDEX idx_villages_district_state (district, state)
);

CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    mobile_number VARCHAR(20),
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'CUSTOMER',
    status VARCHAR(20) DEFAULT 'ACTIVE',
    reset_token_hash VARCHAR(128),
    reset_token_expires_at DATETIME,
    village_id BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_village FOREIGN KEY (village_id) REFERENCES villages(village_id),
    INDEX idx_users_role (role),
    INDEX idx_users_status (status),
    INDEX idx_users_reset_token (reset_token_hash)
);

CREATE TABLE IF NOT EXISTS businesses (
    business_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    owner_id BIGINT NOT NULL,
    business_name VARCHAR(150) NOT NULL,
    business_type VARCHAR(100),
    ecosystem_category VARCHAR(40) DEFAULT 'GENERAL',
    description VARCHAR(1000),
    village_id BIGINT,
    district VARCHAR(100),
    state VARCHAR(100),
    business_address VARCHAR(500),
    contact_phone VARCHAR(20),
    document_path VARCHAR(255),
    verification_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    rejection_reason VARCHAR(500),
    reviewed_by BIGINT,
    reviewed_at DATETIME,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_businesses_owner FOREIGN KEY (owner_id) REFERENCES users(user_id),
    CONSTRAINT fk_businesses_village FOREIGN KEY (village_id) REFERENCES villages(village_id),
    CONSTRAINT fk_businesses_reviewer FOREIGN KEY (reviewed_by) REFERENCES users(user_id),
    INDEX idx_businesses_status (verification_status),
    INDEX idx_businesses_type (business_type),
    INDEX idx_businesses_ecosystem (ecosystem_category)
);

CREATE TABLE IF NOT EXISTS vendor_applications (
    application_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    business_id BIGINT NOT NULL,
    applicant_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    document_path VARCHAR(255),
    admin_notes VARCHAR(500),
    reviewed_by BIGINT,
    submitted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at DATETIME,
    CONSTRAINT fk_vapp_business FOREIGN KEY (business_id) REFERENCES businesses(business_id),
    CONSTRAINT fk_vapp_applicant FOREIGN KEY (applicant_id) REFERENCES users(user_id),
    CONSTRAINT fk_vapp_reviewer FOREIGN KEY (reviewed_by) REFERENCES users(user_id),
    INDEX idx_vendor_app_status (status),
    INDEX idx_vendor_app_business (business_id)
);

CREATE TABLE IF NOT EXISTS product_categories (
    category_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    slug VARCHAR(120) NOT NULL UNIQUE,
    description VARCHAR(500),
    ecosystem_section VARCHAR(40) DEFAULT 'GENERAL',
    active TINYINT(1) DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_category_ecosystem (ecosystem_section)
);

CREATE TABLE IF NOT EXISTS products (
    product_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    business_id BIGINT NOT NULL,
    product_name VARCHAR(150) NOT NULL,
    description VARCHAR(2000),
    price DECIMAL(10, 2) NOT NULL,
    discount_percent DECIMAL(5, 2) DEFAULT 0.00,
    stock_quantity INT NOT NULL DEFAULT 0,
    unit_label VARCHAR(50) DEFAULT '1 unit',
    category VARCHAR(100),
    category_id BIGINT,
    ecosystem_section VARCHAR(40) DEFAULT 'GENERAL',
    product_status VARCHAR(30) DEFAULT 'ACTIVE',
    primary_image_path VARCHAR(255),
    active TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_products_business FOREIGN KEY (business_id) REFERENCES businesses(business_id),
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES product_categories(category_id),
    INDEX idx_products_name (product_name),
    INDEX idx_products_category (category),
    INDEX idx_products_ecosystem (ecosystem_section),
    INDEX idx_products_active (active)
);

CREATE TABLE IF NOT EXISTS product_images (
    image_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id BIGINT NOT NULL,
    image_path VARCHAR(255) NOT NULL,
    primary_image TINYINT(1) DEFAULT 0,
    display_order INT DEFAULT 0,
    uploaded_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pimg_product FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS carts (
    cart_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL UNIQUE,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_carts_customer FOREIGN KEY (customer_id) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS cart_items (
    cart_item_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    cart_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    added_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ci_cart FOREIGN KEY (cart_id) REFERENCES carts(cart_id) ON DELETE CASCADE,
    CONSTRAINT fk_ci_product FOREIGN KEY (product_id) REFERENCES products(product_id),
    CONSTRAINT uk_cart_product UNIQUE (cart_id, product_id)
);

CREATE TABLE IF NOT EXISTS addresses (
    address_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL,
    recipient_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    address_line1 VARCHAR(250) NOT NULL,
    address_line2 VARCHAR(250),
    village_name VARCHAR(100) NOT NULL,
    district VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    pincode VARCHAR(10) NOT NULL,
    default_address TINYINT(1) DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_addr_customer FOREIGN KEY (customer_id) REFERENCES users(user_id),
    INDEX idx_addresses_customer (customer_id)
);

CREATE TABLE IF NOT EXISTS customer_orders (
    order_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_number VARCHAR(40) UNIQUE,
    checkout_reference VARCHAR(40),
    customer_id BIGINT NOT NULL,
    business_id BIGINT,
    subtotal_amount DECIMAL(10, 2) DEFAULT 0.00,
    delivery_fee DECIMAL(10, 2) DEFAULT 0.00,
    discount_amount DECIMAL(10, 2) DEFAULT 0.00,
    total_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    order_status VARCHAR(30) NOT NULL DEFAULT 'PLACED',
    payment_method VARCHAR(30) DEFAULT 'COD',
    payment_status VARCHAR(30) DEFAULT 'PENDING',
    recipient_name VARCHAR(100),
    recipient_phone VARCHAR(20),
    delivery_address VARCHAR(1000),
    cancellation_reason VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES users(user_id),
    CONSTRAINT fk_orders_business FOREIGN KEY (business_id) REFERENCES businesses(business_id),
    INDEX idx_orders_customer (customer_id),
    INDEX idx_orders_business (business_id),
    INDEX idx_orders_status (order_status),
    INDEX idx_orders_checkout_ref (checkout_reference)
);

CREATE TABLE IF NOT EXISTS order_items (
    order_item_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name_snapshot VARCHAR(150),
    quantity INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    discount_amount DECIMAL(10, 2) DEFAULT 0.00,
    line_total DECIMAL(10, 2),
    CONSTRAINT fk_oi_order FOREIGN KEY (order_id) REFERENCES customer_orders(order_id) ON DELETE CASCADE,
    CONSTRAINT fk_oi_product FOREIGN KEY (product_id) REFERENCES products(product_id)
);

CREATE TABLE IF NOT EXISTS payments (
    payment_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    payment_method VARCHAR(30) NOT NULL DEFAULT 'COD',
    payment_provider VARCHAR(40) DEFAULT 'COD',
    payment_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    transaction_id VARCHAR(100) UNIQUE,
    gateway_order_id VARCHAR(100),
    refund_amount DECIMAL(10, 2) DEFAULT 0.00,
    refund_reference VARCHAR(100),
    refund_reason VARCHAR(500),
    refunded_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_pay_order FOREIGN KEY (order_id) REFERENCES customer_orders(order_id),
    CONSTRAINT fk_pay_customer FOREIGN KEY (customer_id) REFERENCES users(user_id),
    INDEX idx_payments_order (order_id),
    INDEX idx_payments_customer (customer_id),
    INDEX idx_payments_status (payment_status)
);

CREATE TABLE IF NOT EXISTS delivery_partners (
    partner_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,
    mobile_number VARCHAR(20) NOT NULL,
    village_id BIGINT,
    district VARCHAR(100),
    state VARCHAR(100),
    vehicle_type VARCHAR(40) NOT NULL DEFAULT 'MOTORCYCLE',
    vehicle_number VARCHAR(40),
    license_number VARCHAR(60),
    approval_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    available TINYINT(1) DEFAULT 1,
    rejection_reason VARCHAR(500),
    reviewed_by BIGINT,
    reviewed_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_dp_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT fk_dp_village FOREIGN KEY (village_id) REFERENCES villages(village_id),
    CONSTRAINT fk_dp_reviewer FOREIGN KEY (reviewed_by) REFERENCES users(user_id),
    INDEX idx_dp_status (approval_status)
);

CREATE TABLE IF NOT EXISTS deliveries (
    delivery_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    partner_id BIGINT NOT NULL,
    delivery_status VARCHAR(30) NOT NULL DEFAULT 'ASSIGNED',
    delivery_notes VARCHAR(500),
    assigned_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    accepted_at DATETIME,
    picked_up_at DATETIME,
    delivered_at DATETIME,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_del_order FOREIGN KEY (order_id) REFERENCES customer_orders(order_id),
    CONSTRAINT fk_del_partner FOREIGN KEY (partner_id) REFERENCES delivery_partners(partner_id),
    INDEX idx_deliveries_order (order_id),
    INDEX idx_deliveries_partner (partner_id),
    INDEX idx_deliveries_status (delivery_status)
);

CREATE TABLE IF NOT EXISTS wishlists (
    wishlist_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_wl_customer FOREIGN KEY (customer_id) REFERENCES users(user_id),
    CONSTRAINT fk_wl_product FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE,
    CONSTRAINT uk_wishlist_customer_product UNIQUE (customer_id, product_id)
);

CREATE TABLE IF NOT EXISTS reviews (
    review_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    rating INT NOT NULL,
    comment VARCHAR(1000),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rev_product FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE,
    CONSTRAINT fk_rev_customer FOREIGN KEY (customer_id) REFERENCES users(user_id),
    CONSTRAINT uk_review_customer_product UNIQUE (customer_id, product_id),
    INDEX idx_reviews_product (product_id)
);

CREATE TABLE IF NOT EXISTS services (
    service_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    provider_id BIGINT NOT NULL,
    business_id BIGINT,
    village_id BIGINT,
    service_title VARCHAR(150) NOT NULL,
    service_category VARCHAR(60) NOT NULL,
    description VARCHAR(1000),
    rate_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    rate_unit VARCHAR(40) DEFAULT 'PER_VISIT',
    contact_phone VARCHAR(20),
    active TINYINT(1) DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_srv_provider FOREIGN KEY (provider_id) REFERENCES users(user_id),
    CONSTRAINT fk_srv_business FOREIGN KEY (business_id) REFERENCES businesses(business_id),
    CONSTRAINT fk_srv_village FOREIGN KEY (village_id) REFERENCES villages(village_id),
    INDEX idx_services_category (service_category),
    INDEX idx_services_active (active)
);

CREATE TABLE IF NOT EXISTS service_bookings (
    booking_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    service_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    preferred_date DATE NOT NULL,
    service_address VARCHAR(500) NOT NULL,
    contact_phone VARCHAR(20) NOT NULL,
    notes VARCHAR(1000),
    booking_status VARCHAR(30) NOT NULL DEFAULT 'REQUESTED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sb_service FOREIGN KEY (service_id) REFERENCES services(service_id),
    CONSTRAINT fk_sb_customer FOREIGN KEY (customer_id) REFERENCES users(user_id),
    INDEX idx_sb_customer (customer_id),
    INDEX idx_sb_service (service_id)
);

CREATE TABLE IF NOT EXISTS jobs (
    job_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    posted_by BIGINT NOT NULL,
    business_id BIGINT,
    village_id BIGINT,
    title VARCHAR(150) NOT NULL,
    job_type VARCHAR(40) NOT NULL DEFAULT 'FULL_TIME',
    skill_category VARCHAR(100),
    description VARCHAR(1500),
    compensation VARCHAR(100),
    openings INT DEFAULT 1,
    active TINYINT(1) DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_jobs_poster FOREIGN KEY (posted_by) REFERENCES users(user_id),
    CONSTRAINT fk_jobs_business FOREIGN KEY (business_id) REFERENCES businesses(business_id),
    CONSTRAINT fk_jobs_village FOREIGN KEY (village_id) REFERENCES villages(village_id),
    INDEX idx_jobs_type (job_type),
    INDEX idx_jobs_active (active)
);

CREATE TABLE IF NOT EXISTS job_applications (
    application_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    job_id BIGINT NOT NULL,
    applicant_id BIGINT NOT NULL,
    applicant_phone VARCHAR(20) NOT NULL,
    skills_summary VARCHAR(300) NOT NULL,
    cover_note VARCHAR(1000),
    status VARCHAR(30) NOT NULL DEFAULT 'APPLIED',
    applied_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ja_job FOREIGN KEY (job_id) REFERENCES jobs(job_id),
    CONSTRAINT fk_ja_applicant FOREIGN KEY (applicant_id) REFERENCES users(user_id),
    CONSTRAINT uk_job_applicant UNIQUE (job_id, applicant_id)
);

CREATE TABLE IF NOT EXISTS community_posts (
    post_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    author_id BIGINT NOT NULL,
    village_id BIGINT,
    post_type VARCHAR(30) NOT NULL DEFAULT 'ANNOUNCEMENT',
    title VARCHAR(150) NOT NULL,
    content VARCHAR(2000) NOT NULL,
    event_date DATE,
    location VARCHAR(200),
    active TINYINT(1) DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cp_author FOREIGN KEY (author_id) REFERENCES users(user_id),
    CONSTRAINT fk_cp_village FOREIGN KEY (village_id) REFERENCES villages(village_id),
    INDEX idx_community_type (post_type)
);

CREATE TABLE IF NOT EXISTS notifications (
    notification_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    event_type VARCHAR(50) NOT NULL DEFAULT 'SYSTEM',
    title VARCHAR(150) NOT NULL,
    message VARCHAR(500) NOT NULL,
    read_flag TINYINT(1) DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    INDEX idx_notifications_user (user_id),
    INDEX idx_notifications_type (event_type)
);
