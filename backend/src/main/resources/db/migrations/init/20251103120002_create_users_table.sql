-- migration: create_users_table
-- purpose: create the users table for storing user accounts
-- affected: users table
-- notes: includes timezone validation, case-insensitive email, and automatic timestamps

-- create users table
-- stores core user account information including authentication credentials
create table users (
  -- primary identifier for the user
  id uuid primary key default gen_random_uuid(),
  
  -- email address using citext for case-insensitive uniqueness
  -- example: "User@Example.com" and "user@example.com" are treated as same
  email citext not null unique,
  
  -- hashed password (never store plain text passwords)
  -- should be hashed using bcrypt or argon2
  password_hash text not null,
  
  -- user's first name
  first_name varchar(255) not null,
  
  -- user's last name
  last_name varchar(255) not null,
  
  -- user's preferred timezone (iana format, e.g., "Europe/Warsaw", "America/New_York")
  -- validated against pg_timezone_names via check constraint
  default_timezone text not null,
  
  -- account status flag
  -- false means account is disabled/suspended
  is_active boolean not null default true,
  
  -- timestamp when the user account was created
  created_at timestamptz not null default now(),
  
  -- timestamp when the user account was last modified
  -- automatically updated via trigger
  updated_at timestamptz not null default now(),
  
  -- validate that default_timezone is a valid iana timezone
  constraint users_valid_timezone_check check (is_valid_timezone(default_timezone))
);

-- create trigger to automatically update updated_at on row modification
create trigger users_set_updated_at
  before update on users
  for each row
  execute function set_updated_at();

-- add table comment
comment on table users is 
  'stores user accounts with authentication credentials and preferences';

-- add column comments
comment on column users.id is 'unique identifier for the user';
comment on column users.email is 'case-insensitive email address, must be unique';
comment on column users.password_hash is 'hashed password using bcrypt or argon2';
comment on column users.first_name is 'user first name';
comment on column users.last_name is 'user last name';
comment on column users.default_timezone is 'user preferred timezone in iana format';
comment on column users.is_active is 'flag indicating if account is active';
comment on column users.created_at is 'timestamp when account was created';
comment on column users.updated_at is 'timestamp when account was last modified';

-- enable row level security (required even though policies will be added later)
alter table users enable row level security;

