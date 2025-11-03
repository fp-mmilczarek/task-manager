-- migration: create_time_entries_table
-- purpose: create the time_entries table for tracking time spent on tasks
-- affected: time_entries table
-- notes: includes validation for time ranges and same-day constraint

-- create time_entries table
-- stores time tracking entries for user tasks
create table time_entries (
  -- primary identifier for the entry
  id uuid primary key default gen_random_uuid(),
  
  -- owner of the entry
  -- cascade delete: when user is deleted, all their entries are deleted
  user_id uuid not null references users(id) on delete cascade,
  
  -- associated task
  -- restrict delete: cannot delete task if it has time entries
  -- this protects time tracking data integrity
  task_id uuid not null references tasks(id) on delete restrict,
  
  -- timestamp when work started
  started_at timestamptz not null,
  
  -- timestamp when work ended
  -- must be after started_at
  ended_at timestamptz not null,
  
  -- generated time range column for exclusion constraints
  -- uses half-open interval [started_at, ended_at) to allow consecutive entries
  entry_span tstzrange generated always as (tstzrange(started_at, ended_at, '[)')) stored,
  
  -- optional note from the user about the work done
  note text,
  
  -- timestamp when the entry was created
  created_at timestamptz not null default now(),
  
  -- timestamp when the entry was last modified
  -- automatically updated via trigger
  updated_at timestamptz not null default now(),
  
  -- validate that end time is after start time
  constraint time_entries_valid_time_check check (ended_at > started_at)
);

-- create trigger to automatically update updated_at on row modification
create trigger time_entries_set_updated_at
  before update on time_entries
  for each row
  execute function set_updated_at();

-- add table comment
comment on table time_entries is 
  'stores time tracking entries for user tasks';

-- add column comments
comment on column time_entries.id is 'unique identifier for the entry';
comment on column time_entries.user_id is 'owner of the entry';
comment on column time_entries.task_id is 'associated task';
comment on column time_entries.started_at is 'timestamp when work started';
comment on column time_entries.ended_at is 'timestamp when work ended';
comment on column time_entries.entry_span is 'generated time range for overlap detection';
comment on column time_entries.note is 'optional user note about the work';
comment on column time_entries.created_at is 'timestamp when entry was created';
comment on column time_entries.updated_at is 'timestamp when entry was last modified';

-- enable row level security
alter table time_entries enable row level security;

-- function to validate that time entry is within same day in user's timezone
-- ensures started_at and ended_at, when converted to user's timezone, are on same calendar day
create or replace function validate_time_entry_same_day()
returns trigger as $$
declare
  user_tz text;
  start_date date;
  end_date date;
begin
  -- get user's timezone
  select default_timezone into user_tz
  from users
  where id = new.user_id;
  
  -- convert timestamps to user's timezone and extract dates
  start_date := (new.started_at at time zone user_tz)::date;
  end_date := (new.ended_at at time zone user_tz)::date;
  
  -- validate that both timestamps are on the same day
  if start_date != end_date then
    raise exception 'time entry must be within the same calendar day in user timezone (start: %, end: %, timezone: %)', 
      start_date, end_date, user_tz;
  end if;
  
  return new;
end;
$$ language plpgsql;

comment on function validate_time_entry_same_day() is 
  'validates that time entry started_at and ended_at are on the same calendar day in user timezone';

-- create trigger to validate same-day constraint
create trigger time_entries_validate_same_day
  before insert or update on time_entries
  for each row
  execute function validate_time_entry_same_day();

