package form;

import model.Katilimci;
import service.BasvuruManager;
import veriTabani.KatilimciDosyaIslemleri;
import veriYapilari.KatilimciBagliListe;
import veriYapilari.KatilimciDugumu;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

public class KatilimciPaneli extends JPanel {

    private static final Color LACIVERT = new Color(23, 43, 77);
    private static final Color LACIVERT_HOVER = new Color(34, 62, 110);
    private static final Color ARKA_PLAN = new Color(238, 242, 247);
    private static final Color KENARLIK = new Color(212, 218, 228);
    private static final Color YAZI = new Color(55, 62, 75);
    private static final Color ZEBRA = new Color(247, 249, 252);
    private static final Color TURUNCU = new Color(230, 155, 45);
    private static final Color TURUNCU_HOVER = new Color(212, 138, 30);
    private static final Color KIRMIZI = new Color(190, 55, 55);
    private static final Color KIRMIZI_HOVER = new Color(165, 42, 42);

    private final KatilimciDosyaIslemleri dosyaIslemleri = new KatilimciDosyaIslemleri();
    private final BasvuruManager basvuruManager;

    private final JTextField noField = new JTextField();
    private final JTextField adSoyadField = new JTextField();
    private final JTextField bolumField = new JTextField();
    private final JTextField epostaField = new JTextField();

    private final JButton ekleButonu = new JButton("Katılımcı Ekle");
    private final JButton guncelleButonu = new JButton("Katılımcı Güncelle");
    private final JButton silButonu = new JButton("Katılımcı Sil");

    private final JTextField aramaField = new JTextField();
    private final JButton araButonu = new JButton("Numaraya Göre Ara");
    private final JButton tumunuGosterButonu = new JButton("Tümünü Göster");

    private DefaultTableModel tabloModel;
    private JTable katilimciTablosu;

    private int sonrakiID = 1;

    public KatilimciPaneli(BasvuruManager basvuruManager) {
        this.basvuruManager = basvuruManager;
        arayuzuOlustur();
        katilimcilariYukle();
    }

    private void arayuzuOlustur() {
        setLayout(new BorderLayout());
        setBackground(ARKA_PLAN);
        add(baslikPaneli(), BorderLayout.NORTH);

        JPanel govde = new JPanel(new BorderLayout(20, 0));
        govde.setBackground(ARKA_PLAN);
        govde.setBorder(BorderFactory.createEmptyBorder(16, 20, 20, 20));
        govde.add(formPaneli(), BorderLayout.WEST);
        govde.add(tabloPaneli(), BorderLayout.CENTER);
        add(govde, BorderLayout.CENTER);

        ekleButonu.addActionListener(e -> katilimciEkle());
        guncelleButonu.addActionListener(e -> katilimciGuncelle());
        silButonu.addActionListener(e -> katilimciSil());

        araButonu.addActionListener(e -> numarayaGoreAra());
        aramaField.addActionListener(e -> numarayaGoreAra());
        tumunuGosterButonu.addActionListener(e -> {
            aramaField.setText("");
            katilimcilariYukle();
        });
    }

    private JPanel baslikPaneli() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(LACIVERT);
        panel.setPreferredSize(new Dimension(0, 80));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, TURUNCU),
                BorderFactory.createEmptyBorder(12, 30, 10, 30)
        ));

        JPanel yaziPanel = new JPanel();
        yaziPanel.setOpaque(false);
        yaziPanel.setLayout(new BoxLayout(yaziPanel, BoxLayout.Y_AXIS));

        JLabel baslik = new JLabel("KAMPÜS ETKİNLİK YÖNETİM SİSTEMİ");
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 23));
        baslik.setForeground(Color.WHITE);

        JLabel altBaslik = new JLabel("Katılımcı Kayıt, Güncelleme ve Numara Sorgulama");
        altBaslik.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        altBaslik.setForeground(new Color(195, 210, 230));

        yaziPanel.add(baslik);
        yaziPanel.add(altBaslik);
        panel.add(yaziPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel formPaneli() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setPreferredSize(new Dimension(350, 0));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KENARLIK),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel baslik = new JLabel("KATILIMCI BİLGİLERİ");
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 18));
        baslik.setForeground(LACIVERT);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(baslik);
        panel.add(Box.createVerticalStrut(18));

        alanEkle(panel, "Katılımcı / Öğrenci No", noField, true);
        alanEkle(panel, "Ad Soyad", adSoyadField, false);
        alanEkle(panel, "Bölüm", bolumField, false);
        alanEkle(panel, "E-posta", epostaField, false);

        panel.add(Box.createVerticalStrut(10));
        butonEkle(panel, ekleButonu, LACIVERT, LACIVERT_HOVER);
        panel.add(Box.createVerticalStrut(10));
        butonEkle(panel, guncelleButonu, TURUNCU, TURUNCU_HOVER);
        panel.add(Box.createVerticalStrut(10));
        butonEkle(panel, silButonu, KIRMIZI, KIRMIZI_HOVER);

        return panel;
    }

    private void alanEkle(JPanel hedef, String etiketMetni, JTextField alan, boolean sadeceRakam) {
        JLabel etiket = new JLabel(etiketMetni);
        etiket.setFont(new Font("Segoe UI", Font.BOLD, 13));
        etiket.setForeground(YAZI);
        etiket.setAlignmentX(Component.LEFT_ALIGNMENT);

        alan.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        alan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KENARLIK),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        alan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        alan.setAlignmentX(Component.LEFT_ALIGNMENT);

        noktaliVirgulEngelle(alan, sadeceRakam);

        hedef.add(etiket);
        hedef.add(Box.createVerticalStrut(5));
        hedef.add(alan);
        hedef.add(Box.createVerticalStrut(12));
    }

    private void butonEkle(JPanel hedef, JButton buton, Color normalRenk, Color hoverRenk) {
        buton.setBackground(normalRenk);
        buton.setForeground(Color.WHITE);
        buton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        buton.setFocusPainted(false);
        buton.setBorderPainted(false);
        buton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        buton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        buton.setPreferredSize(new Dimension(100, 38));
        buton.setAlignmentX(Component.LEFT_ALIGNMENT);
        hoverEkle(buton, normalRenk, hoverRenk);
        hedef.add(buton);
    }

    private JPanel tabloPaneli() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KENARLIK),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JPanel ustArama = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        ustArama.setBackground(Color.WHITE);

        JLabel araEtiket = new JLabel("Katılımcı No:");
        araEtiket.setFont(new Font("Segoe UI", Font.BOLD, 13));
        araEtiket.setForeground(YAZI);

        aramaField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        aramaField.setPreferredSize(new Dimension(220, 32));
        aramaField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KENARLIK),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));

        butonStili(araButonu, LACIVERT, LACIVERT_HOVER);
        butonStili(tumunuGosterButonu, TURUNCU, TURUNCU_HOVER);

        ustArama.add(araEtiket);
        ustArama.add(aramaField);
        ustArama.add(araButonu);
        ustArama.add(tumunuGosterButonu);

        String[] sutunlar = {"ID", "Katılımcı No", "Ad Soyad", "Bölüm", "E-posta"};
        tabloModel = new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        katilimciTablosu = new JTable(tabloModel);
        katilimciTablosu.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        katilimciTablosu.setRowHeight(36);
        katilimciTablosu.setShowVerticalLines(false);
        katilimciTablosu.setGridColor(new Color(230, 235, 242));
        katilimciTablosu.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        katilimciTablosu.getTableHeader().setBackground(LACIVERT);
        katilimciTablosu.getTableHeader().setForeground(Color.WHITE);
        katilimciTablosu.getTableHeader().setPreferredSize(new Dimension(0, 38));
        katilimciTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        katilimciTablosu.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                c.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (isSelected) {
                    c.setBackground(LACIVERT);
                    c.setForeground(Color.WHITE);
                } else {
                    c.setBackground((row % 2 == 0) ? Color.WHITE : ZEBRA);
                    c.setForeground(new Color(45, 50, 60));
                }
                return c;
            }
        });

        katilimciTablosu.getColumnModel().getColumn(0).setMinWidth(0);
        katilimciTablosu.getColumnModel().getColumn(0).setMaxWidth(0);
        katilimciTablosu.getColumnModel().getColumn(0).setWidth(0);

        katilimciTablosu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                katilimciSec();
            }
        });

        JScrollPane scroll = new JScrollPane(katilimciTablosu);
        scroll.setBorder(BorderFactory.createLineBorder(KENARLIK));
        scroll.getViewport().setBackground(Color.WHITE);

        panel.add(ustArama, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void butonStili(JButton buton, Color normalRenk, Color hoverRenk) {
        buton.setBackground(normalRenk);
        buton.setForeground(Color.WHITE);
        buton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        buton.setFocusPainted(false);
        buton.setBorderPainted(false);
        buton.setPreferredSize(new Dimension(170, 32));
        buton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        hoverEkle(buton, normalRenk, hoverRenk);
    }

    private void hoverEkle(JButton buton, Color normalRenk, Color hoverRenk) {
        buton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                buton.setBackground(hoverRenk);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                buton.setBackground(normalRenk);
            }
        });
    }

    private void noktaliVirgulEngelle(JTextComponent alan, boolean sadeceRakam) {
        ((AbstractDocument) alan.getDocument()).setDocumentFilter(new DocumentFilter() {
            private String temizle(String metin) {
                if (metin == null) return "";
                if (sadeceRakam) return metin.replaceAll("[^0-9]", "");
                return metin.replace(";", "");
            }

            @Override
            public void insertString(FilterBypass fb, int offset, String str, AttributeSet attr)
                    throws BadLocationException {
                replace(fb, offset, 0, str, attr);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                fb.replace(offset, length, temizle(text), attrs);
            }
        });
    }

    public void katilimcilariYukle() {
        tabloModel.setRowCount(0);
        for (String[] k : dosyaIslemleri.KatilimcilariOku()) {
            try {
                int id = Integer.parseInt(k[0]);
                tabloModel.addRow(new Object[]{id, k[1], k[2], k[3], k[4]});
                if (id >= sonrakiID) {
                    sonrakiID = id + 1;
                }
            } catch (NumberFormatException e) {
                System.out.println("Geçersiz katılımcı kaydı atlandı.");
            }
        }
    }

    private KatilimciBagliListe dosyadanBagliListeyeYukle() {
        KatilimciBagliListe liste = new KatilimciBagliListe();
        for (String[] k : dosyaIslemleri.KatilimcilariOku()) {
            try {
                liste.sonaEkle(Katilimci.satirdanOlustur(k));
            } catch (NumberFormatException e) {
                System.out.println("Geçersiz katılımcı satırı atlandı.");
            }
        }
        return liste;
    }

    private boolean numaraVarMi(String no, int haricId) {
        for (String[] k : dosyaIslemleri.KatilimcilariOku()) {
            int id = Integer.parseInt(k[0]);
            if (id != haricId && k[1].equals(no)) {
                return true;
            }
        }
        return false;
    }

    private void katilimciEkle() {
        String no = noField.getText().trim();
        String adSoyad = adSoyadField.getText().trim();
        String bolum = bolumField.getText().trim();
        String eposta = epostaField.getText().trim();

        if (no.isEmpty() || adSoyad.isEmpty() || bolum.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen Katılımcı No, Ad Soyad ve Bölüm alanlarını doldurun!");
            return;
        }

        if (numaraVarMi(no, -1)) {
            JOptionPane.showMessageDialog(this, "Bu katılımcı numarası zaten kayıtlı!");
            return;
        }

        dosyaIslemleri.KatilimciKaydet(sonrakiID + ";" + no + ";" + adSoyad + ";" + bolum + ";" + eposta);
        sonrakiID++;

        katilimcilariYukle();
        alanlariTemizle();
        JOptionPane.showMessageDialog(this, "Katılımcı başarıyla eklendi!");
    }

    private void katilimciGuncelle() {
        int seciliSatir = katilimciTablosu.getSelectedRow();
        if (seciliSatir == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen güncellenecek katılımcıyı seçiniz!");
            return;
        }

        int seciliId = Integer.parseInt(tabloModel.getValueAt(seciliSatir, 0).toString());
        String no = noField.getText().trim();
        String adSoyad = adSoyadField.getText().trim();
        String bolum = bolumField.getText().trim();
        String eposta = epostaField.getText().trim();

        if (no.isEmpty() || adSoyad.isEmpty() || bolum.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen zorunlu alanları doldurunuz!");
            return;
        }

        if (numaraVarMi(no, seciliId)) {
            JOptionPane.showMessageDialog(this, "Bu katılımcı numarası başka bir kayıtta kullanılıyor!");
            return;
        }

        ArrayList<String[]> tumKayitlar = dosyaIslemleri.KatilimcilariOku();
        for (String[] k : tumKayitlar) {
            if (Integer.parseInt(k[0]) == seciliId) {
                k[1] = no;
                k[2] = adSoyad;
                k[3] = bolum;
                k[4] = eposta;
                break;
            }
        }
        dosyaIslemleri.KatilimcilariKaydet(tumKayitlar);
        katilimcilariYukle();
        JOptionPane.showMessageDialog(this, "Katılımcı başarıyla güncellendi!");
    }

    private void katilimciSil() {
        int seciliSatir = katilimciTablosu.getSelectedRow();
        if (seciliSatir == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen silmek istediğiniz katılımcıyı seçin!");
            return;
        }

        int cevap = JOptionPane.showConfirmDialog(
                this,
                "Seçili katılımcıyı silmek istediğinize emin misiniz?\n(Aktif başvuruları iptal edilir ve yedeklerden sıradaki kişi asile alınır.)",
                "Katılımcı Sil",
                JOptionPane.YES_NO_OPTION
        );

        if (cevap == JOptionPane.YES_OPTION) {
            int silinenId = Integer.parseInt(tabloModel.getValueAt(seciliSatir, 0).toString());
            ArrayList<String[]> tumKayitlar = dosyaIslemleri.KatilimcilariOku();
            for (int i = tumKayitlar.size() - 1; i >= 0; i--) {
                if (Integer.parseInt(tumKayitlar.get(i)[0]) == silinenId) {
                    tumKayitlar.remove(i);
                }
            }
            dosyaIslemleri.KatilimcilariKaydet(tumKayitlar);
            basvuruManager.katilimciSilindigindeTemizle(silinenId);
            katilimcilariYukle();
            alanlariTemizle();
            JOptionPane.showMessageDialog(this, "Katılımcı başarıyla silindi!");
        }
    }

    private void katilimciSec() {
        int seciliSatir = katilimciTablosu.getSelectedRow();
        if (seciliSatir == -1) {
            return;
        }

        noField.setText(tabloModel.getValueAt(seciliSatir, 1).toString());
        adSoyadField.setText(tabloModel.getValueAt(seciliSatir, 2).toString());
        bolumField.setText(tabloModel.getValueAt(seciliSatir, 3).toString());
        epostaField.setText(tabloModel.getValueAt(seciliSatir, 4).toString());
    }

    private void numarayaGoreAra() {
        String aranan = aramaField.getText().trim();
        KatilimciBagliListe sonuc = dosyadanBagliListeyeYukle().numarayaGoreAra(aranan);

        tabloModel.setRowCount(0);
        KatilimciDugumu gecici = sonuc.getBas();
        while (gecici != null) {
            Katilimci k = gecici.getVeri();
            tabloModel.addRow(new Object[]{
                    k.getId(), k.getKatilimciNo(), k.getAdSoyad(), k.getBolum(), k.getEposta()
            });
            gecici = gecici.getSonraki();
        }
    }

    private void alanlariTemizle() {
        noField.setText("");
        adSoyadField.setText("");
        bolumField.setText("");
        epostaField.setText("");
    }
}