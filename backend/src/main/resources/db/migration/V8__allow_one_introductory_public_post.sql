-- Allow every student one introductory Public Space post, even with zero connections.
-- Higher connection tiers retain their existing configured quotas.
UPDATE app_settings
SET setting_value = '1',
    description = 'Daily post limit for tier 0 (0 connections); one introductory post is allowed'
WHERE setting_key = 'public_space.tier0.daily_limit';

-- Keep the migration safe for installations where the setting row is unexpectedly absent.
INSERT INTO app_settings (setting_key, setting_value, description)
VALUES (
    'public_space.tier0.daily_limit',
    '1',
    'Daily post limit for tier 0 (0 connections); one introductory post is allowed'
)
ON CONFLICT (setting_key) DO UPDATE
SET setting_value = EXCLUDED.setting_value,
    description = EXCLUDED.description;
