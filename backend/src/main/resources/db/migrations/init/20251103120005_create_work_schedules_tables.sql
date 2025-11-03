-- migration: create_work_schedules_tables
-- purpose: create work schedules and schedule slots tables
-- affected: work_schedules, schedule_slots
-- notes: includes date range validation and time slot management

-- create work_schedules table
-- stores user work schedules with date ranges
create table work_schedules (
  -- primary identifier for the schedule
  id uuid primary key default gen_random_uuid(),
  
  -- owner of the schedule
  -- cascade delete: when user is deleted, all their schedules are deleted
  user_id uuid not null references users(id) on delete cascade,
  
  -- schedule name/title
  name varchar(255) not null,
  
  -- current status of the schedule
  status_id smallint not null references schedule_statuses(id),
  
  -- date range when this schedule is valid
  -- uses inclusive bounds by default [lower, upper]
  -- allows defining when a particular schedule is active
  date_range daterange not null,
  
  -- timestamp when the schedule was created
  created_at timestamptz not null default now(),
  
  -- timestamp when the schedule was last modified
  -- automatically updated via trigger
  updated_at timestamptz not null default now(),
  
  -- validate that date range start is not after end
  constraint work_schedules_valid_range_check check (lower(date_range) <= upper(date_range))
);

-- create trigger to automatically update updated_at on row modification
create trigger work_schedules_set_updated_at
  before update on work_schedules
  for each row
  execute function set_updated_at();

-- add table comment
comment on table work_schedules is 
  'stores user work schedules with validity date ranges';

-- add column comments
comment on column work_schedules.id is 'unique identifier for the schedule';
comment on column work_schedules.user_id is 'owner of the schedule';
comment on column work_schedules.name is 'schedule name/title';
comment on column work_schedules.status_id is 'current status of the schedule';
comment on column work_schedules.date_range is 'date range when schedule is valid';
comment on column work_schedules.created_at is 'timestamp when schedule was created';
comment on column work_schedules.updated_at is 'timestamp when schedule was last modified';

-- enable row level security
alter table work_schedules enable row level security;

-- create schedule_slots table
-- stores individual time slots for each weekday in a schedule
create table schedule_slots (
  -- primary identifier for the slot
  id uuid primary key default gen_random_uuid(),
  
  -- parent schedule
  -- cascade delete: when schedule is deleted, all its slots are deleted
  schedule_id uuid not null references work_schedules(id) on delete cascade,
  
  -- day of the week for this slot
  weekday_id smallint not null references weekdays(id),
  
  -- start time for the slot (with timezone offset)
  -- time with time zone allows specifying time in user's timezone
  starts_at time with time zone not null,
  
  -- end time for the slot (with timezone offset)
  -- must be after starts_at
  ends_at time with time zone not null,
  
  -- timestamp when the slot was created
  created_at timestamptz not null default now(),
  
  -- timestamp when the slot was last modified
  -- automatically updated via trigger
  updated_at timestamptz not null default now(),
  
  -- validate that end time is after start time
  constraint schedule_slots_valid_time_check check (ends_at > starts_at)
);

-- create trigger to automatically update updated_at on row modification
create trigger schedule_slots_set_updated_at
  before update on schedule_slots
  for each row
  execute function set_updated_at();

-- add table comment
comment on table schedule_slots is 
  'stores time slots for each weekday within a work schedule';

-- add column comments
comment on column schedule_slots.id is 'unique identifier for the slot';
comment on column schedule_slots.schedule_id is 'parent work schedule';
comment on column schedule_slots.weekday_id is 'day of the week';
comment on column schedule_slots.starts_at is 'start time with timezone';
comment on column schedule_slots.ends_at is 'end time with timezone';
comment on column schedule_slots.created_at is 'timestamp when slot was created';
comment on column schedule_slots.updated_at is 'timestamp when slot was last modified';

-- enable row level security
alter table schedule_slots enable row level security;

