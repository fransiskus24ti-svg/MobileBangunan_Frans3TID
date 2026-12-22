begin;
create table public.profiles (
 id uuid primary key references auth.users on delete cascade default auth.uid(),
 nama text not null, no_hp text
);
create function public.westbuild_profile() returns trigger language plpgsql security definer set search_path='' as $$
begin
 insert into public.profiles(id,nama,no_hp) values(new.id,coalesce(new.raw_user_meta_data->>'nama',''),new.raw_user_meta_data->>'no_hp');
 return new;
end $$;
revoke execute on function public.westbuild_profile() from public, anon, authenticated;
create trigger westbuild_profile after insert on auth.users for each row execute function public.westbuild_profile();
create table public.kategori(id uuid primary key default gen_random_uuid(), nama text unique not null);
create table public.produk(
 id uuid primary key default gen_random_uuid(), kategori_id uuid references public.kategori,
 nama text not null, harga bigint not null check(harga>=0), stok int not null default 0 check(stok>=0)
);
create table public.keranjang(
 user_id uuid not null default auth.uid() references auth.users on delete cascade,
 produk_id uuid references public.produk, jumlah int not null check(jumlah>0), primary key(user_id,produk_id)
);
create table public.transaksi(
 id text primary key, user_id uuid not null default auth.uid() references auth.users,
 created_at timestamptz not null default now(), status text not null default 'Diproses'
 check(status in ('Diproses','Dikirim','Selesai','Dibatalkan')),
 total bigint not null check(total>=0), rincian jsonb not null check(jsonb_typeof(rincian)='object'),
 unique(id,user_id)
);
create table public.detail_transaksi(
 transaksi_id text, user_id uuid not null, urutan int, nama text not null,
 harga bigint not null check(harga>=0), jumlah int not null check(jumlah>0),
 primary key(transaksi_id,urutan), foreign key(transaksi_id,user_id) references public.transaksi(id,user_id) on delete cascade
);
create function public.westbuild_items() returns trigger language plpgsql security definer set search_path='' as $$
declare
 n int := coalesce((new.rincian->>'JUMLAH_BARIS')::int,1);
 direct boolean := new.rincian ? 'NAMA_PRODUK';
begin
 if n not between 1 and 500 then raise exception 'Jumlah produk tidak valid'; end if;
 insert into public.detail_transaksi
 select new.id,new.user_id,i,
 new.rincian->>(case when direct then 'NAMA_PRODUK' else 'nama'||i end),
 regexp_replace(new.rincian->>(case when direct then 'HARGA_PRODUK' else 'harga'||i end),'[^0-9]','','g')::bigint,
 case when direct then 1 else (new.rincian->>('jumlah'||i))::int end
 from generate_series(0,n-1) i;
 if new.total <> 77000 + (select sum(harga*jumlah) from public.detail_transaksi where transaksi_id=new.id) then
 raise exception 'Total tidak cocok'; end if;
 return new;
end $$;
revoke execute on function public.westbuild_items() from public, anon, authenticated;
create trigger westbuild_items after insert on public.transaksi for each row execute function public.westbuild_items();
create table public.chat(
 id uuid primary key default gen_random_uuid(), user_id uuid not null default auth.uid() references auth.users,
 created_at timestamptz default now(), unique(id,user_id)
);
create table public.pesan(
 id uuid primary key default gen_random_uuid(), chat_id uuid not null, user_id uuid not null default auth.uid(),
 isi text not null, created_at timestamptz default now(), dari_penjual boolean not null default false,
 foreign key(chat_id,user_id) references public.chat(id,user_id)
);
do $$
declare t text;
begin
 foreach t in array array['profiles','kategori','produk','keranjang','transaksi','detail_transaksi','chat','pesan'] loop
 execute format('alter table public.%I enable row level security',t);
 execute format('revoke all on public.%I from public,anon,authenticated',t);
 execute format('grant select on public.%I to authenticated',t);
 if t in ('kategori','produk') then
 execute format('grant select on public.%I to anon',t);
 execute format('create policy katalog on public.%I for select to anon,authenticated using(true)',t);
 elsif t='profiles' then
 create policy profil on public.profiles for all to authenticated using(id=auth.uid()) with check(id=auth.uid());
 else
 execute format('create policy pemilik on public.%I for all to authenticated using(user_id=auth.uid()) with check(user_id=auth.uid())',t);
 end if;
 end loop;
end $$;
grant update(nama,no_hp) on public.profiles to authenticated;
grant insert,update,delete on public.keranjang to authenticated;
grant insert(id,total,rincian) on public.transaksi to authenticated;
grant insert(id) on public.chat to authenticated;
grant insert(chat_id,isi) on public.pesan to authenticated;
commit;
