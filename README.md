# GadgetLend — Concert Cam (Sistem Rental HP Konser)

Aplikasi desktop berbasis **Java Swing** dan **MySQL (JDBC)** untuk mengelola penyewaan smartphone khusus konser (*Ultra Zoom* & *Pro Video*), manajemen unit, transaksi kasir, pengembalian & kalkulasi denda otomatis, serta dashboard laporan.

---

## Pembagian Tugas Tim

| Anggota | Peran | Tanggung Jawab Utama |
| :--- | :--- | :--- |
| **Echa** | Database & Model OOP | Skema MySQL (`gadgetlend_db.sql`), koneksi JDBC (`DatabaseHelper`), hierarki model OOP (`UnitHandphone`, `HpUltraZoom`, `HpProVideo`), entitas (`Penyewa`, `TransaksiSewa`), serta interface & implementasi pembayaran (`Pembayaran`, `Tunai`, `NonTunai`). |
| **Acer** | Backend DAO & Multithreading | Operasi CRUD & query (`HandphoneDAO`), transaksi atomik `setAutoCommit(false)` sewa & pengembalian (`TransaksiDAO`), serta pemrosesan asynchronous (`MuatDataThread`, `ProsesTransaksiTask`). |
| **Wahyu** | GUI Utama & Modul Admin | Tema & styling (`Theme`), frame utama dengan `CardLayout` (`Main`), ringkasan statistik & filter laporan (`HalamanDashboard`), serta manajemen unit HP (`HalamanUnitHP`). |
| **Habib** | GUI Transaksi Kasir & Dokumentasi | Form penyewaan unit (`HalamanRental`), pemrosesan pengembalian & denda (`HalamanPengembalian`), pop-up pembayaran & nota (`DialogCheckout`), serta dokumentasi (`README.md` & screenshot). |

---

## Struktur Proyek & Penjelasan Kelas

```text
GadgetLend-main/
├── gadgetlend_db.sql              # Skema database MySQL & dummy data awal
├── lib/
│   └── mysql-connector-j-26.10.0.jar
├── README.md
└── src/
    ├── DatabaseHelper.java        # Koneksi JDBC ke jdbc:mysql://localhost:3306/gadgetlend_db
    ├── UnitHandphone.java         # Abstract superclass (imei, merk, tipeHp, storage, tarifPerHari, status)
    ├── HpUltraZoom.java           # Subclass ULTRA_ZOOM (diskon 10% sewa >= 3 hari, denda tarif + Rp 50.000/hari)
    ├── HpProVideo.java            # Subclass PRO_VIDEO (asuransi lensa Rp 15.000/hari, denda tarif + Rp 75.000/hari)
    ├── Penyewa.java               # Model data penyewa (idPenyewa, namaPenyewa, noHp, jenisJaminan)
    ├── TransaksiSewa.java         # Model transaksi sewa & method hitungHariTelat(LocalDate)
    ├── Pembayaran.java            # Interface pembayaran (prosesBayar, getNamaMetode)
    ├── Tunai.java                 # Implementasi pembayaran tunai & hitung kembalian
    ├── NonTunai.java              # Implementasi pembayaran pas QRIS / Transfer
    ├── HandphoneDAO.java          # DAO CRUD tabel unit_hp
    ├── TransaksiDAO.java          # DAO transaksi sewa, pengembalian, laporan tanggal, & statistik dashboard
    ├── MuatDataThread.java        # Subclass Thread untuk memuat data DB ke JTable secara asynchronous
    ├── ProsesTransaksiTask.java   # Implementasi Runnable untuk eksekusi transaksi SEWA / KEMBALI di background
    ├── Theme.java                 # Konstanta palet warna, font, dan helper styling tombol
    ├── Main.java                  # JFrame utama dengan sidebar navigasi & CardLayout
    ├── HalamanDashboard.java      # Dashboard statistik, filter laporan tanggal, & daftar HP terlaris
    ├── HalamanUnitHP.java         # CRUD unit HP konser & pengaturan status (Tersedia, Disewa, Servis)
    ├── HalamanRental.java         # Pemilihan unit tersedia (filter kategori), input penyewa, durasi, aksesoris, estimasi biaya
    ├── HalamanPengembalian.java   # Daftar sewa aktif, kalkulasi denda keterlambatan otomatis, & proses pengembalian
    ├── DialogCheckout.java        # JDialog pemilihan metode bayar (Tunai / Non-Tunai), hitung kembalian, & cetak/salin nota
    └── assets/                    # Aset gambar unit HP (s24_ultra.png, vivo_x200.png, iphone_16_promax.png, iphone_14_pro.png)
```

---

## Prasyarat & Cara Menjalankan Aplikasi

### 1. Prasyarat
- **Java Development Kit (JDK)** versi 11 atau lebih baru.
- **MySQL / MariaDB** (misalnya melalui XAMPP / Laragon / MySQL Server).
- Driver JDBC **MySQL Connector/J** (sudah tersedia di `lib/mysql-connector-j-26.10.0.jar`).

### 2. Setup Database
1. Jalankan service **MySQL / MariaDB** pada port `3306`.
2. Buat database bernama `gadgetlend_db` di phpMyAdmin atau MySQL CLI.
3. Import file `gadgetlend_db.sql` ke dalam database `gadgetlend_db`.
4. Pastikan konfigurasi koneksi di `src/DatabaseHelper.java` sesuai dengan kredensial MySQL lokal Anda (default: `url = jdbc:mysql://localhost:3306/gadgetlend_db`, `username = root`, `password = ""`).

### 3. Compile & Jalankan (Terminal / PowerShell)
Dari direktori root `GadgetLend-main`:

```powershell
# Buat folder output kompilasi
mkdir out -Force

# Compile seluruh source Java
javac -encoding UTF-8 -cp "lib/mysql-connector-j-26.10.0.jar" -d out src/*.java

# Jalankan aplikasi
java -cp "out;lib/mysql-connector-j-26.10.0.jar" Main
```

*(Untuk Linux/macOS, ganti pemisah classpath `;` menjadi `:` pada perintah `java`.)*

---

## Fitur Utama & Screenshot

1. **Dashboard & Laporan Transaksi (`HalamanDashboard`)**
   - Menampilkan ringkasan total transaksi, total pendapatan (sewa + denda), status unit HP, daftar HP terlaris, dan filter laporan berdasarkan rentang tanggal.
   ![Dashboard](docs/screenshots/dashboard.png)

2. **Manajemen Unit HP (`HalamanUnitHP`)**
   - Menambah, mengubah, dan menghapus unit HP konser (*Ultra Zoom* / *Pro Video*) beserta status ketersediaannya (`Tersedia`, `Disewa`, `Servis`).
   ![Manajemen Unit HP](docs/screenshots/Katalog.png)

3. **Transaksi Sewa Kasir (`HalamanRental` & `DialogCheckout`)**
   - Memilih unit HP yang tersedia dengan filter kategori (`SEMUA`, `ULTRA_ZOOM`, `PRO_VIDEO`), mengisi data penyewa & jaminan (`KTP`, `KTM`, `Deposit Uang`), memilih durasi hari & paket aksesoris, serta melihat estimasi biaya otomatis (termasuk diskon 10% *Ultra Zoom* >= 3 hari atau asuransi lensa *Pro Video*).
   - Melanjutkan ke `DialogCheckout` untuk memilih metode pembayaran (**Tunai** dengan hitung kembalian otomatis atau **Non-Tunai** QRIS/Transfer) dan menampilkan struk/nota transaksi.
   ![Transaksi Sewa](docs/screenshots/Transaksi.png)

   ![Checkout & Nota](docs/screenshots/checkout_nota.png)

4. **Pengembalian Unit & Denda (`HalamanPengembalian`)**
   - Menampilkan daftar transaksi sewa berstatus `AKTIF`, menghitung keterlambatan dan denda secara otomatis berdasarkan kategori unit, lalu memproses pengembalian secara atomik ke database.
   ![Pengembalian Unit](docs/screenshots/pengembalian.png)
