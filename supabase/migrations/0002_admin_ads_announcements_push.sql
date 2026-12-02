-- Admin-controlled promotions, announcements, app settings and push-token registry.
-- Run after 0001_initial_schema.sql in Supabase SQL Editor.
create table if not exists public.admin_users (
  user_id uuid primary key references auth.users(id) on delete cascade,
  granted_at timestamptz not null default now(),
  granted_by uuid references auth.users(id)
);

create table if not exists public.promotions (
  id uuid primary key default gen_random_uuid(),
  title text not null,
  body text not null default '',
  image_path text,
  destination_url text,
  placement text not null default 'home_top' check (placement in ('home_top','home_inline','subject','reader')),
  starts_at timestamptz,
  ends_at timestamptz,
  enabled boolean not null default false,
  created_by uuid references auth.users(id),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.announcements (
  id uuid primary key default gen_random_uuid(),
  title text not null,
  body text not null,
  image_path text,
  priority text not null default 'normal' check (priority in ('normal','important','urgent')),
  starts_at timestamptz,
  ends_at timestamptz,
  enabled boolean not null default false,
  created_by uuid references auth.users(id),
  created_at timestamptz not null default now()
);

create table if not exists public.app_settings (
  setting_key text primary key,
  setting_value jsonb not null default '{}'::jsonb,
  updated_by uuid references auth.users(id),
  updated_at timestamptz not null default now()
);

create table if not exists public.push_devices (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  fcm_token text not null unique,
  platform text not null default 'android' check (platform in ('android','ios')),
  active boolean not null default true,
  updated_at timestamptz not null default now()
);

alter table public.admin_users enable row level security;
alter table public.promotions enable row level security;
alter table public.announcements enable row level security;
alter table public.app_settings enable row level security;
alter table public.push_devices enable row level security;

-- Publicly visible only while enabled and within the scheduled window.
create policy "students read active promotions" on public.promotions for select to authenticated
using (enabled = true and (starts_at is null or starts_at <= now()) and (ends_at is null or ends_at > now()));
create policy "admins manage promotions" on public.promotions for all to authenticated
using (exists(select 1 from public.admin_users a where a.user_id = auth.uid()))
with check (exists(select 1 from public.admin_users a where a.user_id = auth.uid()));

create policy "students read active announcements" on public.announcements for select to authenticated
using (enabled = true and (starts_at is null or starts_at <= now()) and (ends_at is null or ends_at > now()));
create policy "admins manage announcements" on public.announcements for all to authenticated
using (exists(select 1 from public.admin_users a where a.user_id = auth.uid()))
with check (exists(select 1 from public.admin_users a where a.user_id = auth.uid()));

create policy "admins manage app settings" on public.app_settings for all to authenticated
using (exists(select 1 from public.admin_users a where a.user_id = auth.uid()))
with check (exists(select 1 from public.admin_users a where a.user_id = auth.uid()));

create policy "students manage own push devices" on public.push_devices for all to authenticated
using (auth.uid() = user_id) with check (auth.uid() = user_id);

-- Admin membership is intentionally NOT self-service. Grant via trusted SQL editor/service role:
-- insert into public.admin_users(user_id) values ('AUTH_USER_UUID');
-- Never expose the Supabase service_role key in the Android app.
