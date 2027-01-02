create table login_tokens (
    id bigint generated always as identity primary key,
    customer_id bigint not null references customers(id),
    token_hash text unique not null,
    created_at timestamptz not null default now(),
    expires_at timestamptz not null
);