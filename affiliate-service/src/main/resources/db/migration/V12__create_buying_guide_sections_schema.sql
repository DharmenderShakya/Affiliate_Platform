-- Structured, ordered content sections within a buying guide (e.g.
-- "What to Look For", "Top Picks", "How We Tested"), distinct from the
-- guide's own intro/summary content field.

CREATE TABLE buying_guide_sections
(
    id              UUID         NOT NULL,
    buying_guide_id UUID         NOT NULL,
    title           VARCHAR(250) NOT NULL,
    content         TEXT         NOT NULL,
    display_order   INTEGER      NOT NULL DEFAULT 0,
    created_at      TIMESTAMP    NOT NULL,
    updated_at      TIMESTAMP    NOT NULL,
    CONSTRAINT pk_buying_guide_sections PRIMARY KEY (id),
    CONSTRAINT fk_buying_guide_sections_guide FOREIGN KEY (buying_guide_id) REFERENCES buying_guides (id) ON DELETE CASCADE
);

CREATE INDEX idx_buying_guide_sections_guide_id ON buying_guide_sections (buying_guide_id);
