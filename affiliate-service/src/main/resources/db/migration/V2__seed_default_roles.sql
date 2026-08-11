-- Default RBAC roles for CMS staff accounts and the self-registration default.
-- Permissions are intentionally left unassigned here; each CMS module seeds
-- and grants its own permissions as it is built.

INSERT INTO roles (id, name, description, created_at, updated_at)
VALUES (gen_random_uuid(), 'SUPER_ADMIN', 'Full unrestricted access to all CMS modules and settings', now(), now()),
       (gen_random_uuid(), 'ADMIN', 'Administrative access to manage content, users, and settings', now(), now()),
       (gen_random_uuid(), 'EDITOR', 'Can create and edit content across CMS modules', now(), now()),
       (gen_random_uuid(), 'VIEWER', 'Read-only access to CMS modules', now(), now()),
       (gen_random_uuid(), 'USER', 'Default role assigned to newly self-registered accounts', now(), now());
