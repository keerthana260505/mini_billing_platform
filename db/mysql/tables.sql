-- Creates the 5 tables in the database you are currently using.
-- Order matters: a table must exist before another table can point to it.

CREATE TABLE customers (
    id    INT AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(100) NOT NULL,
    phone VARCHAR(20)  NOT NULL UNIQUE
);

CREATE TABLE products (
    id    INT AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(100)  NOT NULL,
    price DECIMAL(12,2) NOT NULL,
    CHECK (price > 0)
);

CREATE TABLE orders (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT  NOT NULL,
    order_date  DATE NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

CREATE TABLE order_items (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    order_id     INT           NOT NULL,
    product_id   INT           NOT NULL,
    product_name VARCHAR(100)  NOT NULL,   -- copy of the name when it was sold
    unit_price   DECIMAL(12,2) NOT NULL,   -- copy of the price when it was sold
    quantity     INT           NOT NULL,
    FOREIGN KEY (order_id)   REFERENCES orders(id),
    FOREIGN KEY (product_id) REFERENCES products(id),
    CHECK (quantity > 0)
);

CREATE TABLE invoices (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    order_id      INT           NOT NULL UNIQUE,  -- one invoice per order
    customer_name VARCHAR(100)  NOT NULL,         -- copy of the name when it was sold
    invoice_date  DATE          NOT NULL,
    subtotal      DECIMAL(12,2) NOT NULL,
    cgst_rate     DECIMAL(5,2)  NOT NULL,         -- 9.00 means 9%
    sgst_rate     DECIMAL(5,2)  NOT NULL,
    cgst          DECIMAL(12,2) NOT NULL,
    sgst          DECIMAL(12,2) NOT NULL,
    total         DECIMAL(12,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id)
);

-- Makes "all invoices in December" fast to find.
CREATE INDEX idx_invoices_date ON invoices(invoice_date);
