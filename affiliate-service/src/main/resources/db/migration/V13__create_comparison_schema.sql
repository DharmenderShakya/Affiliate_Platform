-- Comparisons: same editorial workflow shape as blog articles / buying guides
-- (status, publishedAt/scheduledPublishAt, category, author, tags reused from
-- the existing taxonomies), plus a side-by-side product comparison table:
-- an ordered list of compared products (comparison_products) and an ordered
-- list of comparison attributes/specs (comparison_attributes), with one
-- value per attribute-per-product cell (comparison_attribute_values).

CREATE TABLE comparisons
(
    id                    UUID         NOT NULL,
    title                 VARCHAR(250) NOT NULL,
    slug                  VARCHAR(280) NOT NULL,
    excerpt               VARCHAR(500),
    content               TEXT         NOT NULL,
    featured_image_url    VARCHAR(500),
    category_id           UUID,
    author_id             UUID,
    status                VARCHAR(20)  NOT NULL DEFAULT 'DRAFT',
    published_at          TIMESTAMP,
    scheduled_publish_at  TIMESTAMP,
    is_featured           BOOLEAN      NOT NULL DEFAULT FALSE,
    is_ai_generated       BOOLEAN      NOT NULL DEFAULT FALSE,
    view_count            BIGINT       NOT NULL DEFAULT 0,
    created_at            TIMESTAMP    NOT NULL,
    updated_at            TIMESTAMP    NOT NULL,
    CONSTRAINT pk_comparisons PRIMARY KEY (id),
    CONSTRAINT uk_comparisons_slug UNIQUE (slug),
    CONSTRAINT fk_comparisons_category FOREIGN KEY (category_id) REFERENCES categories (id) ON DELETE SET NULL,
    CONSTRAINT fk_comparisons_author FOREIGN KEY (author_id) REFERENCES users (id) ON DELETE SET NULL
);

CREATE INDEX idx_comparisons_category_id ON comparisons (category_id);
CREATE INDEX idx_comparisons_author_id ON comparisons (author_id);
CREATE INDEX idx_comparisons_status ON comparisons (status);

CREATE TABLE comparison_tags
(
    comparison_id UUID NOT NULL,
    tag_id        UUID NOT NULL,
    CONSTRAINT pk_comparison_tags PRIMARY KEY (comparison_id, tag_id),
    CONSTRAINT fk_comparison_tags_comparison FOREIGN KEY (comparison_id) REFERENCES comparisons (id) ON DELETE CASCADE,
    CONSTRAINT fk_comparison_tags_tag FOREIGN KEY (tag_id) REFERENCES tags (id) ON DELETE CASCADE
);

CREATE INDEX idx_comparison_tags_tag_id ON comparison_tags (tag_id);

-- The products being compared. A proper entity (not a bare M:N) since each
-- entry carries its own display order and highlight (e.g. "Best Value").
CREATE TABLE comparison_products
(
    id               UUID          NOT NULL,
    comparison_id    UUID          NOT NULL,
    product_id       UUID          NOT NULL,
    display_order    INTEGER       NOT NULL DEFAULT 0,
    highlight_label  VARCHAR(150),
    note             VARCHAR(2000),
    created_at       TIMESTAMP     NOT NULL,
    updated_at       TIMESTAMP     NOT NULL,
    CONSTRAINT pk_comparison_products PRIMARY KEY (id),
    CONSTRAINT uk_comparison_products_comparison_product UNIQUE (comparison_id, product_id),
    CONSTRAINT fk_comparison_products_comparison FOREIGN KEY (comparison_id) REFERENCES comparisons (id) ON DELETE CASCADE,
    CONSTRAINT fk_comparison_products_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE
);

CREATE INDEX idx_comparison_products_comparison_id ON comparison_products (comparison_id);
CREATE INDEX idx_comparison_products_product_id ON comparison_products (product_id);

-- Rows of the comparison table (e.g. "Battery Life", "Weight", "Price").
CREATE TABLE comparison_attributes
(
    id             UUID         NOT NULL,
    comparison_id  UUID         NOT NULL,
    name           VARCHAR(150) NOT NULL,
    display_order  INTEGER      NOT NULL DEFAULT 0,
    created_at     TIMESTAMP    NOT NULL,
    updated_at     TIMESTAMP    NOT NULL,
    CONSTRAINT pk_comparison_attributes PRIMARY KEY (id),
    CONSTRAINT fk_comparison_attributes_comparison FOREIGN KEY (comparison_id) REFERENCES comparisons (id) ON DELETE CASCADE
);

CREATE INDEX idx_comparison_attributes_comparison_id ON comparison_attributes (comparison_id);

-- One cell of the comparison table: the value of a given attribute for a
-- given compared product.
CREATE TABLE comparison_attribute_values
(
    id                       UUID      NOT NULL,
    comparison_attribute_id  UUID      NOT NULL,
    comparison_product_id    UUID      NOT NULL,
    value                    VARCHAR(500) NOT NULL,
    created_at               TIMESTAMP NOT NULL,
    updated_at               TIMESTAMP NOT NULL,
    CONSTRAINT pk_comparison_attribute_values PRIMARY KEY (id),
    CONSTRAINT uk_comparison_attribute_values_attr_product UNIQUE (comparison_attribute_id, comparison_product_id),
    CONSTRAINT fk_comparison_attribute_values_attribute FOREIGN KEY (comparison_attribute_id) REFERENCES comparison_attributes (id) ON DELETE CASCADE,
    CONSTRAINT fk_comparison_attribute_values_product FOREIGN KEY (comparison_product_id) REFERENCES comparison_products (id) ON DELETE CASCADE
);

CREATE INDEX idx_comparison_attribute_values_attribute_id ON comparison_attribute_values (comparison_attribute_id);
CREATE INDEX idx_comparison_attribute_values_product_id ON comparison_attribute_values (comparison_product_id);
