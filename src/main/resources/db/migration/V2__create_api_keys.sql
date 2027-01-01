create table api_keys (
    id bigint generated always as identity primary key,
    customer_id bigint not null references customers(id),
    label text not null,
    key_hash text unique not null,
    created_at timestamptz not null default now(),
    revoked_at timestamptz default null
);