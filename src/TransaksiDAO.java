import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TransaksiDAO {

    public static final String STATUS_AKTIF = "AKTIF";
    public static final String STATUS_SELESAI = "SELESAI";

    private static final String SELECT_TRANSAKSI =
            "SELECT t.id_sewa, t.tgl_sewa, t.tgl_jatuh_tempo, t.paket_aksesoris, t.total_biaya, "
            + "t.denda, t.metode_bayar, t.status_sewa, "
            + "u.imei, u.merk, u.tipe_hp, u.storage, u.tarif_per_hari, u.gambar, u.status, "
            + "u.kategori, u.fitur_unggulan, "
            + "p.id_penyewa, p.nama_penyewa, p.no_hp, p.jenis_jaminan "
            + "FROM transaksi_sewa t "
            + "JOIN unit_hp u ON u.imei = t.imei "
            + "JOIN penyewa p ON p.id_penyewa = t.id_penyewa ";

    // ================== SEWA ==================

    /**
     * Menyimpan penyewa (bila baru), transaksi sewa, dan mengubah status unit
     * menjadi DISEWA -- dalam satu transaksi database.
     * trx.getTotalBiaya() dipakai apa adanya (sudah dihitung via hitungBiayaSewa()).
     *
     * @throws SQLException bila unit tidak tersedia atau terjadi error database
     */
    public boolean simpanSewaBaru(TransaksiSewa trx) throws SQLException {
        try (Connection c = DatabaseHelper.getConnection()) {
            c.setAutoCommit(false);
            try {
                String imei = trx.getUnitHp().getImei();

                // 1. Kunci baris unit supaya tidak disewa dua kasir sekaligus
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT status FROM unit_hp WHERE imei = ? FOR UPDATE")) {
                    ps.setString(1, imei);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Unit dengan IMEI " + imei + " tidak ditemukan.");
                        }
                        if (!HandphoneDAO.STATUS_TERSEDIA.equals(rs.getString("status"))) {
                            throw new SQLException("Unit sedang disewa / tidak tersedia.");
                        }
                    }
                }

                // 2. Simpan penyewa baru (idPenyewa <= 0 berarti belum ada di database)
                Penyewa p = trx.getPenyewa();
                if (p.getIdPenyewa() <= 0) {
                    String sqlPenyewa = "INSERT INTO penyewa (nama_penyewa, no_hp, jenis_jaminan) VALUES (?, ?, ?)";
                    try (PreparedStatement ps = c.prepareStatement(sqlPenyewa, PreparedStatement.RETURN_GENERATED_KEYS)) {
                        ps.setString(1, p.getNamaPenyewa());
                        ps.setString(2, p.getNoHp());
                        ps.setString(3, p.getJenisJaminan());
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (!keys.next()) {
                                throw new SQLException("Gagal mendapatkan ID penyewa.");
                            }
                            p.setIdPenyewa(keys.getInt(1));
                        }
                    }
                }

                // 3. Simpan transaksi sewa
                String sqlSewa = "INSERT INTO transaksi_sewa "
                        + "(imei, id_penyewa, tgl_sewa, tgl_jatuh_tempo, paket_aksesoris, total_biaya, "
                        + "denda, metode_bayar, status_sewa) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sqlSewa, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, imei);
                    ps.setInt(2, p.getIdPenyewa());
                    ps.setDate(3, Date.valueOf(trx.getTglSewa()));
                    ps.setDate(4, Date.valueOf(trx.getTglJatuhTempo()));
                    ps.setString(5, trx.getPaketAksesoris() == null ? "Unit Saja" : trx.getPaketAksesoris());
                    ps.setDouble(6, trx.getTotalBiaya());
                    ps.setDouble(7, trx.getDenda());
                    ps.setString(8, trx.getMetodeBayar());
                    ps.setString(9, trx.getStatusSewa() == null ? STATUS_AKTIF : trx.getStatusSewa());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            trx.setIdSewa(keys.getInt(1));
                        }
                    }
                }

                // 4. Ubah status unit -> DISEWA
                ubahStatusUnit(c, imei, HandphoneDAO.STATUS_DISEWA);

                c.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    // ================== PENGEMBALIAN ==================

    /**
     * Menandai transaksi SELESAI (mengisi denda) dan mengubah status unit
     * menjadi TERSEDIA -- dalam satu transaksi database.
     */
    public boolean prosesPengembalian(int idSewa, String imei, double denda) throws SQLException {
        try (Connection c = DatabaseHelper.getConnection()) {
            c.setAutoCommit(false);
            try {
                String sql = "UPDATE transaksi_sewa SET denda = ?, status_sewa = ? "
                        + "WHERE id_sewa = ? AND imei = ? AND status_sewa = ?";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setDouble(1, denda);
                    ps.setString(2, STATUS_SELESAI);
                    ps.setInt(3, idSewa);
                    ps.setString(4, imei);
                    ps.setString(5, STATUS_AKTIF);
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Transaksi tidak ditemukan atau sudah dikembalikan.");
                    }
                }

                ubahStatusUnit(c, imei, HandphoneDAO.STATUS_TERSEDIA);

                c.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    // ================== QUERY DATA ==================

    /** Transaksi yang belum dikembalikan (untuk HalamanPengembalian). */
    public List<TransaksiSewa> getTransaksiAktif() throws SQLException {
        return ambilList(SELECT_TRANSAKSI + "WHERE t.status_sewa = ? ORDER BY t.tgl_jatuh_tempo",
                STATUS_AKTIF, null, null);
    }

    /**
     * Laporan berdasarkan rentang tgl_sewa (inklusif).
     * Format tanggal: "yyyy-MM-dd", contoh "2026-12-01".
     */
    public List<TransaksiSewa> getLaporanByTanggal(String awal, String akhir) throws SQLException {
        LocalDate dari;
        LocalDate sampai;
        try {
            dari = LocalDate.parse(awal.trim());
            sampai = LocalDate.parse(akhir.trim());
        } catch (DateTimeParseException | NullPointerException e) {
            throw new SQLException("Format tanggal harus yyyy-MM-dd (contoh: 2026-12-01).");
        }
        return ambilList(SELECT_TRANSAKSI
                + "WHERE t.tgl_sewa BETWEEN ? AND ? ORDER BY t.tgl_sewa, t.id_sewa", null, dari, sampai);
    }

    // ================== STATISTIK DASHBOARD ==================
    public Map<String, Object> getStatistikDashboard() throws SQLException {
        Map<String, Object> stat = new LinkedHashMap<>();
        stat.put("totalUnit", 0);
        stat.put("unitTersedia", 0);
        stat.put("unitDisewa", 0);
        stat.put("unitServis", 0);
        stat.put("transaksiAktif", 0);
        stat.put("totalPendapatan", 0.0);

        String sqlUnit = "SELECT COUNT(*) AS total, "
                + "COALESCE(SUM(status = ?), 0) AS tersedia, "
                + "COALESCE(SUM(status = ?), 0) AS disewa, "
                + "COALESCE(SUM(status = 'SERVIS'), 0) AS servis FROM unit_hp";
        String sqlTrx = "SELECT COALESCE(SUM(status_sewa = ?), 0) AS aktif, "
                + "COALESCE(SUM(CASE WHEN status_sewa = ? THEN total_biaya + denda ELSE 0 END), 0) AS pendapatan "
                + "FROM transaksi_sewa";

        try (Connection c = DatabaseHelper.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(sqlUnit)) {
                ps.setString(1, HandphoneDAO.STATUS_TERSEDIA);
                ps.setString(2, HandphoneDAO.STATUS_DISEWA);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        stat.put("totalUnit", rs.getInt("total"));
                        stat.put("unitTersedia", rs.getInt("tersedia"));
                        stat.put("unitDisewa", rs.getInt("disewa"));
                        stat.put("unitServis", rs.getInt("servis"));
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement(sqlTrx)) {
                ps.setString(1, STATUS_AKTIF);
                ps.setString(2, STATUS_SELESAI);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        stat.put("transaksiAktif", rs.getInt("aktif"));
                        stat.put("totalPendapatan", rs.getDouble("pendapatan"));
                    }
                }
            }
        }
        return stat;
    }

    // ---------------------------------------------------------------

    private void ubahStatusUnit(Connection c, String imei, String statusBaru) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE unit_hp SET status = ? WHERE imei = ?")) {
            ps.setString(1, statusBaru);
            ps.setString(2, imei);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Gagal memperbarui status unit.");
            }
        }
    }

    /** Parameter opsional: status (satu ?) atau dari+sampai (dua ?). */
    private List<TransaksiSewa> ambilList(String sql, String status, LocalDate dari, LocalDate sampai)
            throws SQLException {
        List<TransaksiSewa> hasil = new ArrayList<>();
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            if (status != null) {
                ps.setString(i++, status);
            }
            if (dari != null && sampai != null) {
                ps.setDate(i++, Date.valueOf(dari));
                ps.setDate(i++, Date.valueOf(sampai));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    UnitHandphone unit = HandphoneDAO.mapUnit(rs);
                    Penyewa penyewa = new Penyewa(
                            rs.getInt("id_penyewa"),
                            rs.getString("nama_penyewa"),
                            rs.getString("no_hp"),
                            rs.getString("jenis_jaminan"));
                    hasil.add(new TransaksiSewa(
                            rs.getInt("id_sewa"),
                            unit,
                            penyewa,
                            rs.getDate("tgl_sewa").toLocalDate(),
                            rs.getDate("tgl_jatuh_tempo").toLocalDate(),
                            rs.getString("paket_aksesoris"),
                            rs.getDouble("total_biaya"),
                            rs.getDouble("denda"),
                            rs.getString("metode_bayar"),
                            rs.getString("status_sewa")));
                }
            }
        }
        return hasil;
    }
}