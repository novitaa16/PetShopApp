<?php
// API PetShop: dipanggil oleh aplikasi Android. Semua aksi lewat api.php?action=...
header('Content-Type: application/json; charset=utf-8');
date_default_timezone_set('Asia/Jakarta');
require __DIR__ . '/config.php';

function out($data = null) { echo json_encode(['ok' => true, 'data' => $data], JSON_UNESCAPED_UNICODE); exit; }
function fail($msg) { echo json_encode(['ok' => false, 'error' => $msg], JSON_UNESCAPED_UNICODE); exit; }
function p($k, $d = '') { return isset($_REQUEST[$k]) ? trim((string)$_REQUEST[$k]) : $d; }
function raw($k) { return isset($_REQUEST[$k]) ? (string)$_REQUEST[$k] : ''; }

try {
    $pdo = new PDO('mysql:host=' . DB_HOST . ';dbname=' . DB_NAME . ';charset=utf8mb4', DB_USER, DB_PASS, [
        PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
    ]);
    $pdo->exec("SET time_zone = '+07:00'");
} catch (PDOException $e) {
    fail('Tidak bisa terhubung ke database: ' . $e->getMessage());
}

function q($sql, $args = []) { global $pdo; $s = $pdo->prepare($sql); $s->execute($args); return $s; }
function one($sql, $args = []) { $r = q($sql, $args)->fetch(); return $r ? $r : null; }
function all($sql, $args = []) { return q($sql, $args)->fetchAll(); }
function val($sql, $args = []) { $r = q($sql, $args)->fetch(PDO::FETCH_NUM); return $r ? $r[0] : null; }

function me() {
    $u = one('SELECT user_id,nama,email,telepon,peran FROM users WHERE user_id=?', [p('uid')]);
    if (!$u) fail('Sesi tidak valid, silakan masuk lagi');
    return $u;
}
function admin() {
    $u = me();
    if ($u['peran'] !== 'admin') fail('Akses ditolak');
    return $u;
}
function uuid() {
    $b = random_bytes(16);
    $b[6] = chr((ord($b[6]) & 0x0f) | 0x40);
    $b[8] = chr((ord($b[8]) & 0x3f) | 0x80);
    $h = bin2hex($b);
    return substr($h, 0, 8) . '-' . substr($h, 8, 4) . '-' . substr($h, 12, 4) . '-' . substr($h, 16, 4) . '-' . substr($h, 20);
}
function pw_ok($pw, $hash) {
    if (password_verify($pw, $hash)) return true;
    return strpos($hash, '$2b$') === 0 && password_verify($pw, '$2y$' . substr($hash, 4));
}

const VALID = "('Dikemas','Dikirim','Selesai')";
const PSQL = "SELECT p.product_id id,p.category_id categoryId,c.nama_kategori kategori,p.nama_produk nama,IFNULL(p.deskripsi,'') deskripsi,p.harga,p.stok,IFNULL(p.foto,'') foto
              FROM products p JOIN categories c ON c.category_id=p.category_id";
const OSQL = "SELECT o.order_id id,o.user_id userId,u.nama pelanggan,DATE_FORMAT(o.tanggal_pesan,'%Y-%m-%d %H:%i') tanggal,IFNULL(o.ekspedisi,'') ekspedisi,o.ongkir,o.total,o.status,IFNULL(o.no_resi,'') noResi,
              (SELECT COUNT(*) FROM order_items x WHERE x.order_id=o.order_id) itemCount,
              IFNULL(a.nama_penerima,'') penerima,IFNULL(a.telepon,'') telepon,
              CONCAT(IFNULL(a.alamat_lengkap,''),IF(IFNULL(a.kota,'')='','',CONCAT(', ',a.kota))) alamat,
              IFNULL(pm.metode,'') metode,IFNULL(pm.bukti_bayar,'') bukti,IFNULL(pm.status_verifikasi,'') statusBayar
              FROM orders o JOIN users u ON u.user_id=o.user_id
              LEFT JOIN addresses a ON a.address_id=o.address_id LEFT JOIN payments pm ON pm.order_id=o.order_id";

function prod($r) {
    return ['id' => (int)$r['id'], 'categoryId' => (int)$r['categoryId'], 'kategori' => $r['kategori'], 'nama' => $r['nama'],
            'deskripsi' => $r['deskripsi'], 'harga' => (float)$r['harga'], 'stok' => (int)$r['stok'], 'foto' => $r['foto']];
}
function ord_($r) {
    return ['id' => (int)$r['id'], 'userId' => $r['userId'], 'pelanggan' => $r['pelanggan'], 'tanggal' => $r['tanggal'],
            'ekspedisi' => $r['ekspedisi'], 'ongkir' => (float)$r['ongkir'], 'total' => (float)$r['total'], 'status' => $r['status'],
            'noResi' => $r['noResi'], 'itemCount' => (int)$r['itemCount'], 'penerima' => $r['penerima'], 'telepon' => $r['telepon'],
            'alamat' => $r['alamat'], 'metode' => $r['metode'], 'bukti' => $r['bukti'], 'statusBayar' => $r['statusBayar']];
}
function can_see_order($u, $orderId) {
    $o = one('SELECT user_id FROM orders WHERE order_id=?', [$orderId]);
    if (!$o) fail('Pesanan tidak ditemukan');
    if ($u['peran'] !== 'admin' && $o['user_id'] !== $u['user_id']) fail('Akses ditolak');
}

$action = p('action');

try {
    switch ($action) {
        case 'ping':
            out('Terhubung ke server dan database PetShop');

        // ------------------------------------------------------------ akun
        case 'register':
            $nama = p('nama'); $email = strtolower(p('email')); $tel = p('telepon'); $pw = raw('password');
            if ($nama === '' || $email === '' || $pw === '') fail('Data belum lengkap');
            if (!filter_var($email, FILTER_VALIDATE_EMAIL)) fail('Format email tidak valid');
            if (strlen($pw) < 6) fail('Kata sandi minimal 6 karakter');
            if (val('SELECT 1 FROM users WHERE email=?', [$email])) fail('Email sudah terdaftar');
            q('INSERT INTO users(user_id,nama,email,telepon,password,peran) VALUES(?,?,?,?,?,?)',
              [uuid(), $nama, $email, $tel, password_hash($pw, PASSWORD_BCRYPT), 'pelanggan']);
            out();

        case 'login':
            $u = one('SELECT user_id,nama,peran,password FROM users WHERE email=?', [strtolower(p('email'))]);
            if (!$u || !pw_ok(raw('password'), $u['password'])) fail('Email atau kata sandi salah');
            out(['user_id' => $u['user_id'], 'nama' => $u['nama'], 'peran' => $u['peran']]);

        case 'user':
            $u = me();
            out(['nama' => $u['nama'], 'email' => $u['email'], 'telepon' => (string)$u['telepon']]);

        case 'user_stats':
            $u = me();
            out(['jumlahPesanan' => (int)val('SELECT COUNT(*) FROM orders WHERE user_id=?', [$u['user_id']]),
                 'totalBelanja' => (float)val('SELECT COALESCE(SUM(total),0) FROM orders WHERE user_id=? AND status IN ' . VALID, [$u['user_id']])]);

        // ------------------------------------------------------------ katalog
        case 'categories':
            $rows = all('SELECT category_id id,nama_kategori nama FROM categories ORDER BY category_id');
            out(array_map(function ($r) { return ['id' => (int)$r['id'], 'nama' => $r['nama']]; }, $rows));

        case 'products':
            $w = ' WHERE 1=1'; $a = [];
            if (p('q') !== '') { $w .= ' AND p.nama_produk LIKE ?'; $a[] = '%' . p('q') . '%'; }
            if ((int)p('cat') > 0) { $w .= ' AND p.category_id=?'; $a[] = (int)p('cat'); }
            out(array_map('prod', all(PSQL . $w . ' ORDER BY p.nama_produk', $a)));

        case 'top_products':
            $n = max(1, min(20, (int)p('n', '4')));
            $sql = PSQL . " ORDER BY (SELECT COALESCE(SUM(i.jumlah),0) FROM order_items i JOIN orders o ON o.order_id=i.order_id
                    WHERE i.product_id=p.product_id AND o.status IN " . VALID . ") DESC, p.product_id LIMIT " . $n;
            out(array_map('prod', all($sql)));

        case 'product':
            $r = one(PSQL . ' WHERE p.product_id=?', [(int)p('id')]);
            out($r ? prod($r) : null);

        case 'save_product':
            admin();
            $id = (int)p('id'); $cat = (int)p('categoryId'); $nama = p('nama');
            $harga = (float)p('harga'); $stok = (int)p('stok');
            if ($nama === '' || $harga <= 0 || $stok < 0) fail('Nama, harga, dan stok tidak valid');
            if (!val('SELECT 1 FROM categories WHERE category_id=?', [$cat])) fail('Kategori tidak valid');
            if ($id > 0) {
                q('UPDATE products SET category_id=?,nama_produk=?,deskripsi=?,harga=?,stok=?,foto=? WHERE product_id=?',
                  [$cat, $nama, p('deskripsi'), $harga, $stok, p('foto'), $id]);
            } else {
                q('INSERT INTO products(category_id,nama_produk,deskripsi,harga,stok,foto) VALUES(?,?,?,?,?,?)',
                  [$cat, $nama, p('deskripsi'), $harga, $stok, p('foto')]);
            }
            out();

        case 'delete_product':
            admin();
            $id = (int)p('id');
            if (val('SELECT 1 FROM order_items WHERE product_id=?', [$id])) fail('Produk sudah dipakai pada pesanan');
            q('DELETE FROM cart_items WHERE product_id=?', [$id]);
            q('DELETE FROM reviews WHERE product_id=?', [$id]);
            q('DELETE FROM products WHERE product_id=?', [$id]);
            out();

        // ------------------------------------------------------------ keranjang
        case 'cart_lines':
            $u = me();
            $rows = all('SELECT ci.cart_id cartId,ci.product_id productId,p.nama_produk nama,k.nama_kategori kategori,p.harga,ci.jumlah,p.stok
                         FROM cart_items ci JOIN products p ON p.product_id=ci.product_id JOIN categories k ON k.category_id=p.category_id
                         WHERE ci.user_id=? ORDER BY ci.cart_id', [$u['user_id']]);
            out(array_map(function ($r) {
                return ['cartId' => (int)$r['cartId'], 'productId' => (int)$r['productId'], 'nama' => $r['nama'], 'kategori' => $r['kategori'],
                        'harga' => (float)$r['harga'], 'jumlah' => (int)$r['jumlah'], 'stok' => (int)$r['stok']];
            }, $rows));

        case 'add_to_cart':
            $u = me();
            $pid = (int)p('productId'); $qty = max(1, (int)p('qty', '1'));
            $pr = one('SELECT stok FROM products WHERE product_id=?', [$pid]);
            if (!$pr) fail('Produk tidak ditemukan');
            if ((int)$pr['stok'] <= 0) fail('Stok habis');
            $row = one('SELECT cart_id,jumlah FROM cart_items WHERE user_id=? AND product_id=?', [$u['user_id'], $pid]);
            if ($row) q('UPDATE cart_items SET jumlah=? WHERE cart_id=?', [min((int)$row['jumlah'] + $qty, (int)$pr['stok']), $row['cart_id']]);
            else q('INSERT INTO cart_items(user_id,product_id,jumlah) VALUES(?,?,?)', [$u['user_id'], $pid, min($qty, (int)$pr['stok'])]);
            out();

        case 'set_qty':
            $u = me();
            $row = one('SELECT ci.cart_id,p.stok FROM cart_items ci JOIN products p ON p.product_id=ci.product_id WHERE ci.cart_id=? AND ci.user_id=?',
                       [(int)p('cartId'), $u['user_id']]);
            if (!$row) fail('Item keranjang tidak ditemukan');
            $qty = (int)p('qty');
            if ($qty <= 0) q('DELETE FROM cart_items WHERE cart_id=?', [$row['cart_id']]);
            else q('UPDATE cart_items SET jumlah=? WHERE cart_id=?', [min($qty, (int)$row['stok']), $row['cart_id']]);
            out();

        // ------------------------------------------------------------ pesanan
        case 'checkout':
            $u = me();
            $nama = p('nama'); $tel = p('telepon'); $alamat = p('alamat'); $kota = p('kota');
            $eks = p('ekspedisi'); $met = p('metode'); $ongkir = max(0, (float)p('ongkir'));
            if ($nama === '' || $tel === '' || $alamat === '' || $kota === '' || $eks === '' || $met === '') fail('Data checkout belum lengkap');
            $pdo->beginTransaction();
            $lines = all('SELECT ci.product_id,ci.jumlah,p.harga,p.stok FROM cart_items ci JOIN products p ON p.product_id=ci.product_id
                          WHERE ci.user_id=? FOR UPDATE', [$u['user_id']]);
            if (!$lines) { $pdo->rollBack(); fail('Keranjang kosong'); }
            $sub = 0;
            foreach ($lines as $l) {
                if ((int)$l['jumlah'] > (int)$l['stok']) { $pdo->rollBack(); fail('Stok tidak mencukupi'); }
                $sub += (float)$l['harga'] * (int)$l['jumlah'];
            }
            q('INSERT INTO addresses(user_id,nama_penerima,telepon,alamat_lengkap,kota) VALUES(?,?,?,?,?)', [$u['user_id'], $nama, $tel, $alamat, $kota]);
            $aid = $pdo->lastInsertId();
            q("INSERT INTO orders(user_id,address_id,tanggal_pesan,ekspedisi,ongkir,total,status,no_resi) VALUES(?,?,NOW(),?,?,?,'Menunggu bayar','')",
              [$u['user_id'], $aid, $eks, $ongkir, $sub + $ongkir]);
            $oid = (int)$pdo->lastInsertId();
            foreach ($lines as $l) {
                q('INSERT INTO order_items(order_id,product_id,jumlah,harga_satuan) VALUES(?,?,?,?)', [$oid, $l['product_id'], $l['jumlah'], $l['harga']]);
            }
            q("INSERT INTO payments(order_id,metode,bukti_bayar,status_verifikasi,tanggal_bayar) VALUES(?,?,'','Belum bayar',NULL)", [$oid, $met]);
            q('DELETE FROM cart_items WHERE user_id=?', [$u['user_id']]);
            $pdo->commit();
            out(['orderId' => $oid]);

        case 'orders':
            $u = me();
            $w = ' WHERE 1=1'; $a = [];
            if ($u['peran'] !== 'admin') { $w .= ' AND o.user_id=?'; $a[] = $u['user_id']; }
            elseif (p('filterUser') !== '') { $w .= ' AND o.user_id=?'; $a[] = p('filterUser'); }
            if (p('status') !== '') { $w .= ' AND o.status=?'; $a[] = p('status'); }
            out(array_map('ord_', all(OSQL . $w . ' ORDER BY o.order_id DESC', $a)));

        case 'order':
            $u = me();
            can_see_order($u, (int)p('id'));
            $r = one(OSQL . ' WHERE o.order_id=?', [(int)p('id')]);
            out($r ? ord_($r) : null);

        case 'order_items':
            $u = me();
            can_see_order($u, (int)p('id'));
            $rows = all('SELECT i.product_id productId,p.nama_produk nama,i.jumlah,i.harga_satuan harga FROM order_items i
                         JOIN products p ON p.product_id=i.product_id WHERE i.order_id=? ORDER BY i.order_item_id', [(int)p('id')]);
            out(array_map(function ($r) {
                return ['productId' => (int)$r['productId'], 'nama' => $r['nama'], 'jumlah' => (int)$r['jumlah'], 'harga' => (float)$r['harga']];
            }, $rows));

        case 'submit_proof':
            $u = me();
            $oid = (int)p('orderId'); $bukti = p('bukti');
            $o = one('SELECT user_id,status FROM orders WHERE order_id=?', [$oid]);
            if (!$o || $o['user_id'] !== $u['user_id']) fail('Akses ditolak');
            if ($o['status'] !== 'Menunggu bayar') fail('Pesanan ini tidak menunggu pembayaran');
            if ($bukti === '') fail('Bukti pembayaran kosong');
            q("UPDATE payments SET bukti_bayar=?,status_verifikasi='Menunggu verifikasi',tanggal_bayar=NOW() WHERE order_id=?", [$bukti, $oid]);
            out();

        case 'verify_payment':
            admin();
            $oid = (int)p('orderId');
            $o = one('SELECT status FROM orders WHERE order_id=?', [$oid]);
            if (!$o || $o['status'] !== 'Menunggu bayar') fail('Pesanan tidak menunggu pembayaran');
            $bukti = val('SELECT bukti_bayar FROM payments WHERE order_id=?', [$oid]);
            if (!$bukti) out(['code' => -2]);
            $pdo->beginTransaction();
            $rows = all('SELECT i.product_id,i.jumlah,p.stok FROM order_items i JOIN products p ON p.product_id=i.product_id WHERE i.order_id=? FOR UPDATE', [$oid]);
            foreach ($rows as $r) {
                if ((int)$r['jumlah'] > (int)$r['stok']) { $pdo->rollBack(); out(['code' => -1]); }
            }
            foreach ($rows as $r) q('UPDATE products SET stok=stok-? WHERE product_id=?', [$r['jumlah'], $r['product_id']]);
            q("UPDATE payments SET status_verifikasi='Terverifikasi' WHERE order_id=?", [$oid]);
            q("UPDATE orders SET status='Dikemas' WHERE order_id=?", [$oid]);
            $pdo->commit();
            out(['code' => 0]);

        case 'set_resi':
            admin();
            $oid = (int)p('orderId');
            $o = one('SELECT status FROM orders WHERE order_id=?', [$oid]);
            if (!$o || $o['status'] !== 'Dikemas') fail('Pesanan belum berstatus Dikemas');
            if (p('resi') === '') fail('Nomor resi kosong');
            q("UPDATE orders SET status='Dikirim',no_resi=? WHERE order_id=?", [p('resi'), $oid]);
            out();

        case 'set_status':
            $u = me();
            $oid = (int)p('orderId'); $st = p('status');
            $o = one('SELECT user_id,status FROM orders WHERE order_id=?', [$oid]);
            if (!$o) fail('Pesanan tidak ditemukan');
            if ($u['peran'] !== 'admin' && $o['user_id'] !== $u['user_id']) fail('Akses ditolak');
            if ($st === 'Dibatalkan' && $o['status'] === 'Menunggu bayar') q("UPDATE orders SET status='Dibatalkan' WHERE order_id=?", [$oid]);
            elseif ($st === 'Selesai' && $o['status'] === 'Dikirim') q("UPDATE orders SET status='Selesai' WHERE order_id=?", [$oid]);
            else fail('Perubahan status tidak diizinkan');
            out();

        // ------------------------------------------------------------ ulasan
        case 'add_review':
            $u = me();
            $pid = (int)p('productId'); $rating = (int)p('rating');
            if ($rating < 1 || $rating > 5) fail('Rating harus 1 sampai 5');
            $ok = val("SELECT 1 FROM orders o JOIN order_items i ON i.order_id=o.order_id WHERE o.user_id=? AND i.product_id=? AND o.status='Selesai' LIMIT 1", [$u['user_id'], $pid]);
            if (!$ok) fail('Ulasan hanya bisa diberikan setelah pesanan selesai');
            q('INSERT INTO reviews(user_id,product_id,rating,komentar,tanggal) VALUES(?,?,?,?,CURDATE())', [$u['user_id'], $pid, $rating, p('komentar')]);
            out();

        case 'reviews':
            $rows = all("SELECT u.nama user,r.rating,IFNULL(r.komentar,'') komentar,DATE_FORMAT(r.tanggal,'%Y-%m-%d') tanggal
                         FROM reviews r JOIN users u ON u.user_id=r.user_id WHERE r.product_id=? ORDER BY r.review_id DESC", [(int)p('productId')]);
            out(array_map(function ($r) {
                return ['user' => $r['user'], 'rating' => (int)$r['rating'], 'komentar' => $r['komentar'], 'tanggal' => $r['tanggal']];
            }, $rows));

        // ------------------------------------------------------------ statistik admin
        case 'stats':
            admin();
            $today = date('Y-m-d');
            $nm = ['Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];
            $bulanan = [];
            for ($i = 4; $i >= 0; $i--) {
                $t = strtotime("first day of -$i months");
                $bulanan[] = ['label' => $nm[(int)date('n', $t) - 1],
                              'total' => (float)val("SELECT COALESCE(SUM(total),0) FROM orders WHERE status IN " . VALID . " AND DATE_FORMAT(tanggal_pesan,'%Y-%m')=?", [date('Y-m', $t)])];
            }
            $counts = [];
            foreach (all('SELECT status,COUNT(*) n FROM orders GROUP BY status') as $r) $counts[$r['status']] = (int)$r['n'];
            $terlaris = all("SELECT pr.nama_produk nama,SUM(i.jumlah) qty FROM order_items i JOIN orders o ON o.order_id=i.order_id
                             JOIN products pr ON pr.product_id=i.product_id WHERE o.status IN " . VALID . " GROUP BY pr.product_id,pr.nama_produk ORDER BY qty DESC LIMIT 5");
            out([
                'penjualanHariIni' => (float)val("SELECT COALESCE(SUM(total),0) FROM orders WHERE status IN " . VALID . " AND DATE(tanggal_pesan)=?", [$today]),
                'pesananHariIni' => (int)val('SELECT COUNT(*) FROM orders WHERE DATE(tanggal_pesan)=?', [$today]),
                'menungguVerifikasi' => (int)val("SELECT COUNT(*) FROM payments pm JOIN orders o ON o.order_id=pm.order_id WHERE o.status='Menunggu bayar' AND pm.status_verifikasi='Menunggu verifikasi'"),
                'stokMenipis' => (int)val('SELECT COUNT(*) FROM products WHERE stok<=5'),
                'totalProduk' => (int)val('SELECT COUNT(*) FROM products'),
                'totalPenjualan' => (float)val("SELECT COALESCE(SUM(total),0) FROM orders WHERE status IN " . VALID),
                'pesananValid' => (int)val("SELECT COUNT(*) FROM orders WHERE status IN " . VALID),
                'statusCounts' => (object)$counts,
                'bulanan' => $bulanan,
                'terlaris' => array_map(function ($r) { return ['nama' => $r['nama'], 'qty' => (int)$r['qty']]; }, $terlaris),
            ]);

        default:
            fail('Aksi tidak dikenal: ' . $action);
    }
} catch (Throwable $e) {
    fail('Kesalahan server: ' . $e->getMessage());
}
