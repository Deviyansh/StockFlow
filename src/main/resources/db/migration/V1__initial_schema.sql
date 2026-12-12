CREATE TABLE IF NOT EXISTS users (
 id UUID PRIMARY KEY, name VARCHAR(100) NOT NULL, email VARCHAR(255) NOT NULL UNIQUE,
 password_hash VARCHAR(100) NOT NULL, role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER' CHECK(role IN ('CUSTOMER','ADMIN')),
 created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE TABLE IF NOT EXISTS products (
 id UUID PRIMARY KEY, name VARCHAR(200) NOT NULL, description TEXT, sku VARCHAR(80) NOT NULL UNIQUE,
 price NUMERIC(12,2) NOT NULL CHECK(price>=0), active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(), updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE TABLE IF NOT EXISTS inventory (
 product_id UUID PRIMARY KEY REFERENCES products(id), on_hand_quantity INTEGER NOT NULL DEFAULT 0 CHECK(on_hand_quantity>=0),
 reserved_quantity INTEGER NOT NULL DEFAULT 0 CHECK(reserved_quantity>=0 AND reserved_quantity<=on_hand_quantity),
 updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE TABLE IF NOT EXISTS orders (
 id UUID PRIMARY KEY, user_id UUID NOT NULL REFERENCES users(id), total_amount NUMERIC(12,2) NOT NULL CHECK(total_amount>=0),
 status VARCHAR(20) NOT NULL CHECK(status IN ('PENDING','CONFIRMED','CANCELLED','EXPIRED')),
 idempotency_key VARCHAR(100) NOT NULL, created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(), updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
 UNIQUE(user_id,idempotency_key)
);
CREATE TABLE IF NOT EXISTS order_items (
 id UUID PRIMARY KEY, order_id UUID NOT NULL REFERENCES orders(id), product_id UUID NOT NULL REFERENCES products(id),
 quantity INTEGER NOT NULL CHECK(quantity>0), unit_price NUMERIC(12,2) NOT NULL CHECK(unit_price>=0), UNIQUE(order_id,product_id)
);
CREATE TABLE IF NOT EXISTS reservations (
 id UUID PRIMARY KEY, order_item_id UUID NOT NULL UNIQUE REFERENCES order_items(id), product_id UUID NOT NULL REFERENCES products(id),
 quantity INTEGER NOT NULL CHECK(quantity>0), status VARCHAR(20) NOT NULL CHECK(status IN ('ACTIVE','CONFIRMED','RELEASED')),
 expires_at TIMESTAMPTZ NOT NULL, created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE TABLE IF NOT EXISTS payment_records (
 id UUID PRIMARY KEY, order_id UUID NOT NULL REFERENCES orders(id), amount NUMERIC(12,2) NOT NULL CHECK(amount>=0),
 status VARCHAR(20) NOT NULL CHECK(status IN ('SUCCESS','FAILED')), idempotency_key VARCHAR(100) NOT NULL,
 created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(), UNIQUE(order_id,idempotency_key)
);
CREATE TABLE IF NOT EXISTS inventory_transactions (
 id UUID PRIMARY KEY, product_id UUID NOT NULL REFERENCES products(id), actor_user_id UUID REFERENCES users(id),
 order_id UUID REFERENCES orders(id), transaction_type VARCHAR(20) NOT NULL CHECK(transaction_type IN ('STOCK_IN','STOCK_OUT','RESERVE','RELEASE','SALE')),
 quantity INTEGER NOT NULL CHECK(quantity>0), created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_products_active_name ON products(active,name);
CREATE INDEX IF NOT EXISTS idx_orders_user_created ON orders(user_id,created_at DESC);
CREATE INDEX IF NOT EXISTS idx_orders_status_created ON orders(status,created_at);
CREATE INDEX IF NOT EXISTS idx_reservations_due ON reservations(expires_at) WHERE status='ACTIVE';
CREATE INDEX IF NOT EXISTS idx_inventory_tx_product ON inventory_transactions(product_id,created_at DESC);
