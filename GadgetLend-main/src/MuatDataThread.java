import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class MuatDataThread extends Thread {

    private final String jenisData;
    private final JTable tabelTarget;
    private final String parameter1;
    private final String parameter2;
    private Runnable onSelesai; // opsional, dijalankan di EDT setelah tabel terisi

    public MuatDataThread(String jenisData, JTable tabelTarget) {
        this(jenisData, tabelTarget, null, null);
    }

    public MuatDataThread(String jenisData, JTable tabelTarget, String parameter1, String parameter2) {
        super("MuatDataThread-" + jenisData);
        this.jenisData = jenisData;
        this.tabelTarget = tabelTarget;
        this.parameter1 = parameter1;
        this.parameter2 = parameter2;
        setDaemon(true);
    }

    public MuatDataThread setOnSelesai(Runnable onSelesai) {
        this.onSelesai = onSelesai;
        return this;
    }

    @Override
    public void run() {
        try {
            final DefaultTableModel model = bangunModel(); // bagian berat: query database
            SwingUtilities.invokeLater(() -> {
                tabelTarget.setModel(model);
                if (onSelesai != null) {
                    onSelesai.run();
                }
            });
        } catch (SQLException | RuntimeException e) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    tabelTarget, "Gagal memuat data: " + e.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE));
        }
    }

    // ---------------------------------------------------------------

    private DefaultTableModel bangunModel() throws SQLException {
        switch (jenisData) {
            case "UNIT_SEMUA":
                return modelUnit(new HandphoneDAO().getAllUnit());
            case "UNIT_TERSEDIA":
                return modelUnit(new HandphoneDAO().getUnitTersedia(parameter1));
            case "TRANSAKSI_AKTIF":
                return modelTransaksi(new TransaksiDAO().getTransaksiAktif());
            case "LAPORAN":
                return modelTransaksi(new TransaksiDAO().getLaporanByTanggal(parameter1, parameter2));
            default:
                throw new IllegalArgumentException("Jenis data tidak dikenal: " + jenisData);
        }
    }

    private DefaultTableModel modelUnit(List<UnitHandphone> data) {
        DefaultTableModel m = modelTakBisaEdit(new String[]{
                "IMEI", "Merk", "Tipe", "Storage", "Kategori", "Fitur Unggulan", "Tarif/Hari", "Status"});
        for (UnitHandphone u : data) {
            m.addRow(new Object[]{u.getImei(), u.getMerk(), u.getTipeHp(), u.getStorage(),
                    u.getKategori(), u.getFiturUnggulan(), u.getTarifPerHari(), u.getStatus()});
        }
        return m;
    }

    private DefaultTableModel modelTransaksi(List<TransaksiSewa> data) {
        DefaultTableModel m = modelTakBisaEdit(new String[]{
                "ID Sewa", "IMEI", "Unit", "Penyewa", "No. HP", "Tgl Sewa", "Jatuh Tempo",
                "Aksesoris", "Total Biaya", "Denda", "Metode", "Status"});
        for (TransaksiSewa t : data) {
            UnitHandphone u = t.getUnitHp();
            m.addRow(new Object[]{t.getIdSewa(), u.getImei(), u.getMerk() + " " + u.getTipeHp(),
                    t.getPenyewa().getNamaPenyewa(), t.getPenyewa().getNoHp(),
                    t.getTglSewa(), t.getTglJatuhTempo(), t.getPaketAksesoris(),
                    t.getTotalBiaya(), t.getDenda(), t.getMetodeBayar(), t.getStatusSewa()});
        }
        return m;
    }

    private DefaultTableModel modelTakBisaEdit(String[] kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}