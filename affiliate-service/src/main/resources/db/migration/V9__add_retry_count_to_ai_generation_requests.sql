-- Supports the AI generation retry queue: caps how many times a failed
-- request may be retried.
ALTER TABLE ai_generation_requests ADD COLUMN retry_count INTEGER NOT NULL DEFAULT 0;
