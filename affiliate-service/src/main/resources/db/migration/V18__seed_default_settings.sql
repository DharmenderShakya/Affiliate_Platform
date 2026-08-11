-- Default setting groups and their settings. Genuinely secret or
-- environment/tenant-specific values (JWT secret, SMTP password, tracking
-- IDs, social links, analytics IDs, company info) are seeded with a NULL
-- setting_value - never a real secret checked into a migration file - and
-- left for an admin to fill in via the settings screen. Universal technical
-- defaults (timeouts, ports, thresholds, feature toggles) are seeded with a
-- usable value in both default_value and setting_value.

INSERT INTO setting_groups (id, uuid, group_name, description, display_order, is_active, created_at, updated_at)
VALUES (DEFAULT, gen_random_uuid(), 'General', 'Application identity, locale, and display defaults', 1, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), 'Company', 'Company profile shown across the site and in communications', 2, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), 'Email', 'Outbound SMTP configuration', 3, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), 'Authentication', 'Login and session behavior', 4, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), 'JWT', 'Access/refresh token signing and expiry', 5, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), 'AI', 'Default AI generation provider and parameters', 6, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), 'Media', 'Media library storage and processing defaults', 7, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), 'SEO', 'Site-wide SEO defaults', 8, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), 'Affiliate', 'Affiliate network tracking and disclosure', 9, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), 'Theme', 'Storefront/admin appearance', 10, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), 'Social Media', 'Social profile links', 11, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), 'Analytics', 'Third-party analytics/tracking integrations', 12, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), 'Notification', 'Notification channels', 13, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), 'System', 'Internal/system-level configuration', 14, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), 'Backup', 'Automated backup schedule and retention', 15, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), 'Security', 'Account and access hardening', 16, TRUE, now(), now());

-- General
INSERT INTO application_settings (id, uuid, setting_group_id, setting_key, setting_label, setting_value, default_value,
                                   setting_type, is_required, is_editable, is_encrypted, placeholder, help_text,
                                   display_order, is_active, created_at, updated_at)
VALUES (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'General'),
        'general.app_name', 'Application Name', 'Affiliate CMS', 'Affiliate CMS', 'TEXT', TRUE, TRUE, FALSE,
        'My Affiliate Site', 'Shown in the admin panel header and page titles', 1, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'General'),
        'general.app_logo', 'Application Logo', NULL, NULL, 'URL', FALSE, TRUE, FALSE,
        'https://example.com/logo.png', 'Displayed in the admin panel and storefront header', 2, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'General'),
        'general.favicon', 'Favicon', NULL, NULL, 'URL', FALSE, TRUE, FALSE,
        'https://example.com/favicon.ico', 'Browser tab icon', 3, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'General'),
        'general.timezone', 'Timezone', 'UTC', 'UTC', 'TEXT', TRUE, TRUE, FALSE,
        'UTC', 'IANA timezone id used for scheduling and displayed timestamps', 4, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'General'),
        'general.language', 'Language', 'en', 'en', 'TEXT', TRUE, TRUE, FALSE,
        'en', 'Default locale code (e.g. en, fr, es)', 5, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'General'),
        'general.currency', 'Currency', 'USD', 'USD', 'TEXT', TRUE, TRUE, FALSE,
        'USD', 'ISO 4217 currency code used where a product/commission currency isn''t set explicitly', 6, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'General'),
        'general.date_format', 'Date Format', 'yyyy-MM-dd', 'yyyy-MM-dd', 'TEXT', TRUE, TRUE, FALSE,
        'yyyy-MM-dd', 'Java date pattern used to render dates', 7, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'General'),
        'general.time_format', 'Time Format', 'HH:mm:ss', 'HH:mm:ss', 'TEXT', TRUE, TRUE, FALSE,
        'HH:mm:ss', 'Java time pattern used to render times', 8, TRUE, now(), now());

-- Company
INSERT INTO application_settings (id, uuid, setting_group_id, setting_key, setting_label, setting_value, default_value,
                                   setting_type, is_required, is_editable, is_encrypted, placeholder, help_text,
                                   display_order, is_active, created_at, updated_at)
VALUES (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Company'),
        'company.name', 'Company Name', NULL, NULL, 'TEXT', FALSE, TRUE, FALSE,
        'Acme Inc.', 'Legal/trading name shown in invoices and the site footer', 1, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Company'),
        'company.address', 'Address', NULL, NULL, 'TEXT', FALSE, TRUE, FALSE,
        '123 Main St, City, Country', 'Registered/mailing address', 2, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Company'),
        'company.phone', 'Phone', NULL, NULL, 'TEXT', FALSE, TRUE, FALSE,
        '+1 555 000 0000', 'Public contact phone number', 3, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Company'),
        'company.email', 'Email', NULL, NULL, 'EMAIL', FALSE, TRUE, FALSE,
        'contact@example.com', 'Public contact email', 4, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Company'),
        'company.website', 'Website', NULL, NULL, 'URL', FALSE, TRUE, FALSE,
        'https://example.com', 'Company website URL', 5, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Company'),
        'company.gst_number', 'GST Number', NULL, NULL, 'TEXT', FALSE, TRUE, FALSE,
        '22AAAAA0000A1Z5', 'Tax/GST registration number shown on invoices', 6, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Company'),
        'company.support_email', 'Support Email', NULL, NULL, 'EMAIL', FALSE, TRUE, FALSE,
        'support@example.com', 'Address customers are directed to for support', 7, TRUE, now(), now());

-- Email (SMTP)
INSERT INTO application_settings (id, uuid, setting_group_id, setting_key, setting_label, setting_value, default_value,
                                   setting_type, is_required, is_editable, is_encrypted, placeholder, help_text,
                                   display_order, is_active, created_at, updated_at)
VALUES (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Email'),
        'email.smtp_host', 'SMTP Host', NULL, NULL, 'TEXT', TRUE, TRUE, FALSE,
        'smtp.example.com', 'Outbound mail server hostname', 1, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Email'),
        'email.smtp_port', 'SMTP Port', '587', '587', 'NUMBER', TRUE, TRUE, FALSE,
        '587', 'Common values: 587 (TLS), 465 (SSL), 25 (unencrypted)', 2, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Email'),
        'email.smtp_username', 'SMTP Username', NULL, NULL, 'TEXT', FALSE, TRUE, FALSE,
        'apikey', 'SMTP auth username', 3, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Email'),
        'email.smtp_password', 'SMTP Password', NULL, NULL, 'PASSWORD', FALSE, TRUE, TRUE,
        NULL, 'SMTP auth password/API key - stored encrypted', 4, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Email'),
        'email.encryption', 'Encryption', 'TLS', 'TLS', 'TEXT', TRUE, TRUE, FALSE,
        'TLS', 'One of NONE, SSL, TLS', 5, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Email'),
        'email.sender_name', 'Sender Name', NULL, NULL, 'TEXT', FALSE, TRUE, FALSE,
        'Affiliate CMS', 'Display name on outbound emails', 6, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Email'),
        'email.sender_email', 'Sender Email', NULL, NULL, 'EMAIL', FALSE, TRUE, FALSE,
        'no-reply@example.com', 'From address on outbound emails', 7, TRUE, now(), now());

-- Authentication
INSERT INTO application_settings (id, uuid, setting_group_id, setting_key, setting_label, setting_value, default_value,
                                   setting_type, is_required, is_editable, is_encrypted, placeholder, help_text,
                                   display_order, is_active, created_at, updated_at)
VALUES (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Authentication'),
        'auth.max_login_attempts', 'Login Attempts', '5', '5', 'NUMBER', TRUE, TRUE, FALSE,
        '5', 'Failed attempts allowed before an account is temporarily locked', 1, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Authentication'),
        'auth.password_policy', 'Password Policy', '{"minLength":8,"requireUppercase":true,"requireNumber":true,"requireSpecialChar":true}',
        '{"minLength":8,"requireUppercase":true,"requireNumber":true,"requireSpecialChar":true}', 'JSON', TRUE, TRUE, FALSE,
        NULL, 'JSON object describing password complexity rules', 2, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Authentication'),
        'auth.session_timeout_minutes', 'Session Timeout', '30', '30', 'NUMBER', TRUE, TRUE, FALSE,
        '30', 'Idle minutes before a session expires', 3, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Authentication'),
        'auth.remember_me_enabled', 'Remember Me', 'true', 'true', 'BOOLEAN', TRUE, TRUE, FALSE,
        NULL, 'Whether the "remember me" long-lived login option is offered', 4, TRUE, now(), now());

-- JWT
INSERT INTO application_settings (id, uuid, setting_group_id, setting_key, setting_label, setting_value, default_value,
                                   setting_type, is_required, is_editable, is_encrypted, placeholder, help_text,
                                   display_order, is_active, created_at, updated_at)
VALUES (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'JWT'),
        'jwt.secret', 'Secret', NULL, NULL, 'PASSWORD', TRUE, TRUE, TRUE,
        NULL, 'Signing key for access/refresh tokens - stored encrypted. Must be set before enabling this as the active JWT source.', 1, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'JWT'),
        'jwt.access_token_expiry_ms', 'Access Token Expiry', '3600000', '3600000', 'NUMBER', TRUE, TRUE, FALSE,
        '3600000', 'Milliseconds until an access token expires (default 1 hour)', 2, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'JWT'),
        'jwt.refresh_token_expiry_ms', 'Refresh Token Expiry', '604800000', '604800000', 'NUMBER', TRUE, TRUE, FALSE,
        '604800000', 'Milliseconds until a refresh token expires (default 7 days)', 3, TRUE, now(), now());

-- AI
INSERT INTO application_settings (id, uuid, setting_group_id, setting_key, setting_label, setting_value, default_value,
                                   setting_type, is_required, is_editable, is_encrypted, placeholder, help_text,
                                   display_order, is_active, created_at, updated_at)
VALUES (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'AI'),
        'ai.default_provider', 'Default Provider', 'OPENAI', 'OPENAI', 'TEXT', TRUE, TRUE, FALSE,
        NULL, 'One of OPENAI, ANTHROPIC, GOOGLE, AZURE_OPENAI, CUSTOM - used when a request omits an explicit provider', 1, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'AI'),
        'ai.default_model', 'Default Model', 'gpt-4o-mini', 'gpt-4o-mini', 'TEXT', TRUE, TRUE, FALSE,
        'gpt-4o-mini', 'Model name passed to the default provider', 2, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'AI'),
        'ai.temperature', 'Temperature', '0.7', '0.7', 'NUMBER', TRUE, TRUE, FALSE,
        '0.7', 'Sampling temperature (0.0-2.0) for generation requests', 3, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'AI'),
        'ai.max_tokens', 'Maximum Tokens', '2048', '2048', 'NUMBER', TRUE, TRUE, FALSE,
        '2048', 'Maximum tokens generated per request', 4, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'AI'),
        'ai.prompt_timeout_seconds', 'Prompt Timeout', '30', '30', 'NUMBER', TRUE, TRUE, FALSE,
        '30', 'Seconds to wait for a provider response before timing out', 5, TRUE, now(), now());

-- Media
INSERT INTO application_settings (id, uuid, setting_group_id, setting_key, setting_label, setting_value, default_value,
                                   setting_type, is_required, is_editable, is_encrypted, placeholder, help_text,
                                   display_order, is_active, created_at, updated_at)
VALUES (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Media'),
        'media.storage_provider', 'Storage Provider', 'LOCAL', 'LOCAL', 'TEXT', TRUE, TRUE, FALSE,
        NULL, 'One of LOCAL, S3, CLOUDINARY, AZURE_BLOB, GCS', 1, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Media'),
        'media.max_upload_size_mb', 'Maximum Upload Size', '50', '50', 'NUMBER', TRUE, TRUE, FALSE,
        '50', 'Maximum size in megabytes for a single uploaded file', 2, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Media'),
        'media.allowed_file_types', 'Allowed File Types', 'jpg,jpeg,png,webp,svg,pdf,docx,xlsx,mp4',
        'jpg,jpeg,png,webp,svg,pdf,docx,xlsx,mp4', 'TEXT', TRUE, TRUE, FALSE,
        NULL, 'Comma-separated list of allowed file extensions', 3, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Media'),
        'media.image_compression_enabled', 'Image Compression', 'true', 'true', 'BOOLEAN', TRUE, TRUE, FALSE,
        NULL, 'Whether uploaded JPEGs are recompressed to save storage', 4, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Media'),
        'media.thumbnail_size_px', 'Thumbnail Size', '300', '300', 'NUMBER', TRUE, TRUE, FALSE,
        '300', 'Maximum thumbnail dimension in pixels', 5, TRUE, now(), now());

-- SEO
INSERT INTO application_settings (id, uuid, setting_group_id, setting_key, setting_label, setting_value, default_value,
                                   setting_type, is_required, is_editable, is_encrypted, placeholder, help_text,
                                   display_order, is_active, created_at, updated_at)
VALUES (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'SEO'),
        'seo.default_meta_title', 'Default Meta Title', NULL, NULL, 'TEXT', FALSE, TRUE, FALSE,
        'My Affiliate Site', 'Fallback meta title for pages without their own SEO metadata', 1, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'SEO'),
        'seo.default_meta_description', 'Default Meta Description', NULL, NULL, 'TEXT', FALSE, TRUE, FALSE,
        NULL, 'Fallback meta description for pages without their own SEO metadata', 2, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'SEO'),
        'seo.default_keywords', 'Default Keywords', NULL, NULL, 'TEXT', FALSE, TRUE, FALSE,
        NULL, 'Comma-separated fallback meta keywords', 3, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'SEO'),
        'seo.auto_generate_sitemap', 'Generate Sitemap Automatically', 'true', 'true', 'BOOLEAN', TRUE, TRUE, FALSE,
        NULL, 'Whether sitemap.xml is regenerated automatically as content changes', 4, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'SEO'),
        'seo.robots_txt_enabled', 'Robots.txt Enabled', 'true', 'true', 'BOOLEAN', TRUE, TRUE, FALSE,
        NULL, 'Whether the dynamic robots.txt endpoint is served', 5, TRUE, now(), now());

-- Affiliate
INSERT INTO application_settings (id, uuid, setting_group_id, setting_key, setting_label, setting_value, default_value,
                                   setting_type, is_required, is_editable, is_encrypted, placeholder, help_text,
                                   display_order, is_active, created_at, updated_at)
VALUES (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Affiliate'),
        'affiliate.amazon_tracking_id', 'Amazon Tracking ID', NULL, NULL, 'TEXT', FALSE, TRUE, FALSE,
        'yoursite-20', 'Amazon Associates tracking/tag id appended to outbound links', 1, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Affiliate'),
        'affiliate.flipkart_tracking_id', 'Flipkart Tracking ID', NULL, NULL, 'TEXT', FALSE, TRUE, FALSE,
        NULL, 'Flipkart affiliate tracking id appended to outbound links', 2, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Affiliate'),
        'affiliate.commission_currency', 'Commission Currency', 'USD', 'USD', 'TEXT', TRUE, TRUE, FALSE,
        'USD', 'ISO 4217 currency code commissions are reported in', 3, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Affiliate'),
        'affiliate.default_disclaimer', 'Default Affiliate Disclaimer', 'As an affiliate, we earn from qualifying purchases.',
        'As an affiliate, we earn from qualifying purchases.', 'TEXT', TRUE, TRUE, FALSE,
        NULL, 'Disclosure text shown on pages containing affiliate links', 4, TRUE, now(), now());

-- Social Media
INSERT INTO application_settings (id, uuid, setting_group_id, setting_key, setting_label, setting_value, default_value,
                                   setting_type, is_required, is_editable, is_encrypted, placeholder, help_text,
                                   display_order, is_active, created_at, updated_at)
VALUES (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Social Media'),
        'social.facebook_url', 'Facebook', NULL, NULL, 'URL', FALSE, TRUE, FALSE,
        'https://facebook.com/yourpage', 'Facebook page URL', 1, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Social Media'),
        'social.instagram_url', 'Instagram', NULL, NULL, 'URL', FALSE, TRUE, FALSE,
        'https://instagram.com/yourhandle', 'Instagram profile URL', 2, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Social Media'),
        'social.youtube_url', 'YouTube', NULL, NULL, 'URL', FALSE, TRUE, FALSE,
        'https://youtube.com/@yourchannel', 'YouTube channel URL', 3, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Social Media'),
        'social.linkedin_url', 'LinkedIn', NULL, NULL, 'URL', FALSE, TRUE, FALSE,
        'https://linkedin.com/company/yourcompany', 'LinkedIn company page URL', 4, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Social Media'),
        'social.twitter_url', 'Twitter/X', NULL, NULL, 'URL', FALSE, TRUE, FALSE,
        'https://x.com/yourhandle', 'Twitter/X profile URL', 5, TRUE, now(), now());

-- Analytics
INSERT INTO application_settings (id, uuid, setting_group_id, setting_key, setting_label, setting_value, default_value,
                                   setting_type, is_required, is_editable, is_encrypted, placeholder, help_text,
                                   display_order, is_active, created_at, updated_at)
VALUES (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Analytics'),
        'analytics.google_analytics_id', 'Google Analytics', NULL, NULL, 'TEXT', FALSE, TRUE, FALSE,
        'G-XXXXXXXXXX', 'Google Analytics (GA4) measurement id', 1, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Analytics'),
        'analytics.google_tag_manager_id', 'Google Tag Manager', NULL, NULL, 'TEXT', FALSE, TRUE, FALSE,
        'GTM-XXXXXXX', 'Google Tag Manager container id', 2, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Analytics'),
        'analytics.facebook_pixel_id', 'Facebook Pixel', NULL, NULL, 'TEXT', FALSE, TRUE, FALSE,
        NULL, 'Meta/Facebook Pixel id', 3, TRUE, now(), now());

-- Notification
INSERT INTO application_settings (id, uuid, setting_group_id, setting_key, setting_label, setting_value, default_value,
                                   setting_type, is_required, is_editable, is_encrypted, placeholder, help_text,
                                   display_order, is_active, created_at, updated_at)
VALUES (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Notification'),
        'notification.email_enabled', 'Email Notifications', 'true', 'true', 'BOOLEAN', TRUE, TRUE, FALSE,
        NULL, 'Whether transactional/system emails are sent', 1, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Notification'),
        'notification.push_enabled', 'Push Notifications', 'false', 'false', 'BOOLEAN', TRUE, TRUE, FALSE,
        NULL, 'Whether browser/app push notifications are sent', 2, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Notification'),
        'notification.sms_enabled', 'SMS Notifications', 'false', 'false', 'BOOLEAN', TRUE, TRUE, FALSE,
        NULL, 'Whether SMS notifications are sent', 3, TRUE, now(), now());

-- Security
INSERT INTO application_settings (id, uuid, setting_group_id, setting_key, setting_label, setting_value, default_value,
                                   setting_type, is_required, is_editable, is_encrypted, placeholder, help_text,
                                   display_order, is_active, created_at, updated_at)
VALUES (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Security'),
        'security.two_factor_enabled', 'Enable Two Factor Authentication', 'false', 'false', 'BOOLEAN', TRUE, TRUE, FALSE,
        NULL, 'Require a second factor at login', 1, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Security'),
        'security.captcha_enabled', 'Enable Captcha', 'false', 'false', 'BOOLEAN', TRUE, TRUE, FALSE,
        NULL, 'Require a CAPTCHA on public-facing forms', 2, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Security'),
        'security.ip_whitelist', 'IP Whitelist', '[]', '[]', 'JSON', TRUE, TRUE, FALSE,
        '["203.0.113.10"]', 'JSON array of IP addresses allowed to access the admin panel (empty = unrestricted)', 3, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Security'),
        'security.password_expiry_days', 'Password Expiry', '90', '90', 'NUMBER', TRUE, TRUE, FALSE,
        '90', 'Days before a password must be changed (0 = never)', 4, TRUE, now(), now());

-- Backup
INSERT INTO application_settings (id, uuid, setting_group_id, setting_key, setting_label, setting_value, default_value,
                                   setting_type, is_required, is_editable, is_encrypted, placeholder, help_text,
                                   display_order, is_active, created_at, updated_at)
VALUES (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Backup'),
        'backup.auto_backup_enabled', 'Automatic Backup', 'false', 'false', 'BOOLEAN', TRUE, TRUE, FALSE,
        NULL, 'Whether scheduled database backups run automatically', 1, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Backup'),
        'backup.frequency', 'Backup Frequency', 'DAILY', 'DAILY', 'TEXT', TRUE, TRUE, FALSE,
        NULL, 'One of DAILY, WEEKLY, MONTHLY', 2, TRUE, now(), now()),
       (DEFAULT, gen_random_uuid(), (SELECT id FROM setting_groups WHERE group_name = 'Backup'),
        'backup.retention_days', 'Backup Retention', '30', '30', 'NUMBER', TRUE, TRUE, FALSE,
        '30', 'Days a backup is kept before being purged', 3, TRUE, now(), now());
