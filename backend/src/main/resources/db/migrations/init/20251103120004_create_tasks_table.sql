-- migration: create_tasks_table
-- purpose: create the tasks table for storing user tasks
-- affected: tasks table
-- notes: includes foreign keys to users, task_statuses, and task_colors

-- create tasks table
-- stores user tasks with color coding and status tracking
create table tasks (
  -- primary identifier for the task
  id uuid primary key default gen_random_uuid(),
  
  -- owner of the task
  -- cascade delete: when user is deleted, all their tasks are deleted
  user_id uuid not null references users(id) on delete cascade,
  
  -- task name/title
  name varchar(255) not null,
  
  -- color from predefined palette for visual categorization
  color_id smallint not null references task_colors(id),
  
  -- current status of the task
  status_id smallint not null references task_statuses(id),
  
  -- timestamp when status was last changed
  -- useful for tracking how long task has been in current status
  status_changed_at timestamptz not null default now(),
  
  -- timestamp when the task was created
  created_at timestamptz not null default now(),
  
  -- timestamp when the task was last modified
  -- automatically updated via trigger
  updated_at timestamptz not null default now()
);

-- create trigger to automatically update updated_at on row modification
create trigger tasks_set_updated_at
  before update on tasks
  for each row
  execute function set_updated_at();

-- add table comment
comment on table tasks is 
  'stores user tasks with color coding and status tracking';

-- add column comments
comment on column tasks.id is 'unique identifier for the task';
comment on column tasks.user_id is 'owner of the task';
comment on column tasks.name is 'task name/title';
comment on column tasks.color_id is 'color for visual categorization';
comment on column tasks.status_id is 'current status of the task';
comment on column tasks.status_changed_at is 'timestamp when status was last changed';
comment on column tasks.created_at is 'timestamp when task was created';
comment on column tasks.updated_at is 'timestamp when task was last modified';

-- enable row level security
-- policies will be added in a separate migration
alter table tasks enable row level security;

-- function to normalize task names for uniqueness check
-- converts to lowercase and trims whitespace for consistent comparison
-- this ensures "Task Name", "task name", and " TASK NAME " are treated as duplicates
create or replace function normalize_task_name(name text)
returns varchar(255) as $$
begin
  return lower(trim(name));
end;
$$ language plpgsql immutable;

comment on function normalize_task_name(text) is 
  'normalizes task name to lowercase and trimmed for uniqueness check';

-- add normalized name column for uniqueness constraint
-- this column stores the normalized version of the name for indexing
alter table tasks add column name_search varchar(255) 
  generated always as (normalize_task_name(name)) stored;

comment on column tasks.name_search is 
  'normalized task name for case-insensitive uniqueness check';

