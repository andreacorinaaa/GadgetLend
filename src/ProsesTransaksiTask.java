import java.sql.SQLException;
import javax.swing.SwingUtilities;

public class ProsesTransaksiTask implements Runnable {

    /** Callback hasil proses, dipanggil di EDT. */
    public interface HasilListener {
        void onSelesai(boolean sukses, String pesan);
    }

    private final TransaksiSewa transaksi;
    private final String modeProses;
    private HasilListener listener;

    public ProsesTransaksiTask(TransaksiSewa transaksi, String modeProses) {
        this.transaksi = transaksi;
        this.modeProses = modeProses;
    }

    public ProsesTransaksiTask setListener(HasilListener listener) {
        this.listener = listener;
        return this;
    }

    @Override
    public void run() {
        boolean sukses;
        String pesan;
        try {
            TransaksiDAO dao = new TransaksiDAO();
            if ("SEWA".equals(modeProses)) {
                sukses = dao.simpanSewaBaru(transaksi);
                pesan = sukses
                        ? String.format("Transaksi sewa #%d berhasil disimpan. Total: Rp %,.0f",
                                transaksi.getIdSewa(), transaksi.getTotalBiaya())
                        : "Transaksi sewa gagal disimpan.";
            } else if ("KEMBALI".equals(modeProses)) {
                sukses = dao.prosesPengembalian(
                        transaksi.getIdSewa(),
                        transaksi.getUnitHp().getImei(),
                        transaksi.getDenda());
                pesan = !sukses ? "Pengembalian gagal diproses."
                        : transaksi.getDenda() > 0
                                ? String.format("Unit dikembalikan. Denda: Rp %,.0f", transaksi.getDenda())
                                : "Unit berhasil dikembalikan tepat waktu.";
            } else {
                sukses = false;
                pesan = "Mode proses tidak dikenal: " + modeProses;
            }
        } catch (SQLException e) {
            sukses = false;
            pesan = "Transaksi dibatalkan, data tidak berubah: " + e.getMessage();
        } catch (RuntimeException e) {
            sukses = false;
            pesan = "Terjadi kesalahan: " + e.getMessage();
        }

        final boolean hasilSukses = sukses;
        final String hasilPesan = pesan;
        if (listener != null) {
            SwingUtilities.invokeLater(() -> listener.onSelesai(hasilSukses, hasilPesan));
        }
    }
}