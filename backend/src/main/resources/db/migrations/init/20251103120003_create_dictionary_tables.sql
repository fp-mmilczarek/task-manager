-- migration: create_dictionary_tables
-- purpose: create lookup/dictionary tables for statuses, colors, and weekdays
-- affected: task_statuses, task_colors, schedule_statuses, weekdays
-- notes: these are reference tables with relatively static data

-- create task_statuses table
-- defines available statuses for tasks (active, inactive, archived)
create table task_statuses (
  -- auto-incrementing small integer id (sufficient for few statuses)
  id smallserial primary key,
  
  -- unique code for programmatic reference (e.g., 'ACTIVE', 'INACTIVE', 'ARCHIVED')
  code varchar(32) not null unique,
  
  -- human-readable name for display
  name varchar(64) not null
);

comment on table task_statuses is 
  'lookup table for task status types';
comment on column task_statuses.code is 'unique status code for programmatic use';
comment on column task_statuses.name is 'display name for the status';

-- enable rls (no restrictive policies - dictionary table)
alter table task_statuses enable row level security;

-- create task_colors table
-- defines color palette for task categorization
create table task_colors (
  -- auto-incrementing small integer id
  id smallserial primary key,
  
  -- unique code for programmatic reference (e.g., 'RED', 'BLUE', 'GREEN')
  code varchar(32) not null unique,
  
  -- hex color value with validation (e.g., '#FF5733')
  -- must match pattern: # followed by exactly 6 hexadecimal characters
  hex_value varchar(7) not null unique,
  
  -- human-readable color name
  name varchar(64) not null,
  
  -- validate hex color format
  constraint task_colors_hex_format_check check (hex_value ~ '^#[0-9A-Fa-f]{6}$')
);

comment on table task_colors is 
  'lookup table for task color palette';
comment on column task_colors.code is 'unique color code for programmatic use';
comment on column task_colors.hex_value is 'hex color value (e.g., #FF5733)';
comment on column task_colors.name is 'display name for the color';

-- enable rls (no restrictive policies - dictionary table)
alter table task_colors enable row level security;

-- create schedule_statuses table
-- defines available statuses for work schedules (active, inactive, archived)
create table schedule_statuses (
  -- auto-incrementing small integer id
  id smallserial primary key,
  
  -- unique code for programmatic reference
  code varchar(32) not null unique,
  
  -- human-readable name for display
  name varchar(64) not null
);

comment on table schedule_statuses is 
  'lookup table for work schedule status types';
comment on column schedule_statuses.code is 'unique status code for programmatic use';
comment on column schedule_statuses.name is 'display name for the status';

-- enable rls (no restrictive policies - dictionary table)
alter table schedule_statuses enable row level security;

-- create weekdays table
-- defines days of the week (monday=1 through sunday=7)
create table weekdays (
  -- day number 1-7 (1=monday, 7=sunday) following iso-8601
  id smallint primary key,
  
  -- unique code for programmatic reference (e.g., 'MONDAY', 'TUESDAY')
  code varchar(16) not null unique,
  
  -- human-readable day name
  name varchar(32) not null,
  
  -- validate id is between 1 and 7
  constraint weekdays_id_range_check check (id between 1 and 7)
);

comment on table weekdays is 
  'lookup table for days of the week (iso-8601: 1=monday, 7=sunday)';
comment on column weekdays.id is 'day number 1-7 where 1=monday and 7=sunday';
comment on column weekdays.code is 'unique weekday code for programmatic use';
comment on column weekdays.name is 'display name for the day';

-- enable rls (no restrictive policies - dictionary table)
alter table weekdays enable row level security;

