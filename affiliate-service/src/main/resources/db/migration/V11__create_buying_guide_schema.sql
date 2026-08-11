-- Buying guides: same editorial workflow shape as blog articles (status,
-- publishedAt/scheduledPublishAt, category, author, tags reused from the
-- existing taxonomies), plus an ordered list of recommended products with
-- per-recommendation metadata (label, note) - the feature that distinguishes
-- a buying guide from a plain article.

CREATE TABLE buying_guides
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
    CONSTRAINT pk_buying_guides PRIMARY KEY (id),
    CONSTRAINT uk_buying_guides_slug UNIQUE (slug),
    CONSTRAINT fk_buying_guides_category FOREIGN KEY (category_id) REFERENCES categories (id) ON DELETE SET NULL,
    CONSTRAINT fk_buying_guides_author FOREIGN KEY (author_id) REFERENCES users (id) ON DELETE SET NULL
);

CREATE INDEX idx_buying_guides_category_id ON buying_guides (category_id);
CREATE INDEX idx_buying_guides_author_id ON buying_guides (author_id);
CREATE INDEX idx_buying_guides_status ON buying_guides (status);

CREATE TABLE buying_guide_tags
(
    buying_guide_id UUID NOT NULL,
    tag_id          UUID NOT NULL,
    CONSTRAINT pk_buying_guide_tags PRIMARY KEY (buying_guide_id, tag_id),
    CONSTRAINT fk_buying_guide_tags_guide FOREIGN KEY (buying_guide_id) REFERENCES buying_guides (id) ON DELETE CASCADE,
    CONSTRAINT fk_buying_guide_tags_tag FOREIGN KEY (tag_id) REFERENCES tags (id) ON DELETE CASCADE
);

CREATE INDEX idx_buying_guide_tags_tag_id ON buying_guide_tags (tag_id);

-- Recommended products within a guide. A proper entity (not a bare M:N) since
-- each recommendation carries its own order, label, and note.
CREATE TABLE buying_guide_products
(
    id                    UUID          NOT NULL,
    buying_guide_id       UUID          NOT NULL,
    product_id            UUID          NOT NULL,
    display_order         INTEGER       NOT NULL DEFAULT 0,
    recommendation_label  VARCHAR(150),
    note                  VARCHAR(2000),
    created_at            TIMESTAMP     NOT NULL,
    updated_at            TIMESTAMP     NOT NULL,
    CONSTRAINT pk_buying_guide_products PRIMARY KEY (id),
    CONSTRAINT uk_buying_guide_products_guide_product UNIQUE (buying_guide_id, product_id),
    CONSTRAINT fk_buying_guide_products_guide FOREIGN KEY (buying_guide_id) REFERENCES buying_guides (id) ON DELETE CASCADE,
    CONSTRAINT fk_buying_guide_products_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE
);

CREATE INDEX idx_buying_guide_products_guide_id ON buying_guide_products (buying_guide_id);
CREATE INDEX idx_buying_guide_products_product_id ON buying_guide_products (product_id);
