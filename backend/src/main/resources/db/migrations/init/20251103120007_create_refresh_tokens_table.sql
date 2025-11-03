-- migration: create_refresh_tokens_table
-- purpose: create the refresh_tokens table for authentication token management
-- affected: refresh_tokens table
-- notes: stores hashed tokens with expiration and revocation support

-- create refresh_tokens table
-- stores refresh tokens for jwt authentication
create table refresh_tokens (
  -- primary identifier for the token record
  id uuid primary key default gen_random_uuid(),
  
  -- owner of the token
  -- cascade delete: when user is deleted, all their tokens are deleted
  user_id uuid not null references users(id) on delete cascade,
  
  -- sha-256 hash of the actual refresh token
  -- tokens should never be stored in plain text
  -- must be unique to prevent duplicate tokens
  token_hash bytea not null unique,
  
  -- timestamp when the token was created/issued
  created_at timestamptz not null default now(),
  
  -- timestamp when the token expires
  -- expired tokens should not be usable
  expires_at timestamptz not null,
  
  -- timestamp when the token was revoked
  -- null means token is still valid (unless expired)
  -- revoked tokens should not be usable even if not expired
  revoked_at timestamptz
);

-- add table comment
comment on table refresh_tokens is 
  'stores hashed refresh tokens for jwt authentication';

-- add column comments
comment on column refresh_tokens.id is 'unique identifier for the token record';
comment on column refresh_tokens.user_id is 'owner of the token';
comment on column refresh_tokens.token_hash is 'sha-256 hash of the refresh token';
comment on column refresh_tokens.created_at is 'timestamp when token was issued';
comment on column refresh_tokens.expires_at is 'timestamp when token expires';
comment on column refresh_tokens.revoked_at is 'timestamp when token was revoked (null if valid)';

-- enable row level security
-- note: refresh_tokens typically accessed by backend service, not directly by users
alter table refresh_tokens enable row level security;

