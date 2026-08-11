-- Blog articles: reuses the existing categories and tags taxonomies rather
-- than introducing blog-specific equivalents. author_id is nullable with
-- ON DELETE SET NULL (matching ai_generation_requests.requested_by) so
-- deleting a user never blocks, and never cascades away, existing content.

CREATE TABLE blog_articles
(
    id                  UUID         NOT NULL,
    title               VARCHAR(250) NOT NULL,
    slug                VARCHAR(280) NOT NULL,
    excerpt             VARCHAR(500),
    content             TEXT         NOT NULL,
    featured_image_url  VARCHAR(500),
    category_id         UUID,
    author_id           UUID,
    status              VARCHAR(20)  NOT NULL DEFAULT 'DRAFT',
    published_at        TIMESTAMP,
    scheduled_publish_at TIMESTAMP,
    is_featured         BOOLEAN      NOT NULL DEFAULT FALSE,
    is_ai_generated     BOOLEAN      NOT NULL DEFAULT FALSE,
    view_count          BIGINT       NOT NULL DEFAULT 0,
    created_at          TIMESTAMP    NOT NULL,
    updated_at          TIMESTAMP    NOT NULL,
    CONSTRAINT pk_blog_articles PRIMARY KEY (id),
    CONSTRAINT uk_blog_articles_slug UNIQUE (slug),
    CONSTRAINT fk_blog_articles_category FOREIGN KEY (category_id) REFERENCES categories (id) ON DELETE SET NULL,
    CONSTRAINT fk_blog_articles_author FOREIGN KEY (author_id) REFERENCES users (id) ON DELETE SET NULL
);

CREATE INDEX idx_blog_articles_category_id ON blog_articles (category_id);
CREATE INDEX idx_blog_articles_author_id ON blog_articles (author_id);
CREATE INDEX idx_blog_articles_status ON blog_articles (status);

CREATE TABLE blog_article_tags
(
    blog_article_id UUID NOT NULL,
    tag_id          UUID NOT NULL,
    CONSTRAINT pk_blog_article_tags PRIMARY KEY (blog_article_id, tag_id),
    CONSTRAINT fk_blog_article_tags_article FOREIGN KEY (blog_article_id) REFERENCES blog_articles (id) ON DELETE CASCADE,
    CONSTRAINT fk_blog_article_tags_tag FOREIGN KEY (tag_id) REFERENCES tags (id) ON DELETE CASCADE
);

CREATE INDEX idx_blog_article_tags_tag_id ON blog_article_tags (tag_id);
