-- Production migration for the existing appusers/notifications tables (PostgreSQL).
-- Run after taking a database backup.
ALTER TABLE appusers ADD COLUMN IF NOT EXISTS fcm_token VARCHAR(512) NULL;
ALTER TABLE notifications ADD COLUMN IF NOT EXISTS user_id BIGINT NULL;
ALTER TABLE notifications ADD COLUMN IF NOT EXISTS booking_id VARCHAR(100) NULL;
ALTER TABLE notifications ADD COLUMN IF NOT EXISTS notification_type VARCHAR(50) DEFAULT 'ORDER_UPDATE';
ALTER TABLE notifications ADD COLUMN IF NOT EXISTS is_read BOOLEAN DEFAULT FALSE;
ALTER TABLE notifications ADD COLUMN IF NOT EXISTS created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
