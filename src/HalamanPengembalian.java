import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.*;
import java.util.*;
import java.util.List;

public class HalamanPengembalian extends JPanel {
    private static final NumberFormat RUPIAH = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private static final DateTimeFormatter FORMAT_TGL = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final Main frame;
    private final TransaksiDAO transaksiDAO;
    private final Map<Integer, TransaksiSewa> mapTransaksiAktif = new HashMap<>();

    private JTable tabelAktif;
    private JLabel lblIdSewa;
    private JLabel lblUnit;
    private JLabel lblPenyewa;
    private JLabel lblTglSewa;
    private JLabel lblJatuhTempo;
    private JLabel lblBiayaSewa;
    private JTextField txtTglKembali;
    private JLabel lblStatusTelat;
    private JLabel lblTotalDenda;
    private JLabel lblTotalAkhir;
    private JButton btnProses;

    private TransaksiSewa transaksiDipilih;
    private double dendaTerhitung = 0.0;

    public HalamanPengembalian(Main frame) {
        this.frame = frame;
        this.transaksiDAO = new TransaksiDAO();

        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        add(buatPanelHeader(), BorderLayout.NORTH);

        JPanel panelTengah = new JPanel(new BorderLayout(16, 0));
        panelTengah.setOpaque(false);
        panelTengah.add(buatPanelTabelAktif(), BorderLayout.CENTER);
        panelTengah.add(buatPanelDetailPengembalian(), BorderLayout.EAST);

        add(panelTengah, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                muatDataAktif();
            }
        });

        muatDataAktif();
    }

    private JPanel buatPanelHeader() {
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setOpaque(false);

        JPanel panelJudul = new JPanel();
        panelJudul.setLayout(new BoxLayout(panelJudul, BoxLayout.Y_AXIS));
        panelJudul.setOpaque(false);

        JLabel lblBreadcrumb = new JLabel("Transaksi  >  Pengembalian & Denda");
        lblBreadcrumb.setFont(Theme.FONT_SMALL);
        lblBreadcrumb.setForeground(Theme.TEXT_MUTED);

        JLabel lblJudul = new JLabel("Pengembalian Unit & Kalkulasi Denda");
        lblJudul.setFont(Theme.FONT_JUDUL);
        lblJudul.setForeground(Theme.TEXT_DARK);

        panelJudul.add(lblBreadcrumb);
        panelJudul.add(Box.createVerticalStrut(3));
        panelJudul.add(lblJudul);
        panelHeader.add(panelJudul, BorderLayout.WEST);

        JButton btnRefresh = new JButton("Muat Ulang Data");
        Theme.styleOutlineButton(btnRefresh);
        btnRefresh.addActionListener(e -> muatDataAktif());
        panelHeader.add(btnRefresh, BorderLayout.EAST);

        return panelHeader;
    }

    private JPanel buatPanelTabelAktif() {
        JPanel panel = new JPanel(new BorderLayout(10, 12));
        panel.setBackground(Theme.CARD_BG);
        panel.setBorder(new Theme.RoundedLineBorder(Theme.BORDER_LIGHT, 10, 1.2f, new Insets(16, 16, 16, 16)));

        JLabel lblInfo = new JLabel("Daftar Transaksi Sewa Aktif (Klik baris untuk memproses pengembalian)");
        lblInfo.setFont(Theme.FONT_SUBJUDUL);
        lblInfo.setForeground(Theme.TEXT_DARK);
        panel.add(lblInfo, BorderLayout.NORTH);

        tabelAktif = new JTable(new DefaultTableModel(
                new String[]{"ID Sewa", "IMEI", "Unit", "Penyewa", "No. HP", "Tgl Sewa", "Jatuh Tempo",
                        "Aksesoris", "Total Biaya", "Denda", "Metode", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        rapikanTabel(tabelAktif);
        tabelAktif.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tabelAktif.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                pilihTransaksiDariTabel();
            }
        });

        JScrollPane scrollTabel = new JScrollPane(
                tabelAktif,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
        scrollTabel.getViewport().setBackground(Color.WHITE);
        scrollTabel.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225)));
        panel.add(scrollTabel, BorderLayout.CENTER);
        return panel;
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

    private JPanel buatPanelDetailPengembalian() {
        JPanel panel = new JPanel(new BorderLayout(10, 12));
        panel.setBackground(Theme.CARD_BG);
        panel.setPreferredSize(new Dimension(400, 0));
        panel.setBorder(new Theme.RoundedLineBorder(Theme.BORDER_LIGHT, 10, 1.2f, new Insets(16, 16, 16, 16)));

        JLabel lblSub = new JLabel("Detail Pengembalian");
        lblSub.setFont(Theme.FONT_SUBJUDUL);
        lblSub.setForeground(Theme.TEXT_DARK);
        panel.add(lblSub, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        lblIdSewa = new JLabel("-");
        lblUnit = new JLabel("Belum ada transaksi dipilih");
        lblUnit.setForeground(Theme.DANGER);
        lblPenyewa = new JLabel("-");
        lblTglSewa = new JLabel("-");
        lblJatuhTempo = new JLabel("-");
        lblBiayaSewa = new JLabel("Rp 0");

        txtTglKembali = new JTextField(LocalDate.now().toString(), 12);
        Theme.styleTextField(txtTglKembali);
        txtTglKembali.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { hitungDendaOtomatis(); }
            @Override
            public void removeUpdate(DocumentEvent e) { hitungDendaOtomatis(); }
            @Override
            public void changedUpdate(DocumentEvent e) { hitungDendaOtomatis(); }
        });

        lblStatusTelat = new JLabel("-");
        lblStatusTelat.setFont(Theme.FONT_SMALL);

        lblTotalDenda = new JLabel("Rp 0");
        lblTotalDenda.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalDenda.setForeground(Theme.DANGER);

        lblTotalAkhir = new JLabel("Rp 0");
        lblTotalAkhir.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTotalAkhir.setForeground(Theme.PRIMARY);

        int r = 0;
        tambahBaris(form, gbc, r++, "ID Sewa", lblIdSewa);
        tambahBaris(form, gbc, r++, "Unit HP", lblUnit);
        tambahBaris(form, gbc, r++, "Penyewa", lblPenyewa);
        tambahBaris(form, gbc, r++, "Tgl Sewa", lblTglSewa);
        tambahBaris(form, gbc, r++, "Jatuh Tempo", lblJatuhTempo);
        tambahBaris(form, gbc, r++, "Biaya Sewa", lblBiayaSewa);
        tambahBaris(form, gbc, r++, "Tgl Kembali", txtTglKembali);
        tambahBaris(form, gbc, r++, "Keterlambatan", lblStatusTelat);
        tambahBaris(form, gbc, r++, "Denda Telat", lblTotalDenda);
        tambahBaris(form, gbc, r++, "Total Akhir", lblTotalAkhir);

        panel.add(form, BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        panelTombol.setOpaque(false);

        JButton btnReset = new JButton("Reset");
        Theme.styleOutlineButton(btnReset);
        btnReset.addActionListener(e -> resetPilihan());

        btnProses = new JButton("Proses Pengembalian");
        Theme.styleButton(btnProses, Theme.PRIMARY);
        btnProses.addActionListener(e -> prosesPengembalian());

        panelTombol.add(btnReset);
        panelTombol.add(btnProses);
        panel.add(panelTombol, BorderLayout.SOUTH);

        return panel;
    }

    private void tambahBaris(JPanel panel, GridBagConstraints gbc, int baris, String label, Component komp) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_NORMAL);
        lbl.setForeground(Theme.TEXT_MUTED);

        gbc.gridx = 0;
        gbc.gridy = baris;
        gbc.weightx = 0.38;
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.62;
        if (komp instanceof JLabel && komp != lblTotalDenda && komp != lblTotalAkhir && komp != lblStatusTelat) {
            komp.setFont(Theme.FONT_NORMAL);
            if (komp != lblUnit) {
                komp.setForeground(Theme.TEXT_DARK);
            }
        }
        panel.add(komp, gbc);
    }

    public void muatDataAktif() {
        resetPilihan();
        new MuatDataThread("TRANSAKSI_AKTIF", tabelAktif)
                .setOnSelesai(() -> {
                    sesuaikanLebarKolom(tabelAktif);
                    sinkronkanCacheAktif();
                })
                .start();
    }

    private void sinkronkanCacheAktif() {
        Thread t = new Thread(() -> {
            try {
                List<TransaksiSewa> daftar = transaksiDAO.getTransaksiAktif();
                SwingUtilities.invokeLater(() -> {
                    mapTransaksiAktif.clear();
                    for (TransaksiSewa trx : daftar) {
                        mapTransaksiAktif.put(trx.getIdSewa(), trx);
                    }
                    sesuaikanLebarKolom(tabelAktif);
                });
            } catch (SQLException ignored) {
            }
        }, "CacheTransaksiAktif");
        t.setDaemon(true);
        t.start();
    }

    private void pilihTransaksiDariTabel() {
        int row = tabelAktif.getSelectedRow();
        if (row < 0) {
            return;
        }

        int idSewa = ((Number) tabelAktif.getValueAt(row, 0)).intValue();
        TransaksiSewa trx = mapTransaksiAktif.get(idSewa);
        if (trx == null) {
            return;
        }

        transaksiDipilih = trx;
        UnitHandphone u = trx.getUnitHp();
        Penyewa p = trx.getPenyewa();

        lblIdSewa.setText("#" + trx.getIdSewa());
        lblUnit.setText(u.getMerk() + " " + u.getTipeHp() + " (" + u.getKategori() + ")");
        lblUnit.setForeground(Theme.TEXT_DARK);
        lblPenyewa.setText(p.getNamaPenyewa() + " • " + p.getNoHp());
        lblTglSewa.setText(trx.getTglSewa().format(FORMAT_TGL));
        lblJatuhTempo.setText(trx.getTglJatuhTempo().format(FORMAT_TGL));
        lblBiayaSewa.setText(RUPIAH.format(trx.getTotalBiaya()));

        hitungDendaOtomatis();
    }

    private void hitungDendaOtomatis() {
        if (transaksiDipilih == null) {
            dendaTerhitung = 0.0;
            lblStatusTelat.setOpaque(false);
            lblStatusTelat.setText("-");
            lblStatusTelat.setForeground(Theme.TEXT_MUTED);
            lblTotalDenda.setText("Rp 0");
            lblTotalAkhir.setText("Rp 0");
            return;
        }

        LocalDate tglKembali;
        try {
            tglKembali = LocalDate.parse(txtTglKembali.getText().trim());
        } catch (DateTimeParseException e) {
            dendaTerhitung = 0.0;
            lblStatusTelat.setOpaque(false);
            lblStatusTelat.setText("Format harus YYYY-MM-DD");
            lblStatusTelat.setForeground(Theme.WARNING);
            lblTotalDenda.setText("-");
            lblTotalAkhir.setText("-");
            return;
        }

        int hariTelat = transaksiDipilih.hitungHariTelat(tglKembali);
        dendaTerhitung = transaksiDipilih.getUnitHp().hitungDenda(hariTelat);

        if (hariTelat > 0) {
            lblStatusTelat.setText("● Terlambat " + hariTelat + " hari");
            Theme.styleBadge(lblStatusTelat, false);
        } else {
            lblStatusTelat.setText("● Tepat Waktu");
            Theme.styleBadge(lblStatusTelat, true);
        }

        lblTotalDenda.setText(RUPIAH.format(dendaTerhitung));
        lblTotalAkhir.setText(RUPIAH.format(transaksiDipilih.getTotalBiaya() + dendaTerhitung));
    }

    private void prosesPengembalian() {
        if (transaksiDipilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi aktif dari tabel terlebih dahulu!",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate tglKembali;
        try {
            tglKembali = LocalDate.parse(txtTglKembali.getText().trim());
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Format tanggal kembali harus YYYY-MM-DD!",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int hariTelat = transaksiDipilih.hitungHariTelat(tglKembali);
        dendaTerhitung = transaksiDipilih.getUnitHp().hitungDenda(hariTelat);

        String pesanKonfirmasi = String.format(
                "Proses pengembalian unit %s %s (Sewa #%d)?%nKeterlambatan: %d hari%nDenda: %s",
                transaksiDipilih.getUnitHp().getMerk(),
                transaksiDipilih.getUnitHp().getTipeHp(),
                transaksiDipilih.getIdSewa(),
                hariTelat,
                RUPIAH.format(dendaTerhitung));

        int konfirmasi = JOptionPane.showConfirmDialog(
                this, pesanKonfirmasi, "Konfirmasi Pengembalian", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        transaksiDipilih.setDenda(dendaTerhitung);
        btnProses.setEnabled(false);
        btnProses.setText("Memproses...");

        ProsesTransaksiTask task = new ProsesTransaksiTask(transaksiDipilih, "KEMBALI")
                .setListener((sukses, pesan) -> {
                    btnProses.setEnabled(true);
                    btnProses.setText("Proses Pengembalian");
                    if (sukses) {
                        JOptionPane.showMessageDialog(this, pesan,
                                "Pengembalian Berhasil", JOptionPane.INFORMATION_MESSAGE);
                        muatDataAktif();
                    } else {
                        JOptionPane.showMessageDialog(this, pesan,
                                "Pengembalian Gagal", JOptionPane.ERROR_MESSAGE);
                    }
                });

        Thread t = new Thread(task, "ProsesKembaliThread");
        t.setDaemon(true);
        t.start();
    }

    public void resetPilihan() {
        transaksiDipilih = null;
        dendaTerhitung = 0.0;
        tabelAktif.clearSelection();
        lblIdSewa.setText("-");
        lblUnit.setText("Belum ada transaksi dipilih");
        lblUnit.setForeground(Theme.DANGER);
        lblPenyewa.setText("-");
        lblTglSewa.setText("-");
        lblJatuhTempo.setText("-");
        lblBiayaSewa.setText("Rp 0");
        txtTglKembali.setText(LocalDate.now().toString());
        lblStatusTelat.setOpaque(false);
        lblStatusTelat.setText("-");
        lblStatusTelat.setForeground(Theme.TEXT_MUTED);
        lblTotalDenda.setText("Rp 0");
        lblTotalAkhir.setText("Rp 0");
    }
}
