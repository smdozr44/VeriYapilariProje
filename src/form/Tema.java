package form;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class Tema {

    // Modern Renk Paleti (Slate + Indigo)
    public static final Color SIDEBAR_BG = new Color(15, 23, 42);       // #0F172A
    public static final Color SIDEBAR_HOVER = new Color(30, 41, 59);    // #1E293B
    public static final Color SIDEBAR_AKTIF = new Color(37, 99, 235);   // #2563EB
    public static final Color SIDEBAR_YAZI = new Color(203, 213, 225);  // #CBD5E1

    public static final Color ARKA_PLAN = new Color(241, 245, 249);     // #F1F5F9
    public static final Color KART_BG = Color.WHITE;
    public static final Color KENARLIK = new Color(226, 232, 240);      // #E2E8F0
    public static final Color KENARLIK_KOYU = new Color(203, 213, 225); // #CBD5E1

    public static final Color LACIVERT = new Color(30, 41, 59);         // #1E293B
    public static final Color MAVI = new Color(37, 99, 235);            // #2563EB
    public static final Color YESIL = new Color(5, 150, 105);           // #059669
    public static final Color TURUNCU = new Color(217, 119, 6);         // #D97706
    public static final Color KIRMIZI = new Color(220, 38, 38);         // #DC2626
    public static final Color GRI_BUTON = new Color(100, 116, 139);     // #64748B

    public static final Color YAZI_KOYU = new Color(15, 23, 42);        // #0F172A
    public static final Color YAZI_NORMAL = new Color(51, 65, 85);      // #334155
    public static final Color YAZI_SOLUK = new Color(100, 116, 139);    // #64748B

    public static final Color TABLO_ZEBRA = new Color(248, 250, 252);   // #F8FAFC
    public static final Color TABLO_SECIM_BG = new Color(219, 234, 254);// #DBEAFE
    public static final Color TABLO_SECIM_FG = new Color(30, 58, 138);  // #1E3A8A

    // Fontlar
    public static final String FONT_ADI = "Segoe UI";
    public static final Font FONT_BASLIK = new Font(FONT_ADI, Font.BOLD, 22);
    public static final Font FONT_ALT_BASLIK = new Font(FONT_ADI, Font.PLAIN, 13);
    public static final Font FONT_KART_BASLIK = new Font(FONT_ADI, Font.BOLD, 16);
    public static final Font FONT_ETIKET = new Font(FONT_ADI, Font.BOLD, 13);
    public static final Font FONT_NORMAL = new Font(FONT_ADI, Font.PLAIN, 13);
    public static final Font FONT_BUTON = new Font(FONT_ADI, Font.BOLD, 13);

    // Yuvarlak Köşeli Beyaz Kart Paneli
    public static class KartPanel extends JPanel {
        private final int radius;

        public KartPanel() {
            this(14);
        }

        public KartPanel(int radius) {
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(KART_BG);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);

            g2.setColor(KENARLIK);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Yuvarlak Doluluk Çubuğu (Her işletim sisteminde aynı görünür)
    public static class DolulukBar extends JPanel {
        private int yuzde = 0;

        public DolulukBar() {
            setOpaque(false);
            setPreferredSize(new Dimension(100, 12));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 12));
        }

        public void setYuzde(int yuzde) {
            this.yuzde = Math.max(0, Math.min(100, yuzde));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(226, 232, 240));
            g2.fillRoundRect(0, 0, w, h, h, h);

            int dolulukW = (int) Math.round((w * yuzde) / 100.0);
            if (dolulukW > 0) {
                Color barRenk;
                if (yuzde >= 100) {
                    barRenk = KIRMIZI;
                } else if (yuzde >= 75) {
                    barRenk = TURUNCU;
                } else {
                    barRenk = YESIL;
                }
                g2.setColor(barRenk);
                g2.fillRoundRect(0, 0, Math.max(dolulukW, h), h, h, h);
            }
            g2.dispose();
        }
    }

    // Hover Efektli Yuvarlak Buton
    public static JButton modernButon(String metin, Color renk) {
        Color hoverRenk = renk.darker();
        Color basiliRenk = hoverRenk.darker();

        JButton buton = new JButton(metin) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (!isEnabled()) {
                    g2.setColor(KENARLIK_KOYU);
                } else if (getModel().isPressed()) {
                    g2.setColor(basiliRenk);
                } else if (getModel().isRollover()) {
                    g2.setColor(hoverRenk);
                } else {
                    g2.setColor(renk);
                }

                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        buton.setForeground(Color.WHITE);
        buton.setFont(FONT_BUTON);
        buton.setContentAreaFilled(false);
        buton.setBorderPainted(false);
        buton.setFocusPainted(false);
        buton.setRolloverEnabled(true);
        buton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        buton.setMargin(new Insets(8, 16, 8, 16));
        return buton;
    }

    // Sayfa Üst Başlığı
    public static JPanel sayfaBasligi(String baslik, String altBaslik) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 0, 14, 0));

        JLabel baslikLbl = new JLabel(baslik);
        baslikLbl.setFont(FONT_BASLIK);
        baslikLbl.setForeground(YAZI_KOYU);

        JLabel altLbl = new JLabel(altBaslik);
        altLbl.setFont(FONT_ALT_BASLIK);
        altLbl.setForeground(YAZI_SOLUK);

        panel.add(baslikLbl);
        panel.add(Box.createVerticalStrut(3));
        panel.add(altLbl);
        return panel;
    }

    // Özet (KPI) Kartı
    public static JPanel ozetKarti(String baslik, JLabel degerLabel, Color vurguRenk) {
        KartPanel kart = new KartPanel(12);
        kart.setLayout(new BorderLayout(12, 0));
        kart.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel serit = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(vurguRenk);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                g2.dispose();
            }
        };
        serit.setOpaque(false);
        serit.setPreferredSize(new Dimension(4, 0));

        JPanel icerik = new JPanel();
        icerik.setOpaque(false);
        icerik.setLayout(new BoxLayout(icerik, BoxLayout.Y_AXIS));

        JLabel baslikLbl = new JLabel(baslik);
        baslikLbl.setFont(new Font(FONT_ADI, Font.BOLD, 12));
        baslikLbl.setForeground(YAZI_SOLUK);

        degerLabel.setFont(new Font(FONT_ADI, Font.BOLD, 22));
        degerLabel.setForeground(YAZI_KOYU);

        icerik.add(baslikLbl);
        icerik.add(Box.createVerticalStrut(4));
        icerik.add(degerLabel);

        kart.add(serit, BorderLayout.WEST);
        kart.add(icerik, BorderLayout.CENTER);
        return kart;
    }

    // Etiket Oluşturucu
    public static JLabel formEtiketi(String metin) {
        JLabel etiket = new JLabel(metin);
        etiket.setFont(FONT_ETIKET);
        etiket.setForeground(YAZI_NORMAL);
        etiket.setAlignmentX(Component.LEFT_ALIGNMENT);
        return etiket;
    }

    // Odaklanma (Focus) Efektli Metin Kutusu
    public static void alanStili(JTextField alan) {
        Border normal = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KENARLIK_KOYU, 1),
                new EmptyBorder(6, 10, 6, 10)
        );
        Border odakli = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MAVI, 2),
                new EmptyBorder(5, 9, 5, 9)
        );

        alan.setFont(FONT_NORMAL);
        alan.setForeground(YAZI_KOYU);
        alan.setBackground(Color.WHITE);
        alan.setBorder(normal);

        alan.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (alan.isEditable()) {
                    alan.setBorder(odakli);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                alan.setBorder(normal);
            }
        });
    }

    public static void comboStili(JComboBox<?> combo) {
        combo.setFont(FONT_NORMAL);
        combo.setBackground(Color.WHITE);
        combo.setForeground(YAZI_KOYU);
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                lbl.setBorder(new EmptyBorder(5, 8, 5, 8));
                return lbl;
            }
        });
    }

    // Modern Tablo Stili (Zebra Satırlar + Özel Başlık + Temiz Çizgiler)
    public static void tabloStiliUygula(JTable tablo) {
        tablo.setFont(FONT_NORMAL);
        tablo.setRowHeight(36);
        tablo.setShowVerticalLines(false);
        tablo.setShowHorizontalLines(true);
        tablo.setGridColor(KENARLIK);
        tablo.setIntercellSpacing(new Dimension(0, 1));
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablo.setFillsViewportHeight(true);
        tablo.setBackground(Color.WHITE);

        // Başlık Renderer
        JTableHeader header = tablo.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 38));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                lbl.setBackground(LACIVERT);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font(FONT_ADI, Font.BOLD, 12));
                lbl.setBorder(new EmptyBorder(0, 10, 0, 10));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setOpaque(true);
                return lbl;
            }
        });

        // Hücre Zebra Renderer
        tablo.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                lbl.setBorder(new EmptyBorder(0, 10, 0, 10));
                if (isSelected) {
                    lbl.setBackground(TABLO_SECIM_BG);
                    lbl.setForeground(TABLO_SECIM_FG);
                } else {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : TABLO_ZEBRA);
                    lbl.setForeground(YAZI_NORMAL);
                }
                return lbl;
            }
        });
    }

    public static void sutunGizle(JTable tablo, int sutunIndex) {
        tablo.getColumnModel().getColumn(sutunIndex).setMinWidth(0);
        tablo.getColumnModel().getColumn(sutunIndex).setMaxWidth(0);
        tablo.getColumnModel().getColumn(sutunIndex).setWidth(0);
    }

    public static void scrollStili(JScrollPane scroll) {
        scroll.setBorder(BorderFactory.createLineBorder(KENARLIK, 1));
        scroll.getViewport().setBackground(Color.WHITE);
    }
}
