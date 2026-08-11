-- AI infrastructure: configurable providers/models and a log of every
-- content-generation request, keyed to whichever CMS content type consumed
-- it (content_type + reference_id) once that module exists.

CREATE TABLE ai_providers
(
    id             UUID          NOT NULL,
    name           VARCHAR(100)  NOT NULL,
    provider       VARCHAR(50)   NOT NULL,
    model          VARCHAR(100)  NOT NULL,
    api_key        VARCHAR(500)  NOT NULL,
    max_tokens     INTEGER       NOT NULL DEFAULT 2048,
    temperature    NUMERIC(2, 1) NOT NULL DEFAULT 0.7,
    is_default     BOOLEAN       NOT NULL DEFAULT FALSE,
    is_active      BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMP     NOT NULL,
    updated_at     TIMESTAMP     NOT NULL,
    CONSTRAINT pk_ai_providers PRIMARY KEY (id),
    CONSTRAINT uk_ai_providers_name UNIQUE (name)
);

CREATE TABLE ai_generation_requests
(
    id                 UUID         NOT NULL,
    ai_provider_id     UUID,
    content_type       VARCHAR(50)  NOT NULL,
    reference_id       UUID,
    prompt             TEXT         NOT NULL,
    generated_content  TEXT,
    status             VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    error_message      VARCHAR(2000),
    tokens_used        INTEGER,
    requested_by       UUID,
    created_at         TIMESTAMP    NOT NULL,
    updated_at         TIMESTAMP    NOT NULL,
    CONSTRAINT pk_ai_generation_requests PRIMARY KEY (id),
    CONSTRAINT fk_ai_generation_requests_provider FOREIGN KEY (ai_provider_id) REFERENCES ai_providers (id) ON DELETE SET NULL,
    CONSTRAINT fk_ai_generation_requests_user FOREIGN KEY (requested_by) REFERENCES users (id) ON DELETE SET NULL
);

CREATE INDEX idx_ai_generation_requests_content_type ON ai_generation_requests (content_type);
CREATE INDEX idx_ai_generation_requests_status ON ai_generation_requests (status);
CREATE INDEX idx_ai_generation_requests_provider_id ON ai_generation_requests (ai_provider_id);
CREATE INDEX idx_ai_generation_requests_reference_id ON ai_generation_requests (reference_id);
