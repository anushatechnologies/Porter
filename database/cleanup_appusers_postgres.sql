-- Run once against production PostgreSQL/RDS after taking a backup.
-- AppUser is mapped to "appusers" in AppUser.java.
BEGIN;

-- Keep the newest row for each phone number.
DELETE FROM appusers older
USING appusers newer
WHERE newer.phone = older.phone
  AND newer.id > older.id
  AND older.phone IS NOT NULL
  AND TRIM(older.phone) <> '';

-- Blank signup emails are not identifiers.
UPDATE appusers
SET email = NULL
WHERE email IS NOT NULL AND TRIM(email) = '';

COMMIT;

-- Verify no duplicate non-blank phones remain before applying the constraint:
-- SELECT phone, COUNT(*) FROM appusers
-- WHERE phone IS NOT NULL AND TRIM(phone) <> ''
-- GROUP BY phone HAVING COUNT(*) > 1;

ALTER TABLE appusers ADD CONSTRAINT uk_appusers_phone UNIQUE (phone);
