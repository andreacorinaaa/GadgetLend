import java.awt.*;
import java.awt.datatransfer.StringSelection;
import javax.swing.*;
import javax.swing.event.*;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DialogCheckout extends JDialog {
    private static final NumberFormat RUPIAH = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private static final DateTimeFormatter FORMAT_TGL = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final TransaksiSewa transaksi;
    private boolean berhasil = false;

    private CardLayout cardLayout;
    private JPanel panelUtama;

    private JRadioButton rbTunai;
    private JRadioButton rbNonTunai;
    private JTextField txtUangBayar;
    private JLabel lblKembalian;
    private JButton btnBayar;
    private JButton btnBatal;

    private JTextArea areaNota;

    public DialogCheckout(Frame owner, TransaksiSewa transaksi) {
        super(owner, "Checkout & Pembayaran", true);
        this.transaksi = transaksi;

        setSize(520, 560);
        setResizable(false);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        panelUtama = new JPanel(cardLayout);
        panelUtama.setBackground(Theme.BG);
        panelUtama.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        panelUtama.add(buatPanelBayar(), "BAYAR");
        panelUtama.add(buatPanelNota(), "NOTA");

        add(panelUtama, BorderLayout.CENTER);
        cardLayout.show(panelUtama, "BAYAR");

        hitungKembalianOtomatis();
    }

    private JPanel buatPanelBayar() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setOpaque(false);

        JLabel lblJudul = new JLabel("Konfirmasi & Pembayaran Sewa");
        lblJudul.setFont(Theme.FONT_JUDUL);
        lblJudul.setForeground(Theme.TEXT_DARK);
        panel.add(lblJudul, BorderLayout.NORTH);

        JPanel cardIsi = new JPanel(new GridBagLayout());
        cardIsi.setBackground(Theme.CARD_BG);
        cardIsi.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        UnitHandphone unit = transaksi.getUnitHp();
        Penyewa penyewa = transaksi.getPenyewa();

        tambahInfo(cardIsi, gbc, 0, "Unit HP:",
                unit.getMerk() + " " + unit.getTipeHp() + " (" + unit.getStorage() + ")");
        tambahInfo(cardIsi, gbc, 1, "Kategori:", unit.getKategori());
        tambahInfo(cardIsi, gbc, 2, "Penyewa:",
                penyewa.getNamaPenyewa() + " (" + penyewa.getNoHp() + ")");
        tambahInfo(cardIsi, gbc, 3, "Jaminan:", penyewa.getJenisJaminan());
        tambahInfo(cardIsi, gbc, 4, "Periode Sewa:",
                transaksi.getTglSewa().format(FORMAT_TGL) + " s/d " + transaksi.getTglJatuhTempo().format(FORMAT_TGL));
        tambahInfo(cardIsi, gbc, 5, "Aksesoris:", transaksi.getPaketAksesoris());

        JLabel lblTagihanVal = new JLabel(RUPIAH.format(transaksi.getTotalBiaya()));
        lblTagihanVal.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTagihanVal.setForeground(Theme.ACCENT);
        tambahKomponen(cardIsi, gbc, 6, "Total Tagihan:", lblTagihanVal);

        // Pilihan metode bayar
        rbTunai = new JRadioButton("Tunai (Cash)", true);
        rbNonTunai = new JRadioButton("Non-Tunai (QRIS / Transfer)");
        rbTunai.setOpaque(false);
        rbNonTunai.setOpaque(false);
        rbTunai.setFont(Theme.FONT_NORMAL);
        rbNonTunai.setFont(Theme.FONT_NORMAL);

        ButtonGroup grupMetode = new ButtonGroup();
        grupMetode.add(rbTunai);
        grupMetode.add(rbNonTunai);

        JPanel panelMetode = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelMetode.setOpaque(false);
        panelMetode.add(rbTunai);
        panelMetode.add(rbNonTunai);
        tambahKomponen(cardIsi, gbc, 7, "Metode Bayar:", panelMetode);

        txtUangBayar = new JTextField(String.format("%.0f", transaksi.getTotalBiaya()), 15);
        txtUangBayar.setFont(Theme.FONT_NORMAL);
        tambahKomponen(cardIsi, gbc, 8, "Uang Bayar (Rp):", txtUangBayar);

        lblKembalian = new JLabel("Kembalian: Rp 0");
        lblKembalian.setFont(Theme.FONT_SUBJUDUL);
        lblKembalian.setForeground(Theme.SUCCESS);
        tambahKomponen(cardIsi, gbc, 9, "Status Bayar:", lblKembalian);

        rbTunai.addActionListener(e -> perbaruiModeMetodeBayar());
        rbNonTunai.addActionListener(e -> perbaruiModeMetodeBayar());
        txtUangBayar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                hitungKembalianOtomatis();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                hitungKembalianOtomatis();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                hitungKembalianOtomatis();
            }
        });

        panel.add(cardIsi, BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelTombol.setOpaque(false);

        btnBatal = new JButton("Batal");
        Theme.styleButton(btnBatal, new Color(100, 116, 139));
        btnBatal.addActionListener(e -> dispose());

        btnBayar = new JButton("Bayar & Simpan Transaksi");
        Theme.styleButton(btnBayar, Theme.SUCCESS);
        btnBayar.addActionListener(e -> prosesPembayaran());

        panelTombol.add(btnBatal);
        panelTombol.add(btnBayar);
        panel.add(panelTombol, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buatPanelNota() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setOpaque(false);

        JLabel lblJudul = new JLabel("Nota / Struk Transaksi Sewa");
        lblJudul.setFont(Theme.FONT_JUDUL);
        lblJudul.setForeground(Theme.SUCCESS);
        panel.add(lblJudul, BorderLayout.NORTH);

        areaNota = new JTextArea();
        areaNota.setEditable(false);
        areaNota.setFont(new Font("Consolas", Font.PLAIN, 13));
        areaNota.setBackground(Theme.CARD_BG);
        areaNota.setForeground(Theme.TEXT_DARK);
        areaNota.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JScrollPane scrollNota = new JScrollPane(areaNota);
        scrollNota.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        panel.add(scrollNota, BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelTombol.setOpaque(false);

        JButton btnSalin = new JButton("Salin Struk");
        Theme.styleButton(btnSalin, Theme.PRIMARY);
        btnSalin.addActionListener(e -> {
            Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(new StringSelection(areaNota.getText()), null);
            JOptionPane.showMessageDialog(this, "Struk berhasil disalin ke clipboard!");
        });

        JButton btnTutup = new JButton("Selesai & Tutup");
        Theme.styleButton(btnTutup, Theme.ACCENT);
        btnTutup.addActionListener(e -> dispose());

        panelTombol.add(btnSalin);
        panelTombol.add(btnTutup);
        panel.add(panelTombol, BorderLayout.SOUTH);

        return panel;
    }

    private void perbaruiModeMetodeBayar() {
        if (rbNonTunai.isSelected()) {
            txtUangBayar.setText(String.format("%.0f", transaksi.getTotalBiaya()));
            txtUangBayar.setEditable(false);
        } else {
            txtUangBayar.setEditable(true);
            txtUangBayar.requestFocus();
        }
        hitungKembalianOtomatis();
    }

    private Pembayaran getMetodeTerpilih() {
        return rbTunai.isSelected() ? new Tunai() : new NonTunai();
    }

    private void hitungKembalianOtomatis() {
        Pembayaran pembayaran = getMetodeTerpilih();
        double tagihan = transaksi.getTotalBiaya();

        if (rbNonTunai.isSelected()) {
            double kembalian = pembayaran.prosesBayar(tagihan, tagihan);
            lblKembalian.setText("Pembayaran Pas (QRIS/Transfer) • Kembalian: " + RUPIAH.format(kembalian));
            lblKembalian.setForeground(Theme.SUCCESS);
            return;
        }

        String input = txtUangBayar.getText().trim().replace(".", "").replace(",", "");
        if (input.isEmpty()) {
            lblKembalian.setText("Masukkan nominal uang bayar");
            lblKembalian.setForeground(Theme.WARNING);
            return;
        }

        try {
            double uangBayar = Double.parseDouble(input);
            double kembalian = pembayaran.prosesBayar(tagihan, uangBayar);
            if (kembalian < 0) {
                lblKembalian.setText("Kurang: " + RUPIAH.format(tagihan - uangBayar));
                lblKembalian.setForeground(Theme.DANGER);
            } else {
                lblKembalian.setText("Kembalian: " + RUPIAH.format(kembalian));
                lblKembalian.setForeground(Theme.SUCCESS);
            }
        } catch (NumberFormatException e) {
            lblKembalian.setText("Nominal uang bayar tidak valid!");
            lblKembalian.setForeground(Theme.DANGER);
        }
    }

    private boolean tampilkanQris() {
        JLabel lblGambar = new JLabel("", SwingConstants.CENTER);

        java.net.URL url = getClass().getResource("/assets/qris.png");
        ImageIcon icon = (url != null) ? new ImageIcon(url) : new ImageIcon("src/assets/qris.png");
        if (icon.getIconWidth() > 0) {
            Image img = icon.getImage().getScaledInstance(230, 260, Image.SCALE_SMOOTH);
            lblGambar.setIcon(new ImageIcon(img));
        } else {
            lblGambar.setText("Gambar QRIS tidak ditemukan (assets/qris.png)");
        }

        JLabel lblTotal = new JLabel("Total: " + RUPIAH.format(transaksi.getTotalBiaya()),
                SwingConstants.CENTER);
        lblTotal.setFont(Theme.FONT_SUBJUDUL);
        lblTotal.setForeground(Theme.ACCENT);

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.add(lblTotal, BorderLayout.NORTH);
        panel.add(lblGambar, BorderLayout.CENTER);

        int pilihan = JOptionPane.showConfirmDialog(this, panel,
                "Scan QRIS - tekan OK setelah pembayaran diterima",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return pilihan == JOptionPane.OK_OPTION;
    }

    private void prosesPembayaran() {
        Pembayaran pembayaran = getMetodeTerpilih();
        double tagihan = transaksi.getTotalBiaya();
        double uangBayar;

        if (rbNonTunai.isSelected()) {
            if (!tampilkanQris()){
                return;
            }
            uangBayar = tagihan;
        } else {
            String input = txtUangBayar.getText().trim().replace(".", "").replace(",", "");
            try {
                uangBayar = Double.parseDouble(input);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Masukkan nominal uang bayar yang valid!",
                        "Validasi Pembayaran", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        double kembalian = pembayaran.prosesBayar(tagihan, uangBayar);
        if (kembalian < 0) {
            JOptionPane.showMessageDialog(this,
                    "Uang bayar kurang dari total tagihan (" + RUPIAH.format(tagihan) + ")!",
                    "Pembayaran Kurang", JOptionPane.WARNING_MESSAGE);
            return;
        }

        transaksi.setMetodeBayar(pembayaran.getNamaMetode());
        transaksi.setStatusSewa(TransaksiDAO.STATUS_AKTIF);

        btnBayar.setEnabled(false);
        btnBatal.setEnabled(false);
        btnBayar.setText("Memproses...");

        ProsesTransaksiTask task = new ProsesTransaksiTask(transaksi, "SEWA")
                .setListener((sukses, pesan) -> {
                    if (sukses) {
                        berhasil = true;
                        tampilkanNota(uangBayar, kembalian);
                    } else {
                        btnBayar.setEnabled(true);
                        btnBatal.setEnabled(true);
                        btnBayar.setText("Bayar & Simpan Transaksi");
                        JOptionPane.showMessageDialog(this, pesan,
                                "Transaksi Gagal", JOptionPane.ERROR_MESSAGE);
                    }
                });

        Thread t = new Thread(task, "ProsesSewaThread");
        t.setDaemon(true);
        t.start();
    }

    private void tampilkanNota(double uangBayar, double kembalian) {
        UnitHandphone u = transaksi.getUnitHp();
        Penyewa p = transaksi.getPenyewa();

        StringBuilder sb = new StringBuilder();
        sb.append("==========================================\n");
        sb.append("        CONCERT CAM - GADGETLEND          \n");
        sb.append("       Struk Resmi Penyewaan HP           \n");
        sb.append("==========================================\n");
        sb.append(String.format("No. Transaksi : #%d%n", transaksi.getIdSewa()));
        sb.append(String.format("Tgl Sewa      : %s%n", transaksi.getTglSewa().format(FORMAT_TGL)));
        sb.append(String.format("Jatuh Tempo   : %s%n", transaksi.getTglJatuhTempo().format(FORMAT_TGL)));
        sb.append("------------------------------------------\n");
        sb.append(String.format("Penyewa       : %s%n", p.getNamaPenyewa()));
        sb.append(String.format("No. HP        : %s%n", p.getNoHp()));
        sb.append(String.format("Jaminan       : %s%n", p.getJenisJaminan()));
        sb.append("------------------------------------------\n");
        sb.append(String.format("Unit HP       : %s %s%n", u.getMerk(), u.getTipeHp()));
        sb.append(String.format("IMEI          : %s%n", u.getImei()));
        sb.append(String.format("Kategori      : %s (%s)%n", u.getKategori(), u.getStorage()));
        sb.append(String.format("Aksesoris     : %s%n", transaksi.getPaketAksesoris()));
        sb.append("------------------------------------------\n");
        sb.append(String.format("Total Biaya   : %s%n", RUPIAH.format(transaksi.getTotalBiaya())));
        sb.append(String.format("Metode Bayar  : %s%n", transaksi.getMetodeBayar()));
        sb.append(String.format("Uang Bayar    : %s%n", RUPIAH.format(uangBayar)));
        sb.append(String.format("Kembalian     : %s%n", RUPIAH.format(kembalian)));
        sb.append("==========================================\n");
        sb.append("  Terima kasih! Harap kembalikan unit     \n");
        sb.append("  tepat waktu untuk menghindari denda.    \n");
        sb.append("==========================================\n");

        areaNota.setText(sb.toString());
        cardLayout.show(panelUtama, "NOTA");
    }

    private void tambahInfo(JPanel panel, GridBagConstraints gbc, int baris, String label, String nilai) {
        JLabel lblVal = new JLabel(nilai);
        lblVal.setFont(Theme.FONT_NORMAL);
        lblVal.setForeground(Theme.TEXT_DARK);
        tambahKomponen(panel, gbc, baris, label, lblVal);
    }

    private void tambahKomponen(JPanel panel, GridBagConstraints gbc, int baris, String label, Component komp) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_NORMAL);
        lbl.setForeground(new Color(71, 85, 105));

        gbc.gridx = 0;
        gbc.gridy = baris;
        gbc.weightx = 0.35;
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(komp, gbc);
    }

    public boolean isBerhasil() {
        return berhasil;
    }
}
