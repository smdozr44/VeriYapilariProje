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
import java.util.ArrayList;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;

public class formUI {

    private static final Color LACIVERT = new Color(23, 43, 77);
    private static final Color LACIVERT_HOVER = new Color(34, 62, 110);
    private static final Color TURUNCU = new Color(230, 155, 45);
    private static final Color TURUNCU_HOVER = new Color(212, 138, 30);
    private static final Color KIRMIZI = new Color(190, 55, 55);
    private static final Color KIRMIZI_HOVER = new Color(165, 42, 42);
    private static final Color ARKA_PLAN = new Color(238, 242, 247);
    private static final Color KENARLIK = new Color(212, 218, 228);
    private static final Color ZEBRA = new Color(247, 249, 252);

    JFrame form = new JFrame();
    JTabbedPane sekmeler = new JTabbedPane();
    JPanel yonetimPaneli = new JPanel();

    JPanel baslikPanel = new JPanel();
    JPanel vurguCizgisi = new JPanel();
    JPanel formPanel = new JPanel();
    JPanel tabloPanel = new JPanel();

    JLabel baslikLabel = new JLabel("KAMPÜS ETKİNLİK YÖNETİM SİSTEMİ");
    JLabel altBaslikLabel = new JLabel("Etkinlik Oluşturma, Güncelleme ve Kontenjan Yönetimi");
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
    JButton guncelleButonu = new JButton("Etkinlik Güncelle");
    JButton silButonu = new JButton("Etkinlik Sil");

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

        form.setVisible(true);
    }

    public void FormUi() {
        form.setTitle("Kampüs Etkinlik Yönetim Sistemi");
        form.setExtendedState(JFrame.MAXIMIZED_BOTH);
        form.setMinimumSize(new Dimension(1100, 700));
        form.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        form.setLocationRelativeTo(null);

        yonetimPaneli.setLayout(null);
        yonetimPaneli.setBackground(ARKA_PLAN);

        sorguPaneli = new EtkinlikSorguPaneli(basvuruManager);
        katilimciPaneli = new KatilimciPaneli(basvuruManager);
        basvuruPaneli = new BasvuruPaneli(basvuruManager);

        sekmeler.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sekmeler.setBackground(Color.WHITE);
        sekmeler.addTab("Etkinlik Yönetimi", yonetimPaneli);
        sekmeler.addTab("Etkinlik Sorgula & Sırala", sorguPaneli);
        sekmeler.addTab("Katılımcı Yönetimi", katilimciPaneli);
        sekmeler.addTab("Başvuru & Yedek Liste", basvuruPaneli);

        sekmeler.addChangeListener(e -> {
            int secili = sekmeler.getSelectedIndex();
            if (secili == 0) {
                EtkinlikleriYukle();
            } else if (secili == 1) {
                sorguPaneli.verileriYenile();
            } else if (secili == 2) {
                katilimciPaneli.katilimcilariYukle();
            } else if (secili == 3) {
                basvuruPaneli.verileriYenile();
            }
        });

        form.add(sekmeler);
    }

    public void paneller() {
        baslikPanel.setBounds(0, 0, 1200, 80);
        baslikPanel.setBackground(LACIVERT);
        baslikPanel.setLayout(null);

        vurguCizgisi.setBounds(0, 77, 1200, 3);
        vurguCizgisi.setBackground(TURUNCU);
        baslikPanel.add(vurguCizgisi);

        formPanel.setBounds(20, 95, 350, 580);
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createLineBorder(KENARLIK));
        formPanel.setLayout(null);

        tabloPanel.setBounds(390, 95, 790, 580);
        tabloPanel.setBackground(Color.WHITE);
        tabloPanel.setBorder(BorderFactory.createLineBorder(KENARLIK));
        tabloPanel.setLayout(null);

        yonetimPaneli.add(baslikPanel);
        yonetimPaneli.add(formPanel);
        yonetimPaneli.add(tabloPanel);
    }

    public void labels() {
        baslikLabel.setBounds(30, 12, 700, 34);
        baslikLabel.setFont(new Font("Segoe UI", Font.BOLD, 23));
        baslikLabel.setForeground(Color.WHITE);
        baslikPanel.add(baslikLabel);

        altBaslikLabel.setBounds(30, 45, 700, 22);
        altBaslikLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        altBaslikLabel.setForeground(new Color(195, 210, 230));
        baslikPanel.add(altBaslikLabel);

        formBaslik.setBounds(20, 12, 300, 30);
        formBaslik.setFont(new Font("Segoe UI", Font.BOLD, 18));
        formBaslik.setForeground(LACIVERT);
        formPanel.add(formBaslik);

        etkinlikIsimLabel.setBounds(20, 48, 300, 20);
        tarihLabel.setBounds(20, 106, 300, 20);
        etkinlikTuruLabel.setBounds(20, 164, 300, 20);
        konumLabel.setBounds(20, 222, 300, 20);
        kontenjanLabel.setBounds(20, 280, 300, 20);
        aciklamaLabel.setBounds(20, 338, 300, 20);

        JLabel[] etiketler = {
                etkinlikIsimLabel,
                tarihLabel,
                etkinlikTuruLabel,
                konumLabel,
                kontenjanLabel,
                aciklamaLabel
        };

        for (JLabel etiket : etiketler) {
            etiket.setFont(new Font("Segoe UI", Font.BOLD, 13));
            etiket.setForeground(new Color(65, 75, 90));
            formPanel.add(etiket);
        }
    }

    public void textFields() {
        int alanGenislik = formPanel.getWidth() - 40;

        etkinlikIsimField.setBounds(20, 70, alanGenislik, 30);

        tarihField.setBounds(20, 128, alanGenislik - 45, 30);
        tarihField.setEditable(false);
        tarihField.setBackground(new Color(248, 250, 252));
        tarihField.setText(secilenTarih.format(tarihFormat));

        takvimButonu.setBounds(alanGenislik - 15, 128, 35, 30);

        etkinlikTuruCombo.setBounds(20, 186, alanGenislik, 30);
        konumField.setBounds(20, 244, alanGenislik, 30);
        kontenjanField.setBounds(20, 302, alanGenislik, 30);

        JTextField[] alanlar = {
                etkinlikIsimField,
                tarihField,
                konumField,
                kontenjanField
        };

        for (JTextField alan : alanlar) {
            alan.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            alan.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(KENARLIK),
                    BorderFactory.createEmptyBorder(4, 10, 4, 10)
            ));
            formPanel.add(alan);
        }

        etkinlikTuruCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        etkinlikTuruCombo.setBackground(Color.WHITE);
        formPanel.add(etkinlikTuruCombo);

        takvimButonu.setFont(new Font("Segoe UI", Font.BOLD, 14));
        takvimButonu.setBackground(new Color(235, 240, 248));
        takvimButonu.setForeground(LACIVERT);
        takvimButonu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        takvimButonu.setFocusPainted(false);
        formPanel.add(takvimButonu);

        takvimButonu.addActionListener(e -> TakvimAc());

        KarakterFiltresiUygula(etkinlikIsimField, false);
        KarakterFiltresiUygula(konumField, false);
        KarakterFiltresiUygula(kontenjanField, true);
    }

    public void textArea() {
        aciklamaArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        aciklamaArea.setLineWrap(true);
        aciklamaArea.setWrapStyleWord(true);
        aciklamaArea.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        aciklamaScroll.setBounds(20, 360, formPanel.getWidth() - 40, 65);
        aciklamaScroll.setBorder(BorderFactory.createLineBorder(KENARLIK));

        formPanel.add(aciklamaScroll);
        KarakterFiltresiUygula(aciklamaArea, false);
    }

    public void buttons() {
        butonHazirla(ekleButonu, 440, LACIVERT, LACIVERT_HOVER);
        ekleButonu.addActionListener(e -> EtkinlikEkle());

        butonHazirla(guncelleButonu, 484, TURUNCU, TURUNCU_HOVER);
        guncelleButonu.addActionListener(e -> EtkinlikGuncelle());

        butonHazirla(silButonu, 528, KIRMIZI, KIRMIZI_HOVER);
        silButonu.addActionListener(e -> EtkinlikSil());
    }

    private void butonHazirla(JButton buton, int y, Color normalRenk, Color hoverRenk) {
        buton.setBounds(20, y, formPanel.getWidth() - 40, 36);
        buton.setBackground(normalRenk);
        buton.setForeground(Color.WHITE);
        buton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        buton.setFocusPainted(false);
        buton.setBorderPainted(false);
        buton.setCursor(new Cursor(Cursor.HAND_CURSOR));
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
        formPanel.add(buton);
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
        ayLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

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
                gunButonu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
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
        etkinlikTablosu.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        etkinlikTablosu.setRowHeight(36);
        etkinlikTablosu.setShowVerticalLines(false);
        etkinlikTablosu.setGridColor(new Color(230, 235, 242));
        etkinlikTablosu.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        etkinlikTablosu.getTableHeader().setBackground(LACIVERT);
        etkinlikTablosu.getTableHeader().setForeground(Color.WHITE);
        etkinlikTablosu.getTableHeader().setPreferredSize(new Dimension(0, 38));
        etkinlikTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        etkinlikTablosu.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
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

        etkinlikTablosu.getColumnModel().getColumn(0).setMinWidth(0);
        etkinlikTablosu.getColumnModel().getColumn(0).setMaxWidth(0);
        etkinlikTablosu.getColumnModel().getColumn(0).setWidth(0);

        tabloScroll = new JScrollPane(etkinlikTablosu);
        tabloScroll.setBorder(BorderFactory.createLineBorder(KENARLIK));
        tabloScroll.getViewport().setBackground(Color.WHITE);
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
                vurguCizgisi.setBounds(0, 77, genislik, 3);
                formPanel.setBounds(20, 95, (int) (genislik * 0.30), Math.max(yukseklik - 115, 580));

                int tabloX = (int) (genislik * 0.33);
                tabloPanel.setBounds(tabloX, 95, genislik - tabloX - 20, Math.max(yukseklik - 115, 580));

                int etiketGenislik = formPanel.getWidth() - 40;

                formBaslik.setBounds(20, 12, etiketGenislik, 30);
                etkinlikIsimLabel.setBounds(20, 48, etiketGenislik, 20);
                tarihLabel.setBounds(20, 106, etiketGenislik, 20);
                etkinlikTuruLabel.setBounds(20, 164, etiketGenislik, 20);
                konumLabel.setBounds(20, 222, etiketGenislik, 20);
                kontenjanLabel.setBounds(20, 280, etiketGenislik, 20);
                aciklamaLabel.setBounds(20, 338, etiketGenislik, 20);

                etkinlikIsimField.setBounds(20, 70, etiketGenislik, 30);
                tarihField.setBounds(20, 128, etiketGenislik - 45, 30);
                takvimButonu.setBounds(etiketGenislik - 15, 128, 35, 30);
                etkinlikTuruCombo.setBounds(20, 186, etiketGenislik, 30);
                konumField.setBounds(20, 244, etiketGenislik, 30);
                kontenjanField.setBounds(20, 302, etiketGenislik, 30);
                aciklamaScroll.setBounds(20, 360, etiketGenislik, 65);

                ekleButonu.setBounds(20, 440, etiketGenislik, 36);
                guncelleButonu.setBounds(20, 484, etiketGenislik, 36);
                silButonu.setBounds(20, 528, etiketGenislik, 36);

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
}