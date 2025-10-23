-- Seed customers
INSERT INTO customers (name, surname, phone_nr, email)
VALUES ( 'John', 'Doe', '0821234567', 'john@doe.com');

INSERT INTO customers (name, surname, phone_nr, email)
VALUES ('Thabo', 'Mokoena', '0812345678', 'thabo@mokoena.com');

-- Seed products
INSERT INTO products (name, description, price)
VALUES ('Standard Widget', 'A basic widget', 19.99);

INSERT INTO products (name, description, price)
VALUES ('Advanced Gadget', 'An advanced gadget with extra features', 49.95);

-- Seed orders (deterministic references for seed data)
INSERT INTO orders (order_reference_number, customer_id, product_id, quantity, created_at)
VALUES ('20251022-0001', 1, 1, 2, CURRENT_TIMESTAMP);

INSERT INTO orders (order_reference_number, customer_id, product_id, quantity, created_at)
VALUES ('20251022-0002', 2, 2, 1, CURRENT_TIMESTAMP);
