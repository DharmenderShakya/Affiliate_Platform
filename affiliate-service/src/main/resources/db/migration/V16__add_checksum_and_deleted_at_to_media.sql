-- Supports two new features:
--  - Duplicate File Detection: checksum is a SHA-256 (hex) of the original
--    uploaded bytes, computed once at upload time and indexed so a duplicate
--    check is an indexed lookup, not a re-hash of every stored file.
--  - Media Cleanup Scheduler: deleted_at records exactly when a media item
--    was soft-deleted, independent of updated_at (which an unrelated rename/
--    move would otherwise bump), so trash retention can be computed reliably.

ALTER TABLE media ADD COLUMN checksum VARCHAR(64);
ALTER TABLE media ADD COLUMN deleted_at TIMESTAMP;

CREATE INDEX idx_media_checksum ON media (checksum);
CREATE INDEX idx_media_deleted_at ON media (deleted_at);
