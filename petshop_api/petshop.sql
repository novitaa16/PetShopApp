-- Database PetShop untuk XAMPP (MySQL / MariaDB)
-- Cara pakai: phpMyAdmin > Import > pilih file ini > Go.
CREATE DATABASE IF NOT EXISTS petshop CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE petshop;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS reviews, payments, order_items, orders, addresses, cart_items, products, categories, users;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE users (
  user_id  VARCHAR(36)  NOT NULL PRIMARY KEY,
  nama     VARCHAR(100) NOT NULL,
  email    VARCHAR(100) NOT NULL UNIQUE,
  telepon  VARCHAR(20)  DEFAULT '',
  password VARCHAR(255) NOT NULL,
  peran    ENUM('admin','pelanggan') NOT NULL DEFAULT 'pelanggan'
) ENGINE=InnoDB;

CREATE TABLE categories (
  category_id   INT AUTO_INCREMENT PRIMARY KEY,
  nama_kategori VARCHAR(60) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE products (
  product_id  INT AUTO_INCREMENT PRIMARY KEY,
  category_id INT NOT NULL,
  nama_produk VARCHAR(120) NOT NULL,
  deskripsi   TEXT,
  harga       DECIMAL(12,2) NOT NULL,
  stok        INT NOT NULL DEFAULT 0,
  foto        VARCHAR(255) DEFAULT '',
  FOREIGN KEY (category_id) REFERENCES categories(category_id)
) ENGINE=InnoDB;

CREATE TABLE cart_items (
  cart_id    INT AUTO_INCREMENT PRIMARY KEY,
  user_id    VARCHAR(36) NOT NULL,
  product_id INT NOT NULL,
  jumlah     INT NOT NULL,
  UNIQUE KEY uq_cart (user_id, product_id),
  FOREIGN KEY (user_id) REFERENCES users(user_id),
  FOREIGN KEY (product_id) REFERENCES products(product_id)
) ENGINE=InnoDB;

CREATE TABLE addresses (
  address_id     INT AUTO_INCREMENT PRIMARY KEY,
  user_id        VARCHAR(36) NOT NULL,
  nama_penerima  VARCHAR(100),
  telepon        VARCHAR(20),
  alamat_lengkap TEXT,
  kota           VARCHAR(60),
  FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB;

CREATE TABLE orders (
  order_id      INT AUTO_INCREMENT PRIMARY KEY,
  user_id       VARCHAR(36) NOT NULL,
  address_id    INT NULL,
  tanggal_pesan DATETIME NOT NULL,
  ekspedisi     VARCHAR(60),
  ongkir        DECIMAL(12,2) NOT NULL DEFAULT 0,
  total         DECIMAL(12,2) NOT NULL DEFAULT 0,
  status        ENUM('Menunggu bayar','Dikemas','Dikirim','Selesai','Dibatalkan') NOT NULL DEFAULT 'Menunggu bayar',
  no_resi       VARCHAR(60) DEFAULT '',
  FOREIGN KEY (user_id) REFERENCES users(user_id),
  FOREIGN KEY (address_id) REFERENCES addresses(address_id)
) ENGINE=InnoDB;

CREATE TABLE order_items (
  order_item_id INT AUTO_INCREMENT PRIMARY KEY,
  order_id      INT NOT NULL,
  product_id    INT NOT NULL,
  jumlah        INT NOT NULL,
  harga_satuan  DECIMAL(12,2) NOT NULL,
  FOREIGN KEY (order_id) REFERENCES orders(order_id),
  FOREIGN KEY (product_id) REFERENCES products(product_id)
) ENGINE=InnoDB;

CREATE TABLE payments (
  payment_id        INT AUTO_INCREMENT PRIMARY KEY,
  order_id          INT NOT NULL UNIQUE,
  metode            VARCHAR(30),
  bukti_bayar       VARCHAR(255) DEFAULT '',
  status_verifikasi VARCHAR(30) DEFAULT 'Belum bayar',
  tanggal_bayar     DATETIME NULL,
  FOREIGN KEY (order_id) REFERENCES orders(order_id)
) ENGINE=InnoDB;

CREATE TABLE reviews (
  review_id  INT AUTO_INCREMENT PRIMARY KEY,
  user_id    VARCHAR(36) NOT NULL,
  product_id INT NOT NULL,
  rating     TINYINT NOT NULL,
  komentar   TEXT,
  tanggal    DATE NOT NULL,
  FOREIGN KEY (user_id) REFERENCES users(user_id),
  FOREIGN KEY (product_id) REFERENCES products(product_id)
) ENGINE=InnoDB;

-- Data awal. Akun admin: admin@petshop.com / admin123
INSERT INTO users (user_id, nama, email, telepon, password, peran) VALUES
('00000000-0000-4000-8000-000000000001', 'Admin PetShop', 'admin@petshop.com', '081200000000', '$2y$12$HPWyPm9OP/DzXvUQjdn4aeUAoDRTWHR8LEpJRvF61bUeayVff/g9u', 'admin');

INSERT INTO categories (nama_kategori) VALUES
('Makanan Kucing'), ('Makanan Anjing'), ('Vitamin'), ('Pasir Kucing'), ('Kandang'), ('Mainan');

INSERT INTO products (category_id, nama_produk, deskripsi, harga, stok, foto) VALUES
(1, 'Dry Food Adult Cat 1kg', 'Makanan kering kucing dewasa, kaya protein dan taurin.', 85000, 42, ''),
(1, 'Wet Food Tuna 85g', 'Makanan basah rasa tuna untuk kucing segala usia.', 12000, 120, ''),
(1, 'Kitten Formula 2kg', 'Nutrisi lengkap untuk anak kucing yang sedang tumbuh.', 160000, 18, ''),
(1, 'Hairball Care 1kg', 'Membantu mengurangi bola bulu pada kucing.', 98000, 4, ''),
(2, 'Dry Food Puppy 1kg', 'Makanan kering anak anjing dengan DHA.', 78000, 30, ''),
(2, 'Dog Snack Beef 100g', 'Camilan anjing rasa daging sapi.', 22000, 55, ''),
(3, 'Vitamin Bulu Anjing 60 tab', 'Vitamin untuk bulu anjing yang sehat dan berkilau.', 65000, 18, ''),
(3, 'Vitamin Kucing Omega 100ml', 'Suplemen omega untuk kulit dan bulu kucing.', 72000, 12, ''),
(4, 'Pasir Gumpal 5L', 'Pasir kucing menggumpal, minim debu.', 48000, 6, ''),
(4, 'Pasir Bentonit Lavender 10L', 'Pasir bentonit wangi lavender, daya serap tinggi.', 89000, 25, ''),
(5, 'Kandang Lipat Besar', 'Kandang besi lipat untuk anjing atau kucing besar.', 350000, 3, ''),
(5, 'Tas Travel Hewan', 'Tas bepergian dengan ventilasi udara.', 175000, 9, ''),
(6, 'Mainan Bola Karet', 'Bola karet tahan gigitan.', 15000, 75, ''),
(6, 'Tongkat Bulu Kucing', 'Tongkat bulu untuk bermain bersama kucing.', 20000, 40, '');
