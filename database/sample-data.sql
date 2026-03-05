USE shopnow_db;

-- INSERT TEST USERS
INSERT INTO users (email, password, first_name, last_name, phone, role, is_verified, is_active) VALUES
('admin@shopnow.com', '$2a$10$dXJ3SW6G7P50eS3xNjxABuJPM7SKVzfaVTMCBMTIEzJAC/zZmZZ2i', 'Admin', 'User', '9999999999', 'ADMIN', TRUE, TRUE),
('seller@shopnow.com', '$2a$10$dXJ3SW6G7P50eS3xNjxABuJPM7SKVzfaVTMCBMTIEzJAC/zZmZZ2i', 'Rajesh', 'Kumar', '8888888888', 'SELLER', TRUE, TRUE),
('buyer@shopnow.com', '$2a$10$dXJ3SW6G7P50eS3xNjxABuJPM7SKVzfaVTMCBMTIEzJAC/zZmZZ2i', 'Amit', 'Singh', '7777777777', 'BUYER', TRUE, TRUE),
('delivery@shopnow.com', '$2a$10$dXJ3SW6G7P50eS3xNjxABuJPM7SKVzfaVTMCBMTIEzJAC/zZmZZ2i', 'Ravi', 'Patel', '6666666666', 'DELIVERY_PARTNER', TRUE, TRUE);

-- INSERT SELLERS
INSERT INTO sellers (user_id, store_name, description, rating, followers, products_count, is_verified) VALUES
(2, 'Electronics Store', 'Premium electronics and gadgets', 4.5, 1200, 50, TRUE);

-- INSERT DELIVERY PARTNERS
INSERT INTO delivery_partners (user_id, license_number, vehicle_type, is_active, rating, deliveries) VALUES
(4, 'DL123456789', 'MOTORCYCLE', TRUE, 4.8, 450);

-- INSERT PRODUCTS
INSERT INTO products (name, description, price, discount, category, image, brand, stock, rating, reviews, seller_id, is_active) VALUES
('Wireless Headphones', 'High quality wireless headphones with noise cancellation', 2999.00, 300.00, 'Electronics', 'https://via.placeholder.com/300x300?text=Headphones', 'Generic', 50, 4.5, 120, 2, TRUE),
('Smart Watch', 'Advanced fitness tracking smartwatch', 5999.00, 500.00, 'Electronics', 'https://via.placeholder.com/300x300?text=SmartWatch', 'Generic', 30, 4.3, 85, 2, TRUE),
('USB-C Cable', 'High speed USB-C charging cable', 399.00, 0.00, 'Accessories', 'https://via.placeholder.com/300x300?text=Cable', 'Generic', 200, 4.7, 250, 2, TRUE),
('Phone Stand', 'Adjustable phone stand for desk', 599.00, 50.00, 'Accessories', 'https://via.placeholder.com/300x300?text=Stand', 'Generic', 100, 4.4, 145, 2, TRUE),
('Portable Charger', '20000mAh portable power bank', 1999.00, 200.00, 'Electronics', 'https://via.placeholder.com/300x300?text=Charger', 'Generic', 75, 4.6, 310, 2, TRUE),
('Screen Protector', 'Tempered glass screen protector', 299.00, 0.00, 'Accessories', 'https://via.placeholder.com/300x300?text=Protector', 'Generic', 500, 4.5, 180, 2, TRUE),
('Phone Case', 'Durable protective phone case', 699.00, 100.00, 'Accessories', 'https://via.placeholder.com/300x300?text=Case', 'Generic', 150, 4.4, 220, 2, TRUE),
('Bluetooth Speaker', 'Portable waterproof speaker', 1599.00, 150.00, 'Electronics', 'https://via.placeholder.com/300x300?text=Speaker', 'Generic', 40, 4.6, 195, 2, TRUE);

-- INSERT CART FOR TEST BUYER
INSERT INTO carts (user_id, total_price) VALUES (3, 0);

-- INSERT ORDERS FOR TEST BUYER
INSERT INTO orders (order_number, user_id, total_price, status, payment_status, shipping_address) VALUES
('ORD-001-2024', 3, 3299.00, 'DELIVERED', 'COMPLETED', 'New Delhi, India'),
('ORD-002-2024', 3, 7598.00, 'SHIPPED', 'COMPLETED', 'Mumbai, India');

-- INSERT ORDER ITEMS
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(1, 1, 1, 2999.00),
(1, 3, 1, 300.00),
(2, 2, 1, 5999.00),
(2, 5, 1, 1599.00);

-- INSERT SHIPMENTS
INSERT INTO shipments (order_id, tracking_number, status, carrier, estimated_delivery, actual_delivery, delivery_partner_id) VALUES
(1, 'SHIP-001-2024', 'DELIVERED', 'FedEx', '2024-03-10', '2024-03-08', 4),
(2, 'SHIP-002-2024', 'IN_TRANSIT', 'DHL', '2024-03-15', NULL, 4);

-- INSERT SHIPMENT TRACKING
INSERT INTO shipment_tracking (shipment_id, status, location, description) VALUES
(1, 'PROCESSING', 'New Delhi', 'Order packed and ready for pickup'),
(1, 'IN_TRANSIT', 'Delhi to Mumbai', 'Package in transit'),
(1, 'DELIVERED', 'Mumbai', 'Package delivered successfully'),
(2, 'PROCESSING', 'Delhi Center', 'Order confirmed and processing'),
(2, 'IN_TRANSIT', 'Delhi to Bangalore', 'Package picked up and on the way');

-- INSERT REVIEWS
INSERT INTO reviews (product_id, user_id, rating, comment) VALUES
(1, 3, 5, 'Excellent headphones, great sound quality!'),
(3, 3, 4, 'Good cable, has lasted long'),
(2, 3, 5, 'Amazing smartwatch, very helpful for fitness tracking');

-- INSERT WISHLIST
INSERT INTO wishlists (user_id, product_id) VALUES
(3, 8),
(3, 2);
