import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

public class HalamanUnitHP extends JPanel {
    private JTextField txtImei;
    private JTextField txtMerk;
    private JTextField txtTipe;
    private JTextField txtStorage;
    private JTextField txtFitur;
    private JTextField txtTarif;
    private JTextField txtGambar;
    private JComboBox<String> cmbKategori;
    private JComboBox<String> cmbStatus;
    private JTable tabelUnit;

    private Main frame;
    private HandphoneDAO handphoneDAO;
    private DefaultTableModel modelTabel;
    private JLabel lblFiturDinamis;

    public HalamanUnitHP(Main frame) {
        this.frame = frame;
        this.handphoneDAO = new HandphoneDAO();

        setLayout(new BorderLayout(15, 15));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblJudul = new JLabel("Manajemen Unit HP Konser");
        lblJudul.setFont(Theme.FONT_JUDUL);
        lblJudul.setForeground(Theme.TEXT_DARK);
        add(lblJudul, BorderLayout.NORTH);

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(Theme.CARD_BG);
        panelForm.setPreferredSize(new Dimension(360, 0));
        panelForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 5, 6, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        txtImei = new JTextField(18);
        txtMerk = new JTextField(18);
        txtTipe = new JTextField(18);
        txtStorage = new JTextField(18);
        cmbKategori = new JComboBox<>(new String[]{"ULTRA_ZOOM", "PRO_VIDEO"});
        txtFitur = new JTextField(18);
        txtTarif = new JTextField(18);
        txtGambar = new JTextField("default_hp.png", 10);
        txtGambar.setEditable(false);
        cmbStatus = new JComboBox<>(new String[]{"TERSEDIA", "DISEWA", "SERVIS"});

        lblFiturDinamis = new JLabel("Kemampuan Zoom:");
        lblFiturDinamis.setFont(Theme.FONT_NORMAL);

        cmbKategori.addActionListener(e -> {
            String kat = (String) cmbKategori.getSelectedItem();
            if ("ULTRA_ZOOM".equals(kat)) {
                lblFiturDinamis.setText("Kemampuan Zoom:");
            } else {
                lblFiturDinamis.setText("Fitur Video:");
            }
        });

        JPanel panelUpload = new JPanel(new BorderLayout(5, 0));
        panelUpload.setOpaque(false);
        JButton btnPilihFoto = new JButton("Pilih Foto");
        Theme.styleButton(btnPilihFoto, Theme.PRIMARY);
        btnPilihFoto.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File fileAsal = chooser.getSelectedFile();
                String namaFile = fileAsal.getName();
                File folderAssets = new File("src/assets");
                if (!folderAssets.exists()) {
                    folderAssets.mkdirs();
                }
                try {
                    Files.copy(fileAsal.toPath(), new File(folderAssets, namaFile).toPath(), StandardCopyOption.REPLACE_EXISTING);
                    txtGambar.setText(namaFile);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Gagal menyalin gambar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        panelUpload.add(txtGambar, BorderLayout.CENTER);
        panelUpload.add(btnPilihFoto, BorderLayout.EAST);

        tambahBarisForm(panelForm, gbc, 0, "Nomor IMEI:", txtImei);
        tambahBarisForm(panelForm, gbc, 1, "Merk HP:", txtMerk);
        tambahBarisForm(panelForm, gbc, 2, "Tipe HP:", txtTipe);
        tambahBarisForm(panelForm, gbc, 3, "Storage:", txtStorage);
        tambahBarisForm(panelForm, gbc, 4, "Kategori:", cmbKategori);
        tambahBarisForm(panelForm, gbc, 5, lblFiturDinamis, txtFitur);
        tambahBarisForm(panelForm, gbc, 6, "Tarif / Hari (Rp):", txtTarif);
        tambahBarisForm(panelForm, gbc, 7, "Foto Unit HP:", panelUpload);
        tambahBarisForm(panelForm, gbc, 8, "Status Unit:", cmbStatus);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 10));
        panelTombol.setOpaque(false);

        JButton btnSimpan = new JButton("Simpan");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset");

        Theme.styleButton(btnSimpan, Theme.SUCCESS);
        Theme.styleButton(btnUbah, Theme.WARNING);
        Theme.styleButton(btnHapus, Theme.DANGER);
        Theme.styleButton(btnReset, Theme.PRIMARY);

        btnSimpan.addActionListener(e -> simpanUnit());
        btnUbah.addActionListener(e -> ubahUnit());
        btnHapus.addActionListener(e -> hapusUnit());
        btnReset.addActionListener(e -> resetForm());

        panelTombol.add(btnSimpan);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnReset);

        gbc.gridx = 0;
        gbc.gridy = 9;
        gbc.gridwidth = 2;
        panelForm.add(panelTombol, gbc);

        add(panelForm, BorderLayout.WEST);

        JPanel panelTabel = new JPanel(new BorderLayout(10, 10));
        panelTabel.setBackground(Theme.CARD_BG);
        panelTabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        String[] kolom = {"IMEI", "Merk", "Tipe HP", "Storage", "Kategori", "Spesialisasi", "Tarif/Hari","Gambar","Status"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelUnit = new JTable(modelTabel);
        tabelUnit.setFont(Theme.FONT_NORMAL);
        tabelUnit.setRowHeight(26);
        tabelUnit.getTableHeader().setFont(Theme.FONT_SUBJUDUL);

        tabelUnit.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tabelUnit.getSelectedRow();
                if (row >= 0) {
                    txtImei.setText(modelTabel.getValueAt(row, 0).toString());
                    txtImei.setEditable(false);
                    txtMerk.setText(modelTabel.getValueAt(row, 1).toString());
                    txtTipe.setText(modelTabel.getValueAt(row, 2).toString());
                    txtStorage.setText(modelTabel.getValueAt(row, 3).toString());
                    cmbKategori.setSelectedItem(modelTabel.getValueAt(row, 4).toString());
                    txtFitur.setText(modelTabel.getValueAt(row, 5).toString());
                    txtTarif.setText(modelTabel.getValueAt(row, 6).toString());
                    txtGambar.setText(modelTabel.getValueAt(row, 7).toString());
                    cmbStatus.setSelectedItem(modelTabel.getValueAt(row, 8).toString());
                }
            }
        });

        panelTabel.add(new JScrollPane(tabelUnit), BorderLayout.CENTER);
        add(panelTabel, BorderLayout.CENTER);

        muatDataTabel();
    }

    private void tambahBarisForm(JPanel panel, GridBagConstraints gbc, int baris, String teksLabel, java.awt.Component komp) {
        JLabel lbl = new JLabel(teksLabel);
        lbl.setFont(Theme.FONT_NORMAL);
        tambahBarisForm(panel, gbc, baris, lbl, komp);
    }

    private void tambahBarisForm(JPanel panel, GridBagConstraints gbc, int baris, JLabel lbl, java.awt.Component komp) {
        gbc.gridx = 0;
        gbc.gridy = baris;
        gbc.gridwidth = 1;
        gbc.weightx = 0.35;
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        komp.setFont(Theme.FONT_NORMAL);
        panel.add(komp, gbc);
    }

    public void muatDataTabel() {
        modelTabel.setRowCount(0);
        try {
            List<UnitHandphone> daftarUnit = handphoneDAO.getAllUnit();
            if (daftarUnit != null) {
                for (UnitHandphone hp : daftarUnit) {
                    modelTabel.addRow(new Object[]{
                        hp.getImei(),
                        hp.getMerk(),
                        hp.getTipeHp(),
                        hp.getStorage(),
                        hp.getKategori(),
                        hp.getFiturUnggulan(),
                        hp.getTarifPerHari(),
                        hp.getGambar(),
                        hp.getStatus()
                    });
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data unit HP: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private UnitHandphone buatObjekDariForm() {
        String imei = txtImei.getText().trim();
        String merk = txtMerk.getText().trim();
        String tipe = txtTipe.getText().trim();
        String storage = txtStorage.getText().trim();
        String fitur = txtFitur.getText().trim();
        String gambar = txtGambar.getText().trim();
        String kategori = (String) cmbKategori.getSelectedItem();
        String status = (String) cmbStatus.getSelectedItem();

        if (imei.isEmpty() || merk.isEmpty() || tipe.isEmpty() || storage.isEmpty() || fitur.isEmpty() || txtTarif.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        double tarif;
        try {
            tarif = Double.parseDouble(txtTarif.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Tarif per hari harus berupa angka!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        if ("Ultra Zoom".equals(kategori)) {
            return new HpUltraZoom(imei, merk, tipe, storage, tarif, gambar, status, fitur);
        } else {
            return new HpProVideo(imei, merk, tipe, storage, tarif, gambar, status, fitur);
        }
    }

    public void simpanUnit() {
        UnitHandphone hpBaru = buatObjekDariForm();
        if (hpBaru == null) return;

        try {
            if (handphoneDAO.tambahUnit(hpBaru)) {
                JOptionPane.showMessageDialog(this, "Unit HP berhasil ditambahkan!");
                muatDataTabel();
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan unit HP (pastikan IMEI belum terdaftar).", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan unit HP: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void ubahUnit() {
        UnitHandphone hpUpdate = buatObjekDariForm();
        if (hpUpdate == null) return;

        try {
            if (handphoneDAO.updateUnit(hpUpdate)) {
                JOptionPane.showMessageDialog(this, "Data unit HP berhasil diperbarui!");
                muatDataTabel();
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal memperbarui data unit HP.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memperbarui data unit HP: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void hapusUnit() {
        String imei = txtImei.getText().trim();
        if (imei.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih unit dari tabel atau masukkan IMEI yang akan dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus unit dengan IMEI: " + imei + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                if (handphoneDAO.hapusUnit(imei)) {
                    JOptionPane.showMessageDialog(this, "Unit HP berhasil dihapus!");
                    muatDataTabel();
                    resetForm();
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal menghapus unit HP (mungkin masih terkait transaksi).", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus unit HP: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void resetForm() {
        txtImei.setText("");
        txtImei.setEditable(true);
        txtMerk.setText("");
        txtTipe.setText("");
        txtStorage.setText("");
        txtFitur.setText("");
        txtTarif.setText("");
        txtGambar.setText("default_hp.png");
        cmbKategori.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
        tabelUnit.clearSelection();
    }
}
