-- Convert purchase_status enum to VARCHAR for Hibernate @Enumerated(EnumType.STRING) compatibility
ALTER TABLE inventory.purchases ALTER COLUMN status TYPE VARCHAR(20) USING status::text;
