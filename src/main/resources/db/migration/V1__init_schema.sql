CREATE TABLE orders (
                        id UUID PRIMARY KEY,
                        customer_id VARCHAR(128) NOT NULL,
                        status VARCHAR(32) NOT NULL,
                        total_amount NUMERIC(19, 2) NOT NULL,
                        created_at TIMESTAMP NOT NULL
);

CREATE TABLE order_items (
                             id UUID PRIMARY KEY,
                             order_id UUID NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
                             product_id VARCHAR(128) NOT NULL,
                             quantity INTEGER NOT NULL,
                             unit_price NUMERIC(19, 2) NOT NULL,
                             subtotal NUMERIC(19, 2) NOT NULL
);

CREATE INDEX idx_order_items_order_id ON order_items(order_id);

CREATE TABLE idempotency_keys (
                                  idempotency_key VARCHAR(128) PRIMARY KEY,
                                  request_hash VARCHAR(64) NOT NULL,
                                  status VARCHAR(32) NOT NULL,
                                  order_id UUID,
                                  response_payload JSONB,
                                  created_at TIMESTAMP NOT NULL,
                                  updated_at TIMESTAMP NOT NULL
);

CREATE TABLE outbox_events (
                               id UUID PRIMARY KEY,
                               aggregate_type VARCHAR(64) NOT NULL,
                               aggregate_id UUID NOT NULL,
                               event_type VARCHAR(128) NOT NULL,
                               payload JSONB NOT NULL,
                               status VARCHAR(32) NOT NULL,
                               attempts INTEGER NOT NULL DEFAULT 0,
                               next_retry_at TIMESTAMP NOT NULL,
                               created_at TIMESTAMP NOT NULL,
                               published_at TIMESTAMP
);

CREATE INDEX idx_outbox_pending ON outbox_events(status, next_retry_at);
