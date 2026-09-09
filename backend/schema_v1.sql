-- ============================================================
-- Glim Focus · Supabase Schema v1
-- 账号体系 + 跨端数据同步地基（M1）
-- 约定：UUID 幂等主键 + updated_at LWW + tombstone 软删除
--
-- ⚠️ 例外：cat_profile 的 exp / completed_minutes / form_level 不能走 LWW。
--    它们是结算时增量累加出来的派生量。两台设备各自离线做了几次专注时，
--    focus_sessions 靠 UUID 追加能正确合并，但 cat_profile 单行谁后写谁赢 ——
--    另一台的分钟数直接丢失，用户看到的是「猫莫名其妙变小了」。
--    同步落地时必须改为：合并完 focus_sessions 后，从会话重算这三个值。
--    详见《未来开发计划》§二·C。
-- ============================================================

-- ---------- 用户扩展表（auth.users 由 Supabase Auth 托管） ----------
create table public.users_profile (
    id uuid primary key references auth.users(id) on delete cascade,
    display_name text,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

-- ---------- 设备表（多端同步去重 / 设备管理） ----------
create table public.devices (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    platform text not null check (platform in ('android', 'ios')),
    device_name text,
    last_synced_at timestamptz,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create index idx_devices_user on public.devices(user_id);

-- ---------- 专注会话（与本地 Room 表同构） ----------
create table public.focus_sessions (
    id uuid primary key,                        -- 会话幂等键（UUID，跨端不重不漏）
    user_id uuid not null references auth.users(id) on delete cascade,
    started_at timestamptz not null,
    ended_at timestamptz not null,
    planned_seconds bigint not null,
    actual_seconds bigint not null,
    intent_id text,
    exp_earned integer not null default 0,
    updated_at timestamptz not null default now(),  -- LWW 冲突解决
    tombstone boolean not null default false        -- 软删除传播
);
create index idx_focus_sessions_user_updated on public.focus_sessions(user_id, updated_at);

-- ---------- 猫咪档案（每用户单行） ----------
create table public.cat_profile (
    user_id uuid primary key references auth.users(id) on delete cascade,
    exp bigint not null default 0,
    form_level integer not null default 1,
    current_skin_id text not null default 'maine_coon',
    updated_at timestamptz not null default now(),
    tombstone boolean not null default false
);

-- ---------- 皮肤拥有记录 ----------
create table public.skin_ownership (
    user_id uuid not null references auth.users(id) on delete cascade,
    skin_id text not null,
    unlocked_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    tombstone boolean not null default false,
    primary key (user_id, skin_id)
);

-- ---------- 同步游标（每用户增量拉取用） ----------
create table public.sync_meta (
    user_id uuid primary key references auth.users(id) on delete cascade,
    cursor_focus_sessions timestamptz,
    cursor_cat_profile timestamptz,
    cursor_skin_ownership timestamptz,
    last_pull_at timestamptz,
    updated_at timestamptz not null default now()
);

-- ============================================================
-- RLS：所有表仅限本人（auth.uid() = user_id）读写
-- ============================================================
alter table public.users_profile enable row level security;
alter table public.devices enable row level security;
alter table public.focus_sessions enable row level security;
alter table public.cat_profile enable row level security;
alter table public.skin_ownership enable row level security;
alter table public.sync_meta enable row level security;

create policy "own_profile" on public.users_profile
    for all using (auth.uid() = id) with check (auth.uid() = id);

create policy "own_devices" on public.devices
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "own_sessions" on public.focus_sessions
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "own_cat" on public.cat_profile
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "own_skins" on public.skin_ownership
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "own_sync_meta" on public.sync_meta
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

-- ============================================================
-- 授权：仅认证用户可访问（Supabase 默认 anon 无表权限，此步显式声明）
-- ============================================================
revoke all on table public.users_profile, public.devices, public.focus_sessions,
    public.cat_profile, public.skin_ownership, public.sync_meta from anon;
grant select, insert, update, delete on table public.users_profile, public.devices,
    public.focus_sessions, public.cat_profile, public.skin_ownership, public.sync_meta
    to authenticated;
