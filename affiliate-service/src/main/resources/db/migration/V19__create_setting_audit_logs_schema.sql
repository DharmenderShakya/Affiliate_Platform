-- Settings Audit Log: an append-only record of every setting mutation
-- (create/update/delete/reset/import). setting_key deliberately has no
-- foreign key to application_settings - a deleted setting's history must
-- still be readable, so the log outlives the setting it describes. Values
-- for encrypted settings are masked before being written here (see
-- SettingServiceImpl) - the audit trail records that a secret changed, never
-- what it changed to.

CREATE TABLE setting_audit_logs
(
    id          UUID         NOT NULL,
    setting_key VARCHAR(150) NOT NULL,
    action      VARCHAR(20)  NOT NULL,
    old_value   TEXT,
    new_value   TEXT,
    changed_by  UUID,
    created_at  TIMESTAMP    NOT NULL,
    updated_at  TIMESTAMP    NOT NULL,
    CONSTRAINT pk_setting_audit_logs PRIMARY KEY (id),
    CONSTRAINT fk_setting_audit_logs_changed_by FOREIGN KEY (changed_by) REFERENCES users (id) ON DELETE SET NULL
);

CREATE INDEX idx_setting_audit_logs_setting_key ON setting_audit_logs (setting_key);
CREATE INDEX idx_setting_audit_logs_created_at ON setting_audit_logs (created_at);
