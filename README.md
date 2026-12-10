# GadgetLend
Aplikasi Manajemen Rental Smartphone

## Struktur Folder

GadgetLend/
├── .vscode/
│   └── settings.json                   (Referensi otomatis ke lib/*.jar)
├── lib/
│   └── mysql-connector-j-26.10.0.jar
├── src/
│   ├── assets/
│   │   ├── icon_hp_zoom.png
│   │   ├── icon_hp_video.png
│   │   ├── check.png
│   │   └── logo_gadgetlend.png
│   ├── gadgetlend_db.sql
│   ├── Main.java                       (JFrame + CardLayout utama)
│   ├── Theme.java                      (Palet warna & Font statis)
│   ├── UnitHandphone.java              (Abstract class superclass)
│   ├── HpUltraZoom.java                (Subclass 1 - Polymorphism)
│   ├── HpProVideo.java                 (Subclass 2 - Polymorphism)
│   ├── Penyewa.java                    (Model data penyewa)
│   ├── TransaksiSewa.java              (Model transaksi & hitung denda)
│   ├── Pembayaran.java                 (Interface metode bayar)
│   ├── Tunai.java                      (Implementasi bayar tunai)
│   ├── NonTunai.java                   (Implementasi bayar QRIS/Transfer)
│   ├── DatabaseHelper.java             (Koneksi JDBC MySQL)
│   ├── HandphoneDAO.java               (CRUD Unit HP ke MySQL)
│   ├── TransaksiDAO.java               (CRUD & JDBC Transaction Sewa/Kembali)
│   ├── HalamanDashboard.java           (JPanel Dashboard & Laporan)
│   ├── HalamanUnitHP.java              (JPanel CRUD Unit HP)
│   ├── HalamanRental.java              (JPanel Form Sewa)
│   ├── HalamanPengembalian.java        (JPanel Sewa Aktif & Denda)
│   ├── DialogCheckout.java             (JDialog Pembayaran & Struk Nota)
│   ├── MuatDataThread.java             (Thread load tabel dari DB)
│   └── ProsesTransaksiTask.java        (Runnable/Thread simpan sewa & kembali)
└── README.md

gini buat strukturnya oke tak?