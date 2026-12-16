import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;

public class Theme {
    public static final Color PRIMARY = new Color(36, 37, 36);          
    public static final Color SIDEBAR_ACTIVE = new Color(56, 58, 56);   
    public static final Color SIDEBAR_HOVER = new Color(46, 48, 46);    
    public static final Color BG = new Color(246, 247, 249);           
    public static final Color ACCENT = new Color(37, 99, 235);          

    public static final Color SUCCESS = new Color(21, 128, 61);
    public static final Color SUCCESS_BG = new Color(220, 252, 231);
    public static final Color WARNING = new Color(180, 83, 9);
    public static final Color WARNING_BG = new Color(254, 243, 199);
    public static final Color DANGER = new Color(185, 28, 28);
    public static final Color DANGER_BG = new Color(254, 226, 226);

    public static final Color CARD_BG = Color.WHITE;
    public static final Color INPUT_BG = new Color(250, 251, 252);
    public static final Color BORDER_LIGHT = new Color(226, 232, 240);
    public static final Color BORDER_FOCUS = new Color(55, 65, 81);
    public static final Color TEXT_DARK = new Color(17, 24, 39);
    public static final Color TEXT_MUTED = new Color(107, 114, 128);

    public static final Font FONT_JUDUL = new Font("Segoe UI", Font.BOLD, 21);
    public static final Font FONT_SUBJUDUL = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);

    public static void styleButton(JButton btn, Color bg) {
        styleButton(btn, bg, Color.WHITE, null, 8);
    }

    public static void styleOutlineButton(JButton btn) {
        styleButton(btn, Color.WHITE, TEXT_DARK, BORDER_LIGHT, 8);
    }

    public static void styleButton(JButton btn, Color bg, Color fg, Color borderColor, int radius) {
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

        final Color normalBg = bg;
        final Color hoverBg = (borderColor != null) ? new Color(248, 250, 252) : bg.darker();
        final Color pressBg = (borderColor != null) ? new Color(241, 245, 249) : bg.darker().darker();

        btn.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                AbstractButton b = (AbstractButton) c;
                ButtonModel model = b.getModel();

                Color fill = normalBg;
                if (model.isPressed()) {
                    fill = pressBg;
                } else if (model.isRollover()) {
                    fill = hoverBg;
                }

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = c.getWidth();
                int h = c.getHeight();

                g2.setColor(fill);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, radius, radius));

                if (borderColor != null) {
                    g2.setColor(model.isRollover() ? BORDER_FOCUS : borderColor);
                    g2.setStroke(new BasicStroke(1.2f));
                    g2.draw(new RoundRectangle2D.Float(0.6f, 0.6f, w - 1.2f, h - 1.2f, radius, radius));
                }

                g2.dispose();
                super.paint(g, c);
            }
        });

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.repaint();
            }
        });
    }

    public static void styleCheckBox(JCheckBox chk) {
        chk.setOpaque(false);
        chk.setFont(FONT_NORMAL);
        chk.setForeground(TEXT_DARK);
        chk.setFocusPainted(false);
        chk.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chk.setIcon(new RoundedCheckIcon(false, false));
        chk.setSelectedIcon(new RoundedCheckIcon(true, false));
        chk.setRolloverIcon(new RoundedCheckIcon(false, true));
        chk.setRolloverSelectedIcon(new RoundedCheckIcon(true, true));
    }

    public static void styleTextField(JTextField txt) {
        txt.setFont(FONT_NORMAL);
        txt.setBackground(INPUT_BG);
        txt.setForeground(TEXT_DARK);
        txt.setCaretColor(TEXT_DARK);
        txt.setBorder(new RoundedLineBorder(BORDER_LIGHT, 8, 1.2f, new Insets(6, 10, 6, 10)));
    }

    public static <T> void styleComboBox(JComboBox<T> cmb) {
        cmb.setFont(FONT_NORMAL);
        cmb.setBackground(Color.WHITE);
        cmb.setForeground(TEXT_DARK);
        cmb.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cmb.setBorder(new RoundedLineBorder(BORDER_LIGHT, 8, 1.2f, new Insets(2, 6, 2, 6)));
        cmb.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton("▾");
                arrow.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                arrow.setForeground(TEXT_MUTED);
                arrow.setBackground(Color.WHITE);
                arrow.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                arrow.setFocusPainted(false);
                arrow.setContentAreaFilled(false);
                return arrow;
            }
        });
    }

    public static void styleBadge(JLabel badge, boolean positif) {
        badge.setOpaque(true);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setBorder(BorderFactory.createEmptyBorder(3, 9, 3, 9));
        if (positif) {
            badge.setBackground(SUCCESS_BG);
            badge.setForeground(SUCCESS);
        } else {
            badge.setBackground(DANGER_BG);
            badge.setForeground(DANGER);
        }
    }

    private static class RoundedCheckIcon implements Icon {
        private final boolean checked;
        private final boolean hover;
        private final int size = 18;

        RoundedCheckIcon(boolean checked, boolean hover) {
            this.checked = checked;
            this.hover = hover;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int r = 5;
            if (checked) {
                g2.setColor(hover ? PRIMARY.darker() : PRIMARY);
                g2.fill(new RoundRectangle2D.Float(x, y, size, size, r, r));

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + 4, y + 9, x + 7, y + 12);
                g2.drawLine(x + 7, y + 12, x + 13, y + 6);
            } else {
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(x, y, size, size, r, r));

                g2.setColor(hover ? BORDER_FOCUS : new Color(203, 213, 225));
                g2.setStroke(new BasicStroke(1.3f));
                g2.draw(new RoundRectangle2D.Float(x + 0.6f, y + 0.6f, size - 1.2f, size - 1.2f, r, r));
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    public static class RoundedLineBorder extends AbstractBorder {
        private final Color color;
        private final int radius;
        private final float thickness;
        private final Insets padding;

        public RoundedLineBorder(Color color, int radius, float thickness, Insets padding) {
            this.color = color;
            this.radius = radius;
            this.thickness = thickness;
            this.padding = padding;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c.isFocusOwner() ? BORDER_FOCUS : color);
            g2.setStroke(new BasicStroke(thickness));
            float off = thickness / 2f;
            g2.draw(new RoundRectangle2D.Float(x + off, y + off, width - thickness, height - thickness, radius, radius));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(
                    padding.top + Math.round(thickness),
                    padding.left + Math.round(thickness),
                    padding.bottom + Math.round(thickness),
                    padding.right + Math.round(thickness)
            );
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            Insets i = getBorderInsets(c);
            insets.set(i.top, i.left, i.bottom, i.right);
            return insets;
        }
    }
}
