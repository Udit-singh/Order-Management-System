CREATE TABLE customers (
  id SERIAL PRIMARY KEY,
  name TEXT NOT NULL,
  email TEXT NOT NULL UNIQUE,
  address TEXT,
  created_at TIMESTAMP DEFAULT now()
);

CREATE TABLE orders (
  id SERIAL PRIMARY KEY,
  customer_id INT REFERENCES customers(id),
  order_date TIMESTAMP NOT NULL DEFAULT now(),
  status TEXT NOT NULL DEFAULT 'PENDING',
  total_value NUMERIC(12,2),
  soft_deleted BOOLEAN DEFAULT FALSE,
  version INT DEFAULT 0,
  created_at TIMESTAMP DEFAULT now(),
  updated_at TIMESTAMP DEFAULT now()
);

CREATE TABLE order_items (
  id SERIAL PRIMARY KEY,
  order_id INT REFERENCES orders(id) ON DELETE CASCADE,
  product_name TEXT NOT NULL,
  price NUMERIC(12,2) NOT NULL,
  quantity INT NOT NULL,
  created_at TIMESTAMP DEFAULT now()
);

CREATE TABLE order_finalization_jobs (
  id SERIAL PRIMARY KEY,
  order_id INT REFERENCES orders(id),
  created_at TIMESTAMP DEFAULT now(),
  processed BOOLEAN DEFAULT FALSE,
  processed_at TIMESTAMP
);
