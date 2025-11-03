-- migration: enable_extensions
-- purpose: enable required postgresql extensions for the application
-- affected: database-wide extensions
-- notes: citext for case-insensitive text, btree_gist for exclusion constraints

-- enable citext extension for case-insensitive text comparison
-- used in users.email to ensure email uniqueness regardless of case
create extension if not exists citext;

-- enable btree_gist extension for exclusion constraints
-- required for preventing overlapping time ranges and date ranges
-- used in time_entries, schedule_slots, and work_schedules
create extension if not exists btree_gist;

