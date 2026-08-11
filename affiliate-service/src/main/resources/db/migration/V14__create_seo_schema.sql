-- SEO management: per-page meta tag overrides (polymorphic - attaches to any
-- content entity via entity_type/entity_id, or to a static page via
-- url_path), URL redirects, manual sitemap entries, and robots.txt rules.
-- entity_id deliberately has no foreign key: it points at different tables
-- depending on entity_type, so referential integrity is enforced in the
-- application layer instead.

CREATE TABLE seo_metadata
(
    id                     UUID         NOT NULL,
    entity_type            VARCHAR(30)  NOT NULL,
    entity_id              UUID,
    url_path               VARCHAR(500),
    meta_title             VARCHAR(250),
    meta_description       VARCHAR(500),
    meta_keywords          VARCHAR(500),
    canonical_url          VARCHAR(500),
    robots_index           BOOLEAN      NOT NULL DEFAULT TRUE,
    robots_follow          BOOLEAN      NOT NULL DEFAULT TRUE,
    og_title               VARCHAR(250),
    og_description         VARCHAR(500),
    og_image_url           VARCHAR(500),
    twitter_title          VARCHAR(250),
    twitter_description    VARCHAR(500),
    twitter_image_url      VARCHAR(500),
    created_at             TIMESTAMP    NOT NULL,
    updated_at             TIMESTAMP    NOT NULL,
    CONSTRAINT pk_seo_metadata PRIMARY KEY (id),
    CONSTRAINT uk_seo_metadata_entity UNIQUE (entity_type, entity_id),
    CONSTRAINT uk_seo_metadata_url_path UNIQUE (url_path)
);

CREATE INDEX idx_seo_metadata_entity_type ON seo_metadata (entity_type);

CREATE TABLE seo_redirects
(
    id             UUID         NOT NULL,
    source_path    VARCHAR(500) NOT NULL,
    target_path    VARCHAR(500) NOT NULL,
    redirect_type  VARCHAR(20)  NOT NULL DEFAULT 'PERMANENT_301',
    is_active      BOOLEAN      NOT NULL DEFAULT TRUE,
    hit_count      BIGINT       NOT NULL DEFAULT 0,
    created_at     TIMESTAMP    NOT NULL,
    updated_at     TIMESTAMP    NOT NULL,
    CONSTRAINT pk_seo_redirects PRIMARY KEY (id),
    CONSTRAINT uk_seo_redirects_source_path UNIQUE (source_path)
);

CREATE INDEX idx_seo_redirects_active ON seo_redirects (is_active);

CREATE TABLE seo_sitemap_entries
(
    id                 UUID          NOT NULL,
    url_path           VARCHAR(500)  NOT NULL,
    priority           NUMERIC(2, 1) NOT NULL DEFAULT 0.5,
    change_frequency   VARCHAR(20)   NOT NULL DEFAULT 'WEEKLY',
    is_active          BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at         TIMESTAMP     NOT NULL,
    updated_at         TIMESTAMP     NOT NULL,
    CONSTRAINT pk_seo_sitemap_entries PRIMARY KEY (id),
    CONSTRAINT uk_seo_sitemap_entries_url_path UNIQUE (url_path)
);

CREATE INDEX idx_seo_sitemap_entries_active ON seo_sitemap_entries (is_active);

CREATE TABLE seo_robots_rules
(
    id                UUID         NOT NULL,
    user_agent        VARCHAR(100) NOT NULL DEFAULT '*',
    directive_type    VARCHAR(20)  NOT NULL,
    path              VARCHAR(500) NOT NULL,
    display_order     INTEGER      NOT NULL DEFAULT 0,
    created_at        TIMESTAMP    NOT NULL,
    updated_at        TIMESTAMP    NOT NULL,
    CONSTRAINT pk_seo_robots_rules PRIMARY KEY (id)
);

CREATE INDEX idx_seo_robots_rules_display_order ON seo_robots_rules (display_order);
