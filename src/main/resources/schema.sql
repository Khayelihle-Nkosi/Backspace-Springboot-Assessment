-- Schema for orders-api (H2)

CREATE TABLE customers (
                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                         name VARCHAR(200) NOT NULL,
                         surname VARCHAR(200) NOT NULL,
                         phone_nr VARCHAR(20),
                         email VARCHAR(255) NOT NULL,
                         CONSTRAINT uq_customers_email UNIQUE (email)
);

CREATE TABLE products (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        name VARCHAR(200) NOT NULL,
                        description VARCHAR(1000),
                        price DECIMAL(19,2) NOT NULL
);

CREATE TABLE orders (
                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                      order_reference_number VARCHAR(64) NOT NULL,
                      customer_id BIGINT NOT NULL,
                      product_id BIGINT NOT NULL,
                      quantity INT NOT NULL,
                      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                      CONSTRAINT uq_orders_ref UNIQUE (order_reference_number),
                      CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE,
                      CONSTRAINT fk_orders_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT
);

Create INDEX idx_customers_id ON customers(id);
Create INDEX idx_customers_email ON customers(email);
Create INDEX idx_customers_phone_nr ON customers(phone_nr);

Create INDEX idx_products_id ON products(id);
Create INDEX idx_products_name ON products(name);

Create INDEX idx_orders_id ON orders(id);
CREATE INDEX idx_orders_customer ON orders(customer_id);
