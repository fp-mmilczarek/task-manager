-- migration: create_helper_functions
-- purpose: create reusable functions for validation and automation
-- affected: functions is_valid_timezone, set_updated_at
-- notes: these functions are used across multiple tables

-- function to validate iana timezone identifiers
-- validates that the provided timezone string exists in pg_timezone_names
-- returns true if valid, false otherwise
create or replace function is_valid_timezone(tz text)
returns boolean as $$
begin
  return exists (
    select 1 
    from pg_timezone_names 
    where name = tz
  );
end;
$$ language plpgsql immutable;

comment on function is_valid_timezone(text) is 
  'validates that the provided timezone is a valid iana timezone identifier';

-- function to automatically update updated_at timestamp
-- this trigger function sets updated_at to current timestamp on row update
-- usage: create trigger <name> before update on <table> 
--        for each row execute function set_updated_at();
create or replace function set_updated_at()
returns trigger as $$
begin
  new.updated_at = now();
  return new;
end;
$$ language plpgsql;

comment on function set_updated_at() is 
  'trigger function that automatically updates the updated_at column to current timestamp';

