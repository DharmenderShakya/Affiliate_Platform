-- Brand table for CMS content organization (product/affiliate brands).
-- Brands are flat (no hierarchy), unlike categories.

CREATE TABLE brands
(
    id             UUID         NOT NULL,
    name           VARCHAR(150) NOT NULL,
    slug           VARCHAR(180) NOT NULL,
    description    VARCHAR(1000),
    logo_url       VARCHAR(500),
    banner_url     VARCHAR(500),
    website_url    VARCHAR(500),
    display_order  INTEGER      NOT NULL DEFAULT 0,
    is_active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMP    NOT NULL,
    updated_at     TIMESTAMP    NOT NULL,
    CONSTRAINT pk_brands PRIMARY KEY (id),
    CONSTRAINT uk_brands_slug UNIQUE (slug)
);
