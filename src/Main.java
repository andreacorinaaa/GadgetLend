import java.awt.*;
import javax.swing.*;

public class Main extends JFrame {
    private CardLayout cardLayout;
    private JPanel panelKonten;
    private HalamanDashboard panelDashboard;
    private HalamanUnitHP panelUnitHP;
    private HalamanRental panelRental;
    private HalamanPengembalian panelKembali;

    public Main() {
        setTitle("Sistem Rental HP Konser - Admin & Kasir");
        setSize(1200, 720);
        setMinimumSize(new Dimension(1024, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panelSidebar = new JPanel(new BorderLayout());
        panelSidebar.setBackground(Theme.PRIMARY);
        panelSidebar.setPreferredSize(new Dimension(230, getHeight()));
        panelSidebar.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JLabel lblBrand = new JLabel("<html><center>CONCERT CAM<br><small style='color:#94a3b8;'>Rental HP Konser</small></center></html>", SwingConstants.CENTER);
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBrand.setBorder(BorderFactory.createEmptyBorder(0, 0, 25, 0));
        panelSidebar.add(lblBrand, BorderLayout.NORTH);

        JPanel panelMenu = new JPanel(new GridLayout(6, 1, 0, 12));
        panelMenu.setOpaque(false);

        JButton btnDashboard = new JButton("Dashboard & Laporan");
        JButton btnUnitHP = new JButton("Manajemen Unit HP");
        JButton btnRental = new JButton("Transaksi Sewa");
        JButton btnKembali = new JButton("Pengembalian Unit");

        Theme.styleButton(btnDashboard, Theme.ACCENT);
        Theme.styleButton(btnUnitHP, new Color(51, 65, 85));
        Theme.styleButton(btnRental, new Color(51, 65, 85));
        Theme.styleButton(btnKembali, new Color(51, 65, 85));

        panelMenu.add(btnDashboard);
        panelMenu.add(btnUnitHP);
        panelMenu.add(btnRental);
        panelMenu.add(btnKembali);
        panelSidebar.add(panelMenu, BorderLayout.CENTER);

        JLabel lblFooter = new JLabel("Modul Admin • Wahyu", SwingConstants.CENTER);
        lblFooter.setForeground(new Color(148, 163, 184));
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        panelSidebar.add(lblFooter, BorderLayout.SOUTH);

        add(panelSidebar, BorderLayout.WEST);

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

        btnDashboard.addActionListener(e -> {
            resetWarnaMenu(btnDashboard, btnUnitHP, btnRental, btnKembali);
            btnDashboard.setBackground(Theme.ACCENT);
            pindahHalaman("DASHBOARD");
        });

        btnUnitHP.addActionListener(e -> {
            resetWarnaMenu(btnDashboard, btnUnitHP, btnRental, btnKembali);
            btnUnitHP.setBackground(Theme.ACCENT);
            pindahHalaman("UNIT_HP");
        });

        btnRental.addActionListener(e -> {
            resetWarnaMenu(btnDashboard, btnUnitHP, btnRental, btnKembali);
            btnRental.setBackground(Theme.ACCENT);
            pindahHalaman("RENTAL");
        });

        btnKembali.addActionListener(e -> {
            resetWarnaMenu(btnDashboard, btnUnitHP, btnRental, btnKembali);
            btnKembali.setBackground(Theme.ACCENT);
            pindahHalaman("PENGEMBALIAN");
        });

        pindahHalaman("DASHBOARD");
    }

    private void resetWarnaMenu(JButton... buttons) {
        for (JButton btn : buttons) {
            btn.setBackground(new Color(51, 65, 85));
        }
    }

    public void pindahHalaman(String namaHalaman) {
        cardLayout.show(panelKonten, namaHalaman);
        if ("DASHBOARD".equals(namaHalaman)) {
            panelDashboard.muatUlangData();
        } else if ("UNIT_HP".equals(namaHalaman)) {
            panelUnitHP.muatDataTabel();
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            new Main().setVisible(true);
        });
    }
}
