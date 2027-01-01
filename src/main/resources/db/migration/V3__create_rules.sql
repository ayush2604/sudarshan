create table rules (
    id bigint generated always as identity primary key,
    customer_id bigint not null references customers(id),
    rule_name text not null,
    max_requests integer not null check(max_requests > 0),
    window_seconds integer not null check(window_seconds > 0),
    unique(customer_id, rule_name)
);