package form;

import model.Basvuru;
import model.Etkinlik;
import model.Katilimci;
import service.BasvuruManager;
import veriTabani.KatilimciDosyaIslemleri;
import veriYapilari.Dugum;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class BasvuruPaneli extends JPanel {

    private static final Color LACIVERT = new Color(23, 43, 77);
    private static final Color LACIVERT_HOVER = new Color(34, 62, 110);
    private static final Color ARKA_PLAN = new Color(238, 242, 247);
    private static final Color KENARLIK = new Color(212, 218, 228);
    private static final Color YAZI = new Color(55, 62, 75);
    private static final Color ZEBRA = new Color(247, 249, 252);
    private static final Color TURUNCU = new Color(230, 155, 45);
    private static final Color KIRMIZI = new Color(190, 55, 55);
    private static final Color KIRMIZI_HOVER = new Color(165, 42, 42);
    private static final Color YESIL_YAZI = new Color(28, 135, 78);
    private static final Color YEDEK_YAZI = new Color(205, 120, 15);

    private final BasvuruManager basvuruManager;
    private final KatilimciDosyaIslemleri katilimciDosya = new KatilimciDosyaIslemleri();
    private final DateTimeFormatter zamanFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    private ArrayList<Etkinlik> etkinlikler = new ArrayList<>();
    private ArrayList<Katilimci> katilimcilar = new ArrayList<>();

    private final JComboBox<Etkinlik> etkinlikCombo = new JComboBox<>();
    private final JComboBox<Katilimci> katilimciCombo = new JComboBox<>();
    private final JLabel kontenjanBilgiLabel = new JLabel(" ");
    private final JButton basvurButonu = new JButton("Başvuru Yap");
    private final JButton iptalButonu = new JButton("Seçili Başvuruyu İptal Et");

    private final JComboBox<String> filtreEtkinlikCombo = new JComboBox<>();
    private final JComboBox<String> filtreDurumCombo = new JComboBox<>(
            new String[]{"Tümü", "ASIL", "YEDEK", "IPTAL"}
    );

    private DefaultTableModel basvuruTabloModel;
    private JTable basvuruTablosu;

    private DefaultTableModel yedekTabloModel;
    private JTable yedekTablosu;

    private boolean yenileniyor = false;

    public BasvuruPaneli(BasvuruManager basvuruManager) {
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
        govde.add(solPanel(), BorderLayout.WEST);
        govde.add(sagPanel(), BorderLayout.CENTER);
        add(govde, BorderLayout.CENTER);

        etkinlikCombo.addActionListener(e -> {
            if (!yenileniyor) {
                seciliEtkinlikBilgisiniGoster();
                yedekKuyrugunuGoster();
            }
        });

        filtreEtkinlikCombo.addActionListener(e -> {
            if (!yenileniyor) {
                basvuruTablosunuDoldur();
            }
        });

        filtreDurumCombo.addActionListener(e -> {
            if (!yenileniyor) {
                basvuruTablosunuDoldur();
            }
        });

        basvurButonu.addActionListener(e -> basvuruYap());
        iptalButonu.addActionListener(e -> basvuruIptalEt());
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

        JLabel altBaslik = new JLabel("Başvuru İşlemleri ve Yedek Kuyruk Takibi");
        altBaslik.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        altBaslik.setForeground(new Color(195, 210, 230));

        yaziPanel.add(baslik);
        yaziPanel.add(altBaslik);
        panel.add(yaziPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel solPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setPreferredSize(new Dimension(350, 0));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KENARLIK),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel baslik = new JLabel("BAŞVURU İŞLEMLERİ");
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 18));
        baslik.setForeground(LACIVERT);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel etkinlikEtiket = etiketOlustur("Etkinlik Seç");
        etkinlikCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        etkinlikCombo.setBackground(Color.WHITE);
        etkinlikCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        etkinlikCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel katilimciEtiket = etiketOlustur("Katılımcı Seç");
        katilimciCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        katilimciCombo.setBackground(Color.WHITE);
        katilimciCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        katilimciCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel bilgiKutusu = new JPanel(new BorderLayout());
        bilgiKutusu.setBackground(new Color(245, 248, 252));
        bilgiKutusu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KENARLIK),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        bilgiKutusu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        bilgiKutusu.setAlignmentX(Component.LEFT_ALIGNMENT);

        kontenjanBilgiLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        kontenjanBilgiLabel.setForeground(LACIVERT);
        bilgiKutusu.add(kontenjanBilgiLabel, BorderLayout.CENTER);

        butonStili(basvurButonu, LACIVERT, LACIVERT_HOVER);
        butonStili(iptalButonu, KIRMIZI, KIRMIZI_HOVER);

        panel.add(baslik);
        panel.add(Box.createVerticalStrut(18));
        panel.add(etkinlikEtiket);
        panel.add(Box.createVerticalStrut(6));
        panel.add(etkinlikCombo);
        panel.add(Box.createVerticalStrut(14));
        panel.add(katilimciEtiket);
        panel.add(Box.createVerticalStrut(6));
        panel.add(katilimciCombo);
        panel.add(Box.createVerticalStrut(16));
        panel.add(bilgiKutusu);
        panel.add(Box.createVerticalStrut(18));
        panel.add(basvurButonu);
        panel.add(Box.createVerticalStrut(12));
        panel.add(iptalButonu);

        return panel;
    }

    private JLabel etiketOlustur(String metin) {
        JLabel etiket = new JLabel(metin);
        etiket.setFont(new Font("Segoe UI", Font.BOLD, 13));
        etiket.setForeground(YAZI);
        etiket.setAlignmentX(Component.LEFT_ALIGNMENT);
        return etiket;
    }

    private void butonStili(JButton buton, Color normalRenk, Color hoverRenk) {
        buton.setBackground(normalRenk);
        buton.setForeground(Color.WHITE);
        buton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        buton.setFocusPainted(false);
        buton.setBorderPainted(false);
        buton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        buton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        buton.setPreferredSize(new Dimension(100, 40));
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

    private JPanel sagPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KENARLIK),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JPanel filtrePaneli = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filtrePaneli.setBackground(Color.WHITE);

        JLabel eFiltreLabel = new JLabel("Etkinlik:");
        eFiltreLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        eFiltreLabel.setForeground(YAZI);
        filtreEtkinlikCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        filtreEtkinlikCombo.setBackground(Color.WHITE);
        filtreEtkinlikCombo.setPreferredSize(new Dimension(240, 32));

        JLabel dFiltreLabel = new JLabel("Durum:");
        dFiltreLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        dFiltreLabel.setForeground(YAZI);
        filtreDurumCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        filtreDurumCombo.setBackground(Color.WHITE);
        filtreDurumCombo.setPreferredSize(new Dimension(130, 32));

        filtrePaneli.add(eFiltreLabel);
        filtrePaneli.add(filtreEtkinlikCombo);
        filtrePaneli.add(dFiltreLabel);
        filtrePaneli.add(filtreDurumCombo);

        String[] basvuruSutunlar = {
                "ID", "Etkinlik ID", "Etkinlik Adı", "Katılımcı No", "Ad Soyad", "Başvuru Tarihi", "Durum"
        };
        basvuruTabloModel = new DefaultTableModel(basvuruSutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        basvuruTablosu = new JTable(basvuruTabloModel);
        tabloStiliUygula(basvuruTablosu, true);
        sutunGizle(basvuruTablosu, 0);
        sutunGizle(basvuruTablosu, 1);

        JPanel altPanel = new JPanel(new BorderLayout(0, 6));
        altPanel.setBackground(Color.WHITE);
        altPanel.setPreferredSize(new Dimension(0, 190));

        JLabel yedekBaslik = new JLabel("Seçili Etkinliğin Yedek Listesi (Başvuru Tarihine Göre Kuyruk Sırası)");
        yedekBaslik.setFont(new Font("Segoe UI", Font.BOLD, 14));
        yedekBaslik.setForeground(LACIVERT);

        String[] yedekSutunlar = {"Sıra", "Katılımcı No", "Ad Soyad", "Başvuru Tarihi"};
        yedekTabloModel = new DefaultTableModel(yedekSutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        yedekTablosu = new JTable(yedekTabloModel);
        tabloStiliUygula(yedekTablosu, false);

        JScrollPane basvuruScroll = new JScrollPane(basvuruTablosu);
        basvuruScroll.setBorder(BorderFactory.createLineBorder(KENARLIK));
        basvuruScroll.getViewport().setBackground(Color.WHITE);

        JScrollPane yedekScroll = new JScrollPane(yedekTablosu);
        yedekScroll.setBorder(BorderFactory.createLineBorder(KENARLIK));
        yedekScroll.getViewport().setBackground(Color.WHITE);

        altPanel.add(yedekBaslik, BorderLayout.NORTH);
        altPanel.add(yedekScroll, BorderLayout.CENTER);

        panel.add(filtrePaneli, BorderLayout.NORTH);
        panel.add(basvuruScroll, BorderLayout.CENTER);
        panel.add(altPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void tabloStiliUygula(JTable tablo, boolean durumRenklendir) {
        tablo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tablo.setRowHeight(34);
        tablo.setShowVerticalLines(false);
        tablo.setGridColor(new Color(230, 235, 242));
        tablo.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tablo.getTableHeader().setBackground(LACIVERT);
        tablo.getTableHeader().setForeground(Color.WHITE);
        tablo.getTableHeader().setPreferredSize(new Dimension(0, 36));
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tablo.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                c.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

                if (isSelected) {
                    c.setBackground(LACIVERT);
                    c.setForeground(Color.WHITE);
                    c.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                } else {
                    c.setBackground((row % 2 == 0) ? Color.WHITE : ZEBRA);
                    c.setForeground(new Color(45, 50, 60));
                    c.setFont(new Font("Segoe UI", Font.PLAIN, 14));

                    if (durumRenklendir && column == 6 && value != null) {
                        String durum = value.toString();
                        c.setFont(new Font("Segoe UI", Font.BOLD, 13));
                        if (durum.equals("ASIL")) {
                            c.setForeground(YESIL_YAZI);
                        } else if (durum.equals("YEDEK")) {
                            c.setForeground(YEDEK_YAZI);
                        } else if (durum.equals("IPTAL")) {
                            c.setForeground(KIRMIZI);
                        }
                    }
                }
                return c;
            }
        });
    }

    private void sutunGizle(JTable tablo, int sutunIndex) {
        tablo.getColumnModel().getColumn(sutunIndex).setMinWidth(0);
        tablo.getColumnModel().getColumn(sutunIndex).setMaxWidth(0);
        tablo.getColumnModel().getColumn(sutunIndex).setWidth(0);
    }

    public void verileriYenile() {
        yenileniyor = true;

        int oncekiEtkinlikId = -1;
        if (etkinlikCombo.getSelectedItem() instanceof Etkinlik) {
            oncekiEtkinlikId = ((Etkinlik) etkinlikCombo.getSelectedItem()).getId();
        }

        etkinlikler = basvuruManager.etkinlikleriVeBasvurulariYukle();

        katilimcilar.clear();
        for (String[] k : katilimciDosya.KatilimcilariOku()) {
            try {
                katilimcilar.add(Katilimci.satirdanOlustur(k));
            } catch (NumberFormatException e) {
                System.out.println("Hatalı katılımcı satırı atlandı.");
            }
        }

        etkinlikCombo.removeAllItems();
        filtreEtkinlikCombo.removeAllItems();
        filtreEtkinlikCombo.addItem("Tümü");

        int secilecekIndex = 0;
        for (int i = 0; i < etkinlikler.size(); i++) {
            Etkinlik e = etkinlikler.get(i);
            etkinlikCombo.addItem(e);
            filtreEtkinlikCombo.addItem(e.getId() + " - " + e.getAd());
            if (e.getId() == oncekiEtkinlikId) {
                secilecekIndex = i;
            }
        }

        if (etkinlikCombo.getItemCount() > 0) {
            etkinlikCombo.setSelectedIndex(secilecekIndex);
        }

        katilimciCombo.removeAllItems();
        for (Katilimci k : katilimcilar) {
            katilimciCombo.addItem(k);
        }

        yenileniyor = false;

        seciliEtkinlikBilgisiniGoster();
        basvuruTablosunuDoldur();
        yedekKuyrugunuGoster();
    }

    private void seciliEtkinlikBilgisiniGoster() {
        Etkinlik secili = (Etkinlik) etkinlikCombo.getSelectedItem();
        if (secili == null) {
            kontenjanBilgiLabel.setText("Kayıtlı etkinlik yok.");
            return;
        }

        kontenjanBilgiLabel.setText(
                "Kontenjan: " + secili.getKontenjan()
                        + "   |   Asil: " + secili.getAsilKayitSayisi()
                        + "   |   Yedek: " + secili.getYedekListesi().getBoyut()
        );
    }

    private void basvuruTablosunuDoldur() {
        basvuruTabloModel.setRowCount(0);

        String seciliEtkinlikFiltre = (filtreEtkinlikCombo.getSelectedItem() == null)
                ? "Tümü" : filtreEtkinlikCombo.getSelectedItem().toString();
        String seciliDurumFiltre = (filtreDurumCombo.getSelectedItem() == null)
                ? "Tümü" : filtreDurumCombo.getSelectedItem().toString();

        int filtreEtkinlikId = -1;
        if (!seciliEtkinlikFiltre.equals("Tümü")) {
            filtreEtkinlikId = Integer.parseInt(seciliEtkinlikFiltre.split(" - ")[0]);
        }

        for (Basvuru b : basvuruManager.getTumBasvurular()) {
            if (filtreEtkinlikId != -1 && b.getEtkinlikId() != filtreEtkinlikId) {
                continue;
            }
            if (!seciliDurumFiltre.equals("Tümü") && !b.getDurum().equals(seciliDurumFiltre)) {
                continue;
            }

            Etkinlik e = basvuruManager.etkinlikBul(etkinlikler, b.getEtkinlikId());
            Katilimci k = katilimciBul(b.getKatilimciId());

            String etkinlikAd = (e != null) ? e.getAd() : "Silinmiş Etkinlik";
            String katilimciNo = (k != null) ? k.getKatilimciNo() : "-";
            String katilimciAd = (k != null) ? k.getAdSoyad() : "Silinmiş Katılımcı";

            basvuruTabloModel.addRow(new Object[]{
                    b.getId(),
                    b.getEtkinlikId(),
                    etkinlikAd,
                    katilimciNo,
                    katilimciAd,
                    b.getBasvuruZamani().format(zamanFormat),
                    b.getDurum()
            });
        }
    }

    private void yedekKuyrugunuGoster() {
        yedekTabloModel.setRowCount(0);
        Etkinlik secili = (Etkinlik) etkinlikCombo.getSelectedItem();
        if (secili == null) {
            return;
        }

        Dugum gezgin = secili.getYedekListesi().getBas();
        int sira = 1;
        while (gezgin != null) {
            Basvuru b = gezgin.veri;
            Katilimci k = katilimciBul(b.getKatilimciId());
            String no = (k != null) ? k.getKatilimciNo() : "-";
            String ad = (k != null) ? k.getAdSoyad() : "Silinmiş Katılımcı";

            yedekTabloModel.addRow(new Object[]{
                    sira++,
                    no,
                    ad,
                    b.getBasvuruZamani().format(zamanFormat)
            });
            gezgin = gezgin.sonraki;
        }
    }

    private void basvuruYap() {
        Etkinlik seciliEtkinlik = (Etkinlik) etkinlikCombo.getSelectedItem();
        Katilimci seciliKatilimci = (Katilimci) katilimciCombo.getSelectedItem();

        if (seciliEtkinlik == null || seciliKatilimci == null) {
            JOptionPane.showMessageDialog(this, "Lütfen hem etkinlik hem de katılımcı seçin!");
            return;
        }

        Basvuru sonuc = basvuruManager.basvuruYap(seciliEtkinlik, seciliKatilimci.getId());
        if (sonuc == null) {
            JOptionPane.showMessageDialog(this, "Bu katılımcının bu etkinliğe zaten aktif bir başvurusu var!");
            return;
        }

        if (sonuc.getDurum().equals("ASIL")) {
            JOptionPane.showMessageDialog(this, "Başvuru başarılı! Katılımcı ASİL listeye eklendi.");
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Kontenjan dolu! Katılımcı YEDEK listesine ("
                            + seciliEtkinlik.getYedekListesi().getBoyut() + ". sıra) alındı."
            );
        }

        verileriYenile();
    }

    private void basvuruIptalEt() {
        int seciliSatir = basvuruTablosu.getSelectedRow();
        if (seciliSatir == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen tablodan iptal edilecek başvuruyu seçin!");
            return;
        }

        String durum = basvuruTabloModel.getValueAt(seciliSatir, 6).toString();
        if (durum.equals("IPTAL")) {
            JOptionPane.showMessageDialog(this, "Bu başvuru zaten iptal edilmiş.");
            return;
        }

        int basvuruId = Integer.parseInt(basvuruTabloModel.getValueAt(seciliSatir, 0).toString());
        int etkinlikId = Integer.parseInt(basvuruTabloModel.getValueAt(seciliSatir, 1).toString());
        Etkinlik etkinlik = basvuruManager.etkinlikBul(etkinlikler, etkinlikId);

        int cevap = JOptionPane.showConfirmDialog(
                this,
                "Seçili başvuruyu iptal etmek istediğinize emin misiniz?",
                "Başvuru İptal",
                JOptionPane.YES_NO_OPTION
        );

        if (cevap == JOptionPane.YES_OPTION) {
            Basvuru asileGecen = basvuruManager.basvuruIptal(basvuruId, etkinlik);
            if (asileGecen != null) {
                Katilimci k = katilimciBul(asileGecen.getKatilimciId());
                String ad = (k != null) ? k.getKatilimciNo() + " - " + k.getAdSoyad() : "Katılımcı";
                JOptionPane.showMessageDialog(
                        this,
                        "Başvuru iptal edildi.\nYedek listeden sıradaki kişi ASİL listeye alındı: " + ad
                );
            } else {
                JOptionPane.showMessageDialog(this, "Başvuru iptal edildi.");
            }
            verileriYenile();
        }
    }

    private Katilimci katilimciBul(int id) {
        for (Katilimci k : katilimcilar) {
            if (k.getId() == id) {
                return k;
            }
        }
        return null;
    }
}