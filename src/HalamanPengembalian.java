import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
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

        setLayout(new BorderLayout(15, 15));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(buatPanelHeader(), BorderLayout.NORTH);

        JPanel panelTengah = new JPanel(new BorderLayout(15, 0));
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

        JLabel lblJudul = new JLabel("Pengembalian Unit & Kalkulasi Denda");
        lblJudul.setFont(Theme.FONT_JUDUL);
        lblJudul.setForeground(Theme.TEXT_DARK);
        panelHeader.add(lblJudul, BorderLayout.WEST);

        JButton btnRefresh = new JButton("Muat Ulang Data");
        Theme.styleButton(btnRefresh, Theme.ACCENT);
        btnRefresh.addActionListener(e -> muatDataAktif());
        panelHeader.add(btnRefresh, BorderLayout.EAST);

        return panelHeader;
    }

    private JPanel buatPanelTabelAktif() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Theme.CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblInfo = new JLabel("Daftar Transaksi Sewa Aktif (Klik baris untuk memproses pengembalian)");
        lblInfo.setFont(Theme.FONT_SUBJUDUL);
        lblInfo.setForeground(Theme.TEXT_DARK);
        panel.add(lblInfo, BorderLayout.NORTH);

        tabelAktif = new JTable(new DefaultTableModel(
                new String[]{"ID Sewa", "IMEI", "Unit", "Penyewa", "No. HP", "Tgl Sewa", "Jatuh Tempo",
                        "Aksesoris", "Total Biaya", "Denda", "Metode", "Status"}, 0));
        tabelAktif.setFont(Theme.FONT_NORMAL);
        tabelAktif.setRowHeight(28);
        tabelAktif.getTableHeader().setFont(Theme.FONT_SUBJUDUL);
        tabelAktif.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tabelAktif.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                pilihTransaksiDariTabel();
            }
        });

        panel.add(new JScrollPane(tabelAktif), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatPanelDetailPengembalian() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Theme.CARD_BG);
        panel.setPreferredSize(new Dimension(390, 0));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblSub = new JLabel("Detail Pengembalian");
        lblSub.setFont(Theme.FONT_SUBJUDUL);
        lblSub.setForeground(Theme.TEXT_DARK);
        panel.add(lblSub, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 5, 6, 5);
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
        txtTglKembali.setFont(Theme.FONT_NORMAL);
        txtTglKembali.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { hitungDendaOtomatis(); }
            @Override
            public void removeUpdate(DocumentEvent e) { hitungDendaOtomatis(); }
            @Override
            public void changedUpdate(DocumentEvent e) { hitungDendaOtomatis(); }
        });

        lblStatusTelat = new JLabel("-");
        lblStatusTelat.setFont(Theme.FONT_SUBJUDUL);

        lblTotalDenda = new JLabel("Rp 0");
        lblTotalDenda.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalDenda.setForeground(Theme.DANGER);

        lblTotalAkhir = new JLabel("Rp 0");
        lblTotalAkhir.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalAkhir.setForeground(Theme.ACCENT);

        int r = 0;
        tambahBaris(form, gbc, r++, "ID Sewa:", lblIdSewa);
        tambahBaris(form, gbc, r++, "Unit HP:", lblUnit);
        tambahBaris(form, gbc, r++, "Penyewa:", lblPenyewa);
        tambahBaris(form, gbc, r++, "Tgl Sewa:", lblTglSewa);
        tambahBaris(form, gbc, r++, "Jatuh Tempo:", lblJatuhTempo);
        tambahBaris(form, gbc, r++, "Biaya Sewa:", lblBiayaSewa);
        tambahBaris(form, gbc, r++, "Tgl Kembali (YYYY-MM-DD):", txtTglKembali);
        tambahBaris(form, gbc, r++, "Keterlambatan:", lblStatusTelat);
        tambahBaris(form, gbc, r++, "Denda Telat:", lblTotalDenda);
        tambahBaris(form, gbc, r++, "Total Keseluruhan:", lblTotalAkhir);

        panel.add(form, BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        panelTombol.setOpaque(false);

        JButton btnReset = new JButton("Reset");
        Theme.styleButton(btnReset, Theme.PRIMARY);
        btnReset.addActionListener(e -> resetPilihan());

        btnProses = new JButton("Proses Pengembalian");
        Theme.styleButton(btnProses, Theme.SUCCESS);
        btnProses.addActionListener(e -> prosesPengembalian());

        panelTombol.add(btnReset);
        panelTombol.add(btnProses);
        panel.add(panelTombol, BorderLayout.SOUTH);

        return panel;
    }

    private void tambahBaris(JPanel panel, GridBagConstraints gbc, int baris, String label, Component komp) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_NORMAL);
        lbl.setForeground(new Color(71, 85, 105));

        gbc.gridx = 0;
        gbc.gridy = baris;
        gbc.weightx = 0.42;
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.58;
        if (komp instanceof JLabel) {
            komp.setFont(Theme.FONT_NORMAL);
        }
        panel.add(komp, gbc);
    }

    public void muatDataAktif() {
        resetPilihan();
        new MuatDataThread("TRANSAKSI_AKTIF", tabelAktif)
                .setOnSelesai(this::sinkronkanCacheAktif)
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
            lblStatusTelat.setText("-");
            lblTotalDenda.setText("Rp 0");
            lblTotalAkhir.setText("Rp 0");
            return;
        }

        LocalDate tglKembali;
        try {
            tglKembali = LocalDate.parse(txtTglKembali.getText().trim());
        } catch (DateTimeParseException e) {
            dendaTerhitung = 0.0;
            lblStatusTelat.setText("Format tanggal harus YYYY-MM-DD");
            lblStatusTelat.setForeground(Theme.WARNING);
            lblTotalDenda.setText("-");
            lblTotalAkhir.setText("-");
            return;
        }

        int hariTelat = transaksiDipilih.hitungHariTelat(tglKembali);
        dendaTerhitung = transaksiDipilih.getUnitHp().hitungDenda(hariTelat);

        if (hariTelat > 0) {
            lblStatusTelat.setText("Terlambat " + hariTelat + " hari");
            lblStatusTelat.setForeground(Theme.DANGER);
        } else {
            lblStatusTelat.setText("Tepat Waktu (0 hari telat)");
            lblStatusTelat.setForeground(Theme.SUCCESS);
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
        lblStatusTelat.setText("-");
        lblTotalDenda.setText("Rp 0");
        lblTotalAkhir.setText("Rp 0");
    }
}
