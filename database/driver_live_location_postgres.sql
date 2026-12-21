-- Driver live location fields (PostgreSQL).
-- Run once if production does not use spring.jpa.hibernate.ddl-auto=update.
ALTER TABLE drivers ADD COLUMN IF NOT EXISTS latitude DOUBLE PRECISION NULL;
ALTER TABLE drivers ADD COLUMN IF NOT EXISTS longitude DOUBLE PRECISION NULL;
ALTER TABLE drivers ADD COLUMN IF NOT EXISTS heading DOUBLE PRECISION NULL;
