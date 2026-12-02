-- Learn With Hacker initial database schema. Run in Supabase SQL Editor.
create extension if not exists pgcrypto;

create table if not exists public.student_profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  display_name text not null default '',
  preferred_language text not null default 'Roman Urdu' check (preferred_language in ('Urdu','Roman Urdu','English')),
  created_at timestamptz not null default now()
);

create table if not exists public.subjects (
  id text primary key,
  title text not null,
  textbook_file text,
  page_count integer not null default 0 check (page_count >= 0),
  active boolean not null default true
);

create table if not exists public.chapters (
  id uuid primary key default gen_random_uuid(),
  subject_id text not null references public.subjects(id) on delete cascade,
  chapter_number integer not null,
  title text not null,
  start_page integer,
  end_page integer,
  syllabus_status text not null default 'unverified' check (syllabus_status in ('included','excluded','mixed','unverified')),
  unique(subject_id, chapter_number)
);

create table if not exists public.bookmarks (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  subject_id text not null references public.subjects(id),
  page_number integer not null check (page_number > 0),
  note text,
  created_at timestamptz not null default now(),
  unique(user_id, subject_id, page_number)
);

create table if not exists public.ai_conversations (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  subject_id text references public.subjects(id),
  chapter_id uuid references public.chapters(id),
  title text not null default 'Study session',
  created_at timestamptz not null default now()
);

create table if not exists public.ai_messages (
  id uuid primary key default gen_random_uuid(),
  conversation_id uuid not null references public.ai_conversations(id) on delete cascade,
  role text not null check (role in ('user','assistant')),
  content text not null,
  source_page integer,
  created_at timestamptz not null default now()
);

create table if not exists public.study_progress (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  subject_id text not null references public.subjects(id),
  chapter_id uuid references public.chapters(id),
  status text not null default 'started' check (status in ('started','completed')),
  updated_at timestamptz not null default now()
);

alter table public.student_profiles enable row level security;
alter table public.bookmarks enable row level security;
alter table public.ai_conversations enable row level security;
alter table public.ai_messages enable row level security;
alter table public.study_progress enable row level security;
alter table public.subjects enable row level security;
alter table public.chapters enable row level security;

create policy "profiles read own" on public.student_profiles for select to authenticated using (auth.uid() = id);
create policy "profiles insert own" on public.student_profiles for insert to authenticated with check (auth.uid() = id);
create policy "profiles update own" on public.student_profiles for update to authenticated using (auth.uid() = id) with check (auth.uid() = id);
create policy "subjects visible" on public.subjects for select to authenticated using (active = true);
create policy "chapters visible" on public.chapters for select to authenticated using (true);
create policy "bookmarks own" on public.bookmarks for all to authenticated using (auth.uid() = user_id) with check (auth.uid() = user_id);
create policy "conversations own" on public.ai_conversations for all to authenticated using (auth.uid() = user_id) with check (auth.uid() = user_id);
create policy "messages own" on public.ai_messages for all to authenticated using (exists(select 1 from public.ai_conversations c where c.id = conversation_id and c.user_id = auth.uid())) with check (exists(select 1 from public.ai_conversations c where c.id = conversation_id and c.user_id = auth.uid()));
create policy "progress own" on public.study_progress for all to authenticated using (auth.uid() = user_id) with check (auth.uid() = user_id);

insert into public.subjects(id,title,textbook_file,page_count) values
('math','Mathematics','10th-class-mathematics-textbook-6d5a8382.pdf',248),
('physics','Physics','10th-class-physics-textbook-f8ef178b.pdf',204),
('chemistry','Chemistry','10-class-chemistry-textbook-2b3a34ee.pdf',156),
('biology','Biology','10-class-biology-textbook-e22b41ff.pdf',132),
('english','English','10th-class-english-book-c886012a.pdf',124)
on conflict (id) do update set title=excluded.title,textbook_file=excluded.textbook_file,page_count=excluded.page_count;
