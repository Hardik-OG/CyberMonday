-- =====================================================================
-- CyberMonday Database Schema (MySQL)
-- Team BroCode | GUVI HCL Hackathon
-- Note: Uses IF NOT EXISTS to preserve existing database structures.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS cyber_monday;
USE cyber_monday;

-- 1. Categories Table
CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- 2. Products Table
CREATE TABLE IF NOT EXISTS products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL,
    discount DECIMAL(5, 2) DEFAULT 0.00,
    stock INT NOT NULL DEFAULT 0,
    category_id INT,
    image VARCHAR(255),
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
);

-- 3. Users Table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) DEFAULT 'CUSTOMER'
);

-- 4. Cart Table (User active cart)
CREATE TABLE IF NOT EXISTS cart (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 5. Cart Items Table
CREATE TABLE IF NOT EXISTS cart_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cart_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    FOREIGN KEY (cart_id) REFERENCES cart(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- 6. Orders Table
CREATE TABLE IF NOT EXISTS orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(50) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 7. Order Items Table
CREATE TABLE IF NOT EXISTS order_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT
);

-- =====================================================================
-- Default Seed Data (Non-destructive: INSERT IGNORE)
-- =====================================================================

INSERT IGNORE INTO categories (id, name) VALUES
    (1, 'Technology'),
    (2, 'Fashion'),
    (3, 'Home'),
    (4, 'Beauty'),
    (5, 'Books');

INSERT IGNORE INTO products (id, name, description, price, discount, stock, category_id, image) VALUES
    (1, 'Wireless Noise-Canceling Headphones', 'Premium over-ear headphones with 30-hour battery life and spatial audio.', 14999.00, 25.00, 18, 1, 'headphone.png'),
    (2, 'Smart Fitness Watch Series 5', 'AMOLED display, 24/7 heart-rate and SpO2 tracking with GPS.', 4999.00, 20.00, 12, 1, 'watch.png'),
    (3, 'Ultra-Slim Gaming Laptop 15.6"', 'Intel i7 13th Gen, 16GB RAM, 512GB NVMe SSD, RTX 4060 graphics.', 89999.00, 15.00, 6, 1, 'laptop.png'),
    (4, 'Minimalist Desk Lamp', 'Adjustable LED warm/cool light lamp with Qi wireless phone charger.', 2499.00, 30.00, 25, 3, 'lamp.png'),
    (5, 'Ergonomic Mesh Office Chair', 'High-back desk chair with adjustable lumbar support and 3D armrests.', 11999.00, 10.00, 4, 3, 'chair.png'),
    (6, 'Classic Denim Overshirt', '100% organic cotton vintage-wash buttoned denim shirt.', 2999.00, 40.00, 15, 2, 'shirt.png'),
    (7, 'Lightweight Road Running Shoes', 'Breathable mesh upper with high-rebound cushioning for marathons.', 3799.00, 35.00, 8, 2, 'shoe.png'),
    (8, 'Hydrating Vitamin C Facial Wash', 'Gentle foaming face wash with natural citrus extracts and hyaluronic acid.', 699.00, 20.00, 40, 4, 'wash.png'),
    (9, 'Designing Data-Intensive Applications', 'The definitive guide to distributed data systems and scalability.', 1899.00, 10.00, 20, 5, 'book.png'),
    (10, 'Portable Bluetooth Speaker', 'IPX7 waterproof outdoor speaker with 20W stereo output and deep bass.', 3499.00, 22.00, 9, 1, 'speaker.png');

