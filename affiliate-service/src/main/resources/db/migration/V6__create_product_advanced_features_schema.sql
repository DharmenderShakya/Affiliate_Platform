-- Advanced product management features: specifications, attributes, tags,
-- image gallery, and directed product-to-product relations (related /
-- cross-sell / up-sell).

CREATE TABLE product_specifications
(
    id             UUID         NOT NULL,
    product_id     UUID         NOT NULL,
    name           VARCHAR(150) NOT NULL,
    value          VARCHAR(500) NOT NULL,
    display_order  INTEGER      NOT NULL DEFAULT 0,
    created_at     TIMESTAMP    NOT NULL,
    updated_at     TIMESTAMP    NOT NULL,
    CONSTRAINT pk_product_specifications PRIMARY KEY (id),
    CONSTRAINT fk_product_specifications_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE
);

CREATE INDEX idx_product_specifications_product_id ON product_specifications (product_id);

CREATE TABLE product_attributes
(
    id             UUID         NOT NULL,
    product_id     UUID         NOT NULL,
    name           VARCHAR(150) NOT NULL,
    value          VARCHAR(500) NOT NULL,
    display_order  INTEGER      NOT NULL DEFAULT 0,
    created_at     TIMESTAMP    NOT NULL,
    updated_at     TIMESTAMP    NOT NULL,
    CONSTRAINT pk_product_attributes PRIMARY KEY (id),
    CONSTRAINT fk_product_attributes_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE
);

CREATE INDEX idx_product_attributes_product_id ON product_attributes (product_id);

CREATE TABLE tags
(
    id          UUID         NOT NULL,
    name        VARCHAR(100) NOT NULL,
    slug        VARCHAR(120) NOT NULL,
    created_at  TIMESTAMP    NOT NULL,
    updated_at  TIMESTAMP    NOT NULL,
    CONSTRAINT pk_tags PRIMARY KEY (id),
    CONSTRAINT uk_tags_name UNIQUE (name),
    CONSTRAINT uk_tags_slug UNIQUE (slug)
);

CREATE TABLE product_tags
(
    product_id UUID NOT NULL,
    tag_id     UUID NOT NULL,
    CONSTRAINT pk_product_tags PRIMARY KEY (product_id, tag_id),
    CONSTRAINT fk_product_tags_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE,
    CONSTRAINT fk_product_tags_tag FOREIGN KEY (tag_id) REFERENCES tags (id) ON DELETE CASCADE
);

CREATE INDEX idx_product_tags_tag_id ON product_tags (tag_id);

-- Image gallery: one row per image, one of which may be flagged as primary (cover image).
CREATE TABLE product_images
(
    id             UUID         NOT NULL,
    product_id     UUID         NOT NULL,
    image_url      VARCHAR(500) NOT NULL,
    alt_text       VARCHAR(255),
    display_order  INTEGER      NOT NULL DEFAULT 0,
    is_primary     BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at     TIMESTAMP    NOT NULL,
    updated_at     TIMESTAMP    NOT NULL,
    CONSTRAINT pk_product_images PRIMARY KEY (id),
    CONSTRAINT fk_product_images_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE
);

CREATE INDEX idx_product_images_product_id ON product_images (product_id);

-- Directed product-to-product relations. Each is independent: linking A -> B
-- as related does not imply B -> A (matches how catalogs commonly work).
CREATE TABLE product_related
(
    product_id         UUID NOT NULL,
    related_product_id UUID NOT NULL,
    CONSTRAINT pk_product_related PRIMARY KEY (product_id, related_product_id),
    CONSTRAINT fk_product_related_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE,
    CONSTRAINT fk_product_related_related_product FOREIGN KEY (related_product_id) REFERENCES products (id) ON DELETE CASCADE
);

CREATE TABLE product_cross_sell
(
    product_id             UUID NOT NULL,
    cross_sell_product_id  UUID NOT NULL,
    CONSTRAINT pk_product_cross_sell PRIMARY KEY (product_id, cross_sell_product_id),
    CONSTRAINT fk_product_cross_sell_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE,
    CONSTRAINT fk_product_cross_sell_cross_sell_product FOREIGN KEY (cross_sell_product_id) REFERENCES products (id) ON DELETE CASCADE
);

CREATE TABLE product_up_sell
(
    product_id          UUID NOT NULL,
    up_sell_product_id  UUID NOT NULL,
    CONSTRAINT pk_product_up_sell PRIMARY KEY (product_id, up_sell_product_id),
    CONSTRAINT fk_product_up_sell_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE,
    CONSTRAINT fk_product_up_sell_up_sell_product FOREIGN KEY (up_sell_product_id) REFERENCES products (id) ON DELETE CASCADE
);

CREATE INDEX idx_product_related_related_product_id ON product_related (related_product_id);
CREATE INDEX idx_product_cross_sell_cross_sell_product_id ON product_cross_sell (cross_sell_product_id);
CREATE INDEX idx_product_up_sell_up_sell_product_id ON product_up_sell (up_sell_product_id);
