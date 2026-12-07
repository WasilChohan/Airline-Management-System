USE airline_db;

SET @checked_in_exists = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'bookings'
      AND column_name = 'checked_in'
);

SET @checkin_migration = IF(
    @checked_in_exists = 0,
    'ALTER TABLE bookings ADD COLUMN checked_in BOOLEAN NOT NULL DEFAULT FALSE',
    'SELECT 1'
);

PREPARE checkin_statement FROM @checkin_migration;
EXECUTE checkin_statement;
DEALLOCATE PREPARE checkin_statement;
