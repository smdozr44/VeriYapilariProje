package form;

import model.Etkinlik;
import service.BasvuruManager;
import veriYapilari.EtkinlikBagliListe;
import veriYapilari.EtkinlikDugumu;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

public class EtkinlikSorguPaneli extends JPanel {

    private static final Color LACIVERT = new Color(23, 43, 77);
    private static final Color LACIVERT_HOVER = new Color(34, 62, 110);
    private static final Color ARKA_PLAN = new Color(238, 242, 247);
    private static final Color KENARLIK = new Color(212, 218, 228);
    private static final Color YAZI = new Color(50, 55, 65);
    private static final Color SOLUK = new Color(110, 118, 130);
    private static final Color KIRMIZI = new Color(190, 55, 55);
    private static final Color TURUNCU = new Color(230, 155, 45);
    private static final Color TURUNCU_HOVER = new Color(212, 138, 30);

    private final BasvuruManager basvuruManager;
    private EtkinlikBagliListe gosterilenListe = new EtkinlikBagliListe();

    private final JTextField aramaField = new JTextField();
    private final JComboBox<String> turCombo = new JComboBox<>(
            new String[]{
                    "Tümü", "Seminer", "Konferans", "Eğitim",
                    "Sosyal Etkinlik", "Yarışma", "Workshop", "Diğer"
            }
    );
    private final JButton araButonu = new JButton("Etkinlik Ara");
    private final JButton tarihSiralaButonu = new JButton("Tarihe Göre Sırala");
    private final JButton dolulukSiralaButonu = new JButton("Doluluğa Göre Sırala");

    private final JLabel durumLabel = new JLabel(" ");
    private final DefaultListModel<String> sonucModel = new DefaultListModel<>();
    private final JList<String> sonucListesi = new JList<>(sonucModel);

    private final CardLayout detayKartlari = new CardLayout();
    private final JPanel detayIcerik = new JPanel(detayKartlari);
    private final JLabel mesajLabel = new JLabel("", SwingConstants.CENTER);

    private final JLabel adLabel = new JLabel();
    private final JLabel turDeger = new JLabel();
    private final JLabel tarihDeger = new JLabel();
    private final JLabel konumDeger = new JLabel();
    private final JLabel kontenjanDeger = new JLabel();
    private final JTextArea aciklamaDeger = new JTextArea();

    public EtkinlikSorguPaneli(BasvuruManager basvuruManager) {
        this.basvuruManager = basvuruManager;
        arayuzuOlustur();
        verileriYenile();
    }

    private void arayuzuOlustur() {
        setLayout(new BorderLayout());
        setBackground(ARKA_PLAN);
        add(baslikPaneli(), BorderLayout.NORTH);

        JPanel govde = new JPanel(new BorderLayout(20, 0));
        govde.setBackground(ARKA_PLAN);
        govde.setBorder(BorderFactory.createEmptyBorder(16, 20, 20, 20));
        govde.add(aramaPaneli(), BorderLayout.WEST);
        govde.add(detayPaneli(), BorderLayout.CENTER);
        add(govde, BorderLayout.CENTER);

        araButonu.addActionListener(e -> etkinlikAra());
        aramaField.addActionListener(e -> etkinlikAra());
        turCombo.addActionListener(e -> etkinlikAra());

        tarihSiralaButonu.addActionListener(e -> {
            gosterilenListe.tariheGoreSirala();
            listeyiDoldur();
        });

        dolulukSiralaButonu.addActionListener(e -> {
            gosterilenListe.dolulukOraninaGoreSirala();
            listeyiDoldur();
        });

        sonucListesi.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                secilenEtkinligiGoster();
            }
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

        JLabel altBaslik = new JLabel("Etkinlik Arama, Tarih ve Doluluk Sıralaması");
        altBaslik.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        altBaslik.setForeground(new Color(195, 210, 230));

        yaziPanel.add(baslik);
        yaziPanel.add(altBaslik);
        panel.add(yaziPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel aramaPaneli() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);
        panel.setPreferredSize(new Dimension(360, 0));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KENARLIK),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JPanel ust = new JPanel();
        ust.setOpaque(false);
        ust.setLayout(new BoxLayout(ust, BoxLayout.Y_AXIS));

        JLabel baslik = new JLabel("ETKİNLİK ARA & SIRALA");
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 18));
        baslik.setForeground(LACIVERT);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel adEtiket = new JLabel("Etkinlik Adı");
        adEtiket.setFont(new Font("Segoe UI", Font.BOLD, 13));
        adEtiket.setForeground(YAZI);
        adEtiket.setAlignmentX(Component.LEFT_ALIGNMENT);

        aramaField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        aramaField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KENARLIK),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        aramaField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        aramaField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel turEtiket = new JLabel("Etkinlik Türü");
        turEtiket.setFont(new Font("Segoe UI", Font.BOLD, 13));
        turEtiket.setForeground(YAZI);
        turEtiket.setAlignmentX(Component.LEFT_ALIGNMENT);

        turCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        turCombo.setBackground(Color.WHITE);
        turCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        turCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        butonStiliUygula(araButonu, LACIVERT, LACIVERT_HOVER);

        JPanel siralaPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        siralaPanel.setOpaque(false);
        siralaPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        siralaPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        butonStiliUygula(tarihSiralaButonu, TURUNCU, TURUNCU_HOVER);
        butonStiliUygula(dolulukSiralaButonu, TURUNCU, TURUNCU_HOVER);
        tarihSiralaButonu.setFont(new Font("Segoe UI", Font.BOLD, 12));
        dolulukSiralaButonu.setFont(new Font("Segoe UI", Font.BOLD, 12));
        siralaPanel.add(tarihSiralaButonu);
        siralaPanel.add(dolulukSiralaButonu);

        durumLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        durumLabel.setForeground(SOLUK);
        durumLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        ust.add(baslik);
        ust.add(Box.createVerticalStrut(14));
        ust.add(adEtiket);
        ust.add(Box.createVerticalStrut(6));
        ust.add(aramaField);
        ust.add(Box.createVerticalStrut(10));
        ust.add(turEtiket);
        ust.add(Box.createVerticalStrut(6));
        ust.add(turCombo);
        ust.add(Box.createVerticalStrut(12));
        ust.add(araButonu);
        ust.add(Box.createVerticalStrut(8));
        ust.add(siralaPanel);
        ust.add(Box.createVerticalStrut(8));
        ust.add(durumLabel);

        JLabel listeBaslik = new JLabel("Etkinlik Listesi");
        listeBaslik.setFont(new Font("Segoe UI", Font.BOLD, 13));
        listeBaslik.setForeground(YAZI);

        sonucListesi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sonucListesi.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sonucListesi.setFixedCellHeight(36);
        sonucListesi.setSelectionBackground(LACIVERT);
        sonucListesi.setSelectionForeground(Color.WHITE);
        sonucListesi.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel etiket = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                etiket.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    etiket.setBackground((index % 2 == 0) ? Color.WHITE : new Color(247, 249, 252));
                }
                return etiket;
            }
        });

        JScrollPane listeScroll = new JScrollPane(sonucListesi);
        listeScroll.setBorder(BorderFactory.createLineBorder(KENARLIK));

        JPanel orta = new JPanel(new BorderLayout(0, 8));
        orta.setOpaque(false);
        orta.add(listeBaslik, BorderLayout.NORTH);
        orta.add(listeScroll, BorderLayout.CENTER);

        panel.add(ust, BorderLayout.NORTH);
        panel.add(orta, BorderLayout.CENTER);
        return panel;
    }

    private void butonStiliUygula(JButton buton, Color normalRenk, Color hoverRenk) {
        buton.setBackground(normalRenk);
        buton.setForeground(Color.WHITE);
        buton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        buton.setFocusPainted(false);
        buton.setBorderPainted(false);
        buton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        buton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        buton.setPreferredSize(new Dimension(100, 36));
        buton.setAlignmentX(Component.LEFT_ALIGNMENT);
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

    private JPanel detayPaneli() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KENARLIK),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        JLabel baslik = new JLabel("ETKİNLİK BİLGİLERİ");
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 18));
        baslik.setForeground(LACIVERT);
        baslik.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        mesajLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        detayIcerik.setOpaque(false);
        detayIcerik.add(mesajLabel, "mesaj");
        detayIcerik.add(bilgiKarti(), "detay");

        panel.add(baslik, BorderLayout.NORTH);
        panel.add(detayIcerik, BorderLayout.CENTER);

        mesajGoster("Bir etkinlik seçin veya arama yapın.", SOLUK);
        return panel;
    }

    private JPanel bilgiKarti() {
        JPanel kart = new JPanel(new BorderLayout(0, 10));
        kart.setOpaque(false);

        JPanel ustAlan = new JPanel();
        ustAlan.setOpaque(false);
        ustAlan.setLayout(new BoxLayout(ustAlan, BoxLayout.Y_AXIS));

        adLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        adLabel.setForeground(LACIVERT);
        adLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel cizgi = new JPanel();
        cizgi.setBackground(TURUNCU);
        cizgi.setPreferredSize(new Dimension(60, 3));
        cizgi.setMaximumSize(new Dimension(60, 3));
        cizgi.setAlignmentX(Component.LEFT_ALIGNMENT);

        ustAlan.add(adLabel);
        ustAlan.add(Box.createVerticalStrut(10));
        ustAlan.add(cizgi);
        ustAlan.add(Box.createVerticalStrut(18));
        alanEkle(ustAlan, "Etkinlik Türü", turDeger);
        alanEkle(ustAlan, "Tarih", tarihDeger);
        alanEkle(ustAlan, "Konum", konumDeger);
        alanEkle(ustAlan, "Kontenjan ve Doluluk", kontenjanDeger);

        JLabel aciklamaBaslik = new JLabel("Açıklama");
        aciklamaBaslik.setFont(new Font("Segoe UI", Font.BOLD, 13));
        aciklamaBaslik.setForeground(SOLUK);

        aciklamaDeger.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        aciklamaDeger.setForeground(YAZI);
        aciklamaDeger.setBackground(new Color(248, 250, 252));
        aciklamaDeger.setEditable(false);
        aciklamaDeger.setLineWrap(true);
        aciklamaDeger.setWrapStyleWord(true);
        aciklamaDeger.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JScrollPane aciklamaScroll = new JScrollPane(aciklamaDeger);
        aciklamaScroll.setBorder(BorderFactory.createLineBorder(KENARLIK));

        JPanel aciklamaPanel = new JPanel(new BorderLayout(0, 6));
        aciklamaPanel.setOpaque(false);
        aciklamaPanel.add(aciklamaBaslik, BorderLayout.NORTH);
        aciklamaPanel.add(aciklamaScroll, BorderLayout.CENTER);

        kart.add(ustAlan, BorderLayout.NORTH);
        kart.add(aciklamaPanel, BorderLayout.CENTER);
        return kart;
    }

    private void alanEkle(JPanel hedef, String baslik, JLabel deger) {
        JLabel b = new JLabel(baslik);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(SOLUK);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);

        deger.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        deger.setForeground(YAZI);
        deger.setAlignmentX(Component.LEFT_ALIGNMENT);

        hedef.add(b);
        hedef.add(Box.createVerticalStrut(2));
        hedef.add(deger);
        hedef.add(Box.createVerticalStrut(14));
    }

    private void mesajGoster(String mesaj, Color renk) {
        mesajLabel.setText(mesaj);
        mesajLabel.setForeground(renk);
        detayKartlari.show(detayIcerik, "mesaj");
    }

    private EtkinlikBagliListe etkinlikleriListeyeYukle() {
        EtkinlikBagliListe liste = new EtkinlikBagliListe();
        ArrayList<Etkinlik> etkinlikler = basvuruManager.etkinlikleriVeBasvurulariYukle();
        for (Etkinlik e : etkinlikler) {
            liste.sonaEkle(e);
        }
        return liste;
    }

    public void verileriYenile() {
        etkinlikAra();
    }

    private void etkinlikAra() {
        String arananAd = aramaField.getText().trim();
        String secilenTur = turCombo.getSelectedItem().toString();

        EtkinlikBagliListe tumEtkinlikler = etkinlikleriListeyeYukle();
        gosterilenListe = tumEtkinlikler.adaVeTureGoreAra(arananAd, secilenTur);

        listeyiDoldur();
    }

    private void listeyiDoldur() {
        sonucModel.clear();

        if (gosterilenListe.bosMu()) {
            durumLabel.setText("0 etkinlik bulundu.");
            mesajGoster("Etkinlik bulunamadı.", KIRMIZI);
            return;
        }

        EtkinlikDugumu gecici = gosterilenListe.getBas();
        while (gecici != null) {
            Etkinlik e = gecici.getVeri();
            int yuzde = (int) Math.round(e.getDolulukOrani() * 100);
            sonucModel.addElement(e.getAd() + "  (" + e.getTarih() + " - %" + yuzde + ")");
            gecici = gecici.getSonraki();
        }

        durumLabel.setText(gosterilenListe.getBoyut() + " etkinlik listeleniyor.");
        sonucListesi.setSelectedIndex(0);
    }

    private void secilenEtkinligiGoster() {
        Etkinlik e = gosterilenListe.getir(sonucListesi.getSelectedIndex());
        if (e == null) {
            return;
        }

        int yuzde = (int) Math.round(e.getDolulukOrani() * 100);
        adLabel.setText(e.getAd());
        turDeger.setText(e.getTur());
        tarihDeger.setText(e.getTarih());
        konumDeger.setText(e.getKonum());
        kontenjanDeger.setText(
                e.getAsilKayitSayisi() + " / " + e.getKontenjan()
                        + " (%" + yuzde + " dolu)  |  Yedek: " + e.getYedekListesi().getBoyut()
        );
        aciklamaDeger.setText(e.getAciklama());
        aciklamaDeger.setCaretPosition(0);

        detayKartlari.show(detayIcerik, "detay");
    }
}