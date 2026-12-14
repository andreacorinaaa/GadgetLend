import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HandphoneDAO {

    // Samakan dengan isi cmbStatus di HalamanUnitHP
    public static final String STATUS_TERSEDIA = "TERSEDIA";
    public static final String STATUS_DISEWA = "DISEWA";

    private static final String SELECT_UNIT =
            "SELECT imei, merk, tipe_hp, storage, tarif_per_hari, gambar, status, kategori, fitur_unggulan "
            + "FROM unit_hp";

    /** Semua unit HP (untuk tabel di HalamanUnitHP). */
    public List<UnitHandphone> getAllUnit() throws SQLException {
        List<UnitHandphone> hasil = new ArrayList<>();
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_UNIT + " ORDER BY merk, tipe_hp");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapUnit(rs));
            }
        }
        return hasil;
    }

    public List<UnitHandphone> getUnitTersedia(String kategori) throws SQLException {
        boolean pakaiFilter = kategori != null && !kategori.trim().isEmpty()
                && !kategori.trim().equalsIgnoreCase("SEMUA");

        String sql = SELECT_UNIT + " WHERE status = ?"
                + (pakaiFilter ? " AND kategori = ?" : "")
                + " ORDER BY merk, tipe_hp";

        List<UnitHandphone> hasil = new ArrayList<>();
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, STATUS_TERSEDIA);
            if (pakaiFilter) {
                ps.setString(2, kategori.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapUnit(rs));
                }
            }
        }
        return hasil;
    }

    /** Menambah unit baru. Kategori & fitur diambil dari subclass (polimorfisme). */
    public boolean tambahUnit(UnitHandphone hp) throws SQLException {
        String sql = "INSERT INTO unit_hp "
                + "(imei, merk, tipe_hp, storage, tarif_per_hari, gambar, status, kategori, fitur_unggulan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, hp.getImei());
            ps.setString(2, hp.getMerk());
            ps.setString(3, hp.getTipeHp());
            ps.setString(4, hp.getStorage());
            ps.setDouble(5, hp.getTarifPerHari());
            ps.setString(6, hp.getGambar());
            ps.setString(7, hp.getStatus() == null ? STATUS_TERSEDIA : hp.getStatus());
            ps.setString(8, hp.getKategori());
            ps.setString(9, hp.getFiturUnggulan());
            return ps.executeUpdate() > 0;
        }
    }

    /** Mengubah data unit berdasarkan IMEI (IMEI sebagai kunci, jadi tidak ikut diubah). */
    public boolean updateUnit(UnitHandphone hp) throws SQLException {
        String sql = "UPDATE unit_hp SET merk = ?, tipe_hp = ?, storage = ?, tarif_per_hari = ?, "
                + "gambar = ?, status = ?, kategori = ?, fitur_unggulan = ? WHERE imei = ?";
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, hp.getMerk());
            ps.setString(2, hp.getTipeHp());
            ps.setString(3, hp.getStorage());
            ps.setDouble(4, hp.getTarifPerHari());
            ps.setString(5, hp.getGambar());
            ps.setString(6, hp.getStatus());
            ps.setString(7, hp.getKategori());
            ps.setString(8, hp.getFiturUnggulan());
            ps.setString(9, hp.getImei());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapusUnit(String imei) throws SQLException {
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM unit_hp WHERE imei = ?")) {
            ps.setString(1, imei);
            return ps.executeUpdate() > 0;
        }
    }

    static UnitHandphone mapUnit(ResultSet rs) throws SQLException {
        String kategori = rs.getString("kategori");
        String imei = rs.getString("imei");
        String merk = rs.getString("merk");
        String tipe = rs.getString("tipe_hp");
        String storage = rs.getString("storage");
        double tarif = rs.getDouble("tarif_per_hari");
        String gambar = rs.getString("gambar");
        String status = rs.getString("status");
        String fitur = rs.getString("fitur_unggulan");

        if ("ULTRA_ZOOM".equals(kategori)) {
            return new HpUltraZoom(imei, merk, tipe, storage, tarif, gambar, status, fitur);
        } else if ("PRO_VIDEO".equals(kategori)) {
            return new HpProVideo(imei, merk, tipe, storage, tarif, gambar, status, fitur);
        }
        throw new SQLException("Kategori unit tidak dikenal: " + kategori + " (IMEI " + imei + ")");
    }
}