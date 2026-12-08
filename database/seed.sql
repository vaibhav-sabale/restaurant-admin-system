-- Restaurant Admin & Order Management System
-- Sample Seed Data for MySQL (Prices in INR)

USE restaurant_orders;

INSERT IGNORE INTO food_items (id, name, category, description, price, available) VALUES
(1, 'Truffle Mushroom Risotto', 'Mains', 'Creamy Arborio rice with roasted wild mushrooms and parmesan', 420.00, 1),
(2, 'Wood-Fired Margherita Pizza', 'Mains', 'San Marzano tomatoes, fresh mozzarella, basil, and olive oil', 340.00, 1),
(3, 'Crispy Calamari', 'Starters', 'Lightly battered calamari rings with lemon garlic aioli', 280.00, 1),
(4, 'Herb Grilled Salmon', 'Mains', 'Atlantic salmon fillet with asparagus and citrus butter', 540.00, 1),
(5, 'Classic Caesar Salad', 'Starters', 'Romaine hearts, sourdough croutons, shaved parmesan', 240.00, 1),
(6, 'Garlic Parmesan Fries', 'Sides', 'Hand-cut fries tossed with roasted garlic and herbs', 160.00, 1),
(7, 'Spiced Mango Fizz', 'Beverages', 'Fresh mango puree, lime, chili rim, and sparkling water', 140.00, 1),
(8, 'Tiramisu Classico', 'Desserts', 'Espresso-soaked ladyfingers layered with mascarpone cream', 220.00, 1),
(9, 'Smoked Chicken Alfredo', 'Mains', 'Fettuccine tossed in aged parmesan cream with smoked chicken', 410.00, 1),
(10, 'Cold Brew Tonic', 'Beverages', 'Single-origin cold brew over artisanal tonic and orange peel', 150.00, 1);

INSERT IGNORE INTO orders (id, order_code, customer_name, mobile_number, customer_email, order_type, delivery_address, total_amount, status, notes, order_date, updated_at) VALUES
(1001, 'ORD-1001', 'Aarav Sharma', '+91-98201-44510', 'aarav.sharma@example.com', 'DELIVERY', '42 Indiranagar 100ft Rd, Bengaluru', 980.00, 'PENDING', 'Please include extra chili flakes and napkins', NOW() - INTERVAL 18 MINUTE, NOW() - INTERVAL 18 MINUTE),
(1002, 'ORD-1002', 'Maya Lin', '+91-98112-39144', 'maya.lin@example.com', 'DINE_IN', 'Table 12 - Patio', 1000.00, 'PREPARING', 'Allergic to peanuts; no garnish on salad', NOW() - INTERVAL 35 MINUTE, NOW() - INTERVAL 20 MINUTE),
(1003, 'ORD-1003', 'Daniel Brooks', '+91-98450-84211', 'daniel.brooks@example.com', 'TAKEAWAY', 'Counter Pickup', 720.00, 'READY', 'Customer arriving in 5 minutes', NOW() - INTERVAL 48 MINUTE, NOW() - INTERVAL 10 MINUTE),
(1004, 'ORD-1004', 'Priya Patel', '+91-98250-61977', 'priya.patel@example.com', 'DELIVERY', '18 Koregaon Park, Lane 6, Pune', 1270.00, 'CONFIRMED', 'Ring doorbell twice upon arrival', NOW() - INTERVAL 1 HOUR, NOW() - INTERVAL 45 MINUTE),
(1005, 'ORD-1005', 'Lucas Fernandez', '+91-98209-77420', 'lucas.f@example.com', 'DELIVERY', '88 Marine Drive, Floor 3, Mumbai', 680.00, 'DELIVERED', 'Leave with security desk', NOW() - INTERVAL 3 HOUR, NOW() - INTERVAL 2 HOUR),
(1006, 'ORD-1006', 'Sofia Chen', '+91-98104-90833', 'sofia.chen@example.com', 'DINE_IN', 'Table 4 - Main Hall', 760.00, 'DELIVERED', 'Birthday dessert candle requested', NOW() - INTERVAL 5 HOUR, NOW() - INTERVAL 4 HOUR),
(1007, 'ORD-1007', 'Ethan Wright', '+91-98330-43266', 'ethan.wright@example.com', 'TAKEAWAY', 'Counter Pickup', 520.00, 'CANCELLED', 'Cancelled by customer prior to prep', NOW() - INTERVAL 6 HOUR, NOW() - INTERVAL 5 HOUR),
(1008, 'ORD-1008', 'Nadia Al-Mansoor', '+91-98400-51290', 'nadia.m@example.com', 'DELIVERY', '14 Jubilee Hills Rd, Hyderabad', 1110.00, 'PENDING', 'No ice in mango fizz', NOW() - INTERVAL 8 MINUTE, NOW() - INTERVAL 8 MINUTE),
(1009, 'ORD-1009', 'Noah Kim', '+91-98711-68812', 'noah.kim@example.com', 'DINE_IN', 'Table 7 - Window', 840.00, 'PREPARING', 'Serve starter and mains together', NOW() - INTERVAL 27 MINUTE, NOW() - INTERVAL 14 MINUTE),
(1010, 'ORD-1010', 'Elena Rostova', '+91-98180-32088', 'elena.r@example.com', 'DELIVERY', '19 Hauz Khas Enclave, New Delhi', 880.00, 'READY', 'Gate code #4412', NOW() - INTERVAL 55 MINUTE, NOW() - INTERVAL 7 MINUTE);

INSERT IGNORE INTO order_items (id, order_id, food_item_id, item_name, quantity, unit_price, subtotal) VALUES
(1, 1001, 2, 'Wood-Fired Margherita Pizza', 2, 340.00, 680.00),
(2, 1001, 6, 'Garlic Parmesan Fries', 1, 160.00, 160.00),
(3, 1001, 7, 'Spiced Mango Fizz', 1, 140.00, 140.00),
(4, 1002, 4, 'Herb Grilled Salmon', 1, 540.00, 540.00),
(5, 1002, 5, 'Classic Caesar Salad', 1, 240.00, 240.00),
(6, 1002, 8, 'Tiramisu Classico', 1, 220.00, 220.00),
(7, 1003, 9, 'Smoked Chicken Alfredo', 1, 410.00, 410.00),
(8, 1003, 10, 'Cold Brew Tonic', 1, 150.00, 150.00),
(9, 1003, 6, 'Garlic Parmesan Fries', 1, 160.00, 160.00),
(10, 1004, 1, 'Truffle Mushroom Risotto', 2, 420.00, 840.00),
(11, 1004, 3, 'Crispy Calamari', 1, 280.00, 280.00),
(12, 1004, 10, 'Cold Brew Tonic', 1, 150.00, 150.00),
(13, 1005, 2, 'Wood-Fired Margherita Pizza', 2, 340.00, 680.00),
(14, 1006, 4, 'Herb Grilled Salmon', 1, 540.00, 540.00),
(15, 1006, 8, 'Tiramisu Classico', 1, 220.00, 220.00),
(16, 1007, 3, 'Crispy Calamari', 1, 280.00, 280.00),
(17, 1007, 5, 'Classic Caesar Salad', 1, 240.00, 240.00),
(18, 1008, 1, 'Truffle Mushroom Risotto', 1, 420.00, 420.00),
(19, 1008, 9, 'Smoked Chicken Alfredo', 1, 410.00, 410.00),
(20, 1008, 7, 'Spiced Mango Fizz', 2, 140.00, 280.00),
(21, 1009, 2, 'Wood-Fired Margherita Pizza', 1, 340.00, 340.00),
(22, 1009, 3, 'Crispy Calamari', 1, 280.00, 280.00),
(23, 1009, 8, 'Tiramisu Classico', 1, 220.00, 220.00),
(24, 1010, 4, 'Herb Grilled Salmon', 1, 540.00, 540.00),
(25, 1010, 2, 'Wood-Fired Margherita Pizza', 1, 340.00, 340.00);
