import java.awt.*;
import javax.swing.*;

public class Main extends JFrame {
    private CardLayout cardLayout;
    private JPanel panelKonten;
    private JLabel lblStatusBar;

    private HalamanDashboard panelDashboard;
    private HalamanUnitHP panelUnitHP;
    private HalamanRental panelRental;
    private HalamanPengembalian panelKembali;

    private JButton btnDashboard;
    private JButton btnUnitHP;
    private JButton btnRental;
    private JButton btnKembali;

    public Main() {
        setTitle("GadgetLend v1.2 — Sistem Manajemen Rental HP (Java Swing)");
        setSize(1280, 760);
        setMinimumSize(new Dimension(1080, 680));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        setJMenuBar(buatMenuBar());
        add(buatSidebar(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        panelKonten = new JPanel(cardLayout);
        panelKonten.setBackground(Theme.BG);

        panelDashboard = new HalamanDashboard(this);
        panelUnitHP = new HalamanUnitHP(this);
        panelRental = new HalamanRental(this);
        panelKembali = new HalamanPengembalian(this);

        panelKonten.add(panelDashboard, "DASHBOARD");
        panelKonten.add(panelUnitHP, "UNIT_HP");
        panelKonten.add(panelRental, "RENTAL");
        panelKonten.add(panelKembali, "PENGEMBALIAN");

        add(panelKonten, BorderLayout.CENTER);
        add(buatStatusBar(), BorderLayout.SOUTH);

        pilihMenu("DASHBOARD", btnDashboard);
    }

    private JMenuBar buatMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(Color.WHITE);
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_LIGHT));

        JMenu mFile = new JMenu("File");
        JMenuItem itemKeluar = new JMenuItem("Keluar");
        itemKeluar.addActionListener(e -> dispose());
        mFile.add(itemKeluar);

        JMenu mMaster = new JMenu("Data Master");
        JMenuItem itemUnit = new JMenuItem("Katalog / Unit HP");
        itemUnit.addActionListener(e -> pilihMenu("UNIT_HP", btnUnitHP));
        mMaster.add(itemUnit);

        JMenu mTransaksi = new JMenu("Transaksi");
        JMenuItem itemSewa = new JMenuItem("Transaksi Sewa");
        JMenuItem itemKembali = new JMenuItem("Pengembalian Unit");
        itemSewa.addActionListener(e -> pilihMenu("RENTAL", btnRental));
        itemKembali.addActionListener(e -> pilihMenu("PENGEMBALIAN", btnKembali));
        mTransaksi.add(itemSewa);
        mTransaksi.add(itemKembali);

        JMenu mLaporan = new JMenu("Laporan");
        JMenuItem itemDash = new JMenuItem("Dashboard & Laporan");
        itemDash.addActionListener(e -> pilihMenu("DASHBOARD", btnDashboard));
        mLaporan.add(itemDash);

        menuBar.add(mFile);
        menuBar.add(mMaster);
        menuBar.add(mTransaksi);
        menuBar.add(mLaporan);
        menuBar.add(new JMenu("Pengaturan"));
        menuBar.add(new JMenu("Bantuan"));

        return menuBar;
    }

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.PRIMARY);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 14, 14, 14));

        JLabel lblBrand = new JLabel("GadgetLend");
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBrand.setBorder(BorderFactory.createEmptyBorder(0, 6, 20, 0));
        sidebar.add(lblBrand, BorderLayout.NORTH);

        JPanel daftarMenu = new JPanel();
        daftarMenu.setLayout(new BoxLayout(daftarMenu, BoxLayout.Y_AXIS));
        daftarMenu.setOpaque(false);

        btnDashboard = buatTombolNav("Dashboard");
        btnUnitHP = buatTombolNav("Katalog HP");
        btnRental = buatTombolNav("Transaksi Sewa");
        btnKembali = buatTombolNav("Pengembalian");

        btnDashboard.addActionListener(e -> pilihMenu("DASHBOARD", btnDashboard));
        btnUnitHP.addActionListener(e -> pilihMenu("UNIT_HP", btnUnitHP));
        btnRental.addActionListener(e -> pilihMenu("RENTAL", btnRental));
        btnKembali.addActionListener(e -> pilihMenu("PENGEMBALIAN", btnKembali));

        for (JButton btn : new JButton[]{btnDashboard, btnUnitHP, btnRental, btnKembali}) {
            daftarMenu.add(btn);
            daftarMenu.add(Box.createVerticalStrut(6));
        }
        sidebar.add(daftarMenu, BorderLayout.CENTER);

        JPanel panelAdmin = new JPanel(new BorderLayout());
        panelAdmin.setOpaque(false);
        panelAdmin.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(51, 65, 85)),
                BorderFactory.createEmptyBorder(12, 6, 2, 6)
        ));
        JLabel lblAdmin = new JLabel("Admin: Budi Santoso");
        lblAdmin.setForeground(new Color(203, 213, 225));
        lblAdmin.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panelAdmin.add(lblAdmin, BorderLayout.CENTER);

        sidebar.add(panelAdmin, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton buatTombolNav(String teks) {
        JButton btn = new JButton(teks);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(new Color(203, 213, 225));
        btn.setBackground(Theme.PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        return btn;
    }

    private JPanel buatStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(Color.WHITE);
        statusBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));

        lblStatusBar = new JLabel("Database Terhubung  |  Versi 1.2.0  |  Sistem Rental HP");
        lblStatusBar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStatusBar.setForeground(Theme.TEXT_MUTED);
        statusBar.add(lblStatusBar, BorderLayout.WEST);
        return statusBar;
    }

    private void pilihMenu(String halaman, JButton aktif) {
        for (JButton btn : new JButton[]{btnDashboard, btnUnitHP, btnRental, btnKembali}) {
            btn.setBackground(Theme.PRIMARY);
            btn.setForeground(new Color(203, 213, 225));
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        }
        aktif.setBackground(Theme.SIDEBAR_ACTIVE);
        aktif.setForeground(Color.WHITE);
        aktif.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pindahHalaman(halaman);
    }

    public void setInfoStatusBar(String teks) {
        if (lblStatusBar != null) {
            lblStatusBar.setText(teks);
        }
    }

    public void pindahHalaman(String namaHalaman) {
        cardLayout.show(panelKonten, namaHalaman);
        if ("DASHBOARD".equals(namaHalaman)) {
            panelDashboard.muatUlangData();
        } else if ("UNIT_HP".equals(namaHalaman)) {
            panelUnitHP.muatDataTabel();
        } else if ("RENTAL".equals(namaHalaman)) {
            panelRental.muatDataUnit();
        } else if ("PENGEMBALIAN".equals(namaHalaman)) {
            panelKembali.muatDataAktif();
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
