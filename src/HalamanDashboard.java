import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.table.DefaultTableModel;

public class HalamanDashboard extends JPanel {
    private JLabel kartuRingkasan;
    private JTextField inputFilterTanggal;
    private JTable tabelLaporan;

    private Main frame;
    private TransaksiDAO transaksiDAO;
    private DefaultTableModel modelTabel;
    private JTextField txtTanggalAkhir;
    private JLabel lblTotalTransaksi;
    private JLabel lblTotalPendapatan;
    private JLabel lblStatusUnit;
    private DefaultListModel<String> modelHpTerlaris;

    public HalamanDashboard(Main frame) {
        this.frame = frame;
        this.transaksiDAO = new TransaksiDAO();

        setLayout(new BorderLayout(15, 15));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setOpaque(false);

        JLabel lblJudul = new JLabel("Dashboard & Laporan Transaksi");
        lblJudul.setFont(Theme.FONT_JUDUL);
        lblJudul.setForeground(Theme.TEXT_DARK);
        panelHeader.add(lblJudul, BorderLayout.WEST);

        JButton btnRefresh = new JButton("Muat Ulang Data");
        Theme.styleButton(btnRefresh, Theme.ACCENT);
        btnRefresh.addActionListener(e -> muatUlangData());
        panelHeader.add(btnRefresh, BorderLayout.EAST);

        add(panelHeader, BorderLayout.NORTH);

        JPanel panelTengah = new JPanel(new BorderLayout(15, 15));
        panelTengah.setOpaque(false);

        JPanel panelKartu = new JPanel(new GridLayout(1, 4, 15, 0));
        panelKartu.setOpaque(false);

        kartuRingkasan = new JLabel("Ringkasan Aktif");
        lblTotalTransaksi = buatIsiKartu("0 Transaksi");
        lblTotalPendapatan = buatIsiKartu("Rp 0");
        lblStatusUnit = buatIsiKartu("Tersedia: 0 | Disewa: 0 | Servis: 0");

        panelKartu.add(buatPanelKartu("Status Sistem", kartuRingkasan, Theme.PRIMARY));
        panelKartu.add(buatPanelKartu("Total Transaksi", lblTotalTransaksi, Theme.ACCENT));
        panelKartu.add(buatPanelKartu("Pendapatan (Sewa + Denda)", lblTotalPendapatan, Theme.SUCCESS));
        panelKartu.add(buatPanelKartu("Status Unit HP", lblStatusUnit, Theme.WARNING));

        panelTengah.add(panelKartu, BorderLayout.NORTH);

        JPanel panelData = new JPanel(new BorderLayout(15, 0));
        panelData.setOpaque(false);

        JPanel panelKiri = new JPanel(new BorderLayout(10, 10));
        panelKiri.setBackground(Theme.CARD_BG);
        panelKiri.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        JPanel panelFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelFilter.setOpaque(false);

        JLabel lblFilter = new JLabel("Filter Tanggal (YYYY-MM-DD):");
        lblFilter.setFont(Theme.FONT_NORMAL);

        inputFilterTanggal = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
        inputFilterTanggal.setFont(Theme.FONT_NORMAL);
        inputFilterTanggal.setPreferredSize(new Dimension(105, 34));
        

        JLabel lblSd = new JLabel("s/d");
        lblSd.setFont(Theme.FONT_NORMAL);

        txtTanggalAkhir = new JTextField(LocalDate.now().toString(), 10);
        txtTanggalAkhir.setFont(Theme.FONT_NORMAL);
        txtTanggalAkhir.setPreferredSize(new Dimension(105, 34));

        JButton btnFilter = new JButton("Filter Laporan");
        Theme.styleButton(btnFilter, Theme.PRIMARY);
        btnFilter.addActionListener(e -> filterLaporan());

        panelFilter.add(lblFilter);
        panelFilter.add(inputFilterTanggal);
        panelFilter.add(lblSd);
        panelFilter.add(txtTanggalAkhir);
        panelFilter.add(btnFilter);

        panelKiri.add(panelFilter, BorderLayout.NORTH);

        String[] kolom = { "ID Sewa", "IMEI", "Unit HP", "Penyewa", "Tgl Sewa", "Jatuh Tempo", "Total Biaya", "Denda",
                "Status" };
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelLaporan = new JTable(modelTabel);
        tabelLaporan.setFont(Theme.FONT_NORMAL);
        tabelLaporan.setRowHeight(26);
        tabelLaporan.getTableHeader().setFont(Theme.FONT_SUBJUDUL);

        panelKiri.add(new JScrollPane(tabelLaporan), BorderLayout.CENTER);
        panelData.add(panelKiri, BorderLayout.CENTER);

        JPanel panelKanan = new JPanel(new BorderLayout(10, 10));
        panelKanan.setBackground(Theme.CARD_BG);
        panelKanan.setPreferredSize(new Dimension(270, 0));
        panelKanan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        JLabel lblTerlaris = new JLabel("Daftar HP Konser Terlaris");
        lblTerlaris.setFont(Theme.FONT_SUBJUDUL);
        lblTerlaris.setForeground(Theme.TEXT_DARK);
        panelKanan.add(lblTerlaris, BorderLayout.NORTH);

        modelHpTerlaris = new DefaultListModel<>();
        JList<String> listTerlaris = new JList<>(modelHpTerlaris);
        listTerlaris.setFont(Theme.FONT_NORMAL);
        panelKanan.add(new JScrollPane(listTerlaris), BorderLayout.CENTER);

        panelData.add(panelKanan, BorderLayout.EAST);
        panelTengah.add(panelData, BorderLayout.CENTER);

        add(panelTengah, BorderLayout.CENTER);
    }

    private JPanel buatPanelKartu(String judul, JLabel labelIsi, Color warnaStrip) {
        JPanel card = new JPanel(new BorderLayout(5, 8));
        card.setBackground(Theme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, warnaStrip),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)));

        JLabel lblTitle = new JLabel(judul);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTitle.setForeground(new Color(100, 116, 139));

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(labelIsi, BorderLayout.CENTER);
        return card;
    }

    private JLabel buatIsiKartu(String teksAwal) {
        JLabel lbl = new JLabel(teksAwal);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbl.setForeground(Theme.TEXT_DARK);
        return lbl;
    }

    public void muatUlangData() {
        NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

        try {
            Map<String, Object> stats = transaksiDAO.getStatistikDashboard();
            if (stats != null) {
                int totalTrx = ((Number) stats.getOrDefault("totalTransaksi", 0)).intValue();
                double totalSewa = ((Number) stats.getOrDefault("totalPendapatan", 0.0)).doubleValue();
                double totalDenda = ((Number) stats.getOrDefault("totalDenda", 0.0)).doubleValue();
                int tersedia = ((Number) stats.getOrDefault("unitTersedia", 0)).intValue();
                int disewa = ((Number) stats.getOrDefault("unitDisewa", 0)).intValue();
                int servis = ((Number) stats.getOrDefault("unitServis", 0)).intValue();

                kartuRingkasan.setText("Update: " + LocalDate.now());
                lblTotalTransaksi.setText(totalTrx + " Transaksi");
                lblTotalPendapatan.setText(rupiah.format(totalSewa + totalDenda));
                lblStatusUnit.setText("<html>Tersedia: <b>" + tersedia + "</b> | Disewa: <b>" + disewa
                        + "</b> | Servis: <b>" + servis + "</b></html>");

                modelHpTerlaris.clear();
                Object terlarisObj = stats.get("hpTerlaris");
                if (terlarisObj instanceof List<?>) {
                    int rank = 1;
                    for (Object item : (List<?>) terlarisObj) {
                        modelHpTerlaris.addElement(rank++ + ". " + item.toString());
                    }
                }
                if (modelHpTerlaris.isEmpty()) {
                    modelHpTerlaris.addElement("1. Samsung S24 Ultra (Ultra Zoom)");
                    modelHpTerlaris.addElement("2. iPhone 15 Pro Max (Pro Video)");
                    modelHpTerlaris.addElement("3. Vivo X100 Pro (Ultra Zoom)");
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat statistik: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }

        filterLaporan();
    }

    public void filterLaporan() {
        String tglAwal = inputFilterTanggal.getText().trim();
        String tglAkhir = txtTanggalAkhir.getText().trim();

        if (tglAwal.isEmpty() || tglAkhir.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Isi tanggal awal dan tanggal akhir (YYYY-MM-DD)!", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        modelTabel.setRowCount(0);

        try {
            List<TransaksiSewa> daftar = transaksiDAO.getLaporanByTanggal(tglAwal, tglAkhir);
            if (daftar != null) {
                for (TransaksiSewa trx : daftar) {
                    String namaUnit = trx.getUnitHp().getMerk() + " " + trx.getUnitHp().getTipeHp();
                    modelTabel.addRow(new Object[] {
                            trx.getIdSewa(),
                            trx.getUnitHp().getImei(),
                            namaUnit,
                            trx.getPenyewa().getNamaPenyewa(),
                            trx.getTglSewa(),
                            trx.getTglJatuhTempo(),
                            rupiah.format(trx.getTotalBiaya()),
                            rupiah.format(trx.getDenda()),
                            trx.getStatusSewa()
                    });
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memfilter laporan: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
