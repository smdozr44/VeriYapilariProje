
package form;

import veriTabani.EtkinlikDosyaIslemleri;

import java.util.ArrayList;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;

public class formUI {

    JFrame form = new JFrame();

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
    JButton guncelleButonu = new JButton("Etkinlik Güncelle");
    JButton silButonu = new JButton("Etkinlik Sil");

    JTable etkinlikTablosu;
    DefaultTableModel tabloModel;
    JScrollPane tabloScroll;

    int sonrakiID = 1;

    LocalDate secilenTarih = LocalDate.now();

    DateTimeFormatter tarihFormat =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");

    EtkinlikDosyaIslemleri dosyaIslemleri =
            new EtkinlikDosyaIslemleri();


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
        form.setResizable(false);
        form.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        form.setLocationRelativeTo(null);
        form.setLayout(null);
    }


    public void paneller() {

        baslikPanel.setBounds(0, 0, 1200, 100);
        baslikPanel.setBackground(new Color(23, 43, 77));
        baslikPanel.setLayout(null);

        formPanel.setBounds(20, 120, 350, 620);
        formPanel.setBackground(new Color(240, 243, 247));
        formPanel.setLayout(null);

        tabloPanel.setBounds(390, 120, 790, 620);
        tabloPanel.setBackground(Color.WHITE);
        tabloPanel.setLayout(null);

        form.add(baslikPanel);
        form.add(formPanel);
        form.add(tabloPanel);
    }


    public void labels() {

        baslikLabel.setBounds(30, 25, 700, 50);
        baslikLabel.setFont(new Font("Arial", Font.BOLD, 25));
        baslikLabel.setForeground(Color.WHITE);

        baslikPanel.add(baslikLabel);

        formBaslik.setBounds(20, 15, 300, 35);
        formBaslik.setFont(new Font("Arial", Font.BOLD, 20));
        formBaslik.setForeground(new Color(23, 43, 77));

        formPanel.add(formBaslik);

        etkinlikIsimLabel.setBounds(20, 55, 300, 25);
        tarihLabel.setBounds(20, 120, 300, 25);
        etkinlikTuruLabel.setBounds(20, 185, 300, 25);
        konumLabel.setBounds(20, 250, 300, 25);
        kontenjanLabel.setBounds(20, 315, 300, 25);
        aciklamaLabel.setBounds(20, 380, 300, 25);

        JLabel[] etiketler = {
                etkinlikIsimLabel,
                tarihLabel,
                etkinlikTuruLabel,
                konumLabel,
                kontenjanLabel,
                aciklamaLabel
        };

        for (JLabel etiket : etiketler) {

            etiket.setFont(new Font("Arial", Font.BOLD, 15));
            etiket.setForeground(new Color(50, 50, 50));

            formPanel.add(etiket);
        }
    }


    public void textFields() {

        int alanGenislik = formPanel.getWidth() - 40;

        etkinlikIsimField.setBounds(20, 80, alanGenislik, 32);

        tarihField.setBounds(20, 145, alanGenislik - 50, 32);
        tarihField.setEditable(false);
        tarihField.setText(secilenTarih.format(tarihFormat));

        takvimButonu.setBounds(alanGenislik - 15, 145, 35, 32);

        etkinlikTuruCombo.setBounds(20, 210, alanGenislik, 32);

        konumField.setBounds(20, 275, alanGenislik, 32);

        kontenjanField.setBounds(20, 340, alanGenislik, 32);

        JTextField[] alanlar = {
                etkinlikIsimField,
                tarihField,
                konumField,
                kontenjanField
        };

        for (JTextField alan : alanlar) {

            alan.setFont(new Font("Arial", Font.PLAIN, 15));

            alan.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                            new Color(200, 205, 215)
                    ),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));

            formPanel.add(alan);
        }

        etkinlikTuruCombo.setFont(new Font("Arial", Font.PLAIN, 15));
        formPanel.add(etkinlikTuruCombo);

        takvimButonu.setFont(new Font("Arial", Font.BOLD, 14));
        takvimButonu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        takvimButonu.setFocusPainted(false);
        formPanel.add(takvimButonu);

        takvimButonu.addActionListener(e -> TakvimAc());

        // Metin alanlarına karakter kısıtlaması uygula.
        KarakterFiltresiUygula(etkinlikIsimField, false);
        KarakterFiltresiUygula(konumField, false);

        // Kontenjan alanına yalnızca rakam girilebilir.
        KarakterFiltresiUygula(kontenjanField, true);
    }


    public void textArea() {

        aciklamaArea.setFont(new Font("Arial", Font.PLAIN, 15));
        aciklamaArea.setLineWrap(true);
        aciklamaArea.setWrapStyleWord(true);

        aciklamaArea.setBorder(
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        );

        aciklamaScroll.setBounds(
                20, 405, formPanel.getWidth() - 40, 75
        );

        aciklamaScroll.setBorder(
                BorderFactory.createLineBorder(
                        new Color(200, 205, 215)
                )
        );

        formPanel.add(aciklamaScroll);

        KarakterFiltresiUygula(aciklamaArea, false);
    }


    public void buttons() {

        ekleButonu.setBounds(
                20, 490, formPanel.getWidth() - 40, 40
        );

        ekleButonu.setBackground(new Color(23, 43, 77));
        ekleButonu.setForeground(Color.WHITE);
        ekleButonu.setFont(new Font("Arial", Font.BOLD, 15));
        ekleButonu.setFocusPainted(false);
        ekleButonu.setBorderPainted(false);
        ekleButonu.setCursor(new Cursor(Cursor.HAND_CURSOR));

        ekleButonu.addActionListener(e -> EtkinlikEkle());

        formPanel.add(ekleButonu);


        guncelleButonu.setBounds(
                20, 540, formPanel.getWidth() - 40, 40
        );

        guncelleButonu.setBackground(new Color(230, 155, 45));
        guncelleButonu.setForeground(Color.WHITE);
        guncelleButonu.setFont(new Font("Arial", Font.BOLD, 15));
        guncelleButonu.setFocusPainted(false);
        guncelleButonu.setBorderPainted(false);
        guncelleButonu.setCursor(new Cursor(Cursor.HAND_CURSOR));

        guncelleButonu.addActionListener(e -> EtkinlikGuncelle());

        formPanel.add(guncelleButonu);


        silButonu.setBounds(
                20, 590, formPanel.getWidth() - 40, 40
        );

        silButonu.setBackground(new Color(190, 55, 55));
        silButonu.setForeground(Color.WHITE);
        silButonu.setFont(new Font("Arial", Font.BOLD, 15));
        silButonu.setFocusPainted(false);
        silButonu.setBorderPainted(false);
        silButonu.setCursor(new Cursor(Cursor.HAND_CURSOR));

        silButonu.addActionListener(e -> EtkinlikSil());

        formPanel.add(silButonu);
    }


    // Takvim penceresini açar.
    public void TakvimAc() {

        JDialog takvimPenceresi = new JDialog(
                form,
                "Tarih Seç",
                true
        );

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

        YearMonth[] gorunenAy = {
                YearMonth.from(secilenTarih)
        };

        Runnable takvimiYenile = () -> {

            gunPanel.removeAll();

            ayLabel.setText(
                    gorunenAy[0].getMonthValue() + "."
                            + gorunenAy[0].getYear()
            );

            String[] gunler = {
                    "Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz"
            };

            for (String gun : gunler) {

                JLabel gunLabel = new JLabel(
                        gun,
                        SwingConstants.CENTER
                );

                gunPanel.add(gunLabel);
            }

            int ilkGun = gorunenAy[0]
                    .atDay(1)
                    .getDayOfWeek()
                    .getValue();

            int ayGunSayisi = gorunenAy[0].lengthOfMonth();

            for (int i = 1; i < ilkGun; i++) {

                gunPanel.add(new JLabel(""));
            }

            for (int gun = 1; gun <= ayGunSayisi; gun++) {

                int secilecekGun = gun;

                JButton gunButonu = new JButton(
                        String.valueOf(gun)
                );

                gunButonu.setFont(new Font("Arial", Font.PLAIN, 13));
                gunButonu.setMargin(new Insets(1, 1, 1, 1));
                gunButonu.setFocusPainted(false);
                gunButonu.setPreferredSize(new Dimension(45, 35));

                gunButonu.addActionListener(e -> {

                    secilenTarih = gorunenAy[0].atDay(secilecekGun);

                    tarihField.setText(
                            secilenTarih.format(tarihFormat)
                    );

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


    // Girilebilecek karakterleri kontrol eder.
    public void KarakterFiltresiUygula(
            JTextComponent alan,
            boolean sadeceRakam
    ) {

        AbstractDocument belge =
                (AbstractDocument) alan.getDocument();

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
            public void insertString(
                    FilterBypass fb,
                    int offset,
                    String metin,
                    AttributeSet attributes
            ) throws BadLocationException {

                replace(
                        fb,
                        offset,
                        0,
                        metin,
                        attributes
                );
            }


            @Override
            public void replace(
                    FilterBypass fb,
                    int offset,
                    int length,
                    String metin,
                    AttributeSet attributes
            ) throws BadLocationException {

                String temizMetin = karakterleriTemizle(metin);

                fb.replace(
                        offset,
                        length,
                        temizMetin,
                        attributes
                );
            }
        });
    }


    public void EtkinlikEkle() {

        String etkinlikIsim = etkinlikIsimField.getText().trim();

        String tarih = secilenTarih.format(tarihFormat);

        String etkinlikTuru =
                etkinlikTuruCombo.getSelectedItem().toString();

        String konum = konumField.getText().trim();

        String kontenjanMetin = kontenjanField.getText().trim();

        String aciklama = aciklamaArea.getText().trim();


        if (etkinlikIsim.isEmpty()
                || konum.isEmpty()
                || kontenjanMetin.isEmpty()) {

            JOptionPane.showMessageDialog(
                    form,
                    "Lütfen zorunlu alanları doldurun!"
            );

            return;
        }


        int kontenjan;

        try {

            kontenjan = Integer.parseInt(kontenjanMetin);

            if (kontenjan <= 0) {

                JOptionPane.showMessageDialog(
                        form,
                        "Kontenjan sıfırdan büyük olmalıdır!"
                );

                return;
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    form,
                    "Kontenjan alanına geçerli bir sayı girin!"
            );

            return;
        }


        dosyaIslemleri.EtkinlikKaydet(
                sonrakiID + ";"
                        + etkinlikIsim + ";"
                        + tarih + ";"
                        + etkinlikTuru + ";"
                        + konum + ";"
                        + kontenjan + ";"
                        + aciklama
        );


        tabloModel.addRow(new Object[]{
                sonrakiID,
                etkinlikIsim,
                tarih,
                etkinlikTuru,
                konum,
                kontenjan,
                aciklama
        });

        sonrakiID++;


        JOptionPane.showMessageDialog(
                form,
                "Etkinlik başarıyla eklendi!"
        );


        etkinlikIsimField.setText("");
        konumField.setText("");
        kontenjanField.setText("");
        aciklamaArea.setText("");

        secilenTarih = LocalDate.now();

        tarihField.setText(
                secilenTarih.format(tarihFormat)
        );

        etkinlikTuruCombo.setSelectedIndex(0);
    }


    public void EtkinlikSil() {

        int seciliSatir = etkinlikTablosu.getSelectedRow();

        if (seciliSatir == -1) {

            JOptionPane.showMessageDialog(
                    form,
                    "Lütfen silmek istediğiniz etkinliği seçin!"
            );

            return;
        }


        int cevap = JOptionPane.showConfirmDialog(
                form,
                "Seçili etkinliği silmek istediğinize emin misiniz?",
                "Etkinlik Sil",
                JOptionPane.YES_NO_OPTION
        );


        if (cevap == JOptionPane.YES_OPTION) {

            tabloModel.removeRow(seciliSatir);

            DosyayiGuncelle();

            JOptionPane.showMessageDialog(
                    form,
                    "Etkinlik başarıyla silindi!"
            );
        }
    }


    public void EtkinlikSec() {

        int seciliSatir = etkinlikTablosu.getSelectedRow();

        if (seciliSatir == -1) {
            return;
        }


        etkinlikIsimField.setText(
                tabloModel.getValueAt(seciliSatir, 1).toString()
        );

        try {

            secilenTarih = LocalDate.parse(
                    tabloModel.getValueAt(seciliSatir, 2).toString(),
                    tarihFormat
            );

            tarihField.setText(
                    secilenTarih.format(tarihFormat)
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    form,
                    "Tarih okunamadı!"
            );
        }


        etkinlikTuruCombo.setSelectedItem(
                tabloModel.getValueAt(seciliSatir, 3).toString()
        );

        konumField.setText(
                tabloModel.getValueAt(seciliSatir, 4).toString()
        );

        kontenjanField.setText(
                tabloModel.getValueAt(seciliSatir, 5).toString()
        );

        aciklamaArea.setText(
                tabloModel.getValueAt(seciliSatir, 6).toString()
        );
    }


    public void EtkinlikGuncelle() {

        int seciliSatir = etkinlikTablosu.getSelectedRow();

        if (seciliSatir == -1) {

            JOptionPane.showMessageDialog(
                    form,
                    "Lütfen güncellenecek etkinliği seçiniz!"
            );

            return;
        }


        String etkinlikIsim = etkinlikIsimField.getText().trim();

        String tarih = secilenTarih.format(tarihFormat);

        String etkinlikTuru =
                etkinlikTuruCombo.getSelectedItem().toString();

        String konum = konumField.getText().trim();

        String kontenjan = kontenjanField.getText().trim();

        String aciklama = aciklamaArea.getText().trim();


        if (etkinlikIsim.isEmpty()
                || konum.isEmpty()
                || kontenjan.isEmpty()) {

            JOptionPane.showMessageDialog(
                    form,
                    "Lütfen zorunlu alanları doldurunuz!"
            );

            return;
        }


        int kontenjanSayi;

        try {

            kontenjanSayi = Integer.parseInt(kontenjan);

            if (kontenjanSayi <= 0) {

                JOptionPane.showMessageDialog(
                        form,
                        "Kontenjan sıfırdan büyük olmalıdır!"
                );

                return;
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    form,
                    "Kontenjan sayısal bir değer olmalıdır!"
            );

            return;
        }


        tabloModel.setValueAt(etkinlikIsim, seciliSatir, 1);
        tabloModel.setValueAt(tarih, seciliSatir, 2);
        tabloModel.setValueAt(etkinlikTuru, seciliSatir, 3);
        tabloModel.setValueAt(konum, seciliSatir, 4);
        tabloModel.setValueAt(kontenjanSayi, seciliSatir, 5);
        tabloModel.setValueAt(aciklama, seciliSatir, 6);


        DosyayiGuncelle();

        JOptionPane.showMessageDialog(
                form,
                "Etkinlik başarıyla güncellendi!"
        );
    }


    public void TabloOlustur() {

        String[] sutunlar = {
                "ID",
                "Etkinlik Adı",
                "Tarih",
                "Etkinlik Türü",
                "Konum",
                "Kontenjan",
                "Açıklama"
        };


        tabloModel = new DefaultTableModel(sutunlar, 0);

        etkinlikTablosu = new JTable(tabloModel);

        etkinlikTablosu.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        etkinlikTablosu.setRowHeight(35);

        etkinlikTablosu.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        etkinlikTablosu.getTableHeader().setBackground(
                new Color(23, 43, 77)
        );

        etkinlikTablosu.getTableHeader().setForeground(Color.WHITE);

        etkinlikTablosu.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );


        // ID sütununu gizle.
        etkinlikTablosu.getColumnModel()
                .getColumn(0).setMinWidth(0);

        etkinlikTablosu.getColumnModel()
                .getColumn(0).setMaxWidth(0);

        etkinlikTablosu.getColumnModel()
                .getColumn(0).setWidth(0);


        tabloScroll = new JScrollPane(etkinlikTablosu);

        tabloScroll.setBounds(
                15,
                15,
                tabloPanel.getWidth() - 30,
                tabloPanel.getHeight() - 30
        );


        etkinlikTablosu.getSelectionModel()
                .addListSelectionListener(e -> {

                    if (!e.getValueIsAdjusting()) {
                        EtkinlikSec();
                    }
                });


        tabloPanel.add(tabloScroll);

        EtkinlikleriYukle();
    }


    public void pencereBoyutuDegisti() {

        form.addComponentListener(new ComponentAdapter() {

            @Override
            public void componentResized(ComponentEvent e) {

                int genislik =
                        form.getContentPane().getWidth();

                int yukseklik =
                        form.getContentPane().getHeight();


                baslikPanel.setBounds(
                        0, 0, genislik, 100
                );

                formPanel.setBounds(
                        20,
                        120,
                        (int) (genislik * 0.30),
                        Math.max(yukseklik - 140, 650)
                );


                int tabloX = (int) (genislik * 0.33);

                tabloPanel.setBounds(
                        tabloX,
                        120,
                        genislik - tabloX - 20,
                        yukseklik - 140
                );


                int etiketGenislik =
                        formPanel.getWidth() - 40;


                formBaslik.setBounds(
                        20, 15, etiketGenislik, 35
                );

                etkinlikIsimLabel.setBounds(
                        20, 55, etiketGenislik, 25
                );

                tarihLabel.setBounds(
                        20, 120, etiketGenislik, 25
                );

                etkinlikTuruLabel.setBounds(
                        20, 185, etiketGenislik, 25
                );

                konumLabel.setBounds(
                        20, 250, etiketGenislik, 25
                );

                kontenjanLabel.setBounds(
                        20, 315, etiketGenislik, 25
                );

                aciklamaLabel.setBounds(
                        20, 380, etiketGenislik, 25
                );


                etkinlikIsimField.setBounds(
                        20, 80, etiketGenislik, 32
                );

                tarihField.setBounds(
                        20, 145, etiketGenislik - 50, 32
                );

                takvimButonu.setBounds(
                        etiketGenislik - 15, 145, 35, 32
                );

                etkinlikTuruCombo.setBounds(
                        20, 210, etiketGenislik, 32
                );

                konumField.setBounds(
                        20, 275, etiketGenislik, 32
                );

                kontenjanField.setBounds(
                        20, 340, etiketGenislik, 32
                );

                aciklamaScroll.setBounds(
                        20, 405, etiketGenislik, 75
                );


                ekleButonu.setBounds(
                        20, 490, etiketGenislik, 40
                );

                guncelleButonu.setBounds(
                        20, 540, etiketGenislik, 40
                );

                silButonu.setBounds(
                        20, 590, etiketGenislik, 40
                );


                tabloScroll.setBounds(
                        15,
                        15,
                        tabloPanel.getWidth() - 30,
                        tabloPanel.getHeight() - 30
                );
            }
        });
    }


    public void EtkinlikleriYukle() {

        ArrayList<String[]> etkinlikler =
                dosyaIslemleri.EtkinlikleriOku();


        for (String[] etkinlik : etkinlikler) {

            try {

                tabloModel.addRow(new Object[]{
                        Integer.parseInt(etkinlik[0]),
                        etkinlik[1],
                        etkinlik[2],
                        etkinlik[3],
                        etkinlik[4],
                        Integer.parseInt(etkinlik[5]),
                        etkinlik[6]
                });


                int id = Integer.parseInt(etkinlik[0]);

                if (id >= sonrakiID) {
                    sonrakiID = id + 1;
                }

            } catch (NumberFormatException e) {

                System.out.println(
                        "Geçersiz etkinlik kaydı atlandı."
                );
            }
        }
    }


    public void DosyayiGuncelle() {

        ArrayList<String[]> etkinlikler =
                new ArrayList<>();


        for (int i = 0; i < tabloModel.getRowCount(); i++) {

            String[] etkinlik = new String[7];

            for (int j = 0; j < 7; j++) {

                etkinlik[j] =
                        tabloModel.getValueAt(i, j).toString();
            }

            etkinlikler.add(etkinlik);
        }


        dosyaIslemleri.EtkinlikleriKaydet(etkinlikler);
    }
}
