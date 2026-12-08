-- C2 schema for Supabase
-- Run once in: Dashboard -> SQL Editor -> New query -> Run

create table if not exists public.devices (
  id text primary key,
  info jsonb,
  last_seen timestamptz not null default now()
);

create table if not exists public.commands (
  id bigint generated always as identity primary key,
  device text not null,
  payload jsonb not null,
  delivered boolean not null default false,
  created timestamptz not null default now()
);

create table if not exists public.results (
  id bigint generated always as identity primary key,
  device text,
  type text,
  data jsonb,
  ts timestamptz not null default now()
);

create index if not exists commands_queue_idx
  on public.commands (device, delivered, id);
create index if not exists results_recent_idx
  on public.results (id desc);

alter table public.devices enable row level security;
alter table public.commands enable row level security;
alter table public.results enable row level security;
-- No policies on purpose: only service_role (the Edge Function) touches these.

-- Private bucket for captured files (photos, audio, screenshots, downloads)
insert into storage.buckets (id, name, public)
values ('uploads', 'uploads', false)
on conflict (id) do nothing;
