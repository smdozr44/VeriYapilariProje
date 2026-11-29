package Form;

import Model.Etkinlik;
import VeriTabani.EtkinlikDosyaIslemleri;
import VeriYapilari.EtkinlikBagliListe;
import VeriYapilari.EtkinlikDugumu;

import javax.swing.*;
import java.awt.*;

/**
 * Etkinlik sorgulama sekmesi.
 * Akis: etkinlikler.txt -> (EtkinlikDosyaIslemleri) -> bagli listeye yukle -> bagli listede ara -> goster
 */
public class EtkinlikSorguPaneli extends JPanel {

    // formUI ile ayni renk paleti
    private static final Color LACIVERT = new Color(23, 43, 77);
    private static final Color ACIK_GRI = new Color(240, 243, 247);
    private static final Color KENARLIK = new Color(200, 205, 215);
    private static final Color YAZI = new Color(50, 50, 50);
    private static final Color SOLUK = new Color(110, 115, 125);
    private static final Color KIRMIZI = new Color(190, 55, 55);
    private static final Color TURUNCU = new Color(230, 155, 45);

    private final EtkinlikDosyaIslemleri dosyaIslemleri = new EtkinlikDosyaIslemleri();

    // Arama sonucunda bulunan etkinlikler (tek yonlu bagli liste)
    private EtkinlikBagliListe bulunanlar = new EtkinlikBagliListe();

    // Sol taraf: arama
    private final JTextField aramaField = new JTextField();
    private final JButton araButonu = new JButton("Etkinlik Ara");
    private final JLabel durumLabel = new JLabel(" ");
    private final DefaultListModel<String> sonucModel = new DefaultListModel<>();
    private final JList<String> sonucListesi = new JList<>(sonucModel);

    // Sag taraf: sonuc (mesaj ya da etkinlik bilgileri)
    private final CardLayout detayKartlari = new CardLayout();
    private final JPanel detayIcerik = new JPanel(detayKartlari);
    private final JLabel mesajLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel adLabel = new JLabel();
    private final JLabel tarihDeger = new JLabel();
    private final JLabel konumDeger = new JLabel();
    private final JLabel kontenjanDeger = new JLabel();
    private final JTextArea aciklamaDeger = new JTextArea();

    public EtkinlikSorguPaneli() {
        arayuzuOlustur();
    }

    private void arayuzuOlustur() {
        setLayout(new BorderLayout());
        add(baslikPaneli(), BorderLayout.NORTH);

        JPanel govde = new JPanel(new BorderLayout(20, 0));
        govde.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        govde.add(aramaPaneli(), BorderLayout.WEST);
        govde.add(detayPaneli(), BorderLayout.CENTER);
        add(govde, BorderLayout.CENTER);

        // Olaylar
        araButonu.addActionListener(e -> etkinlikAra());
        aramaField.addActionListener(e -> etkinlikAra()); // Enter tusu

        sonucListesi.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                secilenEtkinligiGoster();
            }
        });
    }

    // ---------------- ARAYUZ PARCALARI ----------------

    private JPanel baslikPaneli() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(LACIVERT);
        panel.setPreferredSize(new Dimension(0, 100));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 30));

        JLabel baslik = new JLabel("KAMPÜS ETKİNLİK YÖNETİM SİSTEMİ");
        baslik.setFont(new Font("Arial", Font.BOLD, 25));
        baslik.setForeground(Color.WHITE);

        panel.add(baslik, BorderLayout.CENTER);
        return panel;
    }

    private JPanel aramaPaneli() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(ACIK_GRI);
        panel.setPreferredSize(new Dimension(350, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // ---- Ust: baslik, arama kutusu, buton ----
        JPanel ust = new JPanel();
        ust.setOpaque(false);
        ust.setLayout(new BoxLayout(ust, BoxLayout.Y_AXIS));

        JLabel baslik = new JLabel("ETKİNLİK ARA");
        baslik.setFont(new Font("Arial", Font.BOLD, 20));
        baslik.setForeground(LACIVERT);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel etiket = new JLabel("Etkinlik Adı");
        etiket.setFont(new Font("Arial", Font.BOLD, 15));
        etiket.setForeground(YAZI);
        etiket.setAlignmentX(Component.LEFT_ALIGNMENT);

        aramaField.setFont(new Font("Arial", Font.PLAIN, 15));
        aramaField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KENARLIK),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        aramaField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        aramaField.setAlignmentX(Component.LEFT_ALIGNMENT);

        araButonu.setBackground(LACIVERT);
        araButonu.setForeground(Color.WHITE);
        araButonu.setFont(new Font("Arial", Font.BOLD, 15));
        araButonu.setFocusPainted(false);
        araButonu.setBorderPainted(false);
        araButonu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        araButonu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        araButonu.setPreferredSize(new Dimension(100, 40));
        araButonu.setAlignmentX(Component.LEFT_ALIGNMENT);

        durumLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        durumLabel.setForeground(SOLUK);
        durumLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        ust.add(baslik);
        ust.add(Box.createVerticalStrut(20));
        ust.add(etiket);
        ust.add(Box.createVerticalStrut(8));
        ust.add(aramaField);
        ust.add(Box.createVerticalStrut(12));
        ust.add(araButonu);
        ust.add(Box.createVerticalStrut(10));
        ust.add(durumLabel);

        // ---- Orta: bulunan etkinlikler listesi ----
        JLabel listeBaslik = new JLabel("Bulunan Etkinlikler");
        listeBaslik.setFont(new Font("Arial", Font.BOLD, 15));
        listeBaslik.setForeground(YAZI);

        sonucListesi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sonucListesi.setFont(new Font("Arial", Font.PLAIN, 14));
        sonucListesi.setFixedCellHeight(34);
        sonucListesi.setSelectionBackground(LACIVERT);
        sonucListesi.setSelectionForeground(Color.WHITE);
        sonucListesi.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel etiket = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                etiket.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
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

    private JPanel detayPaneli() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel baslik = new JLabel("ETKİNLİK BİLGİLERİ");
        baslik.setFont(new Font("Arial", Font.BOLD, 20));
        baslik.setForeground(LACIVERT);
        baslik.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        mesajLabel.setFont(new Font("Arial", Font.BOLD, 16));

        detayIcerik.setOpaque(false);
        detayIcerik.add(mesajLabel, "mesaj");
        detayIcerik.add(bilgiKarti(), "detay");

        panel.add(baslik, BorderLayout.NORTH);
        panel.add(detayIcerik, BorderLayout.CENTER);

        mesajGoster("Bir etkinlik adı yazarak arama yapın.", SOLUK);
        return panel;
    }

    /** Bulunan etkinligin bilgilerinin gosterildigi kart. */
    private JPanel bilgiKarti() {
        JPanel kart = new JPanel(new BorderLayout(0, 10));
        kart.setOpaque(false);

        JPanel ustAlan = new JPanel();
        ustAlan.setOpaque(false);
        ustAlan.setLayout(new BoxLayout(ustAlan, BoxLayout.Y_AXIS));

        adLabel.setFont(new Font("Arial", Font.BOLD, 22));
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
        ustAlan.add(Box.createVerticalStrut(20));
        alanEkle(ustAlan, "Tarih", tarihDeger);
        alanEkle(ustAlan, "Konum", konumDeger);
        alanEkle(ustAlan, "Kontenjan", kontenjanDeger);

        // Aciklama (uzun olabilir, kendi alaninda kayar)
        JLabel aciklamaBaslik = new JLabel("Açıklama");
        aciklamaBaslik.setFont(new Font("Arial", Font.BOLD, 13));
        aciklamaBaslik.setForeground(SOLUK);

        aciklamaDeger.setFont(new Font("Arial", Font.PLAIN, 15));
        aciklamaDeger.setForeground(YAZI);
        aciklamaDeger.setEditable(false);
        aciklamaDeger.setLineWrap(true);
        aciklamaDeger.setWrapStyleWord(true);
        aciklamaDeger.setBorder(null);

        JScrollPane aciklamaScroll = new JScrollPane(aciklamaDeger);
        aciklamaScroll.setBorder(null);

        JPanel aciklamaPanel = new JPanel(new BorderLayout(0, 6));
        aciklamaPanel.setOpaque(false);
        aciklamaPanel.add(aciklamaBaslik, BorderLayout.NORTH);
        aciklamaPanel.add(aciklamaScroll, BorderLayout.CENTER);

        kart.add(ustAlan, BorderLayout.NORTH);
        kart.add(aciklamaPanel, BorderLayout.CENTER);
        return kart;
    }

    /** Kucuk gri baslik + altinda deger seklinde bir satir ekler. */
    private void alanEkle(JPanel hedef, String baslik, JLabel deger) {
        JLabel b = new JLabel(baslik);
        b.setFont(new Font("Arial", Font.BOLD, 13));
        b.setForeground(SOLUK);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);

        deger.setFont(new Font("Arial", Font.PLAIN, 17));
        deger.setForeground(YAZI);
        deger.setAlignmentX(Component.LEFT_ALIGNMENT);

        hedef.add(b);
        hedef.add(Box.createVerticalStrut(2));
        hedef.add(deger);
        hedef.add(Box.createVerticalStrut(16));
    }

    private void mesajGoster(String mesaj, Color renk) {
        mesajLabel.setText(mesaj);
        mesajLabel.setForeground(renk);
        detayKartlari.show(detayIcerik, "mesaj");
    }

    // ---------------- ARAMA MANTIGI ----------------

    /** Dosyadaki etkinlikleri bagli listeye yukler. */
    private EtkinlikBagliListe etkinlikleriListeyeYukle() {
        EtkinlikBagliListe liste = new EtkinlikBagliListe();

        for (String[] satir : dosyaIslemleri.EtkinlikleriOku()) {
            try {
                liste.sonaEkle(Etkinlik.satirdanOlustur(satir));
            } catch (NumberFormatException e) {
                System.out.println("Hatalı satır atlandı: " + String.join(";", satir));
            }
        }
        return liste;
    }

    private void etkinlikAra() {
        String aranan = aramaField.getText().trim();

        if (aranan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen aramak istediğiniz etkinlik adını yazın!");
            return;
        }

        // Her aramada dosya yeniden okunur; yonetim sekmesinden eklenenler de gelir.
        EtkinlikBagliListe tumEtkinlikler = etkinlikleriListeyeYukle();
        bulunanlar = tumEtkinlikler.adaGoreAra(aranan);

        sonucModel.clear();

        if (bulunanlar.bosMu()) {
            durumLabel.setText("0 etkinlik bulundu.");
            mesajGoster("Etkinlik bulunamadı.", KIRMIZI);
            return;
        }

        // Bagli listeyi bastan sona gezip adlari listeye yaz
        EtkinlikDugumu gecici = bulunanlar.getBas();
        while (gecici != null) {
            sonucModel.addElement(gecici.getVeri().getAd());
            gecici = gecici.getSonraki();
        }

        durumLabel.setText(bulunanlar.getBoyut() + " etkinlik bulundu.");
        sonucListesi.setSelectedIndex(0); // ilkini otomatik sec -> bilgileri gelir
    }

    /** Listeden secilen etkinligin bilgilerini sag tarafta gosterir. */
    private void secilenEtkinligiGoster() {
        Etkinlik e = bulunanlar.getir(sonucListesi.getSelectedIndex());

        if (e == null) {
            return;
        }

        adLabel.setText(e.getAd());
        tarihDeger.setText(e.getTarih());
        konumDeger.setText(e.getKonum());
        kontenjanDeger.setText(String.valueOf(e.getKontenjan()));
        aciklamaDeger.setText(e.getAciklama());
        aciklamaDeger.setCaretPosition(0);

        detayKartlari.show(detayIcerik, "detay");
    }
}