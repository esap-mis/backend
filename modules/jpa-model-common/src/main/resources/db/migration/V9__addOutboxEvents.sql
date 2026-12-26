-- V9__create_outbox_events.sql
CREATE TABLE outbox_events
(
    id           bigserial primary key,
    event_type   varchar(255) not null,
    payload      text         not null,
    status       varchar(32)  not null,
    retry_count  integer      not null,
    available_at timestamptz  not null,
    created_at   timestamptz  not null,
    updated_at   timestamptz  not null
);

create index idx_outbox_events_pending
    on outbox_events (status, available_at, created_at);

create index idx_outbox_events_event_type
    on outbox_events (event_type);