import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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

        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        // Header dengan Breadcrumb
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setOpaque(false);

        JPanel panelJudul = new JPanel();
        panelJudul.setLayout(new BoxLayout(panelJudul, BoxLayout.Y_AXIS));
        panelJudul.setOpaque(false);

        JLabel lblBreadcrumb = new JLabel("Laporan  >  Ringkasan Utama");
        lblBreadcrumb.setFont(Theme.FONT_SMALL);
        lblBreadcrumb.setForeground(Theme.TEXT_MUTED);

        JLabel lblJudul = new JLabel("Dashboard & Laporan Transaksi");
        lblJudul.setFont(Theme.FONT_JUDUL);
        lblJudul.setForeground(Theme.TEXT_DARK);

        panelJudul.add(lblBreadcrumb);
        panelJudul.add(Box.createVerticalStrut(3));
        panelJudul.add(lblJudul);
        panelHeader.add(panelJudul, BorderLayout.WEST);

        JButton btnRefresh = new JButton("Muat Ulang Data");
        Theme.styleOutlineButton(btnRefresh);
        btnRefresh.addActionListener(e -> muatUlangData());
        panelHeader.add(btnRefresh, BorderLayout.EAST);

        add(panelHeader, BorderLayout.NORTH);

        JPanel panelTengah = new JPanel(new BorderLayout(16, 16));
        panelTengah.setOpaque(false);

        // 4 Kartu Statistik
        JPanel panelKartu = new JPanel(new GridLayout(1, 4, 14, 0));
        panelKartu.setOpaque(false);

        kartuRingkasan = buatIsiKartu("Ringkasan Aktif");
        lblTotalTransaksi = buatIsiKartu("0 Transaksi");
        lblTotalPendapatan = buatIsiKartu("Rp 0");
        lblStatusUnit = buatIsiKartu("Tersedia: 0 | Disewa: 0");

        panelKartu.add(buatPanelKartu("Status Sistem", kartuRingkasan, Theme.PRIMARY));
        panelKartu.add(buatPanelKartu("Total Transaksi", lblTotalTransaksi, Theme.ACCENT));
        panelKartu.add(buatPanelKartu("Pendapatan (Sewa + Denda)", lblTotalPendapatan, Theme.SUCCESS));
        panelKartu.add(buatPanelKartu("Status Unit HP", lblStatusUnit, Theme.WARNING));

        panelTengah.add(panelKartu, BorderLayout.NORTH);

        JPanel panelData = new JPanel(new BorderLayout(16, 0));
        panelData.setOpaque(false);

        // Panel Kiri: Filter & Tabel Laporan
        JPanel panelKiri = new JPanel(new BorderLayout(10, 12));
        panelKiri.setBackground(Theme.CARD_BG);
        panelKiri.setBorder(new Theme.RoundedLineBorder(Theme.BORDER_LIGHT, 10, 1.2f, new Insets(16, 16, 16, 16)));

        JPanel panelFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelFilter.setOpaque(false);

        JLabel lblFilter = new JLabel("Filter Tanggal:");
        lblFilter.setFont(Theme.FONT_SUBJUDUL);
        lblFilter.setForeground(Theme.TEXT_DARK);

        inputFilterTanggal = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
        Theme.styleTextField(inputFilterTanggal);

        JLabel lblSd = new JLabel("s/d");
        lblSd.setFont(Theme.FONT_NORMAL);
        lblSd.setForeground(Theme.TEXT_MUTED);

        txtTanggalAkhir = new JTextField(LocalDate.now().toString(), 10);
        Theme.styleTextField(txtTanggalAkhir);

        JButton btnFilter = new JButton("Filter Laporan");
        Theme.styleButton(btnFilter, Theme.PRIMARY);
        btnFilter.addActionListener(e -> filterLaporan());

        panelFilter.add(lblFilter);
        panelFilter.add(inputFilterTanggal);
        panelFilter.add(lblSd);
        panelFilter.add(txtTanggalAkhir);
        panelFilter.add(btnFilter);

        panelKiri.add(panelFilter, BorderLayout.NORTH);

        String[] kolom = { "ID Sewa", "IMEI", "Unit HP", "Penyewa", "Tgl Sewa", "Jatuh Tempo", "Total Biaya", "Denda", "Status" };
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelLaporan = new JTable(modelTabel);
        rapikanTabel(tabelLaporan);

        JScrollPane scrollTabel = new JScrollPane(
                tabelLaporan,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
        scrollTabel.getViewport().setBackground(Color.WHITE);
        scrollTabel.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225)));
        panelKiri.add(scrollTabel, BorderLayout.CENTER);
        panelData.add(panelKiri, BorderLayout.CENTER);

        // Panel Kanan: HP Terlaris
        JPanel panelKanan = new JPanel(new BorderLayout(10, 12));
        panelKanan.setBackground(Theme.CARD_BG);
        panelKanan.setPreferredSize(new Dimension(280, 0));
        panelKanan.setBorder(new Theme.RoundedLineBorder(Theme.BORDER_LIGHT, 10, 1.2f, new Insets(16, 16, 16, 16)));

        JLabel lblTerlaris = new JLabel("HP Konser Terlaris");
        lblTerlaris.setFont(Theme.FONT_SUBJUDUL);
        lblTerlaris.setForeground(Theme.TEXT_DARK);
        panelKanan.add(lblTerlaris, BorderLayout.NORTH);

        modelHpTerlaris = new DefaultListModel<>();
        JList<String> listTerlaris = new JList<>(modelHpTerlaris);
        listTerlaris.setFont(Theme.FONT_NORMAL);
        listTerlaris.setForeground(Theme.TEXT_DARK);
        listTerlaris.setFixedCellHeight(32);

        JScrollPane scrollList = new JScrollPane(listTerlaris);
        scrollList.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT));
        panelKanan.add(scrollList, BorderLayout.CENTER);

        panelData.add(panelKanan, BorderLayout.EAST);
        panelTengah.add(panelData, BorderLayout.CENTER);

        add(panelTengah, BorderLayout.CENTER);
    }

    private void rapikanTabel(JTable tabel) {
        tabel.setFont(Theme.FONT_NORMAL);
        tabel.setForeground(Theme.TEXT_DARK);
        tabel.setBackground(Color.WHITE);
        tabel.setRowHeight(28);
        tabel.setIntercellSpacing(new Dimension(8, 2));
        tabel.setShowGrid(true);
        tabel.setShowHorizontalLines(true);
        tabel.setShowVerticalLines(true);
        tabel.setGridColor(new Color(215, 220, 229));
        tabel.setSelectionBackground(new Color(226, 232, 240));
        tabel.setSelectionForeground(Theme.TEXT_DARK);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JTableHeader header = tabel.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        header.setBackground(new Color(238, 240, 244));
        header.setForeground(Theme.TEXT_DARK);
        header.setReorderingAllowed(false);

        sesuaikanLebarKolom(tabel);
    }

    private void sesuaikanLebarKolom(JTable tabel) {
        TableColumnModel columnModel = tabel.getColumnModel();
        for (int col = 0; col < columnModel.getColumnCount(); col++) {
            int lebarMaks = 90;

            TableCellRenderer headerRenderer = tabel.getTableHeader().getDefaultRenderer();
            Object headerVal = columnModel.getColumn(col).getHeaderValue();
            Component hComp = headerRenderer.getTableCellRendererComponent(
                    tabel, headerVal, false, false, -1, col);
            lebarMaks = Math.max(lebarMaks, hComp.getPreferredSize().width + 24);

            for (int row = 0; row < tabel.getRowCount(); row++) {
                TableCellRenderer cellRenderer = tabel.getCellRenderer(row, col);
                Component cComp = tabel.prepareRenderer(cellRenderer, row, col);
                lebarMaks = Math.max(lebarMaks, cComp.getPreferredSize().width + 24);
            }

            columnModel.getColumn(col).setPreferredWidth(lebarMaks);
        }
    }

    private JPanel buatPanelKartu(String judul, JLabel labelIsi, Color warnaAksen) {
        JPanel card = new JPanel(new BorderLayout(5, 8));
        card.setBackground(Theme.CARD_BG);
        card.setBorder(new Theme.RoundedLineBorder(Theme.BORDER_LIGHT, 10, 1.2f, new Insets(14, 16, 14, 16)));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);

        JLabel lblTitle = new JLabel(judul);
        lblTitle.setFont(Theme.FONT_SMALL);
        lblTitle.setForeground(Theme.TEXT_MUTED);

        JLabel titik = new JLabel("●");
        titik.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        titik.setForeground(warnaAksen);

        atas.add(lblTitle, BorderLayout.WEST);
        atas.add(titik, BorderLayout.EAST);

        card.add(atas, BorderLayout.NORTH);
        card.add(labelIsi, BorderLayout.CENTER);
        return card;
    }

    private JLabel buatIsiKartu(String teksAwal) {
        JLabel lbl = new JLabel(teksAwal);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 17));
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
        } finally {
            sesuaikanLebarKolom(tabelLaporan);
        }
    }
}
