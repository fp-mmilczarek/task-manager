-- migration: create_indexes
-- purpose: create indexes and exclusion constraints for performance and data integrity
-- affected: users, tasks, work_schedules, schedule_slots, time_entries
-- notes: includes btree indexes for lookups and gist exclusion constraints for overlap prevention

-- ============================================================================
-- users table indexes
-- ============================================================================

-- unique index on email for fast lookup during authentication
-- note: already created implicitly by unique constraint in create_users_table migration

-- ============================================================================
-- tasks table indexes
-- ============================================================================

-- unique index ensuring task name uniqueness per user (case-insensitive)
-- uses the normalized name_search column for comparison
create unique index tasks_user_name_uidx on tasks(user_id, name_search);

comment on index tasks_user_name_uidx is 
  'ensures task names are unique per user (case-insensitive)';

-- index for filtering tasks by user and status
-- common query pattern: show all active tasks for a user
create index tasks_user_status_idx on tasks(user_id, status_id);

comment on index tasks_user_status_idx is 
  'optimizes queries filtering tasks by user and status';

-- ============================================================================
-- work_schedules table indexes
-- ============================================================================

-- index for filtering schedules by user and status
-- common query pattern: show all active schedules for a user
create index work_schedules_user_status_idx on work_schedules(user_id, status_id);

comment on index work_schedules_user_status_idx is 
  'optimizes queries filtering schedules by user and status';

-- exclusion constraint to prevent overlapping active schedules for the same user
-- only one active schedule can be valid for any given date
-- partial index: only applies to active schedules (status_id = 1)
-- note: assumes status_id 1 is 'ACTIVE' - will be set during data initialization
create extension if not exists btree_gist;

-- we need to create this as a partial unique index with exclusion constraint
-- this prevents users from having multiple active schedules with overlapping date ranges
alter table work_schedules add constraint work_schedules_active_daterange_excl
  exclude using gist (
    user_id with =,
    date_range with &&
  )
  where (status_id = 1);

comment on constraint work_schedules_active_daterange_excl on work_schedules is 
  'prevents overlapping active schedules for the same user (assumes status_id 1 is ACTIVE)';

-- ============================================================================
-- schedule_slots table indexes
-- ============================================================================

-- exclusion constraint to prevent overlapping time slots on the same day within a schedule
-- ensures no time conflicts within a single schedule's weekday
-- uses gist index to check for range overlaps
-- converts time to minutes since midnight for comparison
alter table schedule_slots add constraint schedule_slots_schedule_day_excl
  exclude using gist (
    schedule_id with =,
    weekday_id with =,
    int4range(
      extract(hour from starts_at)::int * 60 + extract(minute from starts_at)::int,
      extract(hour from ends_at)::int * 60 + extract(minute from ends_at)::int,
      '[)'
    ) with &&
  );

comment on constraint schedule_slots_schedule_day_excl on schedule_slots is 
  'prevents overlapping time slots for the same weekday within a schedule';

-- ============================================================================
-- time_entries table indexes
-- ============================================================================

-- index for filtering and sorting time entries by user and start time
-- common query pattern: show all entries for a user in a date range
-- supports reports and time tracking queries
create index time_entries_user_started_idx on time_entries(user_id, started_at);

comment on index time_entries_user_started_idx is 
  'optimizes queries filtering and sorting time entries by user and date';

-- exclusion constraint to prevent overlapping time entries for the same user
-- ensures a user cannot be working on multiple tasks at the same time
-- uses the generated entry_span column for overlap detection
alter table time_entries add constraint time_entries_user_range_excl
  exclude using gist (
    user_id with =,
    entry_span with &&
  );

comment on constraint time_entries_user_range_excl on time_entries is 
  'prevents overlapping time entries for the same user';

-- ============================================================================
-- refresh_tokens table indexes
-- ============================================================================

-- index for looking up tokens by user
-- useful for listing or revoking all user tokens
create index refresh_tokens_user_id_idx on refresh_tokens(user_id);

comment on index refresh_tokens_user_id_idx is 
  'optimizes queries listing or revoking tokens by user';

-- index for efficient cleanup of expired tokens
-- supports periodic cleanup jobs that delete expired tokens
create index refresh_tokens_expires_at_idx on refresh_tokens(expires_at) 
  where revoked_at is null;

comment on index refresh_tokens_expires_at_idx is 
  'optimizes cleanup of expired tokens';

