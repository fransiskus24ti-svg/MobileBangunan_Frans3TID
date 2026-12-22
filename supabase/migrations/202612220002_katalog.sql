begin;
alter table public.produk
  add column if not exists kode_produk text,
  add column if not exists gambar text,
  add column if not exists rating text,
  add column if not exists terjual text,
  add column if not exists harga_coret bigint;
create unique index if not exists produk_kode_westbuild on public.produk(kode_produk);

insert into public.kategori(nama) values
('Semen'),('Besi'),('Cat'),('Kayu'),('Pipa'),('Keramik'),('Pasir'),('Bata')
on conflict(nama) do nothing;

with sumber(kode,kategori,nama,harga,gambar,rating,terjual,harga_coret) as (
 values
('PRD-001','Semen','Semen Tiga Roda 50kg',65000,'semen','4.9','850+',80000),
('PRD-005','Semen','Semen Gresik 40kg',58000,'semengresik','4.9','500+',null),
('PRD-011','Semen','Semen Padang 50kg',63000,'semenpadang','4.8','420+',null),
('PRD-012','Semen','Semen Putih Tiga Roda 40kg',92000,'semenputih','4.7','190+',null),
('PRD-003','Besi','Besi Beton 10mm SNI',85000,'besi10mm','4.8','320+',100000),
('PRD-006','Besi','Besi Ulir 12mm SNI',95000,'besi12','4.9','410+',null),
('PRD-013','Besi','Baja Ringan Kanal C75',78000,'besiringan','4.8','600+',null),
('PRD-002','Cat','Cat Tembok Dulux 5kg',120000,'cat','4.9','310+',150000),
('PRD-007','Cat','Cat Avian Kayu & Besi 1kg',45000,'catavian','4.7','280+',null),
('PRD-014','Cat','Cat Pelapis Anti Bocor 4kg',165000,'catantibocor','4.8','240+',null),
('PRD-010','Kayu','Triplek Meranti 9mm',110000,'triplekmeranti9mm','4.8','220+',null),
('PRD-015','Kayu','Kayu Kaso Borneo 4x6',32000,'kayuborneo','4.7','450+',null),
('PRD-004','Pipa','Pipa PVC Rucika 3 inch',45000,'pipa3inch','4.9','510+',55000),
('PRD-009','Pipa','Pipa Paralon 2 inch',35000,'paralon2inch','4.6','150+',null),
('PRD-008','Keramik','Keramik Roman 40x40 Putih',55000,'keramikroman','4.9','410+',null),
('PRD-016','Keramik','Granit Lantai 60x60 Glossy',135000,'granit60x60','4.8','290+',null),
('PRD-017','Pasir','Pasir Pasang Bangka 1 Pick Up',320000,'pasirbangka','4.9','340+',null),
('PRD-018','Pasir','Pasir Cor Beton 1 Kubik',290000,'pasircor','4.8','210+',null),
('PRD-019','Bata','Bata Merah Press (1000 pcs)',750000,'bata','4.9','480+',null),
('PRD-020','Bata','Batako Semen Press (100 pcs)',350000,'batakosemen','4.7','260+',null)
)
insert into public.produk(kode_produk,kategori_id,nama,harga,gambar,rating,terjual,harga_coret)
select s.kode,k.id,s.nama,s.harga,s.gambar,s.rating,s.terjual,s.harga_coret
from sumber s join public.kategori k on k.nama=s.kategori
where not exists (
 select 1 from public.produk p where p.kategori_id=k.id and lower(trim(p.nama))=lower(s.nama)
)
on conflict(kode_produk) do nothing;
commit;

select k.nama as kategori, count(p.id) as jumlah_produk
from public.kategori k left join public.produk p on p.kategori_id=k.id
group by k.nama order by k.nama;
