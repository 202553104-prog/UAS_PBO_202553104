-- PERHATIAN: script ini menghapus database kasir_koperasi lalu membuatnya dari awal
DROP DATABASE IF EXISTS kasir_koperasi;
CREATE DATABASE kasir_koperasi;
USE kasir_koperasi;

CREATE TABLE petugas (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(30) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nama     VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE pelanggan (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    jenis         ENUM('UMUM','ANGGOTA') NOT NULL,
    nama          VARCHAR(100) NOT NULL,
    no_hp         VARCHAR(15) NOT NULL,
    alamat        VARCHAR(200),
    nomor_anggota VARCHAR(20) UNIQUE,
    prodi         VARCHAR(100)
) ENGINE=InnoDB;

CREATE TABLE produk (
    kode  VARCHAR(10) PRIMARY KEY,
    jenis ENUM('SATUAN','TIMBANG') NOT NULL,
    nama  VARCHAR(100) NOT NULL,
    stok  DECIMAL(10,2) NOT NULL,
    harga DECIMAL(12,2) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE penjualan (
    no           VARCHAR(20) PRIMARY KEY,
    tanggal      DATE NOT NULL,
    id_pelanggan INT NOT NULL,
    id_petugas   INT NOT NULL,
    status       VARCHAR(20) NOT NULL,
    FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id),
    FOREIGN KEY (id_petugas) REFERENCES petugas(id)
) ENGINE=InnoDB;

CREATE TABLE detail_penjualan (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    no_penjualan VARCHAR(20) NOT NULL,
    kode_produk  VARCHAR(10) NOT NULL,
    jumlah       DECIMAL(10,2) NOT NULL,
    subtotal     DECIMAL(12,2) NOT NULL,
    FOREIGN KEY (no_penjualan) REFERENCES penjualan(no) ON DELETE CASCADE,
    FOREIGN KEY (kode_produk) REFERENCES produk(kode)
) ENGINE=InnoDB;

INSERT INTO petugas (username, password, nama) VALUES ('kasir', 'kasir123', 'Sari');

INSERT INTO pelanggan (jenis, nama, no_hp, alamat, nomor_anggota, prodi) VALUES
('ANGGOTA', 'Dina', '081234567890', NULL, 'KOP001', 'Sistem Informasi'),
('UMUM',    'Rudi', '082345678901', 'Kudus', NULL, NULL),
('ANGGOTA', 'Bayu', '083456789012', NULL, 'KOP002', 'Teknik Informatika'),
('UMUM',    'Sinta', '084567890123', 'Jati, Kudus', NULL, NULL),
('ANGGOTA', 'Wulan', '085678901234', NULL, 'KOP003', 'Sistem Informasi');

INSERT INTO produk (kode, jenis, nama, stok, harga) VALUES
('P001', 'SATUAN',  'Pulpen', 100, 3000),
('P002', 'SATUAN',  'Buku Tulis', 80, 5000),
('P003', 'SATUAN',  'Air Mineral', 60, 4000),
('T001', 'TIMBANG', 'Gula Pasir', 50, 16000),
('T002', 'TIMBANG', 'Beras', 100, 14000);

INSERT INTO penjualan (no, tanggal, id_pelanggan, id_petugas, status) VALUES
('PJ001', '2026-12-20', 1, 1, 'SELESAI'),
('PJ002', '2026-12-21', 2, 1, 'SELESAI'),
('PJ003', '2026-12-22', 3, 1, 'SELESAI');

INSERT INTO detail_penjualan (no_penjualan, kode_produk, jumlah, subtotal) VALUES
('PJ001', 'P001', 1, 3000),
('PJ001', 'T001', 1.5, 24000),
('PJ002', 'P002', 2, 10000),
('PJ003', 'P003', 3, 12000),
('PJ003', 'T002', 2, 28000);
