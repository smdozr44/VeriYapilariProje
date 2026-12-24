package form;

import model.Etkinlik;
import service.BasvuruManager;
import veriTabani.EtkinlikDosyaIslemleri;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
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

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;

public class formUI {

    private static final String KART_ETKINLIK = "ETKINLIK";
    private static final String KART_SORGU = "SORGU";
    private static final String KART_KATILIMCI = "KATILIMCI";
    private static final String KART_BASVURU = "BASVURU";

    JFrame form = new JFrame();
    CardLayout icerikKartlari = new CardLayout();
    JPanel icerikAlani = new JPanel(icerikKartlari);
    JPanel yonetimPaneli = new JPanel();

    // Sol menü butonları (Ozan'ın eklediği menü)
    private final ArrayList<SidebarButon> menuButonlari = new ArrayList<>();

    JPanel baslikPanel = new JPanel();
    JPanel formPanel = new JPanel();
    JPanel tabloPanel = new JPanel();

    JLabel baslikLabel = new JLabel("KAMPÜS ETKİNLİK YÖNETİM SİSTEMİ");
    JLabel formBaslik = new JLabel("ETKİNLİK BİLGİLERİ");

    JLabel etkinlikIsimLabel = new JLabel("Etkinlik Adı");
    JLabel tarihLabel = new JLabel("Tarih");
    JLabel etkinlikTuruLabel = new JLabel("Etkinlik Türü");
    JLabel konumLabel = new JLabel("Konum");
    JLabel kontenjanLabel = new JLabel("Kontenjan");
    JLabel aciklamaLabel = new JLabel("Açıklama");

    JTextField etkinlikIsimField = new JTextField();
    JTextField tarihField = new JTextField();
    JTextField konumField = new JTextField();
    JTextField kontenjanField = new JTextField();

    JButton takvimButonu = new JButton("...");

    JComboBox<String> etkinlikTuruCombo = new JComboBox<>(
            new String[]{
                    "Seminer",
                    "Konferans",
                    "Eğitim",
                    "Sosyal Etkinlik",
                    "Yarışma",
                    "Workshop",
                    "Diğer"
            }
    );

    JTextArea aciklamaArea = new JTextArea();
    JScrollPane aciklamaScroll = new JScrollPane(aciklamaArea);

    JButton ekleButonu = new JButton("Etkinlik Ekle");
    JButton guncelleButonu = new JButton("Güncelle");
    JButton silButonu = new JButton("Sil");
    JButton geriAlButonu = new JButton("Geri Al");
    JButton istatistikButonu = new JButton("Tür Sayısı");

    // Stack (LIFO): en son silinen etkinlik ilk geri gelir
    Deque<Object[]> silinenler = new ArrayDeque<>();

    JTable etkinlikTablosu;
    DefaultTableModel tabloModel;
    JScrollPane tabloScroll;

    int sonrakiID = 1;

    LocalDate secilenTarih = LocalDate.now();
    DateTimeFormatter tarihFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    EtkinlikDosyaIslemleri dosyaIslemleri = new EtkinlikDosyaIslemleri();
    BasvuruManager basvuruManager = new BasvuruManager();

    EtkinlikSorguPaneli sorguPaneli;
    KatilimciPaneli katilimciPaneli;
    BasvuruPaneli basvuruPaneli;

    public void FormCalistir() {
        FormUi();
        paneller();
        labels();
        textFields();
        textArea();
        buttons();
        TabloOlustur();
        pencereBoyutuDegisti();

        sayfayaGec(KART_ETKINLIK);
        form.setVisible(true);
    }

    public void FormUi() {
        form.setTitle("Kampüs Etkinlik Yönetim Sistemi");
        java.net.URL ikonUrl = formUI.class.getResource("/ikon.png");
        if (ikonUrl != null) {
            form.setIconImage(new ImageIcon(ikonUrl).getImage());
        }
        form.setExtendedState(JFrame.MAXIMIZED_BOTH);
        form.setMinimumSize(new Dimension(1180, 740));
        form.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        form.setLocationRelativeTo(null);
        form.setLayout(new BorderLayout());

        yonetimPaneli.setLayout(null);

        sorguPaneli = new EtkinlikSorguPaneli(basvuruManager);
        katilimciPaneli = new KatilimciPaneli(basvuruManager);
        basvuruPaneli = new BasvuruPaneli(basvuruManager);

        icerikAlani.setBackground(Tema.ARKA_PLAN);
        icerikAlani.add(yonetimPaneli, KART_ETKINLIK);
        icerikAlani.add(sorguPaneli, KART_SORGU);
        icerikAlani.add(katilimciPaneli, KART_KATILIMCI);
        icerikAlani.add(basvuruPaneli, KART_BASVURU);

        form.add(sidebarOlustur(), BorderLayout.WEST);
        form.add(icerikAlani, BorderLayout.CENTER);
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
        markaPanel.add(Box.createVerticalStrut(4));
        markaPanel.add(baslik);

        // Menü Butonları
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

        // Alt Bilgi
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
        for (SidebarButon btn : menuButonlari) {
            btn.setAktif(btn.kartAdi.equals(kartAdi));
        }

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
        icerikKartlari.show(icerikAlani, kartAdi);
    }

    public void paneller() {
        baslikPanel.setBounds(0, 0, 1200, 80);
        baslikPanel.setBackground(new Color(23, 43, 77));
        baslikPanel.setLayout(null);

        formPanel.setBounds(20, 95, 350, 580);
        formPanel.setBackground(new Color(240, 243, 247));
        formPanel.setLayout(null);

        tabloPanel.setBounds(390, 95, 790, 580);
        tabloPanel.setBackground(Color.WHITE);
        tabloPanel.setLayout(null);

        yonetimPaneli.add(baslikPanel);
        yonetimPaneli.add(formPanel);
        yonetimPaneli.add(tabloPanel);
    }

    public void labels() {
        baslikLabel.setBounds(30, 15, 700, 50);
        baslikLabel.setFont(new Font("Arial", Font.BOLD, 25));
        baslikLabel.setForeground(Color.WHITE);
        baslikPanel.add(baslikLabel);

        formBaslik.setBounds(20, 10, 300, 30);
        formBaslik.setFont(new Font("Arial", Font.BOLD, 20));
        formBaslik.setForeground(new Color(23, 43, 77));
        formPanel.add(formBaslik);

        etkinlikIsimLabel.setBounds(20, 45, 300, 22);
        tarihLabel.setBounds(20, 104, 300, 22);
        etkinlikTuruLabel.setBounds(20, 163, 300, 22);
        konumLabel.setBounds(20, 222, 300, 22);
        kontenjanLabel.setBounds(20, 281, 300, 22);
        aciklamaLabel.setBounds(20, 340, 300, 22);

        JLabel[] etiketler = {
                etkinlikIsimLabel,
                tarihLabel,
                etkinlikTuruLabel,
                konumLabel,
                kontenjanLabel,
                aciklamaLabel
        };

        for (JLabel etiket : etiketler) {
            etiket.setFont(new Font("Arial", Font.BOLD, 14));
            etiket.setForeground(new Color(50, 50, 50));
            formPanel.add(etiket);
        }
    }

    public void textFields() {
        int alanGenislik = formPanel.getWidth() - 40;

        etkinlikIsimField.setBounds(20, 68, alanGenislik, 30);

        tarihField.setBounds(20, 127, alanGenislik - 45, 30);
        tarihField.setEditable(false);
        tarihField.setText(secilenTarih.format(tarihFormat));

        takvimButonu.setBounds(alanGenislik - 15, 127, 35, 30);

        etkinlikTuruCombo.setBounds(20, 186, alanGenislik, 30);
        konumField.setBounds(20, 245, alanGenislik, 30);
        kontenjanField.setBounds(20, 304, alanGenislik, 30);

        JTextField[] alanlar = {
                etkinlikIsimField,
                tarihField,
                konumField,
                kontenjanField
        };

        for (JTextField alan : alanlar) {
            alan.setFont(new Font("Arial", Font.PLAIN, 14));
            alan.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 205, 215)),
                    BorderFactory.createEmptyBorder(4, 10, 4, 10)
            ));
            formPanel.add(alan);
        }

        etkinlikTuruCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(etkinlikTuruCombo);

        takvimButonu.setFont(new Font("Arial", Font.BOLD, 14));
        takvimButonu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        takvimButonu.setFocusPainted(false);
        formPanel.add(takvimButonu);

        takvimButonu.addActionListener(e -> TakvimAc());

        KarakterFiltresiUygula(etkinlikIsimField, false);
        KarakterFiltresiUygula(konumField, false);
        KarakterFiltresiUygula(kontenjanField, true);
    }

    public void textArea() {
        aciklamaArea.setFont(new Font("Arial", Font.PLAIN, 14));
        aciklamaArea.setLineWrap(true);
        aciklamaArea.setWrapStyleWord(true);
        aciklamaArea.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        aciklamaScroll.setBounds(20, 363, formPanel.getWidth() - 40, 65);
        aciklamaScroll.setBorder(BorderFactory.createLineBorder(new Color(200, 205, 215)));

        formPanel.add(aciklamaScroll);
        KarakterFiltresiUygula(aciklamaArea, false);
    }

    public void buttons() {
        ekleButonu.setBounds(20, 440, formPanel.getWidth() - 40, 36);
        ekleButonu.setBackground(new Color(23, 43, 77));
        ekleButonu.setForeground(Color.WHITE);
        ekleButonu.setFont(new Font("Arial", Font.BOLD, 14));
        ekleButonu.setFocusPainted(false);
        ekleButonu.setBorderPainted(false);
        ekleButonu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        ekleButonu.addActionListener(e -> EtkinlikEkle());
        formPanel.add(ekleButonu);

        guncelleButonu.setBounds(20, 484, formPanel.getWidth() - 40, 36);
        guncelleButonu.setBackground(new Color(230, 155, 45));
        guncelleButonu.setForeground(Color.WHITE);
        guncelleButonu.setFont(new Font("Arial", Font.BOLD, 14));
        guncelleButonu.setFocusPainted(false);
        guncelleButonu.setBorderPainted(false);
        guncelleButonu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        guncelleButonu.addActionListener(e -> EtkinlikGuncelle());
        formPanel.add(guncelleButonu);

        silButonu.setBounds(20, 528, formPanel.getWidth() - 40, 36);
        silButonu.setBackground(new Color(190, 55, 55));
        silButonu.setForeground(Color.WHITE);
        silButonu.setFont(new Font("Arial", Font.BOLD, 14));
        silButonu.setFocusPainted(false);
        silButonu.setBorderPainted(false);
        silButonu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        silButonu.addActionListener(e -> EtkinlikSil());
        formPanel.add(silButonu);

        geriAlButonu.setBackground(new Color(60, 130, 80));
        istatistikButonu.setBackground(new Color(80, 90, 110));
        for (JButton buton : new JButton[]{geriAlButonu, istatistikButonu}) {
            buton.setForeground(Color.WHITE);
            buton.setFont(new Font("Arial", Font.BOLD, 14));
            buton.setFocusPainted(false);
            buton.setBorderPainted(false);
            buton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            formPanel.add(buton);
        }
        geriAlButonu.addActionListener(e -> SilineniGeriAl());
        istatistikButonu.addActionListener(e -> TurIstatistigiGoster());
    }

    // HashSet: aynı ad ve tarihte ikinci kaydı engeller
    public boolean KayitVarMi(String isim, String tarih, int haricSatir) {
        Locale tr = Locale.forLanguageTag("tr-TR");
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
                gunButonu.setFont(new Font("Arial", Font.PLAIN, 13));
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
    // sadeceRakam true ise yalnızca rakam girilebilir.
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

        JOptionPane.showMessageDialog(form, "Etkinlik başarıyla eklendi!");

        etkinlikIsimField.setText("");
        konumField.setText("");
        kontenjanField.setText("");
        aciklamaArea.setText("");
        secilenTarih = LocalDate.now();
        tarihField.setText(secilenTarih.format(tarihFormat));
        etkinlikTuruCombo.setSelectedIndex(0);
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
        JOptionPane.showMessageDialog(form, "Etkinlik başarıyla güncellendi!");
    }

    public void TabloOlustur() {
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
        etkinlikTablosu.setFont(new Font("Arial", Font.PLAIN, 14));
        etkinlikTablosu.setRowHeight(35);
        etkinlikTablosu.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        etkinlikTablosu.getTableHeader().setBackground(new Color(23, 43, 77));
        etkinlikTablosu.getTableHeader().setForeground(Color.WHITE);
        etkinlikTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        etkinlikTablosu.getColumnModel().getColumn(0).setMinWidth(0);
        etkinlikTablosu.getColumnModel().getColumn(0).setMaxWidth(0);
        etkinlikTablosu.getColumnModel().getColumn(0).setWidth(0);

        tabloScroll = new JScrollPane(etkinlikTablosu);
        tabloScroll.setBounds(15, 15, tabloPanel.getWidth() - 30, tabloPanel.getHeight() - 30);

        etkinlikTablosu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                EtkinlikSec();
            }
        });

        tabloPanel.add(tabloScroll);
        EtkinlikleriYukle();
    }

    public void pencereBoyutuDegisti() {
        yonetimPaneli.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int genislik = yonetimPaneli.getWidth();
                int yukseklik = yonetimPaneli.getHeight();

                baslikPanel.setBounds(0, 0, genislik, 80);
                formPanel.setBounds(20, 95, (int) (genislik * 0.30), Math.max(yukseklik - 115, 580));

                int tabloX = (int) (genislik * 0.33);
                tabloPanel.setBounds(tabloX, 95, genislik - tabloX - 20, Math.max(yukseklik - 115, 580));

                int etiketGenislik = formPanel.getWidth() - 40;

                formBaslik.setBounds(20, 10, etiketGenislik, 30);
                etkinlikIsimLabel.setBounds(20, 45, etiketGenislik, 22);
                tarihLabel.setBounds(20, 104, etiketGenislik, 22);
                etkinlikTuruLabel.setBounds(20, 163, etiketGenislik, 22);
                konumLabel.setBounds(20, 222, etiketGenislik, 22);
                kontenjanLabel.setBounds(20, 281, etiketGenislik, 22);
                aciklamaLabel.setBounds(20, 340, etiketGenislik, 22);

                etkinlikIsimField.setBounds(20, 68, etiketGenislik, 30);
                tarihField.setBounds(20, 127, etiketGenislik - 45, 30);
                takvimButonu.setBounds(etiketGenislik - 15, 127, 35, 30);
                etkinlikTuruCombo.setBounds(20, 186, etiketGenislik, 30);
                konumField.setBounds(20, 245, etiketGenislik, 30);
                kontenjanField.setBounds(20, 304, etiketGenislik, 30);
                aciklamaScroll.setBounds(20, 363, etiketGenislik, 65);

                ekleButonu.setBounds(20, 440, etiketGenislik, 36);
                int yarim = (etiketGenislik - 10) / 2;
                guncelleButonu.setBounds(20, 484, yarim, 36);
                istatistikButonu.setBounds(30 + yarim, 484, yarim, 36);
                silButonu.setBounds(20, 528, yarim, 36);
                geriAlButonu.setBounds(30 + yarim, 528, yarim, 36);

                tabloScroll.setBounds(15, 15, tabloPanel.getWidth() - 30, tabloPanel.getHeight() - 30);
            }
        });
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

    // Sidebar Navigasyon Butonu (Ozan'ın eklediği menü)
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