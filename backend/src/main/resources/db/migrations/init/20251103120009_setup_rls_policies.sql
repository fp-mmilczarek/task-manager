-- migration: setup_rls_policies
-- purpose: configure row level security policies for all tables
-- affected: all tables
-- notes: granular policies per operation (select/insert/update/delete) and role (anon/authenticated)

-- ============================================================================
-- create required database roles for RLS
-- ============================================================================
-- create roles if they don't exist (used by Supabase-style RLS)
-- these roles are used to control access at the database level

do $$
begin
  if not exists (select 1 from pg_roles where rolname = 'anon') then
    create role anon nologin;
  end if;
  
  if not exists (select 1 from pg_roles where rolname = 'authenticated') then
    create role authenticated nologin;
  end if;
end
$$;

comment on role anon is 
  'role for anonymous/unauthenticated access';

comment on role authenticated is 
  'role for authenticated user access';

-- ============================================================================
-- users table policies
-- ============================================================================
-- users can only access their own user record
-- anonymous users have no access

-- policy: authenticated users can read their own user record
create policy users_select_own
  on users
  for select
  to authenticated
  using (id = current_setting('app.current_user_id', true)::uuid);

comment on policy users_select_own on users is 
  'allows authenticated users to read their own user record';

-- policy: authenticated users can update their own user record
create policy users_update_own
  on users
  for update
  to authenticated
  using (id = current_setting('app.current_user_id', true)::uuid)
  with check (id = current_setting('app.current_user_id', true)::uuid);

comment on policy users_update_own on users is 
  'allows authenticated users to update their own user record';

-- policy: no direct delete on users (should be handled by application logic)
-- if needed, create a soft delete via is_active flag

-- ============================================================================
-- task_statuses table policies (dictionary - public read)
-- ============================================================================

-- policy: anonymous users can read task statuses
create policy task_statuses_select_anon
  on task_statuses
  for select
  to anon
  using (true);

comment on policy task_statuses_select_anon on task_statuses is 
  'allows anonymous users to read task statuses';

-- policy: authenticated users can read task statuses
create policy task_statuses_select_authenticated
  on task_statuses
  for select
  to authenticated
  using (true);

comment on policy task_statuses_select_authenticated on task_statuses is 
  'allows authenticated users to read task statuses';

-- ============================================================================
-- task_colors table policies (dictionary - public read)
-- ============================================================================

-- policy: anonymous users can read task colors
create policy task_colors_select_anon
  on task_colors
  for select
  to anon
  using (true);

comment on policy task_colors_select_anon on task_colors is 
  'allows anonymous users to read task colors';

-- policy: authenticated users can read task colors
create policy task_colors_select_authenticated
  on task_colors
  for select
  to authenticated
  using (true);

comment on policy task_colors_select_authenticated on task_colors is 
  'allows authenticated users to read task colors';

-- ============================================================================
-- schedule_statuses table policies (dictionary - public read)
-- ============================================================================

-- policy: anonymous users can read schedule statuses
create policy schedule_statuses_select_anon
  on schedule_statuses
  for select
  to anon
  using (true);

comment on policy schedule_statuses_select_anon on schedule_statuses is 
  'allows anonymous users to read schedule statuses';

-- policy: authenticated users can read schedule statuses
create policy schedule_statuses_select_authenticated
  on schedule_statuses
  for select
  to authenticated
  using (true);

comment on policy schedule_statuses_select_authenticated on schedule_statuses is 
  'allows authenticated users to read schedule statuses';

-- ============================================================================
-- weekdays table policies (dictionary - public read)
-- ============================================================================

-- policy: anonymous users can read weekdays
create policy weekdays_select_anon
  on weekdays
  for select
  to anon
  using (true);

comment on policy weekdays_select_anon on weekdays is 
  'allows anonymous users to read weekdays';

-- policy: authenticated users can read weekdays
create policy weekdays_select_authenticated
  on weekdays
  for select
  to authenticated
  using (true);

comment on policy weekdays_select_authenticated on weekdays is 
  'allows authenticated users to read weekdays';

-- ============================================================================
-- tasks table policies
-- ============================================================================
-- users can only access their own tasks

-- policy: authenticated users can read their own tasks
create policy tasks_select_own
  on tasks
  for select
  to authenticated
  using (user_id = current_setting('app.current_user_id', true)::uuid);

comment on policy tasks_select_own on tasks is 
  'allows authenticated users to read their own tasks';

-- policy: authenticated users can insert their own tasks
create policy tasks_insert_own
  on tasks
  for insert
  to authenticated
  with check (user_id = current_setting('app.current_user_id', true)::uuid);

comment on policy tasks_insert_own on tasks is 
  'allows authenticated users to create tasks for themselves';

-- policy: authenticated users can update their own tasks
create policy tasks_update_own
  on tasks
  for update
  to authenticated
  using (user_id = current_setting('app.current_user_id', true)::uuid)
  with check (user_id = current_setting('app.current_user_id', true)::uuid);

comment on policy tasks_update_own on tasks is 
  'allows authenticated users to update their own tasks';

-- policy: authenticated users can delete their own tasks
create policy tasks_delete_own
  on tasks
  for delete
  to authenticated
  using (user_id = current_setting('app.current_user_id', true)::uuid);

comment on policy tasks_delete_own on tasks is 
  'allows authenticated users to delete their own tasks';

-- ============================================================================
-- work_schedules table policies
-- ============================================================================
-- users can only access their own schedules

-- policy: authenticated users can read their own schedules
create policy work_schedules_select_own
  on work_schedules
  for select
  to authenticated
  using (user_id = current_setting('app.current_user_id', true)::uuid);

comment on policy work_schedules_select_own on work_schedules is 
  'allows authenticated users to read their own work schedules';

-- policy: authenticated users can insert their own schedules
create policy work_schedules_insert_own
  on work_schedules
  for insert
  to authenticated
  with check (user_id = current_setting('app.current_user_id', true)::uuid);

comment on policy work_schedules_insert_own on work_schedules is 
  'allows authenticated users to create work schedules for themselves';

-- policy: authenticated users can update their own schedules
create policy work_schedules_update_own
  on work_schedules
  for update
  to authenticated
  using (user_id = current_setting('app.current_user_id', true)::uuid)
  with check (user_id = current_setting('app.current_user_id', true)::uuid);

comment on policy work_schedules_update_own on work_schedules is 
  'allows authenticated users to update their own work schedules';

-- policy: authenticated users can delete their own schedules
create policy work_schedules_delete_own
  on work_schedules
  for delete
  to authenticated
  using (user_id = current_setting('app.current_user_id', true)::uuid);

comment on policy work_schedules_delete_own on work_schedules is 
  'allows authenticated users to delete their own work schedules';

-- ============================================================================
-- schedule_slots table policies
-- ============================================================================
-- users can only access slots from their own schedules
-- note: uses join to work_schedules to verify ownership

-- policy: authenticated users can read slots from their own schedules
create policy schedule_slots_select_own
  on schedule_slots
  for select
  to authenticated
  using (
    exists (
      select 1 
      from work_schedules ws 
      where ws.id = schedule_slots.schedule_id 
        and ws.user_id = current_setting('app.current_user_id', true)::uuid
    )
  );

comment on policy schedule_slots_select_own on schedule_slots is 
  'allows authenticated users to read slots from their own work schedules';

-- policy: authenticated users can insert slots into their own schedules
create policy schedule_slots_insert_own
  on schedule_slots
  for insert
  to authenticated
  with check (
    exists (
      select 1 
      from work_schedules ws 
      where ws.id = schedule_slots.schedule_id 
        and ws.user_id = current_setting('app.current_user_id', true)::uuid
    )
  );

comment on policy schedule_slots_insert_own on schedule_slots is 
  'allows authenticated users to create slots in their own work schedules';

-- policy: authenticated users can update slots in their own schedules
create policy schedule_slots_update_own
  on schedule_slots
  for update
  to authenticated
  using (
    exists (
      select 1 
      from work_schedules ws 
      where ws.id = schedule_slots.schedule_id 
        and ws.user_id = current_setting('app.current_user_id', true)::uuid
    )
  )
  with check (
    exists (
      select 1 
      from work_schedules ws 
      where ws.id = schedule_slots.schedule_id 
        and ws.user_id = current_setting('app.current_user_id', true)::uuid
    )
  );

comment on policy schedule_slots_update_own on schedule_slots is 
  'allows authenticated users to update slots in their own work schedules';

-- policy: authenticated users can delete slots from their own schedules
create policy schedule_slots_delete_own
  on schedule_slots
  for delete
  to authenticated
  using (
    exists (
      select 1 
      from work_schedules ws 
      where ws.id = schedule_slots.schedule_id 
        and ws.user_id = current_setting('app.current_user_id', true)::uuid
    )
  );

comment on policy schedule_slots_delete_own on schedule_slots is 
  'allows authenticated users to delete slots from their own work schedules';

-- ============================================================================
-- time_entries table policies
-- ============================================================================
-- users can only access their own time entries

-- policy: authenticated users can read their own time entries
create policy time_entries_select_own
  on time_entries
  for select
  to authenticated
  using (user_id = current_setting('app.current_user_id', true)::uuid);

comment on policy time_entries_select_own on time_entries is 
  'allows authenticated users to read their own time entries';

-- policy: authenticated users can insert their own time entries
create policy time_entries_insert_own
  on time_entries
  for insert
  to authenticated
  with check (user_id = current_setting('app.current_user_id', true)::uuid);

comment on policy time_entries_insert_own on time_entries is 
  'allows authenticated users to create time entries for themselves';

-- policy: authenticated users can update their own time entries
create policy time_entries_update_own
  on time_entries
  for update
  to authenticated
  using (user_id = current_setting('app.current_user_id', true)::uuid)
  with check (user_id = current_setting('app.current_user_id', true)::uuid);

comment on policy time_entries_update_own on time_entries is 
  'allows authenticated users to update their own time entries';

-- policy: authenticated users can delete their own time entries
create policy time_entries_delete_own
  on time_entries
  for delete
  to authenticated
  using (user_id = current_setting('app.current_user_id', true)::uuid);

comment on policy time_entries_delete_own on time_entries is 
  'allows authenticated users to delete their own time entries';

-- ============================================================================
-- refresh_tokens table policies
-- ============================================================================
-- refresh tokens are typically managed by backend service
-- users can read their own tokens but not modify them directly

-- policy: authenticated users can read their own refresh tokens
create policy refresh_tokens_select_own
  on refresh_tokens
  for select
  to authenticated
  using (user_id = current_setting('app.current_user_id', true)::uuid);

comment on policy refresh_tokens_select_own on refresh_tokens is 
  'allows authenticated users to read their own refresh tokens';

-- note: insert/update/delete on refresh_tokens should be handled by backend service
-- with elevated privileges, not by users directly

