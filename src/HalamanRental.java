import java.awt.*;
import java.awt.event.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;
import java.io.File;
import java.net.URL;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class HalamanRental extends JPanel {
    private static final NumberFormat RUPIAH = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private static final DateTimeFormatter FORMAT_TGL = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private static final double HARGA_POWERBANK = 25000;
    private static final double HARGA_TRIPOD = 35000;
    private static final double HARGA_MIC = 50000;

    private final Main frame;
    private final HandphoneDAO handphoneDAO = new HandphoneDAO();
    private final Map<String, UnitHandphone> mapUnitTersedia = new HashMap<>();
    private JComboBox<String> cmbFilterKategori;
    private JTable tabelUnitTersedia;

    private JLabel lblGambarHp;
    private JLabel lblUnitTerpilih;
    private JLabel lblDetailUnit;
    private JTextField txtNamaPenyewa;
    private JTextField txtNoHp;
    private JComboBox<String> cmbJaminan;
    private JSpinner spnDurasi;
    private JLabel lblTglSewa;
    private JLabel lblJatuhTempo;

    private JCheckBox chkPowerbank;
    private JCheckBox chkTripod;
    private JCheckBox chkMic;

    private JLabel lblInfoTarif;
    private JLabel lblBiayaAksesoris;
    private JLabel lblEstimasiTotal;

    private UnitHandphone unitDipilih;

    public HalamanRental(Main frame) {
        this.frame = frame;

        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        add(buatPanelHeader(), BorderLayout.NORTH);

        JPanel panelTengah = new JPanel(new BorderLayout(16, 0));
        panelTengah.setOpaque(false);
        panelTengah.add(buatPanelDaftarUnit(), BorderLayout.CENTER);
        panelTengah.add(buatPanelFormSewa(), BorderLayout.EAST);

        add(panelTengah, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                muatDataUnit();
            }
        });

        muatDataUnit();
    }

    private JPanel buatPanelHeader() {
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setOpaque(false);

        JPanel panelJudul = new JPanel();
        panelJudul.setLayout(new BoxLayout(panelJudul, BoxLayout.Y_AXIS));
        panelJudul.setOpaque(false);

        JLabel lblBreadcrumb = new JLabel("Transaksi  >  Penyewaan Unit");
        lblBreadcrumb.setFont(Theme.FONT_SMALL);
        lblBreadcrumb.setForeground(Theme.TEXT_MUTED);

        JLabel lblJudul = new JLabel("Transaksi Sewa HP Konser");
        lblJudul.setFont(Theme.FONT_JUDUL);
        lblJudul.setForeground(Theme.TEXT_DARK);

        panelJudul.add(lblBreadcrumb);
        panelJudul.add(Box.createVerticalStrut(3));
        panelJudul.add(lblJudul);
        panelHeader.add(panelJudul, BorderLayout.WEST);

        JButton btnRefresh = new JButton("Muat Ulang Unit");
        Theme.styleOutlineButton(btnRefresh);
        btnRefresh.addActionListener(e -> muatDataUnit());
        panelHeader.add(btnRefresh, BorderLayout.EAST);

        return panelHeader;
    }

    private JPanel buatPanelDaftarUnit() {
        JPanel panel = new JPanel(new BorderLayout(10, 12));
        panel.setBackground(Theme.CARD_BG);
        panel.setBorder(new Theme.RoundedLineBorder(Theme.BORDER_LIGHT, 10, 1.2f, new Insets(16, 16, 16, 16)));

        JPanel panelFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelFilter.setOpaque(false);

        JLabel lblFilter = new JLabel("Filter Kategori:");
        lblFilter.setFont(Theme.FONT_SUBJUDUL);
        lblFilter.setForeground(Theme.TEXT_DARK);

        cmbFilterKategori = new JComboBox<>(new String[] { "SEMUA", "ULTRA_ZOOM", "PRO_VIDEO" });
        Theme.styleComboBox(cmbFilterKategori);
        cmbFilterKategori.addActionListener(e -> muatDataUnit());

        JLabel lblPetunjuk = new JLabel("  (Klik baris unit HP untuk memilih)");
        lblPetunjuk.setFont(Theme.FONT_SMALL);
        lblPetunjuk.setForeground(Theme.TEXT_MUTED);

        panelFilter.add(lblFilter);
        panelFilter.add(cmbFilterKategori);
        panelFilter.add(lblPetunjuk);
        panel.add(panelFilter, BorderLayout.NORTH);

        tabelUnitTersedia = new JTable(new DefaultTableModel(
                new String[] { "IMEI", "Merk", "Tipe", "Storage", "Kategori", "Fitur Unggulan", "Tarif/Hari", "Status" },
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        rapikanTabel(tabelUnitTersedia);
        tabelUnitTersedia.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tabelUnitTersedia.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                pilihUnitDariTabel();
            }
        });

        JScrollPane scrollTabel = new JScrollPane(
                tabelUnitTersedia,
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

    private JPanel buatPanelFormSewa() {
        JPanel panel = new JPanel(new BorderLayout(10, 12));
        panel.setBackground(Theme.CARD_BG);
        panel.setPreferredSize(new Dimension(420, 0));
        panel.setBorder(new Theme.RoundedLineBorder(Theme.BORDER_LIGHT, 10, 1.2f, new Insets(16, 16, 16, 16)));

        JPanel panelPreview = new JPanel(new BorderLayout(12, 0));
        panelPreview.setBackground(Theme.BG);
        panelPreview.setBorder(new Theme.RoundedLineBorder(Theme.BORDER_LIGHT, 8, 1.0f, new Insets(10, 10, 10, 10)));

        lblGambarHp = new JLabel("Pilih Unit", SwingConstants.CENTER);
        lblGambarHp.setPreferredSize(new Dimension(76, 76));
        lblGambarHp.setFont(Theme.FONT_SMALL);
        lblGambarHp.setForeground(Theme.TEXT_MUTED);
        lblGambarHp.setOpaque(true);
        lblGambarHp.setBackground(Color.WHITE);
        lblGambarHp.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT));

        JPanel panelInfoPreview = new JPanel(new GridLayout(2, 1, 0, 4));
        panelInfoPreview.setOpaque(false);

        lblUnitTerpilih = new JLabel("Belum ada unit dipilih");
        lblUnitTerpilih.setFont(Theme.FONT_SUBJUDUL);
        lblUnitTerpilih.setForeground(Theme.DANGER);

        lblDetailUnit = new JLabel("Klik unit pada tabel di samping");
        lblDetailUnit.setFont(Theme.FONT_SMALL);
        lblDetailUnit.setForeground(Theme.TEXT_MUTED);

        panelInfoPreview.add(lblUnitTerpilih);
        panelInfoPreview.add(lblDetailUnit);

        panelPreview.add(lblGambarHp, BorderLayout.WEST);
        panelPreview.add(panelInfoPreview, BorderLayout.CENTER);
        panel.add(panelPreview, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        txtNamaPenyewa = new JTextField(18);
        Theme.styleTextField(txtNamaPenyewa);

        txtNoHp = new JTextField(18);
        Theme.styleTextField(txtNoHp);

        cmbJaminan = new JComboBox<>(new String[] { "KTP", "KTM", "Deposit Uang" });
        Theme.styleComboBox(cmbJaminan);

        spnDurasi = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));
        spnDurasi.setFont(Theme.FONT_NORMAL);
        spnDurasi.setBorder(new Theme.RoundedLineBorder(Theme.BORDER_LIGHT, 8, 1.2f, new Insets(3, 6, 3, 6)));
        spnDurasi.addChangeListener(e -> hitungEstimasiBiaya());

        lblTglSewa = new JLabel(LocalDate.now().format(FORMAT_TGL));
        lblTglSewa.setFont(Theme.FONT_NORMAL);
        lblTglSewa.setForeground(Theme.TEXT_DARK);

        lblJatuhTempo = new JLabel(LocalDate.now().plusDays(1).format(FORMAT_TGL));
        lblJatuhTempo.setFont(Theme.FONT_NORMAL);
        lblJatuhTempo.setForeground(Theme.TEXT_DARK);

        chkPowerbank = new JCheckBox("Powerbank MagSafe (+Rp 25.000)");
        chkTripod = new JCheckBox("Tripod Konser (+Rp 35.000)");
        chkMic = new JCheckBox("Mic Wireless (+Rp 50.000)");
        for (JCheckBox chk : new JCheckBox[] { chkPowerbank, chkTripod, chkMic }) {
            Theme.styleCheckBox(chk);
            chk.addActionListener(e -> hitungEstimasiBiaya());
        }

        JPanel panelAksesoris = new JPanel(new GridLayout(3, 1, 0, 6));
        panelAksesoris.setOpaque(false);
        panelAksesoris.add(chkPowerbank);
        panelAksesoris.add(chkTripod);
        panelAksesoris.add(chkMic);

        lblInfoTarif = new JLabel("-");
        lblInfoTarif.setFont(Theme.FONT_SMALL);
        lblInfoTarif.setForeground(Theme.ACCENT);

        lblBiayaAksesoris = new JLabel("Rp 0");
        lblBiayaAksesoris.setFont(Theme.FONT_NORMAL);
        lblBiayaAksesoris.setForeground(Theme.TEXT_DARK);

        lblEstimasiTotal = new JLabel("Rp 0");
        lblEstimasiTotal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblEstimasiTotal.setForeground(Theme.SUCCESS);

        int r = 0;
        tambahBaris(form, gbc, r++, "Nama Penyewa", txtNamaPenyewa);
        tambahBaris(form, gbc, r++, "No. HP / WA", txtNoHp);
        tambahBaris(form, gbc, r++, "Jenis Jaminan", cmbJaminan);
        tambahBaris(form, gbc, r++, "Durasi (Hari)", spnDurasi);
        tambahBaris(form, gbc, r++, "Tgl Sewa", lblTglSewa);
        tambahBaris(form, gbc, r++, "Jatuh Tempo", lblJatuhTempo);
        tambahBaris(form, gbc, r++, "Aksesoris", panelAksesoris);
        tambahBaris(form, gbc, r++, "Info Tarif", lblInfoTarif);
        tambahBaris(form, gbc, r++, "Biaya Aksesoris", lblBiayaAksesoris);
        tambahBaris(form, gbc, r++, "Estimasi Total", lblEstimasiTotal);

        JScrollPane scrollForm = new JScrollPane(form);
        scrollForm.setBorder(null);
        scrollForm.getViewport().setOpaque(false);
        scrollForm.setOpaque(false);
        panel.add(scrollForm, BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        panelTombol.setOpaque(false);

        JButton btnReset = new JButton("Reset");
        Theme.styleOutlineButton(btnReset);
        btnReset.addActionListener(e -> resetForm());

        JButton btnCheckout = new JButton("Lanjut Pembayaran");
        Theme.styleButton(btnCheckout, Theme.PRIMARY);
        btnCheckout.addActionListener(e -> bukaDialogCheckout());

        panelTombol.add(btnReset);
        panelTombol.add(btnCheckout);
        panel.add(panelTombol, BorderLayout.SOUTH);

        return panel;
    }

    private void tambahBaris(JPanel panel, GridBagConstraints gbc, int baris, String label, Component komp) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_NORMAL);
        lbl.setForeground(Theme.TEXT_MUTED);

        gbc.gridx = 0;
        gbc.gridy = baris;
        gbc.weightx = 0.34;
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.66;
        panel.add(komp, gbc);
    }

    public void muatDataUnit() {
        String kategori = (String) cmbFilterKategori.getSelectedItem();
        new MuatDataThread("UNIT_TERSEDIA", tabelUnitTersedia, kategori, null)
                .setOnSelesai(() -> {
                    unitDipilih = null;
                    lblUnitTerpilih.setText("Belum ada unit dipilih");
                    lblUnitTerpilih.setForeground(Theme.DANGER);
                    lblDetailUnit.setText("Klik unit pada tabel di samping");
                    tampilkanGambarUnit(null);
                    hitungEstimasiBiaya();
                    sesuaikanLebarKolom(tabelUnitTersedia);
                    sinkronkanCacheUnit(kategori);
                })
                .start();
    }

    private void sinkronkanCacheUnit(String kategori) {
        Thread t = new Thread(() -> {
            try {
                List<UnitHandphone> daftar = handphoneDAO.getUnitTersedia(kategori);
                SwingUtilities.invokeLater(() -> {
                    mapUnitTersedia.clear();
                    for (UnitHandphone u : daftar) {
                        mapUnitTersedia.put(u.getImei(), u);
                    }
                    if (unitDipilih != null && mapUnitTersedia.containsKey(unitDipilih.getImei())) {
                        unitDipilih = mapUnitTersedia.get(unitDipilih.getImei());
                        tampilkanGambarUnit(unitDipilih.getGambar());
                    }
                    sesuaikanLebarKolom(tabelUnitTersedia);
                });
            } catch (SQLException ignored) {
            }
        }, "CacheUnitTersedia");
        t.setDaemon(true);
        t.start();
    }

    private void pilihUnitDariTabel() {
        int row = tabelUnitTersedia.getSelectedRow();
        if (row < 0) {
            return;
        }

        DefaultTableModel m = (DefaultTableModel) tabelUnitTersedia.getModel();
        String imei = m.getValueAt(row, 0).toString();
        String merk = m.getValueAt(row, 1).toString();
        String tipe = m.getValueAt(row, 2).toString();
        String storage = m.getValueAt(row, 3).toString();
        String kategori = m.getValueAt(row, 4).toString();
        String fitur = m.getValueAt(row, 5).toString();
        double tarif = ((Number) m.getValueAt(row, 6)).doubleValue();
        String status = m.getValueAt(row, 7).toString();

        UnitHandphone dariCache = mapUnitTersedia.get(imei);
        if (dariCache != null) {
            unitDipilih = dariCache;
        } else if ("ULTRA_ZOOM".equals(kategori)) {
            unitDipilih = new HpUltraZoom(imei, merk, tipe, storage, tarif, "default_hp.png", status, fitur);
        } else {
            unitDipilih = new HpProVideo(imei, merk, tipe, storage, tarif, "default_hp.png", status, fitur);
        }

        lblUnitTerpilih.setText(merk + " " + tipe + " (" + storage + ")");
        lblUnitTerpilih.setForeground(Theme.TEXT_DARK);
        lblDetailUnit.setText(kategori + " • " + RUPIAH.format(tarif) + "/hari");
        tampilkanGambarUnit(unitDipilih.getGambar());

        hitungEstimasiBiaya();
    }

    private void tampilkanGambarUnit(String namaFile) {
        if (namaFile == null || namaFile.trim().isEmpty()) {
            lblGambarHp.setIcon(null);
            lblGambarHp.setText("Pilih Unit");
            return;
        }

        Image img = null;
        try {
            URL resource = getClass().getResource("/assets/" + namaFile);
            if (resource != null) {
                img = ImageIO.read(resource);
            }
            if (img == null) {
                String[] jalur = {
                        "src/assets/" + namaFile,
                        "assets/" + namaFile,
                        "GadgetLend-main/src/assets/" + namaFile,
                        "../src/assets/" + namaFile
                };
                for (String p : jalur) {
                    File f = new File(p);
                    if (f.exists()) {
                        img = ImageIO.read(f);
                        if (img != null) break;
                    }
                }
            }
        } catch (Exception ignored) {
        }

        if (img != null) {
            Image scaled = img.getScaledInstance(70, 70, Image.SCALE_SMOOTH);
            lblGambarHp.setIcon(new ImageIcon(scaled));
            lblGambarHp.setText("");
        } else {
            lblGambarHp.setIcon(null);
            lblGambarHp.setText("No Image");
        }
    }

    private double hitungBiayaAksesoris() {
        double total = 0;
        if (chkPowerbank.isSelected()) total += HARGA_POWERBANK;
        if (chkTripod.isSelected()) total += HARGA_TRIPOD;
        if (chkMic.isSelected()) total += HARGA_MIC;
        return total;
    }

    private String getPaketAksesorisText() {
        List<String> list = new ArrayList<>();
        if (chkPowerbank.isSelected()) list.add("Powerbank MagSafe");
        if (chkTripod.isSelected()) list.add("Tripod Konser");
        if (chkMic.isSelected()) list.add("Mic Wireless");
        if (list.isEmpty()) {
            return "Unit Saja";
        }
        String hasil = "+ " + String.join(", ", list);
        return hasil.length() > 60 ? hasil.substring(0, 60) : hasil;
    }

    private void hitungEstimasiBiaya() {
        int durasi = (Integer) spnDurasi.getValue();
        LocalDate tglSewa = LocalDate.now();
        lblTglSewa.setText(tglSewa.format(FORMAT_TGL));
        lblJatuhTempo.setText(tglSewa.plusDays(durasi).format(FORMAT_TGL));

        double biayaAksesoris = hitungBiayaAksesoris();
        lblBiayaAksesoris.setText(RUPIAH.format(biayaAksesoris));

        if (unitDipilih == null) {
            lblInfoTarif.setText("Pilih unit HP terlebih dahulu");
            lblEstimasiTotal.setText("Rp 0");
            return;
        }

        double total = unitDipilih.hitungBiayaSewa(durasi, biayaAksesoris);
        if (unitDipilih instanceof HpUltraZoom) {
            lblInfoTarif.setText(durasi >= 3
                    ? "Diskon 10% (Ultra Zoom >= 3 hari)"
                    : "Tarif normal (Diskon 10% min. 3 hari)");
        } else {
            lblInfoTarif.setText("Termasuk Asuransi Lensa Rp 15.000/hari");
        }

        lblEstimasiTotal.setText(RUPIAH.format(total));
    }

    private void bukaDialogCheckout() {
        if (unitDipilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih unit HP yang tersedia dari tabel terlebih dahulu!",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String nama = txtNamaPenyewa.getText().trim();
        String noHp = txtNoHp.getText().trim();
        String jaminan = (String) cmbJaminan.getSelectedItem();

        if (nama.isEmpty() || noHp.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama penyewa dan nomor HP wajib diisi!",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int durasi = (Integer) spnDurasi.getValue();
        LocalDate tglSewa = LocalDate.now();
        LocalDate tglJatuhTempo = tglSewa.plusDays(durasi);
        double biayaAksesoris = hitungBiayaAksesoris();
        double totalBiaya = unitDipilih.hitungBiayaSewa(durasi, biayaAksesoris);

        Penyewa penyewa = new Penyewa(0, nama, noHp, jaminan);
        TransaksiSewa trx = new TransaksiSewa(
                0,
                unitDipilih,
                penyewa,
                tglSewa,
                tglJatuhTempo,
                getPaketAksesorisText(),
                totalBiaya,
                0.0,
                "TUNAI",
                TransaksiDAO.STATUS_AKTIF);

        DialogCheckout dialog = new DialogCheckout(frame, trx);
        dialog.setVisible(true);

        if (dialog.isBerhasil()) {
            resetForm();
            muatDataUnit();
        }
    }

    public void resetForm() {
        unitDipilih = null;
        tabelUnitTersedia.clearSelection();
        lblUnitTerpilih.setText("Belum ada unit dipilih");
        lblUnitTerpilih.setForeground(Theme.DANGER);
        lblDetailUnit.setText("Klik unit pada tabel di samping");
        tampilkanGambarUnit(null);
        txtNamaPenyewa.setText("");
        txtNoHp.setText("");
        cmbJaminan.setSelectedIndex(0);
        spnDurasi.setValue(1);
        chkPowerbank.setSelected(false);
        chkTripod.setSelected(false);
        chkMic.setSelected(false);
        hitungEstimasiBiaya();
    }
}
