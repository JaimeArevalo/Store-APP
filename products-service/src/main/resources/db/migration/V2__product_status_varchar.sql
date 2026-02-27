-- Convert product_status enum to VARCHAR for Hibernate @Enumerated(EnumType.STRING) compatibility
ALTER TABLE products.products ALTER COLUMN status TYPE VARCHAR(20) USING status::text;
