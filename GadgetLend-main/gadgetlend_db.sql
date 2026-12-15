-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 11, 2026 at 04:19 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.1.25

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `gadgetlend_db`
--
CREATE DATABASE IF NOT EXISTS `gadgetlend_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `gadgetlend_db`;

-- --------------------------------------------------------

--
-- Table structure for table `penyewa`
--

CREATE TABLE `penyewa` (
  `id_penyewa` int(11) NOT NULL,
  `nama_penyewa` varchar(100) NOT NULL,
  `no_hp` varchar(20) NOT NULL,
  `jenis_jaminan` enum('KTP','KTM','Deposit Uang') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `penyewa`
--

INSERT INTO `penyewa` (`id_penyewa`, `nama_penyewa`, `no_hp`, `jenis_jaminan`) VALUES
(1, 'Astrella Cha', '081234567890', 'KTP'),
(2, 'Nadia Putri', '085712349876', 'KTM');

-- --------------------------------------------------------

--
-- Table structure for table `transaksi_sewa`
--

CREATE TABLE `transaksi_sewa` (
  `id_sewa` int(11) NOT NULL,
  `imei` varchar(20) NOT NULL,
  `id_penyewa` int(11) NOT NULL,
  `tgl_sewa` date NOT NULL,
  `tgl_jatuh_tempo` date NOT NULL,
  `paket_aksesoris` varchar(60) DEFAULT 'Unit Saja',
  `total_biaya` double NOT NULL,
  `denda` double DEFAULT 0,
  `metode_bayar` enum('TUNAI','NON_TUNAI') NOT NULL,
  `status_sewa` enum('AKTIF','SELESAI') DEFAULT 'AKTIF'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `transaksi_sewa`
--

INSERT INTO `transaksi_sewa` (`id_sewa`, `imei`, `id_penyewa`, `tgl_sewa`, `tgl_jatuh_tempo`, `paket_aksesoris`, `total_biaya`, `denda`, `metode_bayar`, `status_sewa`) VALUES
(1, '354891000100001', 1, '2026-12-01', '2026-12-03', '+ Powerbank MagSafe', 750000, 0, 'NON_TUNAI', 'SELESAI'),
(2, '354891000100003', 2, '2026-12-06', '2026-12-08', '+ Tripod Konser', 690000, 0, 'TUNAI', 'AKTIF');

-- --------------------------------------------------------

--
-- Table structure for table `unit_hp`
--

CREATE TABLE `unit_hp` (
  `imei` varchar(20) NOT NULL,
  `merk` varchar(30) NOT NULL,
  `tipe_hp` varchar(60) NOT NULL,
  `storage` varchar(20) NOT NULL,
  `kategori` enum('ULTRA_ZOOM','PRO_VIDEO') NOT NULL,
  `fitur_unggulan` varchar(60) NOT NULL,
  `tarif_per_hari` double NOT NULL,
  `gambar` varchar(100) DEFAULT 'default_hp.png',
  `status` enum('TERSEDIA','DISEWA','SERVIS') DEFAULT 'TERSEDIA'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `unit_hp`
--

INSERT INTO `unit_hp` (`imei`, `merk`, `tipe_hp`, `storage`, `kategori`, `fitur_unggulan`, `tarif_per_hari`, `gambar`, `status`) VALUES
('354891000100001', 'Samsung', 'Galaxy S24 Ultra', '512GB', 'ULTRA_ZOOM', '100x Space Zoom Telephoto', 350000, 's24_ultra.png', 'TERSEDIA'),
('354891000100003', 'Vivo', 'X200 Pro', '512GB', 'ULTRA_ZOOM', '200MP ZEISS APO Telephoto', 320000, 'vivo_x200.png', 'DISEWA'),
('354891000200001', 'Apple', 'iPhone 16 Pro Max', '256GB', 'PRO_VIDEO', '4K 120fps Dolby Vision ProRes', 400000, 'iphone_16_promax.png', 'TERSEDIA'),
('354891000200003', 'Apple', 'iPhone 14 Pro', '128GB', 'PRO_VIDEO', '4K Action Mode Stabilization', 250000, 'iphone_14_pro.png', 'SERVIS');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `penyewa`
--
ALTER TABLE `penyewa`
  ADD PRIMARY KEY (`id_penyewa`);

--
-- Indexes for table `transaksi_sewa`
--
ALTER TABLE `transaksi_sewa`
  ADD PRIMARY KEY (`id_sewa`),
  ADD KEY `imei` (`imei`),
  ADD KEY `id_penyewa` (`id_penyewa`);

--
-- Indexes for table `unit_hp`
--
ALTER TABLE `unit_hp`
  ADD PRIMARY KEY (`imei`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `penyewa`
--
ALTER TABLE `penyewa`
  MODIFY `id_penyewa` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `transaksi_sewa`
--
ALTER TABLE `transaksi_sewa`
  MODIFY `id_sewa` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `transaksi_sewa`
--
ALTER TABLE `transaksi_sewa`
  ADD CONSTRAINT `transaksi_sewa_ibfk_1` FOREIGN KEY (`imei`) REFERENCES `unit_hp` (`imei`) ON UPDATE CASCADE,
  ADD CONSTRAINT `transaksi_sewa_ibfk_2` FOREIGN KEY (`id_penyewa`) REFERENCES `penyewa` (`id_penyewa`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
