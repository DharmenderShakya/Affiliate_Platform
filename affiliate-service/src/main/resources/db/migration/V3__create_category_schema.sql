-- Category table for CMS content organization, supporting a self-referencing
-- parent/child hierarchy (top-level categories have a NULL parent_id).

CREATE TABLE categories
(
    id             UUID         NOT NULL,
    name           VARCHAR(150) NOT NULL,
    slug           VARCHAR(180) NOT NULL,
    description    VARCHAR(1000),
    image_url      VARCHAR(500),
    parent_id      UUID,
    display_order  INTEGER      NOT NULL DEFAULT 0,
    is_active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMP    NOT NULL,
    updated_at     TIMESTAMP    NOT NULL,
    CONSTRAINT pk_categories PRIMARY KEY (id),
    CONSTRAINT uk_categories_slug UNIQUE (slug),
    CONSTRAINT fk_categories_parent FOREIGN KEY (parent_id) REFERENCES categories (id) ON DELETE SET NULL
);

CREATE INDEX idx_categories_parent_id ON categories (parent_id);
