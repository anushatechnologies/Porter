-- Safe additive migration for the Master API contracts (PostgreSQL).
-- Run after taking a production database backup.
ALTER TABLE orders ADD COLUMN IF NOT EXISTS delivery_otp VARCHAR(10) NULL;
ALTER TABLE orders ADD COLUMN IF NOT EXISTS otp_expires_at TIMESTAMP NULL;
ALTER TABLE orders ADD COLUMN IF NOT EXISTS cancellation_reason VARCHAR(500) NULL;
