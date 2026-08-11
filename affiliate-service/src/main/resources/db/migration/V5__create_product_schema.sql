-- Product table for the affiliate catalog: product listings that link out to
-- a merchant via affiliate_url, optionally organized by category and brand.

CREATE TABLE products
(
    id                 UUID           NOT NULL,
    name               VARCHAR(200)   NOT NULL,
    slug               VARCHAR(220)   NOT NULL,
    short_description  VARCHAR(500),
    description        VARCHAR(2000),
    sku                VARCHAR(100),
    price              NUMERIC(12, 2) NOT NULL,
    discount_price     NUMERIC(12, 2),
    affiliate_url      VARCHAR(1000)  NOT NULL,
    image_url          VARCHAR(500),
    category_id        UUID,
    brand_id           UUID,
    rating             NUMERIC(2, 1),
    display_order      INTEGER        NOT NULL DEFAULT 0,
    is_active          BOOLEAN        NOT NULL DEFAULT TRUE,
    is_featured        BOOLEAN        NOT NULL DEFAULT FALSE,
    is_published       BOOLEAN        NOT NULL DEFAULT FALSE,
    deleted_at         TIMESTAMP,
    created_at         TIMESTAMP      NOT NULL,
    updated_at         TIMESTAMP      NOT NULL,
    CONSTRAINT pk_products PRIMARY KEY (id),
    CONSTRAINT uk_products_slug UNIQUE (slug),
    CONSTRAINT uk_products_sku UNIQUE (sku),
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories (id) ON DELETE SET NULL,
    CONSTRAINT fk_products_brand FOREIGN KEY (brand_id) REFERENCES brands (id) ON DELETE SET NULL
);

CREATE INDEX idx_products_category_id ON products (category_id);
CREATE INDEX idx_products_brand_id ON products (brand_id);
CREATE INDEX idx_products_deleted_at ON products (deleted_at);
