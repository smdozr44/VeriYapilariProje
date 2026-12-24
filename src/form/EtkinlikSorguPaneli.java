package form;

import model.Etkinlik;
import service.BasvuruManager;
import veriYapilari.EtkinlikBST;
import veriYapilari.EtkinlikBagliListe;
import veriYapilari.EtkinlikDugumu;
import veriYapilari.EtkinlikHashTablosu;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;

public class EtkinlikSorguPaneli extends JPanel {

    private final BasvuruManager basvuruManager;
    private EtkinlikBagliListe gosterilenListe = new EtkinlikBagliListe();

    private final JTextField aramaField = new JTextField();
    private final JComboBox<String> turCombo = new JComboBox<>(
            new String[]{
                    "Tümü", "Seminer", "Konferans", "Eğitim",
                    "Sosyal Etkinlik", "Yarışma", "Workshop", "Diğer"
            }
    );
    private final JButton araButonu = Tema.modernButon("Etkinlik Ara", Tema.MAVI);
    private final JTextField idField = new JTextField();
    private final JButton idAraButonu = Tema.modernButon("ID ile Bul", Tema.LACIVERT);
    private final JButton tarihSiralaButonu = Tema.modernButon("Tarihe Göre Sırala", Tema.TURUNCU);
    private final JButton dolulukSiralaButonu = Tema.modernButon("Doluluğa Göre Sırala", Tema.LACIVERT);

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
    private final Tema.DolulukBar dolulukBar = new Tema.DolulukBar();
    private final JTextArea aciklamaDeger = new JTextArea();

    public EtkinlikSorguPaneli(BasvuruManager basvuruManager) {
        this.basvuruManager = basvuruManager;
        arayuzuOlustur();
        verileriYenile();
    }

    private void arayuzuOlustur() {
        setLayout(new BorderLayout(0, 14));
        setBackground(Tema.ARKA_PLAN);
        setBorder(new EmptyBorder(22, 24, 24, 24));

        add(
                Tema.sayfaBasligi(
                        "Etkinlik Sorgula & Sırala",
                        "Etkinlikleri ada veya türe göre filtreleyin, tarihe ya da doluluk oranına göre sıralayın"
                ),
                BorderLayout.NORTH
        );

        JPanel govde = new JPanel(new BorderLayout(18, 0));
        govde.setOpaque(false);
        govde.add(aramaPaneli(), BorderLayout.WEST);
        govde.add(detayPaneli(), BorderLayout.CENTER);
        add(govde, BorderLayout.CENTER);

        araButonu.addActionListener(e -> etkinlikAra());
        aramaField.addActionListener(e -> etkinlikAra());
        turCombo.addActionListener(e -> etkinlikAra());

        tarihSiralaButonu.addActionListener(e -> {
            EtkinlikBST bst = new EtkinlikBST();
            EtkinlikDugumu gecici = gosterilenListe.getBas();
            while (gecici != null) {
                bst.ekle(gecici.getVeri());
                gecici = gecici.getSonraki();
            }
            gosterilenListe = bst.tariheGoreSiraliListe();
            listeyiDoldur();
            durumLabel.setText(gosterilenListe.getBoyut()
                    + " etkinlik BST ile sıralandı (yükseklik: " + bst.yukseklik() + ").");
        });

        idAraButonu.addActionListener(e -> idIleEtkinlikAra());
        idField.addActionListener(e -> idIleEtkinlikAra());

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

    private JPanel aramaPaneli() {
        Tema.KartPanel kart = new Tema.KartPanel();
        kart.setPreferredSize(new Dimension(370, 0));
        kart.setLayout(new BorderLayout(0, 12));
        kart.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel ust = new JPanel();
        ust.setOpaque(false);
        ust.setLayout(new BoxLayout(ust, BoxLayout.Y_AXIS));

        JLabel baslik = new JLabel("ETKİNLİK ARA & SIRALA");
        baslik.setFont(Tema.FONT_KART_BASLIK);
        baslik.setForeground(Tema.YAZI_KOYU);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        Tema.alanStili(aramaField);
        aramaField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        aramaField.setAlignmentX(Component.LEFT_ALIGNMENT);

        Tema.comboStili(turCombo);
        turCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        turCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        araButonu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        araButonu.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel siralaPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        siralaPanel.setOpaque(false);
        siralaPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        siralaPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        tarihSiralaButonu.setFont(new Font(Tema.FONT_ADI, Font.BOLD, 12));
        dolulukSiralaButonu.setFont(new Font(Tema.FONT_ADI, Font.BOLD, 12));
        siralaPanel.add(tarihSiralaButonu);
        siralaPanel.add(dolulukSiralaButonu);

        Tema.alanStili(idField);
        idAraButonu.setFont(new Font(Tema.FONT_ADI, Font.BOLD, 12));
        idAraButonu.setPreferredSize(new Dimension(110, 34));

        JPanel idSatiri = new JPanel(new BorderLayout(8, 0));
        idSatiri.setOpaque(false);
        idSatiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        idSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);
        idSatiri.add(idField, BorderLayout.CENTER);
        idSatiri.add(idAraButonu, BorderLayout.EAST);

        durumLabel.setFont(new Font(Tema.FONT_ADI, Font.BOLD, 12));
        durumLabel.setForeground(Tema.YAZI_SOLUK);
        durumLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        ust.add(baslik);
        ust.add(Box.createVerticalStrut(14));
        ust.add(Tema.formEtiketi("Etkinlik Adı"));
        ust.add(Box.createVerticalStrut(5));
        ust.add(aramaField);
        ust.add(Box.createVerticalStrut(10));
        ust.add(Tema.formEtiketi("Etkinlik Türü"));
        ust.add(Box.createVerticalStrut(5));
        ust.add(turCombo);
        ust.add(Box.createVerticalStrut(12));
        ust.add(araButonu);
        ust.add(Box.createVerticalStrut(8));
        ust.add(siralaPanel);
        ust.add(Box.createVerticalStrut(12));
        ust.add(Tema.formEtiketi("Etkinlik ID (Hash Table)"));
        ust.add(Box.createVerticalStrut(5));
        ust.add(idSatiri);
        ust.add(Box.createVerticalStrut(10));
        ust.add(durumLabel);

        sonucListesi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sonucListesi.setFont(Tema.FONT_NORMAL);
        sonucListesi.setFixedCellHeight(40);
        sonucListesi.setSelectionBackground(Tema.TABLO_SECIM_BG);
        sonucListesi.setSelectionForeground(Tema.TABLO_SECIM_FG);
        sonucListesi.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel etiket = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                etiket.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.KENARLIK),
                        new EmptyBorder(0, 12, 0, 12)
                ));
                if (!isSelected) {
                    etiket.setBackground(index % 2 == 0 ? Color.WHITE : Tema.TABLO_ZEBRA);
                    etiket.setForeground(Tema.YAZI_NORMAL);
                }
                return etiket;
            }
        });

        JScrollPane listeScroll = new JScrollPane(sonucListesi);
        Tema.scrollStili(listeScroll);

        JPanel orta = new JPanel(new BorderLayout(0, 6));
        orta.setOpaque(false);
        orta.add(Tema.formEtiketi("Sonuç Listesi"), BorderLayout.NORTH);
        orta.add(listeScroll, BorderLayout.CENTER);

        kart.add(ust, BorderLayout.NORTH);
        kart.add(orta, BorderLayout.CENTER);
        return kart;
    }

    private JPanel detayPaneli() {
        Tema.KartPanel kart = new Tema.KartPanel();
        kart.setLayout(new BorderLayout());
        kart.setBorder(new EmptyBorder(22, 26, 22, 26));

        JLabel baslik = new JLabel("ETKİNLİK DETAYLARI");
        baslik.setFont(Tema.FONT_KART_BASLIK);
        baslik.setForeground(Tema.YAZI_KOYU);
        baslik.setBorder(new EmptyBorder(0, 0, 16, 0));

        mesajLabel.setFont(new Font(Tema.FONT_ADI, Font.BOLD, 16));

        detayIcerik.setOpaque(false);
        detayIcerik.add(mesajLabel, "mesaj");
        detayIcerik.add(bilgiKarti(), "detay");

        kart.add(baslik, BorderLayout.NORTH);
        kart.add(detayIcerik, BorderLayout.CENTER);

        mesajGoster("Bir etkinlik seçin veya arama yapın.", Tema.YAZI_SOLUK);
        return kart;
    }

    private JPanel bilgiKarti() {
        JPanel kart = new JPanel(new BorderLayout(0, 14));
        kart.setOpaque(false);

        JPanel ustAlan = new JPanel();
        ustAlan.setOpaque(false);
        ustAlan.setLayout(new BoxLayout(ustAlan, BoxLayout.Y_AXIS));

        adLabel.setFont(new Font(Tema.FONT_ADI, Font.BOLD, 24));
        adLabel.setForeground(Tema.YAZI_KOYU);
        adLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel cizgi = new JPanel();
        cizgi.setBackground(Tema.MAVI);
        cizgi.setPreferredSize(new Dimension(70, 4));
        cizgi.setMaximumSize(new Dimension(70, 4));
        cizgi.setAlignmentX(Component.LEFT_ALIGNMENT);

        ustAlan.add(adLabel);
        ustAlan.add(Box.createVerticalStrut(8));
        ustAlan.add(cizgi);
        ustAlan.add(Box.createVerticalStrut(20));

        // 2x2 Bilgi Kutucukları
        JPanel bilgiGrid = new JPanel(new GridLayout(2, 2, 14, 14));
        bilgiGrid.setOpaque(false);
        bilgiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        bilgiGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        bilgiGrid.add(bilgiKutusu("Etkinlik Türü", turDeger));
        bilgiGrid.add(bilgiKutusu("Tarih", tarihDeger));
        bilgiGrid.add(bilgiKutusu("Konum", konumDeger));
        bilgiGrid.add(kontenjanKutusu());

        ustAlan.add(bilgiGrid);

        // Açıklama Alanı
        JLabel aciklamaBaslik = new JLabel("AÇIKLAMA");
        aciklamaBaslik.setFont(new Font(Tema.FONT_ADI, Font.BOLD, 12));
        aciklamaBaslik.setForeground(Tema.YAZI_SOLUK);

        aciklamaDeger.setFont(new Font(Tema.FONT_ADI, Font.PLAIN, 14));
        aciklamaDeger.setForeground(Tema.YAZI_NORMAL);
        aciklamaDeger.setBackground(Tema.TABLO_ZEBRA);
        aciklamaDeger.setEditable(false);
        aciklamaDeger.setLineWrap(true);
        aciklamaDeger.setWrapStyleWord(true);
        aciklamaDeger.setBorder(new EmptyBorder(12, 14, 12, 14));

        JScrollPane aciklamaScroll = new JScrollPane(aciklamaDeger);
        Tema.scrollStili(aciklamaScroll);

        JPanel aciklamaPanel = new JPanel(new BorderLayout(0, 6));
        aciklamaPanel.setOpaque(false);
        aciklamaPanel.add(aciklamaBaslik, BorderLayout.NORTH);
        aciklamaPanel.add(aciklamaScroll, BorderLayout.CENTER);

        kart.add(ustAlan, BorderLayout.NORTH);
        kart.add(aciklamaPanel, BorderLayout.CENTER);
        return kart;
    }

    private JPanel bilgiKutusu(String baslik, JLabel deger) {
        JPanel kutu = new JPanel();
        kutu.setBackground(Tema.TABLO_ZEBRA);
        kutu.setLayout(new BoxLayout(kutu, BoxLayout.Y_AXIS));
        kutu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.KENARLIK),
                new EmptyBorder(10, 14, 10, 14)
        ));

        JLabel b = new JLabel(baslik.toUpperCase());
        b.setFont(new Font(Tema.FONT_ADI, Font.BOLD, 11));
        b.setForeground(Tema.YAZI_SOLUK);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);

        deger.setFont(new Font(Tema.FONT_ADI, Font.BOLD, 15));
        deger.setForeground(Tema.YAZI_KOYU);
        deger.setAlignmentX(Component.LEFT_ALIGNMENT);

        kutu.add(b);
        kutu.add(Box.createVerticalStrut(4));
        kutu.add(deger);
        return kutu;
    }

    private JPanel kontenjanKutusu() {
        JPanel kutu = bilgiKutusu("Kontenjan ve Doluluk", kontenjanDeger);
        dolulukBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        kutu.add(Box.createVerticalStrut(8));
        kutu.add(dolulukBar);
        return kutu;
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

    private void idIleEtkinlikAra() {
        String metin = idField.getText().trim();
        if (metin.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen bir etkinlik ID girin!");
            return;
        }

        int arananId;
        try {
            arananId = Integer.parseInt(metin);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID sadece rakam olmalıdır!");
            return;
        }

        EtkinlikBagliListe tumEtkinlikler = etkinlikleriListeyeYukle();
        EtkinlikHashTablosu hashTablosu = new EtkinlikHashTablosu(16);
        EtkinlikDugumu gecici = tumEtkinlikler.getBas();
        while (gecici != null) {
            hashTablosu.ekle(gecici.getVeri());
            gecici = gecici.getSonraki();
        }

        Etkinlik bulunan = hashTablosu.idIleBul(arananId);
        gosterilenListe = new EtkinlikBagliListe();
        if (bulunan != null) {
            gosterilenListe.sonaEkle(bulunan);
            listeyiDoldur();
            durumLabel.setText("ID " + arananId + " Hash Table ile bulundu.");
        } else {
            sonucModel.clear();
            durumLabel.setText("0 etkinlik bulundu.");
            mesajGoster("Bu ID'ye sahip etkinlik bulunamadı.", Tema.KIRMIZI);
        }
    }

    private void listeyiDoldur() {
        sonucModel.clear();

        if (gosterilenListe.bosMu()) {
            durumLabel.setText("0 etkinlik bulundu.");
            mesajGoster("Arama kriterlerine uygun etkinlik bulunamadı.", Tema.KIRMIZI);
            return;
        }

        EtkinlikDugumu gecici = gosterilenListe.getBas();
        while (gecici != null) {
            Etkinlik e = gecici.getVeri();
            int yuzde = (int) Math.round(e.getDolulukOrani() * 100);
            sonucModel.addElement(e.getAd() + "  (" + e.getTarih() + " • %" + yuzde + ")");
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
                        + " (%" + yuzde + ")  •  Yedek: " + e.getYedekListesi().getBoyut()
        );
        dolulukBar.setYuzde(yuzde);

        aciklamaDeger.setText(e.getAciklama().isEmpty() ? "Açıklama girilmemiş." : e.getAciklama());
        aciklamaDeger.setCaretPosition(0);

        detayKartlari.show(detayIcerik, "detay");
    }
}