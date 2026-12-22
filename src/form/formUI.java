package form;

import model.Basvuru;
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
import java.util.ArrayList;

public class formUI {

    private static final String KART_ETKINLIK = "ETKINLIK";
    private static final String KART_SORGU = "SORGU";
    private static final String KART_KATILIMCI = "KATILIMCI";
    private static final String KART_BASVURU = "BASVURU";

    JFrame form = new JFrame();
    CardLayout icerikKartlari = new CardLayout();
    JPanel icerikAlani = new JPanel(icerikKartlari);
    JPanel yonetimPaneli = new JPanel();

    private final ArrayList<SidebarButon> menuButonlari = new ArrayList<>();
    private String aktifKart = KART_ETKINLIK;

    private final JLabel kpiEtkinlikLbl = new JLabel("0");
    private final JLabel kpiKatilimciLbl = new JLabel("0");
    private final JLabel kpiAsilLbl = new JLabel("0");
    private final JLabel kpiYedekLbl = new JLabel("0");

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
    JButton guncelleButonu = Tema.modernButon("Etkinlik Güncelle", Tema.TURUNCU);
    JButton silButonu = Tema.modernButon("Etkinlik Sil", Tema.KIRMIZI);
    JButton temizleButonu = Tema.modernButon("Temizle", Tema.GRI_BUTON);

    JTable etkinlikTablosu;
    DefaultTableModel tabloModel;

    int sonrakiID = 1;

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
        markaPanel.add(Box.createVerticalStrut(4));
        markaPanel.add(baslik);

        JPanel menuPanel = new JPanel();
        menuPanel.setOpaque(false);
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBorder(new EmptyBorder(8, 12, 12, 12));

        JLabel menuBaslik = new JLabel("MENÜ");
        menuBaslik.setFont(new Font(Tema.FONT_ADI, Font.BOLD, 11));
        menuBaslik.setForeground(new Color(100, 116, 139));
        menuBaslik.setBorder(new EmptyBorder(0, 10, 8, 0));
        menuBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);
        menuPanel.add(menuBaslik);

        menuButonuEkle(menuPanel, "Etkinlik Yönetimi", KART_ETKINLIK);
        menuButonuEkle(menuPanel, "Sorgula & Sırala", KART_SORGU);
        menuButonuEkle(menuPanel, "Katılımcı Yönetimi", KART_KATILIMCI);
        menuButonuEkle(menuPanel, "Başvuru & Yedek", KART_BASVURU);

        JPanel altPanel = new JPanel(new BorderLayout());
        altPanel.setOpaque(false);
        altPanel.setBorder(new EmptyBorder(16, 22, 20, 22));
        JLabel altYazi = new JLabel("Veri Yapıları Projesi");
        altYazi.setFont(new Font(Tema.FONT_ADI, Font.PLAIN, 12));
        altYazi.setForeground(new Color(100, 116, 139));
        altPanel.add(altYazi, BorderLayout.CENTER);

        sidebar.add(markaPanel, BorderLayout.NORTH);
        sidebar.add(menuPanel, BorderLayout.CENTER);
        sidebar.add(altPanel, BorderLayout.SOUTH);
        return sidebar;
    }

    private void menuButonuEkle(JPanel hedef, String metin, String kartAdi) {
        SidebarButon btn = new SidebarButon(metin, kartAdi);
        btn.addActionListener(e -> sayfayaGec(kartAdi));
        menuButonlari.add(btn);
        hedef.add(btn);
        hedef.add(Box.createVerticalStrut(6));
    }

    private void sayfayaGec(String kartAdi) {
        aktifKart = kartAdi;
        for (SidebarButon btn : menuButonlari) {
            btn.setAktif(btn.kartAdi.equals(kartAdi));
        }

        switch (kartAdi) {
            case KART_ETKINLIK:
                EtkinlikleriYukle();
                ozetKartlariniGuncelle();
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
        icerikKartlari.show(icerikAlani, kartAdi);
    }

    private void ozetKartlariniGuncelle() {
        ArrayList<Etkinlik> etkinlikler = basvuruManager.etkinlikleriVeBasvurulariYukle();
        int katilimciSayisi = katilimciDosya.KatilimcilariOku().size();
        int asilSayisi = 0;
        int yedekSayisi = 0;

        for (Basvuru b : basvuruManager.getTumBasvurular()) {
            if ("ASIL".equals(b.getDurum())) {
                asilSayisi++;
            } else if ("YEDEK".equals(b.getDurum())) {
                yedekSayisi++;
            }
        }

        kpiEtkinlikLbl.setText(String.valueOf(etkinlikler.size()));
        kpiKatilimciLbl.setText(String.valueOf(katilimciSayisi));
        kpiAsilLbl.setText(String.valueOf(asilSayisi));
        kpiYedekLbl.setText(String.valueOf(yedekSayisi));
    }

    private void yonetimSayfasiniKur() {
        yonetimPaneli.setLayout(new BorderLayout(0, 16));
        yonetimPaneli.setBackground(Tema.ARKA_PLAN);
        yonetimPaneli.setBorder(new EmptyBorder(22, 24, 24, 24));

        JPanel ustAlan = new JPanel(new BorderLayout(0, 6));
        ustAlan.setOpaque(false);
        ustAlan.add(
                Tema.sayfaBasligi(
                        "Etkinlik Yönetimi",
                        "Yeni etkinlik oluşturun, mevcut etkinlikleri düzenleyin veya kontenjanları yönetin"
                ),
                BorderLayout.NORTH
        );

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.add(Tema.ozetKarti("TOPLAM ETKİNLİK", kpiEtkinlikLbl, Tema.MAVI));
        kpiGrid.add(Tema.ozetKarti("KAYITLI KATILIMCI", kpiKatilimciLbl, Tema.YESIL));
        kpiGrid.add(Tema.ozetKarti("ASİL BAŞVURULAR", kpiAsilLbl, Tema.LACIVERT));
        kpiGrid.add(Tema.ozetKarti("YEDEK BEKLEYEN", kpiYedekLbl, Tema.TURUNCU));
        ustAlan.add(kpiGrid, BorderLayout.CENTER);

        JPanel govde = new JPanel(new BorderLayout(18, 0));
        govde.setOpaque(false);
        govde.add(formKartiOlustur(), BorderLayout.WEST);
        govde.add(tabloKartiOlustur(), BorderLayout.CENTER);

        yonetimPaneli.add(ustAlan, BorderLayout.NORTH);
        yonetimPaneli.add(govde, BorderLayout.CENTER);
    }

    private JPanel formKartiOlustur() {
        Tema.KartPanel kart = new Tema.KartPanel();
        kart.setPreferredSize(new Dimension(360, 0));
        kart.setLayout(new BorderLayout());
        kart.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel formIcerik = new JPanel();
        formIcerik.setOpaque(false);
        formIcerik.setLayout(new BoxLayout(formIcerik, BoxLayout.Y_AXIS));

        JLabel kartBaslik = new JLabel("ETKİNLİK BİLGİLERİ");
        kartBaslik.setFont(Tema.FONT_KART_BASLIK);
        kartBaslik.setForeground(Tema.YAZI_KOYU);
        kartBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        Tema.alanStili(etkinlikIsimField);
        Tema.alanStili(tarihField);
        Tema.alanStili(konumField);
        Tema.alanStili(kontenjanField);
        Tema.comboStili(etkinlikTuruCombo);

        tarihField.setEditable(false);
        tarihField.setBackground(Tema.TABLO_ZEBRA);
        tarihField.setText(secilenTarih.format(tarihFormat));

        etkinlikIsimField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        etkinlikTuruCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        konumField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        kontenjanField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        JPanel tarihSatir = new JPanel(new BorderLayout(8, 0));
        tarihSatir.setOpaque(false);
        tarihSatir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        tarihSatir.setAlignmentX(Component.LEFT_ALIGNMENT);
        takvimButonu.setPreferredSize(new Dimension(68, 34));
        tarihSatir.add(tarihField, BorderLayout.CENTER);
        tarihSatir.add(takvimButonu, BorderLayout.EAST);

        aciklamaArea.setFont(Tema.FONT_NORMAL);
        aciklamaArea.setForeground(Tema.YAZI_KOYU);
        aciklamaArea.setLineWrap(true);
        aciklamaArea.setWrapStyleWord(true);
        aciklamaArea.setBorder(new EmptyBorder(6, 10, 6, 10));

        JScrollPane aciklamaScroll = new JScrollPane(aciklamaArea);
        aciklamaScroll.setBorder(BorderFactory.createLineBorder(Tema.KENARLIK_KOYU));
        aciklamaScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        aciklamaScroll.setPreferredSize(new Dimension(100, 76));
        aciklamaScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        formIcerik.add(kartBaslik);
        formIcerik.add(Box.createVerticalStrut(14));

        formIcerik.add(Tema.formEtiketi("Etkinlik Adı"));
        formIcerik.add(Box.createVerticalStrut(4));
        etkinlikIsimField.setAlignmentX(Component.LEFT_ALIGNMENT);
        formIcerik.add(etkinlikIsimField);
        formIcerik.add(Box.createVerticalStrut(10));

        formIcerik.add(Tema.formEtiketi("Tarih"));
        formIcerik.add(Box.createVerticalStrut(4));
        formIcerik.add(tarihSatir);
        formIcerik.add(Box.createVerticalStrut(10));

        formIcerik.add(Tema.formEtiketi("Etkinlik Türü"));
        formIcerik.add(Box.createVerticalStrut(4));
        etkinlikTuruCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        formIcerik.add(etkinlikTuruCombo);
        formIcerik.add(Box.createVerticalStrut(10));

        formIcerik.add(Tema.formEtiketi("Konum"));
        formIcerik.add(Box.createVerticalStrut(4));
        konumField.setAlignmentX(Component.LEFT_ALIGNMENT);
        formIcerik.add(konumField);
        formIcerik.add(Box.createVerticalStrut(10));

        formIcerik.add(Tema.formEtiketi("Kontenjan"));
        formIcerik.add(Box.createVerticalStrut(4));
        kontenjanField.setAlignmentX(Component.LEFT_ALIGNMENT);
        formIcerik.add(kontenjanField);
        formIcerik.add(Box.createVerticalStrut(10));

        formIcerik.add(Tema.formEtiketi("Açıklama"));
        formIcerik.add(Box.createVerticalStrut(4));
        formIcerik.add(aciklamaScroll);

        JPanel butonAlani = new JPanel(new GridLayout(2, 2, 8, 8));
        butonAlani.setOpaque(false);
        butonAlani.setBorder(new EmptyBorder(14, 0, 0, 0));
        ekleButonu.setPreferredSize(new Dimension(0, 38));
        guncelleButonu.setPreferredSize(new Dimension(0, 38));
        silButonu.setPreferredSize(new Dimension(0, 38));
        temizleButonu.setPreferredSize(new Dimension(0, 38));

        butonAlani.add(ekleButonu);
        butonAlani.add(guncelleButonu);
        butonAlani.add(silButonu);
        butonAlani.add(temizleButonu);

        takvimButonu.addActionListener(e -> TakvimAc());
        ekleButonu.addActionListener(e -> EtkinlikEkle());
        guncelleButonu.addActionListener(e -> EtkinlikGuncelle());
        silButonu.addActionListener(e -> EtkinlikSil());
        temizleButonu.addActionListener(e -> {
            etkinlikTablosu.clearSelection();
            alanlariTemizle();
        });

        KarakterFiltresiUygula(etkinlikIsimField, false);
        KarakterFiltresiUygula(konumField, false);
        KarakterFiltresiUygula(kontenjanField, true);
        KarakterFiltresiUygula(aciklamaArea, false);

        kart.add(formIcerik, BorderLayout.CENTER);
        kart.add(butonAlani, BorderLayout.SOUTH);
        return kart;
    }

    private JPanel tabloKartiOlustur() {
        Tema.KartPanel kart = new Tema.KartPanel();
        kart.setLayout(new BorderLayout(0, 12));
        kart.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel listeBaslik = new JLabel("KAYITLI ETKİNLİKLER");
        listeBaslik.setFont(Tema.FONT_KART_BASLIK);
        listeBaslik.setForeground(Tema.YAZI_KOYU);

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
        Tema.sutunGizle(etkinlikTablosu, 0);

        etkinlikTablosu.getColumnModel().getColumn(1).setPreferredWidth(200);
        etkinlikTablosu.getColumnModel().getColumn(2).setPreferredWidth(95);
        etkinlikTablosu.getColumnModel().getColumn(3).setPreferredWidth(115);
        etkinlikTablosu.getColumnModel().getColumn(4).setPreferredWidth(140);
        etkinlikTablosu.getColumnModel().getColumn(5).setPreferredWidth(85);
        etkinlikTablosu.getColumnModel().getColumn(6).setPreferredWidth(220);

        etkinlikTablosu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                EtkinlikSec();
            }
        });

        JScrollPane scroll = new JScrollPane(etkinlikTablosu);
        Tema.scrollStili(scroll);

        kart.add(listeBaslik, BorderLayout.NORTH);
        kart.add(scroll, BorderLayout.CENTER);
        EtkinlikleriYukle();
        return kart;
    }

    public void TakvimAc() {
        JDialog takvimPenceresi = new JDialog(form, "Tarih Seç", true);
        takvimPenceresi.setSize(380, 350);
        takvimPenceresi.setLayout(new BorderLayout(10, 10));
        takvimPenceresi.getContentPane().setBackground(Color.WHITE);
        ((JPanel) takvimPenceresi.getContentPane()).setBorder(new EmptyBorder(12, 12, 12, 12));
        takvimPenceresi.setLocationRelativeTo(tarihField);

        JPanel ustPanel = new JPanel(new BorderLayout());
        ustPanel.setOpaque(false);
        JButton oncekiAy = Tema.modernButon("<", Tema.LACIVERT);
        JButton sonrakiAy = Tema.modernButon(">", Tema.LACIVERT);
        oncekiAy.setPreferredSize(new Dimension(44, 32));
        sonrakiAy.setPreferredSize(new Dimension(44, 32));

        JLabel ayLabel = new JLabel("", SwingConstants.CENTER);
        ayLabel.setFont(new Font(Tema.FONT_ADI, Font.BOLD, 15));
        ayLabel.setForeground(Tema.YAZI_KOYU);

        ustPanel.add(oncekiAy, BorderLayout.WEST);
        ustPanel.add(ayLabel, BorderLayout.CENTER);
        ustPanel.add(sonrakiAy, BorderLayout.EAST);

        JPanel gunPanel = new JPanel(new GridLayout(0, 7, 5, 5));
        gunPanel.setOpaque(false);

        takvimPenceresi.add(ustPanel, BorderLayout.NORTH);
        takvimPenceresi.add(gunPanel, BorderLayout.CENTER);

        String[] aylar = {
                "Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
                "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık"
        };

        YearMonth[] gorunenAy = {YearMonth.from(secilenTarih)};
        LocalDate bugun = LocalDate.now();

        Runnable takvimiYenile = () -> {
            gunPanel.removeAll();
            ayLabel.setText(aylar[gorunenAy[0].getMonthValue() - 1] + " " + gorunenAy[0].getYear());

            String[] gunler = {"Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz"};
            for (String gun : gunler) {
                JLabel lbl = new JLabel(gun, SwingConstants.CENTER);
                lbl.setFont(new Font(Tema.FONT_ADI, Font.BOLD, 12));
                lbl.setForeground(Tema.YAZI_SOLUK);
                gunPanel.add(lbl);
            }

            int ilkGun = gorunenAy[0].atDay(1).getDayOfWeek().getValue();
            int ayGunSayisi = gorunenAy[0].lengthOfMonth();

            for (int i = 1; i < ilkGun; i++) {
                gunPanel.add(new JLabel(""));
            }

            for (int gun = 1; gun <= ayGunSayisi; gun++) {
                LocalDate tarih = gorunenAy[0].atDay(gun);
                boolean seciliMi = tarih.equals(secilenTarih);
                boolean bugunMu = tarih.equals(bugun);

                JButton gunButonu = new JButton(String.valueOf(gun));
                gunButonu.setFont(new Font(Tema.FONT_ADI, seciliMi ? Font.BOLD : Font.PLAIN, 13));
                gunButonu.setFocusPainted(false);
                gunButonu.setCursor(new Cursor(Cursor.HAND_CURSOR));
                gunButonu.setMargin(new Insets(2, 2, 2, 2));

                if (seciliMi) {
                    gunButonu.setBackground(Tema.MAVI);
                    gunButonu.setForeground(Color.WHITE);
                } else if (bugunMu) {
                    gunButonu.setBackground(Tema.TABLO_SECIM_BG);
                    gunButonu.setForeground(Tema.MAVI);
                } else {
                    gunButonu.setBackground(Tema.TABLO_ZEBRA);
                    gunButonu.setForeground(Tema.YAZI_KOYU);
                }

                gunButonu.addActionListener(e -> {
                    secilenTarih = tarih;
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
                return metin.replaceAll("[^\\p{L}\\p{N} .,-]", "");
            }

            @Override
            public void insertString(FilterBypass fb, int offset, String metin, AttributeSet attributes)
                    throws BadLocationException {
                replace(fb, offset, 0, metin, attributes);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String metin, AttributeSet attributes)
                    throws BadLocationException {
                fb.replace(offset, length, karakterleriTemizle(metin), attributes);
            }
        });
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

        if (!etkinlikIsim.matches(".*[\\p{L}\\p{N}].*")) {
            JOptionPane.showMessageDialog(form, "Lütfen geçerli bir etkinlik adı girin!");
            return;
        }

        if (!konum.matches(".*[\\p{L}\\p{N}].*")) {
            JOptionPane.showMessageDialog(form, "Lütfen geçerli bir konum girin!");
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

        dosyaIslemleri.EtkinlikKaydet(
                sonrakiID + ";" + etkinlikIsim + ";" + tarih + ";" + etkinlikTuru
                        + ";" + konum + ";" + kontenjan + ";" + aciklama
        );

        tabloModel.addRow(new Object[]{
                sonrakiID, etkinlikIsim, tarih, etkinlikTuru, konum, kontenjan, aciklama
        });
        sonrakiID++;

        ozetKartlariniGuncelle();
        alanlariTemizle();
        JOptionPane.showMessageDialog(form, "Etkinlik başarıyla eklendi!");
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
            tabloModel.removeRow(seciliSatir);
            DosyayiGuncelle();
            basvuruManager.etkinlikSilindigindeTemizle(silinenId);
            ozetKartlariniGuncelle();
            alanlariTemizle();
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

        if (!etkinlikIsim.matches(".*[\\p{L}\\p{N}].*")) {
            JOptionPane.showMessageDialog(form, "Lütfen geçerli bir etkinlik adı girin!");
            return;
        }

        if (!konum.matches(".*[\\p{L}\\p{N}].*")) {
            JOptionPane.showMessageDialog(form, "Lütfen geçerli bir konum girin!");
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

    private void alanlariTemizle() {
        etkinlikIsimField.setText("");
        konumField.setText("");
        kontenjanField.setText("");
        aciklamaArea.setText("");
        secilenTarih = LocalDate.now();
        tarihField.setText(secilenTarih.format(tarihFormat));
        etkinlikTuruCombo.setSelectedIndex(0);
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

    private static class SidebarButon extends JButton {
        final String kartAdi;
        private boolean aktif = false;
        private boolean uzerinde = false;

        SidebarButon(String metin, String kartAdi) {
            super(metin);
            this.kartAdi = kartAdi;

            setFont(new Font(Tema.FONT_ADI, Font.BOLD, 14));
            setForeground(Tema.SIDEBAR_YAZI);
            setHorizontalAlignment(SwingConstants.LEFT);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(12, 16, 12, 16));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setAlignmentX(Component.LEFT_ALIGNMENT);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    uzerinde = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    uzerinde = false;
                    repaint();
                }
            });
        }

        void setAktif(boolean aktif) {
            this.aktif = aktif;
            setForeground(aktif ? Color.WHITE : Tema.SIDEBAR_YAZI);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (aktif) {
                g2.setColor(Tema.SIDEBAR_AKTIF);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            } else if (uzerinde) {
                g2.setColor(Tema.SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }
}