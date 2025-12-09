CREATE TABLE categories (
id SERIAL PRIMARY KEY,
name VARCHAR(255) NOT NULL
);

CREATE TABLE products (
id SERIAL PRIMARY KEY,
name VARCHAR(255) NOT NULL,
price NUMERIC(10,2) NOT NULL,
creation_datetime TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
category_id INTEGER REFERENCES categories(id)
);

-- Création des index
CREATE INDEX idx_products_name ON products (lower(name));
CREATE INDEX idx_categories_name ON categories (lower(name));
CREATE INDEX idx_products_creation ON products (creation_datetime);
