-- ============================================================
-- LogiTrack Seed Data
-- Users di-seed via DataSeeder (BCrypt password encoder)
-- ============================================================

-- MITRA
INSERT INTO mitra (kode_mitra, nama, tipe, kota, provinsi, kontak, telepon, email, total_kirim, rating, status, bergabung) VALUES
('MIT-001', 'PT Elektronik Maju',       'pengirim', 'Surabaya',    'Jawa Timur',          'Agus Wahyudi',    '0812-3456-7890', 'agus@elektmaju.com',        312, 4.8, 'terverifikasi', '2023-01-01'),
('MIT-002', 'CV Sandang Nusantara',     'pengirim', 'Bandung',     'Jawa Barat',          'Dewi Kusuma',     '0822-1122-3344', 'dewi@sandangnusa.co.id',    187, 4.5, 'aktif',         '2023-03-01'),
('MIT-003', 'PT Agro Kalimantan',       'pengirim', 'Balikpapan',  'Kalimantan Timur',    'Budi Hartono',    '0811-5566-7788', 'budi@agrokali.com',         254, 4.2, 'terverifikasi', '2022-06-01'),
('MIT-004', 'UD Rempah Sulawesi',       'pengirim', 'Manado',      'Sulawesi Utara',      'Candra Wijaya',   '0813-9900-1122', 'candra@rempahsul.id',        98, 3.9, 'aktif',         '2023-09-01'),
('MIT-005', 'Toko Batik Pekalongan',    'pengirim', 'Pekalongan',  'Jawa Tengah',         'Eni Rahayu',      '0819-2233-4455', 'eni@batikpkl.com',          421, 4.9, 'terverifikasi', '2021-11-01'),
('MIT-006', 'PT Distributor Medan',     'penerima', 'Medan',       'Sumatera Utara',      'Fajar Nugroho',   '0812-8877-6655', 'fajar@distribedan.com',      56, 4.1, 'aktif',         '2024-02-01'),
('MIT-007', 'CV Logistik Makassar',     'agen',     'Makassar',    'Sulawesi Selatan',    'Gunawan Sanjaya', '0821-4455-6677', 'gunawan@logmks.co.id',      689, 4.7, 'terverifikasi', '2022-04-01'),
('MIT-008', 'PT Swalayan Jakarta',      'penerima', 'Jakarta',     'DKI Jakarta',         'Hendra Kurnia',   '0817-3344-5566', 'hendra@swalayanJkt.com',    134, 4.3, 'aktif',         '2023-07-01'),
('MIT-009', 'UD Seafood Ambon',         'pengirim', 'Ambon',       'Maluku',              'Indah Lestari',   '0815-7788-9900', 'indah@seafoodambon.id',      77, 3.7, 'tidak-aktif',   '2022-10-01'),
('MIT-010', 'CV Mebel Jepara Utama',   'pengirim', 'Jepara',      'Jawa Tengah',         'Joko Susilo',     '0823-6677-8899', 'joko@mebeljepara.com',      203, 4.6, 'terverifikasi', '2022-01-01'),
('MIT-011', 'PT Hub Surabaya Selatan',  'agen',     'Surabaya',    'Jawa Timur',          'Kartika Putri',   '0818-1234-5678', 'kartika@hubsby.co.id',      834, 4.8, 'terverifikasi', '2021-03-01'),
('MIT-012', 'CV Grosir Elektronik',     'penerima', 'Semarang',    'Jawa Tengah',         'Lukman Hakim',    '0824-9988-7766', 'lukman@grosirelek.com',      92, 4.0, 'aktif',         '2023-08-01'),
('MIT-013', 'PT Pertanian Flores',      'pengirim', 'Flores',      'Nusa Tenggara Timur', 'Maria Magdalena', '0816-5544-3322', 'maria@pertanianflores.id',   45, 3.8, 'aktif',         '2023-12-01'),
('MIT-014', 'UD Kerajinan Yogyakarta',  'pengirim', 'Yogyakarta',  'DI Yogyakarta',       'Nanda Saputra',   '0820-1133-5577', 'nanda@kerajinanyk.com',     167, 4.4, 'terverifikasi', '2022-05-01'),
('MIT-015', 'PT Hub Kalimantan Barat',  'agen',     'Pontianak',   'Kalimantan Barat',    'Oky Firmansyah',  '0826-2244-6688', 'oky@hubkalbar.co.id',       512, 4.6, 'terverifikasi', '2022-02-01');

-- PENGIRIMAN
INSERT INTO pengiriman (resi, pengirim, asal, tujuan, wilayah, layanan, berat, status, tanggal, biaya) VALUES
('LGT-2026-001', 'PT Elektronik Maju',      'Surabaya',     'Jakarta Pusat',   'jawa',       'express',  2.5,  'delivered', '2026-05-01', 125000),
('LGT-2026-002', 'CV Sandang Nusantara',    'Bandung',      'Medan',           'sumatera',   'reguler',  5.0,  'delivered', '2026-05-02', 210000),
('LGT-2026-003', 'Toko Alat Tulis Raya',    'Semarang',     'Makassar',        'sulawesi',   'kargo',    18.0, 'transit',   '2026-05-03', 245000),
('LGT-2026-004', 'UD Mebel Jepara',         'Jepara',       'Denpasar',        'bali',       'kargo',    35.0, 'delayed',   '2026-05-04', 198000),
('LGT-2026-005', 'PT Agro Kalimantan',      'Balikpapan',   'Surabaya',        'kalimantan', 'reguler',  8.5,  'delivered', '2026-05-05', 87000),
('LGT-2026-006', 'CV Batik Solo Asri',      'Solo',         'Jakarta Selatan', 'jawa',       'express',  1.8,  'delivered', '2026-05-07', 95000),
('LGT-2026-007', 'PT Seafood Papua',        'Jayapura',     'Makassar',        'papua',      'express',  4.2,  'transit',   '2026-05-08', 178000),
('LGT-2026-008', 'Toko Komputer Digital',   'Jakarta',      'Banjarmasin',     'kalimantan', 'reguler',  3.6,  'delivered', '2026-05-09', 62000),
('LGT-2026-009', 'UD Rempah Sulawesi',      'Manado',       'Surabaya',        'sulawesi',   'kargo',    22.0, 'delivered', '2026-05-10', 156000),
('LGT-2026-010', 'PT Karet Sumatra',        'Palembang',    'Jakarta Barat',   'sumatera',   'kargo',    50.0, 'delayed',   '2026-05-11', 235000),
('LGT-2026-011', 'CV Kerajinan Bali',       'Ubud',         'Bandung',         'bali',       'reguler',  3.0,  'delivered', '2026-05-12', 75000),
('LGT-2026-012', 'PT Tambang Borneo',       'Pontianak',    'Semarang',        'kalimantan', 'kargo',    40.0, 'transit',   '2026-05-14', 220000),
('LGT-2026-013', 'UD Elektronik Jaya',      'Surabaya',     'Lombok',          'bali',       'express',  2.1,  'delivered', '2026-05-15', 110000),
('LGT-2026-014', 'CV Pakaian Mode Jakarta', 'Jakarta Timur','Medan',           'sumatera',   'reguler',  6.5,  'delayed',   '2026-05-16', 148000),
('LGT-2026-015', 'PT Pangan Papua Lestari', 'Sorong',       'Jakarta Utara',   'papua',      'express',  3.8,  'delivered', '2026-05-18', 192000);

-- ARMADA
INSERT INTO armada (kode_armada, driver, muatan, kapasitas, status, latitude, longitude, kecepatan, tujuan) VALUES
('JKT-078', 'Ahmad Fauzi',    'Paket Elektronik (SBY→JKT)', 5000, 'aktif',     -6.9175,  107.6191,  80, 'Jakarta Pusat'),
('SMG-045', 'Budi Prasetyo',  'Kargo Tekstil (SMG→MDN)',    8000, 'aktif',     3.5952,   98.6722,   70, 'Medan'),
('BDG-023', 'Cahyo Nugroho',  'Paket Express (BDG→SBY)',    4000, 'aktif',     -7.2575,  112.7521,  75, 'Surabaya'),
('SBY-112', 'Dian Marlina',   'Dokumen & Paket (SBY→DPS)',  3000, 'aktif',     -8.6705,  115.2126,  65, 'Denpasar'),
('MDN-067', 'Eko Santoso',    'Kargo Pangan (MDN→JKT)',     9000, 'aktif',     1.5801,   104.9079,  72, 'Jakarta Barat'),
('JKT-034', 'Farid Aditya',   '-',                          5000, 'idle',      -6.2088,  106.8456,   0, '-'),
('PTK-019', 'Gilang Ramadan', '-',                          7000, 'idle',      -0.0263,  109.3425,   0, '-'),
('MKS-008', 'Hendra Wijaya',  '-',                          6000, 'perawatan', -5.1477,  119.4327,   0, '-');

-- CHECKPOINT
INSERT INTO checkpoint (kode, nama, lokasi, petugas, is_active) VALUES
('smg', 'Hub Semarang Barat',       'Semarang, Jawa Tengah',      'Budi Santoso',  true),
('jkt', 'Hub Cempaka Putih Jakarta','Jakarta Pusat, DKI Jakarta',  'Sinta Rahayu',  true),
('sby', 'Hub Surabaya Timur',       'Surabaya, Jawa Timur',       'Agus Wahyudi',  true),
('bdg', 'Hub Bandung Utara',        'Bandung, Jawa Barat',        'Dewi Kartika',  true),
('mdn', 'Hub Medan Selatan',        'Medan, Sumatera Utara',      'Fajar Nugroho', true);
