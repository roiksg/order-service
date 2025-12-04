------------------------------------------------------------
-- Очистка связанных таблиц (child → parent)
------------------------------------------------------------
DELETE FROM order_items;
DELETE FROM orders;
DELETE FROM items;

-- Сброс последовательностей (для автоинкремента)
ALTER SEQUENCE items_id_seq RESTART WITH 1;
ALTER SEQUENCE orders_id_seq RESTART WITH 1;
ALTER SEQUENCE order_items_id_seq RESTART WITH 1;

------------------------------------------------------------
-- Таблица: items
------------------------------------------------------------
INSERT INTO items (name, price)
VALUES
    ('Laptop Lenovo ThinkPad X1', 2500.00),
    ('Smartphone Samsung A54', 780.00),
    ('Wireless Mouse Logitech M590', 45.50),
    ('Mechanical Keyboard Keychron K8', 120.99),
    ('USB-C Cable 1m', 9.99);

------------------------------------------------------------
-- Таблица: orders
-- user_id — фиктивные UUID (замени при необходимости)
------------------------------------------------------------
INSERT INTO orders (user_id, status, total_price, create_date, deleted)
VALUES
    ('11111111-1111-1111-1111-111111111111', 'CREATED',  2890.50, CURRENT_DATE, false),
    ('22222222-2222-2222-2222-222222222222', 'PAID',     780.00, CURRENT_DATE - INTERVAL '1 day', false),
    ('33333333-3333-3333-3333-333333333333', 'CANCELLED', 120.99, CURRENT_DATE - INTERVAL '2 day', false);

------------------------------------------------------------
-- Таблица: order_items
-- Пример: товары в заказах
------------------------------------------------------------
-- Order 1
INSERT INTO order_items (order_id, item_id, quantity) VALUES (1, 1, 1); -- Laptop
INSERT INTO order_items (order_id, item_id, quantity) VALUES (1, 3, 2); -- Mouse x2

-- Order 2
INSERT INTO order_items (order_id, item_id, quantity) VALUES (2, 2, 1); -- Smartphone

-- Order 3
INSERT INTO order_items (order_id, item_id, quantity) VALUES (3, 4, 1); -- Keyboard
