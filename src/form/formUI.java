package form;

import model.Etkinlik;
import service.BasvuruManager;
import veriTabani.EtkinlikDosyaIslemleri;
import veriTabani.KatilimciDosyaIslemleri;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;

public class formUI {

    private static final String KART_ETKINLIK = "ETKINLIK";
    private static final String KART_SORGU = "SORGU";
    private static final String KART_KATILIMCI = "KATILIMCI";
    private static final String KART_BASVURU = "BASVURU";

    JFrame form = new JFrame();
    CardLayout icerikKartlari = new CardLayout();
    JPanel icerikAlani = new JPanel(icerikKartlari);
    JPanel yonetimPaneli = new JPanel();

    // Sol menü butonları
    private final ArrayList<SidebarButon> menuButonlari = new ArrayList<>();
    private String aktifKart = KART_ETKINLIK;

    // KPI etiketleri
    private final JLabel kpiEtkinlikLbl = new JLabel("0");
    private final JLabel kpiKatilimciLbl = new JLabel("0");
    private final JLabel kpiAsilLbl = new JLabel("0");
    private final JLabel kpiYedekLbl = new JLabel("0");

    // Form bileşenleri
    JTextField etkinlikIsimField = new JTextField();
    JTextField tarihField = new JTextField();
    JTextField konumField = new JTextField();
    JTextField kontenjanField = new JTextField();

    JButton takvimButonu = Tema.modernButon("Seç", Tema.MAVI);

    JComboBox<String> etkinlikTuruCombo = new JComboBox<>(
            new String[]{
                    "Seminer", "Konferans", "Eğitim",
                    "Sosyal Etkinlik", "Yarışma", "Workshop", "Diğer"
            }
    );

    JTextArea aciklamaArea = new JTextArea(3, 20);

    JButton ekleButonu = Tema.modernButon("Etkinlik Ekle", Tema.MAVI);
    JButton guncelleButonu = Tema.modernButon("Güncelle", Tema.TURUNCU);
    JButton silButonu = Tema.modernButon("Sil", Tema.KIRMIZI);
    JButton geriAlButonu = Tema.modernButon("Geri Al", Tema.YESIL);
    JButton istatistikButonu = Tema.modernButon("Tür Sayısı", Tema.LACIVERT);
    JButton temizleButonu = Tema.modernButon("Temizle", Tema.GRI_BUTON);

    // Stack (LIFO): en son silinen etkinlik ilk geri gelir
    Deque<Object[]> silinenler = new ArrayDeque<>();

    JTable etkinlikTablosu;
    DefaultTableModel tabloModel;

    // 8 basamaklı başlangıç ID'si (int sınırları içinde: 20260001, 20260002, ...)
    int sonrakiID = 20260001;

    LocalDate secilenTarih = LocalDate.now();
    DateTimeFormatter tarihFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    EtkinlikDosyaIslemleri dosyaIslemleri = new EtkinlikDosyaIslemleri();
    KatilimciDosyaIslemleri katilimciDosya = new KatilimciDosyaIslemleri();
    BasvuruManager basvuruManager = new BasvuruManager();

    EtkinlikSorguPaneli sorguPaneli;
    KatilimciPaneli katilimciPaneli;
    BasvuruPaneli basvuruPaneli;

    public void FormCalistir() {
        form.setTitle("Kampüs Etkinlik Yönetim Sistemi");
        form.setMinimumSize(new Dimension(1180, 740));
        form.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        form.setLayout(new BorderLayout());
        form.getContentPane().setBackground(Tema.ARKA_PLAN);

        // Pencere ikonu (src/ikon.png)
        try {
            java.net.URL ikonUrl = getClass().getResource("/ikon.png");
            if (ikonUrl != null) {
                form.setIconImage(new ImageIcon(ikonUrl).getImage());
            }
        } catch (Exception ignored) {
        }

        sorguPaneli = new EtkinlikSorguPaneli(basvuruManager);
        katilimciPaneli = new KatilimciPaneli(basvuruManager);
        basvuruPaneli = new BasvuruPaneli(basvuruManager);

        yonetimSayfasiniKur();

        icerikAlani.setBackground(Tema.ARKA_PLAN);
        icerikAlani.add(yonetimPaneli, KART_ETKINLIK);
        icerikAlani.add(sorguPaneli, KART_SORGU);
        icerikAlani.add(katilimciPaneli, KART_KATILIMCI);
        icerikAlani.add(basvuruPaneli, KART_BASVURU);

        form.add(sidebarOlustur(), BorderLayout.WEST);
        form.add(icerikAlani, BorderLayout.CENTER);

        sayfayaGec(KART_ETKINLIK);

        form.setExtendedState(JFrame.MAXIMIZED_BOTH);
        form.setLocationRelativeTo(null);
        form.setVisible(true);
    }

    private JPanel sidebarOlustur() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Tema.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(245, 0));

        // Üst Marka Alanı
        JPanel markaPanel = new JPanel();
        markaPanel.setOpaque(false);
        markaPanel.setLayout(new BoxLayout(markaPanel, BoxLayout.Y_AXIS));
        markaPanel.setBorder(new EmptyBorder(26, 22, 22, 22));

        JLabel projeKodu = new JLabel("VY-003");
        projeKodu.setFont(new Font(Tema.FONT_ADI, Font.BOLD, 11));
        projeKodu.setForeground(new Color(96, 165, 250));

        JLabel baslik = new JLabel("<html>Kampüs Etkinlik<br>Yönetim Sistemi</html>");
        baslik.setFont(new Font(Tema.FONT_ADI, Font.BOLD, 18));
        baslik.setForeground(Color.WHITE);

        markaPanel.add(projeKodu);
        markaPanel.add(Box.createVerticalStrut(6));
        markaPanel.add(baslik);

        // Menü Butonları
        JPanel menuPanel = new JPanel();
        menuPanel.setOpaque(false);
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBorder(new EmptyBorder(10, 12, 12, 12));

        JLabel menuBaslik = new JLabel("MENÜ");
        menuBaslik.setFont(new Font(Tema.FONT_ADI, Font.BOLD, 10));
        menuBaslik.setForeground(new Color(100, 116, 139));
        menuBaslik.setBorder(new EmptyBorder(0, 10, 10, 0));
        menuBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);
        menuPanel.add(menuBaslik);

        SidebarButon b1 = new SidebarButon("Etkinlik Yönetimi", KART_ETKINLIK);
        SidebarButon b2 = new SidebarButon("Sorgula & Sırala", KART_SORGU);
        SidebarButon b3 = new SidebarButon("Katılımcı Yönetimi", KART_KATILIMCI);
        SidebarButon b4 = new SidebarButon("Başvuru & Yedek", KART_BASVURU);

        for (SidebarButon b : new SidebarButon[]{b1, b2, b3, b4}) {
            menuButonlari.add(b);
            menuPanel.add(b);
            menuPanel.add(Box.createVerticalStrut(6));
        }

        // Alt Bilgi
        JLabel altBilgi = new JLabel("Veri Yapıları Projesi");
        altBilgi.setFont(new Font(Tema.FONT_ADI, Font.PLAIN, 11));
        altBilgi.setForeground(new Color(100, 116, 139));
        altBilgi.setBorder(new EmptyBorder(14, 22, 20, 22));

        sidebar.add(markaPanel, BorderLayout.NORTH);
        sidebar.add(menuPanel, BorderLayout.CENTER);
        sidebar.add(altBilgi, BorderLayout.SOUTH);
        return sidebar;
    }

    private void sayfayaGec(String kartAdi) {
        aktifKart = kartAdi;
        for (SidebarButon b : menuButonlari) {
            b.repaint();
        }
        icerikKartlari.show(icerikAlani, kartAdi);

        switch (kartAdi) {
            case KART_ETKINLIK:
                EtkinlikleriYukle();
                break;
            case KART_SORGU:
                sorguPaneli.verileriYenile();
                break;
            case KART_KATILIMCI:
                katilimciPaneli.katilimcilariYukle();
                break;
            case KART_BASVURU:
                basvuruPaneli.verileriYenile();
                break;
        }
    }

    private class SidebarButon extends JPanel {
        private final String kartAdi;
        private boolean hover = false;

        SidebarButon(String metin, String kartAdi) {
            this.kartAdi = kartAdi;
            setOpaque(false);
            setLayout(new BorderLayout());
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setPreferredSize(new Dimension(220, 44));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            JLabel lbl = new JLabel(metin);
            lbl.setFont(new Font(Tema.FONT_ADI, Font.BOLD, 13));
            lbl.setForeground(Tema.SIDEBAR_YAZI);
            lbl.setBorder(new EmptyBorder(0, 16, 0, 12));
            add(lbl, BorderLayout.CENTER);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    sayfayaGec(kartAdi);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            boolean aktif = aktifKart.equals(kartAdi);
            if (aktif) {
                g2.setColor(Tema.SIDEBAR_AKTIF);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            } else if (hover) {
                g2.setColor(Tema.SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }

            JLabel lbl = (JLabel) getComponent(0);
            lbl.setForeground(aktif || hover ? Color.WHITE : Tema.SIDEBAR_YAZI);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private void yonetimSayfasiniKur() {
        yonetimPaneli.setLayout(new BorderLayout(0, 14));
        yonetimPaneli.setBackground(Tema.ARKA_PLAN);
        yonetimPaneli.setBorder(new EmptyBorder(22, 24, 24, 24));

        JPanel ust = new JPanel(new BorderLayout(0, 10));
        ust.setOpaque(false);
        ust.add(
                Tema.sayfaBasligi(
                        "Etkinlik Yönetimi",
                        "Etkinlikleri ekleyin, güncelleyin veya silin. Değişiklikler tüm sekmelere anında yansır"
                ),
                BorderLayout.NORTH
        );

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.add(Tema.ozetKarti("Toplam Etkinlik", kpiEtkinlikLbl, Tema.MAVI));
        kpiGrid.add(Tema.ozetKarti("Toplam Katılımcı", kpiKatilimciLbl, Tema.YESIL));
        kpiGrid.add(Tema.ozetKarti("Asil Başvuru", kpiAsilLbl, Tema.LACIVERT));
        kpiGrid.add(Tema.ozetKarti("Yedek Kuyruğu", kpiYedekLbl, Tema.TURUNCU));
        ust.add(kpiGrid, BorderLayout.CENTER);

        JPanel govde = new JPanel(new BorderLayout(18, 0));
        govde.setOpaque(false);
        govde.add(formKartiOlustur(), BorderLayout.WEST);
        govde.add(tabloKartiOlustur(), BorderLayout.CENTER);

        yonetimPaneli.add(ust, BorderLayout.NORTH);
        yonetimPaneli.add(govde, BorderLayout.CENTER);

        TabloOlustur();
    }

    private JPanel formKartiOlustur() {
        Tema.KartPanel kart = new Tema.KartPanel();
        kart.setPreferredSize(new Dimension(360, 0));
        kart.setLayout(new BorderLayout());
        kart.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel ic = new JPanel();
        ic.setOpaque(false);
        ic.setLayout(new BoxLayout(ic, BoxLayout.Y_AXIS));

        JLabel baslik = new JLabel("ETKİNLİK BİLGİLERİ");
        baslik.setFont(Tema.FONT_KART_BASLIK);
        baslik.setForeground(Tema.YAZI_KOYU);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        Tema.alanStili(etkinlikIsimField);
        etkinlikIsimField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        etkinlikIsimField.setAlignmentX(Component.LEFT_ALIGNMENT);

        tarihField.setEditable(false);
        tarihField.setText(secilenTarih.format(tarihFormat));
        Tema.alanStili(tarihField);
        takvimButonu.setPreferredSize(new Dimension(72, 34));
        takvimButonu.addActionListener(e -> TakvimAc());

        JPanel tarihSatir = new JPanel(new BorderLayout(8, 0));
        tarihSatir.setOpaque(false);
        tarihSatir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        tarihSatir.setAlignmentX(Component.LEFT_ALIGNMENT);
        tarihSatir.add(tarihField, BorderLayout.CENTER);
        tarihSatir.add(takvimButonu, BorderLayout.EAST);

        Tema.comboStili(etkinlikTuruCombo);
        etkinlikTuruCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        etkinlikTuruCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        Tema.alanStili(konumField);
        konumField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        konumField.setAlignmentX(Component.LEFT_ALIGNMENT);

        Tema.alanStili(kontenjanField);
        kontenjanField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        kontenjanField.setAlignmentX(Component.LEFT_ALIGNMENT);

        aciklamaArea.setFont(Tema.FONT_NORMAL);
        aciklamaArea.setForeground(Tema.YAZI_KOYU);
        aciklamaArea.setLineWrap(true);
        aciklamaArea.setWrapStyleWord(true);
        aciklamaArea.setBorder(new EmptyBorder(6, 8, 6, 8));
        JScrollPane aciklamaScroll = new JScrollPane(aciklamaArea);
        Tema.scrollStili(aciklamaScroll);
        aciklamaScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
        aciklamaScroll.setPreferredSize(new Dimension(300, 74));
        aciklamaScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        KarakterFiltresiUygula(etkinlikIsimField, false);
        KarakterFiltresiUygula(konumField, false);
        KarakterFiltresiUygula(kontenjanField, true);
        KarakterFiltresiUygula(aciklamaArea, false);

        ekleButonu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        ekleButonu.setAlignmentX(Component.LEFT_ALIGNMENT);
        ekleButonu.addActionListener(e -> EtkinlikEkle());

        JPanel butonGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        butonGrid.setOpaque(false);
        butonGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));
        butonGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        guncelleButonu.addActionListener(e -> EtkinlikGuncelle());
        silButonu.addActionListener(e -> EtkinlikSil());
        geriAlButonu.addActionListener(e -> SilineniGeriAl());
        istatistikButonu.addActionListener(e -> TurIstatistigiGoster());

        butonGrid.add(guncelleButonu);
        butonGrid.add(istatistikButonu);
        butonGrid.add(silButonu);
        butonGrid.add(geriAlButonu);

        temizleButonu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        temizleButonu.setAlignmentX(Component.LEFT_ALIGNMENT);
        temizleButonu.addActionListener(e -> formuTemizle());

        ic.add(baslik);
        ic.add(Box.createVerticalStrut(12));
        ic.add(Tema.formEtiketi("Etkinlik Adı"));
        ic.add(Box.createVerticalStrut(4));
        ic.add(etkinlikIsimField);
        ic.add(Box.createVerticalStrut(9));
        ic.add(Tema.formEtiketi("Tarih"));
        ic.add(Box.createVerticalStrut(4));
        ic.add(tarihSatir);
        ic.add(Box.createVerticalStrut(9));
        ic.add(Tema.formEtiketi("Etkinlik Türü"));
        ic.add(Box.createVerticalStrut(4));
        ic.add(etkinlikTuruCombo);
        ic.add(Box.createVerticalStrut(9));
        ic.add(Tema.formEtiketi("Konum"));
        ic.add(Box.createVerticalStrut(4));
        ic.add(konumField);
        ic.add(Box.createVerticalStrut(9));
        ic.add(Tema.formEtiketi("Kontenjan"));
        ic.add(Box.createVerticalStrut(4));
        ic.add(kontenjanField);
        ic.add(Box.createVerticalStrut(9));
        ic.add(Tema.formEtiketi("Açıklama"));
        ic.add(Box.createVerticalStrut(4));
        ic.add(aciklamaScroll);
        ic.add(Box.createVerticalStrut(12));
        ic.add(ekleButonu);
        ic.add(Box.createVerticalStrut(8));
        ic.add(butonGrid);
        ic.add(Box.createVerticalStrut(8));
        ic.add(temizleButonu);

        JScrollPane formScroll = new JScrollPane(ic);
        formScroll.setBorder(null);
        formScroll.setOpaque(false);
        formScroll.getViewport().setOpaque(false);
        kart.add(formScroll, BorderLayout.CENTER);
        return kart;
    }

    private JPanel tabloKartiOlustur() {
        Tema.KartPanel kart = new Tema.KartPanel();
        kart.setLayout(new BorderLayout(0, 10));
        kart.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel baslik = new JLabel("KAYITLI ETKİNLİKLER");
        baslik.setFont(Tema.FONT_KART_BASLIK);
        baslik.setForeground(Tema.YAZI_KOYU);

        String[] sutunlar = {
                "ID", "Etkinlik Adı", "Tarih", "Etkinlik Türü", "Konum", "Kontenjan", "Açıklama"
        };

        tabloModel = new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        etkinlikTablosu = new JTable(tabloModel);
        Tema.tabloStiliUygula(etkinlikTablosu);

        JScrollPane tabloScroll = new JScrollPane(etkinlikTablosu);
        Tema.scrollStili(tabloScroll);

        kart.add(baslik, BorderLayout.NORTH);
        kart.add(tabloScroll, BorderLayout.CENTER);
        return kart;
    }

    public void TabloOlustur() {
        // ID sütunu artık GÖRÜNÜR (8 basamaklı ID için uygun genişlik)
        etkinlikTablosu.getColumnModel().getColumn(0).setMinWidth(90);
        etkinlikTablosu.getColumnModel().getColumn(0).setPreferredWidth(100);
        etkinlikTablosu.getColumnModel().getColumn(0).setMaxWidth(125);

        etkinlikTablosu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                EtkinlikSec();
            }
        });

        EtkinlikleriYukle();
    }

    private void ozetKartlariniGuncelle() {
        ArrayList<Etkinlik> etkinlikler = basvuruManager.etkinlikleriVeBasvurulariYukle();
        int asilToplam = 0;
        int yedekToplam = 0;
        for (Etkinlik e : etkinlikler) {
            asilToplam += e.getAsilKayitSayisi();
            yedekToplam += e.getYedekListesi().getBoyut();
        }
        kpiEtkinlikLbl.setText(String.valueOf(tabloModel.getRowCount()));
        kpiKatilimciLbl.setText(String.valueOf(katilimciDosya.KatilimcilariOku().size()));
        kpiAsilLbl.setText(String.valueOf(asilToplam));
        kpiYedekLbl.setText(String.valueOf(yedekToplam));
    }

    // HashSet: aynı ad ve tarihte ikinci kaydı engeller
    public boolean KayitVarMi(String isim, String tarih, int haricSatir) {
        Locale tr = new Locale("tr", "TR");
        HashSet<String> mevcutlar = new HashSet<>();
        for (int i = 0; i < tabloModel.getRowCount(); i++) {
            if (i != haricSatir) {
                String ad = tabloModel.getValueAt(i, 1).toString().toLowerCase(tr);
                mevcutlar.add(ad + "|" + tabloModel.getValueAt(i, 2));
            }
        }
        return mevcutlar.contains(isim.toLowerCase(tr) + "|" + tarih);
    }

    // HashMap: etkinlik türü -> etkinlik sayısı
    public void TurIstatistigiGoster() {
        HashMap<String, Integer> sayilar = new HashMap<>();
        for (int i = 0; i < tabloModel.getRowCount(); i++) {
            sayilar.merge(tabloModel.getValueAt(i, 3).toString(), 1, Integer::sum);
        }

        if (sayilar.isEmpty()) {
            JOptionPane.showMessageDialog(form, "Kayıtlı etkinlik yok!");
            return;
        }

        StringBuilder mesaj = new StringBuilder();
        for (Map.Entry<String, Integer> kayit : sayilar.entrySet()) {
            mesaj.append(kayit.getKey()).append(": ").append(kayit.getValue()).append("\n");
        }
        JOptionPane.showMessageDialog(form, mesaj.toString(), "Tür Sayısı", JOptionPane.INFORMATION_MESSAGE);
    }

    public void SilineniGeriAl() {
        if (silinenler.isEmpty()) {
            JOptionPane.showMessageDialog(form, "Geri alınacak etkinlik yok!");
            return;
        }

        Object[] satir = silinenler.peek();
        if (KayitVarMi(satir[1].toString(), satir[2].toString(), -1)) {
            JOptionPane.showMessageDialog(form, "Bu etkinlik aynı tarihte zaten kayıtlı!");
            return;
        }

        tabloModel.addRow(silinenler.pop());
        DosyayiGuncelle();
        ozetKartlariniGuncelle();
    }

    public void TakvimAc() {
        JDialog takvimPenceresi = new JDialog(form, "Tarih Seç", true);
        takvimPenceresi.setSize(420, 380);
        takvimPenceresi.setLayout(new BorderLayout(10, 10));
        takvimPenceresi.setLocationRelativeTo(tarihField);

        JPanel ustPanel = new JPanel(new BorderLayout());
        JButton oncekiAy = new JButton("<");
        JButton sonrakiAy = new JButton(">");
        JLabel ayLabel = new JLabel("", SwingConstants.CENTER);

        ustPanel.add(oncekiAy, BorderLayout.WEST);
        ustPanel.add(ayLabel, BorderLayout.CENTER);
        ustPanel.add(sonrakiAy, BorderLayout.EAST);

        JPanel gunPanel = new JPanel(new GridLayout(0, 7, 4, 4));
        takvimPenceresi.add(ustPanel, BorderLayout.NORTH);
        takvimPenceresi.add(gunPanel, BorderLayout.CENTER);

        YearMonth[] gorunenAy = {YearMonth.from(secilenTarih)};

        Runnable takvimiYenile = () -> {
            gunPanel.removeAll();
            ayLabel.setText(gorunenAy[0].getMonthValue() + "." + gorunenAy[0].getYear());

            String[] gunler = {"Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz"};
            for (String gun : gunler) {
                gunPanel.add(new JLabel(gun, SwingConstants.CENTER));
            }

            int ilkGun = gorunenAy[0].atDay(1).getDayOfWeek().getValue();
            int ayGunSayisi = gorunenAy[0].lengthOfMonth();

            for (int i = 1; i < ilkGun; i++) {
                gunPanel.add(new JLabel(""));
            }

            for (int gun = 1; gun <= ayGunSayisi; gun++) {
                int secilecekGun = gun;
                JButton gunButonu = new JButton(String.valueOf(gun));
                gunButonu.setFont(new Font(Tema.FONT_ADI, Font.PLAIN, 13));
                gunButonu.setMargin(new Insets(1, 1, 1, 1));
                gunButonu.setFocusPainted(false);
                gunButonu.setPreferredSize(new Dimension(45, 35));

                gunButonu.addActionListener(e -> {
                    secilenTarih = gorunenAy[0].atDay(secilecekGun);
                    tarihField.setText(secilenTarih.format(tarihFormat));
                    takvimPenceresi.dispose();
                });

                gunPanel.add(gunButonu);
            }

            gunPanel.revalidate();
            gunPanel.repaint();
        };

        oncekiAy.addActionListener(e -> {
            gorunenAy[0] = gorunenAy[0].minusMonths(1);
            takvimiYenile.run();
        });

        sonrakiAy.addActionListener(e -> {
            gorunenAy[0] = gorunenAy[0].plusMonths(1);
            takvimiYenile.run();
        });

        takvimiYenile.run();
        takvimPenceresi.setVisible(true);
    }

    // Harf (Türkçe dahil), rakam ve boşluk dışındaki karakterleri engeller.
    public void KarakterFiltresiUygula(JTextComponent alan, boolean sadeceRakam) {
        AbstractDocument belge = (AbstractDocument) alan.getDocument();
        belge.setDocumentFilter(new DocumentFilter() {
            private String karakterleriTemizle(String metin) {
                if (metin == null) {
                    return "";
                }
                if (sadeceRakam) {
                    return metin.replaceAll("[^0-9]", "");
                }
                return metin.replaceAll("[^\\p{L}\\p{N} ]", "");
            }

            @Override
            public void insertString(FilterBypass fb, int offset, String metin, AttributeSet attributes)
                    throws BadLocationException {
                replace(fb, offset, 0, metin, attributes);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String metin, AttributeSet attributes)
                    throws BadLocationException {
                String temiz = karakterleriTemizle(metin);

                // Yasak karakter yazılınca seçili metin silinmesin
                if (temiz.isEmpty() && metin != null && !metin.isEmpty()) {
                    return;
                }
                fb.replace(offset, length, temiz, attributes);
            }
        });
    }

    private void formuTemizle() {
        etkinlikIsimField.setText("");
        konumField.setText("");
        kontenjanField.setText("");
        aciklamaArea.setText("");
        secilenTarih = LocalDate.now();
        tarihField.setText(secilenTarih.format(tarihFormat));
        etkinlikTuruCombo.setSelectedIndex(0);
        etkinlikTablosu.clearSelection();
    }

    public void EtkinlikEkle() {
        String etkinlikIsim = etkinlikIsimField.getText().trim();
        String tarih = secilenTarih.format(tarihFormat);
        String etkinlikTuru = etkinlikTuruCombo.getSelectedItem().toString();
        String konum = konumField.getText().trim();
        String kontenjanMetin = kontenjanField.getText().trim();
        String aciklama = aciklamaArea.getText().trim();

        if (etkinlikIsim.isEmpty() || konum.isEmpty() || kontenjanMetin.isEmpty()) {
            JOptionPane.showMessageDialog(form, "Lütfen zorunlu alanları doldurun!");
            return;
        }

        int kontenjan;
        try {
            kontenjan = Integer.parseInt(kontenjanMetin);
            if (kontenjan <= 0) {
                JOptionPane.showMessageDialog(form, "Kontenjan sıfırdan büyük olmalıdır!");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(form, "Kontenjan alanına geçerli bir sayı girin!");
            return;
        }

        if (KayitVarMi(etkinlikIsim, tarih, -1)) {
            JOptionPane.showMessageDialog(form, "Bu etkinlik aynı tarihte zaten kayıtlı!");
            return;
        }

        dosyaIslemleri.EtkinlikKaydet(
                sonrakiID + ";" + etkinlikIsim + ";" + tarih + ";" + etkinlikTuru
                        + ";" + konum + ";" + kontenjan + ";" + aciklama
        );

        tabloModel.addRow(new Object[]{
                sonrakiID, etkinlikIsim, tarih, etkinlikTuru, konum, kontenjan, aciklama
        });
        sonrakiID++;

        ozetKartlariniGuncelle();
        JOptionPane.showMessageDialog(form, "Etkinlik başarıyla eklendi!");
        formuTemizle();
    }

    public void EtkinlikSil() {
        int seciliSatir = etkinlikTablosu.getSelectedRow();
        if (seciliSatir == -1) {
            JOptionPane.showMessageDialog(form, "Lütfen silmek istediğiniz etkinliği seçin!");
            return;
        }

        int cevap = JOptionPane.showConfirmDialog(
                form,
                "Seçili etkinliği silmek istediğinize emin misiniz?\n(Etkinliğe ait başvurular da silinecektir.)",
                "Etkinlik Sil",
                JOptionPane.YES_NO_OPTION
        );

        if (cevap == JOptionPane.YES_OPTION) {
            int silinenId = Integer.parseInt(tabloModel.getValueAt(seciliSatir, 0).toString());
            Object[] yedek = new Object[7];
            for (int j = 0; j < 7; j++) {
                yedek[j] = tabloModel.getValueAt(seciliSatir, j);
            }
            silinenler.push(yedek);
            tabloModel.removeRow(seciliSatir);
            DosyayiGuncelle();
            basvuruManager.etkinlikSilindigindeTemizle(silinenId);
            ozetKartlariniGuncelle();
            JOptionPane.showMessageDialog(form, "Etkinlik başarıyla silindi!");
        }
    }

    public void EtkinlikSec() {
        int seciliSatir = etkinlikTablosu.getSelectedRow();
        if (seciliSatir == -1) {
            return;
        }

        etkinlikIsimField.setText(tabloModel.getValueAt(seciliSatir, 1).toString());

        try {
            secilenTarih = LocalDate.parse(
                    tabloModel.getValueAt(seciliSatir, 2).toString(),
                    tarihFormat
            );
            tarihField.setText(secilenTarih.format(tarihFormat));
        } catch (Exception e) {
            tarihField.setText(tabloModel.getValueAt(seciliSatir, 2).toString());
        }

        etkinlikTuruCombo.setSelectedItem(tabloModel.getValueAt(seciliSatir, 3).toString());
        konumField.setText(tabloModel.getValueAt(seciliSatir, 4).toString());
        kontenjanField.setText(tabloModel.getValueAt(seciliSatir, 5).toString());
        aciklamaArea.setText(tabloModel.getValueAt(seciliSatir, 6).toString());
    }

    public void EtkinlikGuncelle() {
        int seciliSatir = etkinlikTablosu.getSelectedRow();
        if (seciliSatir == -1) {
            JOptionPane.showMessageDialog(form, "Lütfen güncellenecek etkinliği seçiniz!");
            return;
        }

        String etkinlikIsim = etkinlikIsimField.getText().trim();
        String tarih = secilenTarih.format(tarihFormat);
        String etkinlikTuru = etkinlikTuruCombo.getSelectedItem().toString();
        String konum = konumField.getText().trim();
        String kontenjan = kontenjanField.getText().trim();
        String aciklama = aciklamaArea.getText().trim();

        if (etkinlikIsim.isEmpty() || konum.isEmpty() || kontenjan.isEmpty()) {
            JOptionPane.showMessageDialog(form, "Lütfen zorunlu alanları doldurunuz!");
            return;
        }

        int kontenjanSayi;
        try {
            kontenjanSayi = Integer.parseInt(kontenjan);
            if (kontenjanSayi <= 0) {
                JOptionPane.showMessageDialog(form, "Kontenjan sıfırdan büyük olmalıdır!");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(form, "Kontenjan sayısal bir değer olmalıdır!");
            return;
        }

        if (KayitVarMi(etkinlikIsim, tarih, seciliSatir)) {
            JOptionPane.showMessageDialog(form, "Bu etkinlik aynı tarihte zaten kayıtlı!");
            return;
        }

        int seciliEtkinlikId = Integer.parseInt(tabloModel.getValueAt(seciliSatir, 0).toString());
        ArrayList<Etkinlik> guncelEtkinlikler = basvuruManager.etkinlikleriVeBasvurulariYukle();
        Etkinlik seciliEtkinlik = basvuruManager.etkinlikBul(guncelEtkinlikler, seciliEtkinlikId);

        if (seciliEtkinlik != null) {
            if (!basvuruManager.kontenjanGuncelle(seciliEtkinlik, kontenjanSayi)) {
                JOptionPane.showMessageDialog(
                        form,
                        "Kontenjan, mevcut asil katılımcı sayısının ("
                                + seciliEtkinlik.getAsilKayitSayisi() + ") altına düşürülemez!"
                );
                return;
            }
        }

        tabloModel.setValueAt(etkinlikIsim, seciliSatir, 1);
        tabloModel.setValueAt(tarih, seciliSatir, 2);
        tabloModel.setValueAt(etkinlikTuru, seciliSatir, 3);
        tabloModel.setValueAt(konum, seciliSatir, 4);
        tabloModel.setValueAt(kontenjanSayi, seciliSatir, 5);
        tabloModel.setValueAt(aciklama, seciliSatir, 6);

        DosyayiGuncelle();
        ozetKartlariniGuncelle();
        JOptionPane.showMessageDialog(form, "Etkinlik başarıyla güncellendi!");
    }

    public void EtkinlikleriYukle() {
        tabloModel.setRowCount(0);
        ArrayList<String[]> etkinlikler = dosyaIslemleri.EtkinlikleriOku();

        for (String[] etkinlik : etkinlikler) {
            try {
                int id = Integer.parseInt(etkinlik[0]);
                tabloModel.addRow(new Object[]{
                        id,
                        etkinlik[1],
                        etkinlik[2],
                        etkinlik[3],
                        etkinlik[4],
                        Integer.parseInt(etkinlik[5]),
                        etkinlik[6]
                });

                if (id >= sonrakiID) {
                    sonrakiID = id + 1;
                }
            } catch (NumberFormatException e) {
                System.out.println("Geçersiz etkinlik kaydı atlandı.");
            }
        }
        ozetKartlariniGuncelle();
    }

    public void DosyayiGuncelle() {
        ArrayList<String[]> etkinlikler = new ArrayList<>();
        for (int i = 0; i < tabloModel.getRowCount(); i++) {
            String[] etkinlik = new String[7];
            for (int j = 0; j < 7; j++) {
                etkinlik[j] = tabloModel.getValueAt(i, j).toString();
            }
            etkinlikler.add(etkinlik);
        }
        dosyaIslemleri.EtkinlikleriKaydet(etkinlikler);
    }
}