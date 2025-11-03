-- migration: insert_initial_data
-- purpose: populate dictionary tables with initial reference data
-- affected: task_statuses, task_colors, schedule_statuses, weekdays
-- notes: uses explicit ids for statuses to support exclusion constraints

-- ============================================================================
-- task_statuses initial data
-- ============================================================================

-- insert standard task statuses
-- note: explicit id=1 for ACTIVE is used in exclusion constraint
insert into task_statuses (id, code, name) values
  (1, 'ACTIVE', 'Active'),
  (2, 'INACTIVE', 'Inactive'),
  (3, 'ARCHIVED', 'Archived');

-- reset sequence to continue after manual ids
select setval('task_statuses_id_seq', (select max(id) from task_statuses));

comment on table task_statuses is 
  'lookup table for task status types (ACTIVE=1, INACTIVE=2, ARCHIVED=3)';

-- ============================================================================
-- schedule_statuses initial data
-- ============================================================================

-- insert standard schedule statuses
-- note: explicit id=1 for ACTIVE is used in exclusion constraint
insert into schedule_statuses (id, code, name) values
  (1, 'ACTIVE', 'Active'),
  (2, 'INACTIVE', 'Inactive'),
  (3, 'ARCHIVED', 'Archived');

-- reset sequence to continue after manual ids
select setval('schedule_statuses_id_seq', (select max(id) from schedule_statuses));

comment on table schedule_statuses is 
  'lookup table for schedule status types (ACTIVE=1, INACTIVE=2, ARCHIVED=3)';

-- ============================================================================
-- weekdays initial data
-- ============================================================================

-- insert days of the week (iso-8601: monday=1, sunday=7)
insert into weekdays (id, code, name) values
  (1, 'MONDAY', 'Monday'),
  (2, 'TUESDAY', 'Tuesday'),
  (3, 'WEDNESDAY', 'Wednesday'),
  (4, 'THURSDAY', 'Thursday'),
  (5, 'FRIDAY', 'Friday'),
  (6, 'SATURDAY', 'Saturday'),
  (7, 'SUNDAY', 'Sunday');

-- ============================================================================
-- task_colors initial data (16 colors)
-- ============================================================================

-- insert 16 distinct colors for task categorization
-- colors chosen for good visibility and accessibility
insert into task_colors (code, hex_value, name) values
  ('RED', '#E53E3E', 'Red'),
  ('ORANGE', '#DD6B20', 'Orange'),
  ('YELLOW', '#D69E2E', 'Yellow'),
  ('GREEN', '#38A169', 'Green'),
  ('TEAL', '#319795', 'Teal'),
  ('BLUE', '#3182CE', 'Blue'),
  ('CYAN', '#00B5D8', 'Cyan'),
  ('PURPLE', '#805AD5', 'Purple'),
  ('PINK', '#D53F8C', 'Pink'),
  ('GRAY', '#718096', 'Gray'),
  ('DARK_RED', '#9B2C2C', 'Dark Red'),
  ('DARK_ORANGE', '#C05621', 'Dark Orange'),
  ('DARK_GREEN', '#276749', 'Dark Green'),
  ('DARK_BLUE', '#2C5282', 'Dark Blue'),
  ('DARK_PURPLE', '#553C9A', 'Dark Purple'),
  ('BLACK', '#2D3748', 'Black');

comment on table task_colors is 
  'lookup table for task color palette (16 colors for visual categorization)';

