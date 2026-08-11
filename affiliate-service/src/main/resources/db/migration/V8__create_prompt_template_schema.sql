-- Prompt template management: a named, versioned template per (content_type,
-- provider_type). Metadata lives on prompt_templates; the actual prompt text
-- is versioned separately in prompt_template_versions so history is
-- preserved rather than overwritten on every edit.

CREATE TABLE prompt_templates
(
    id                      UUID         NOT NULL,
    name                    VARCHAR(150) NOT NULL,
    content_type            VARCHAR(50)  NOT NULL,
    provider_type           VARCHAR(50),
    description             VARCHAR(1000),
    current_version_number  INTEGER      NOT NULL DEFAULT 1,
    is_active               BOOLEAN      NOT NULL DEFAULT TRUE,
    is_default              BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at              TIMESTAMP    NOT NULL,
    updated_at              TIMESTAMP    NOT NULL,
    CONSTRAINT pk_prompt_templates PRIMARY KEY (id),
    CONSTRAINT uk_prompt_templates_name UNIQUE (name)
);

CREATE INDEX idx_prompt_templates_content_type ON prompt_templates (content_type);

CREATE TABLE prompt_template_versions
(
    id                  UUID      NOT NULL,
    prompt_template_id  UUID      NOT NULL,
    version_number      INTEGER   NOT NULL,
    prompt_text         TEXT      NOT NULL,
    change_notes        VARCHAR(500),
    created_by          UUID,
    created_at          TIMESTAMP NOT NULL,
    updated_at          TIMESTAMP NOT NULL,
    CONSTRAINT pk_prompt_template_versions PRIMARY KEY (id),
    CONSTRAINT uk_prompt_template_versions_template_version UNIQUE (prompt_template_id, version_number),
    CONSTRAINT fk_prompt_template_versions_template FOREIGN KEY (prompt_template_id) REFERENCES prompt_templates (id) ON DELETE CASCADE,
    CONSTRAINT fk_prompt_template_versions_user FOREIGN KEY (created_by) REFERENCES users (id) ON DELETE SET NULL
);

CREATE INDEX idx_prompt_template_versions_template_id ON prompt_template_versions (prompt_template_id);
