package form;

import model.Basvuru;
import model.Etkinlik;
import model.Katilimci;
import service.BasvuruManager;
import veriTabani.KatilimciDosyaIslemleri;
import veriYapilari.Dugum;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class BasvuruPaneli extends JPanel {

    private final BasvuruManager basvuruManager;
    private final KatilimciDosyaIslemleri katilimciDosya = new KatilimciDosyaIslemleri();
    private final DateTimeFormatter zamanFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    private ArrayList<Etkinlik> etkinlikler = new ArrayList<>();
    private ArrayList<Katilimci> katilimcilar = new ArrayList<>();

    private final JComboBox<Etkinlik> etkinlikCombo = new JComboBox<>();
    private final JComboBox<Katilimci> katilimciCombo = new JComboBox<>();
    private final JLabel kontenjanBilgiLabel = new JLabel(" ");
    private final Tema.DolulukBar dolulukBar = new Tema.DolulukBar();

    private final JButton basvurButonu = Tema.modernButon("Başvuru Yap", Tema.MAVI);
    private final JButton iptalButonu = Tema.modernButon("Seçili Başvuruyu İptal Et", Tema.KIRMIZI);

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
        setLayout(new BorderLayout(0, 14));
        setBackground(Tema.ARKA_PLAN);
        setBorder(new EmptyBorder(22, 24, 24, 24));

        add(
                Tema.sayfaBasligi(
                        "Başvuru & Yedek Liste",
                        "Etkinliklere başvuru alın, asil iptalinde yedek kuyruğundan otomatik geçişi takip edin"
                ),
                BorderLayout.NORTH
        );

        JPanel govde = new JPanel(new BorderLayout(18, 0));
        govde.setOpaque(false);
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

    private JPanel solPanel() {
        Tema.KartPanel kart = new Tema.KartPanel();
        kart.setPreferredSize(new Dimension(360, 0));
        kart.setLayout(new BorderLayout());
        kart.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel ust = new JPanel();
        ust.setOpaque(false);
        ust.setLayout(new BoxLayout(ust, BoxLayout.Y_AXIS));

        JLabel baslik = new JLabel("BAŞVURU İŞLEMLERİ");
        baslik.setFont(Tema.FONT_KART_BASLIK);
        baslik.setForeground(Tema.YAZI_KOYU);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        Tema.comboStili(etkinlikCombo);
        etkinlikCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        etkinlikCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        Tema.comboStili(katilimciCombo);
        katilimciCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        katilimciCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Kontenjan Bilgi Kutusu
        JPanel durumKutusu = new JPanel();
        durumKutusu.setBackground(Tema.TABLO_ZEBRA);
        durumKutusu.setLayout(new BoxLayout(durumKutusu, BoxLayout.Y_AXIS));
        durumKutusu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.KENARLIK),
                new EmptyBorder(12, 14, 12, 14)
        ));
        durumKutusu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        durumKutusu.setAlignmentX(Component.LEFT_ALIGNMENT);

        kontenjanBilgiLabel.setFont(new Font(Tema.FONT_ADI, Font.BOLD, 13));
        kontenjanBilgiLabel.setForeground(Tema.YAZI_KOYU);
        kontenjanBilgiLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        dolulukBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        durumKutusu.add(kontenjanBilgiLabel);
        durumKutusu.add(Box.createVerticalStrut(10));
        durumKutusu.add(dolulukBar);

        basvurButonu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        basvurButonu.setPreferredSize(new Dimension(100, 40));
        basvurButonu.setAlignmentX(Component.LEFT_ALIGNMENT);

        iptalButonu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        iptalButonu.setPreferredSize(new Dimension(100, 40));
        iptalButonu.setAlignmentX(Component.LEFT_ALIGNMENT);

        ust.add(baslik);
        ust.add(Box.createVerticalStrut(16));
        ust.add(Tema.formEtiketi("Etkinlik Seç"));
        ust.add(Box.createVerticalStrut(5));
        ust.add(etkinlikCombo);
        ust.add(Box.createVerticalStrut(14));
        ust.add(Tema.formEtiketi("Katılımcı Seç"));
        ust.add(Box.createVerticalStrut(5));
        ust.add(katilimciCombo);
        ust.add(Box.createVerticalStrut(16));
        ust.add(durumKutusu);
        ust.add(Box.createVerticalStrut(18));
        ust.add(basvurButonu);
        ust.add(Box.createVerticalStrut(10));
        ust.add(iptalButonu);

        kart.add(ust, BorderLayout.NORTH);
        return kart;
    }

    private JPanel sagPanel() {
        JPanel sag = new JPanel(new BorderLayout(0, 16));
        sag.setOpaque(false);

        // Üst Kart: Başvurular Tablosu
        Tema.KartPanel ustKart = new Tema.KartPanel();
        ustKart.setLayout(new BorderLayout(0, 12));
        ustKart.setBorder(new EmptyBorder(16, 20, 18, 20));

        JPanel filtrePaneli = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filtrePaneli.setOpaque(false);

        JLabel eFiltreLabel = new JLabel("Etkinlik:");
        eFiltreLabel.setFont(Tema.FONT_ETIKET);
        eFiltreLabel.setForeground(Tema.YAZI_NORMAL);
        Tema.comboStili(filtreEtkinlikCombo);
        filtreEtkinlikCombo.setPreferredSize(new Dimension(250, 34));

        JLabel dFiltreLabel = new JLabel("Durum:");
        dFiltreLabel.setFont(Tema.FONT_ETIKET);
        dFiltreLabel.setForeground(Tema.YAZI_NORMAL);
        Tema.comboStili(filtreDurumCombo);
        filtreDurumCombo.setPreferredSize(new Dimension(130, 34));

        filtrePaneli.add(eFiltreLabel);
        filtrePaneli.add(filtreEtkinlikCombo);
        filtrePaneli.add(Box.createHorizontalStrut(8));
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
        Tema.tabloStiliUygula(basvuruTablosu);
        Tema.sutunGizle(basvuruTablosu, 0);
        Tema.sutunGizle(basvuruTablosu, 1);

        basvuruTablosu.getColumnModel().getColumn(2).setPreferredWidth(210);
        basvuruTablosu.getColumnModel().getColumn(3).setPreferredWidth(110);
        basvuruTablosu.getColumnModel().getColumn(4).setPreferredWidth(160);
        basvuruTablosu.getColumnModel().getColumn(5).setPreferredWidth(150);
        basvuruTablosu.getColumnModel().getColumn(6).setPreferredWidth(90);

        // Renkli Durum Rozeti
        basvuruTablosu.getColumnModel().getColumn(6).setCellRenderer(new DurumHucreRenderer());

        JScrollPane basvuruScroll = new JScrollPane(basvuruTablosu);
        Tema.scrollStili(basvuruScroll);

        ustKart.add(filtrePaneli, BorderLayout.NORTH);
        ustKart.add(basvuruScroll, BorderLayout.CENTER);

        // Alt Kart: Seçili Etkinliğin Yedek Kuyruğu
        Tema.KartPanel altKart = new Tema.KartPanel();
        altKart.setLayout(new BorderLayout(0, 10));
        altKart.setPreferredSize(new Dimension(0, 215));
        altKart.setBorder(new EmptyBorder(14, 20, 16, 20));

        JLabel yedekBaslik = new JLabel("SEÇİLİ ETKİNLİĞİN YEDEK KUYRUĞU (FIFO Sırası)");
        yedekBaslik.setFont(new Font(Tema.FONT_ADI, Font.BOLD, 14));
        yedekBaslik.setForeground(Tema.YAZI_KOYU);

        String[] yedekSutunlar = {"Sıra", "Katılımcı No", "Ad Soyad", "Başvuru Tarihi"};
        yedekTabloModel = new DefaultTableModel(yedekSutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        yedekTablosu = new JTable(yedekTabloModel);
        Tema.tabloStiliUygula(yedekTablosu);
        yedekTablosu.getColumnModel().getColumn(0).setPreferredWidth(60);
        yedekTablosu.getColumnModel().getColumn(1).setPreferredWidth(130);
        yedekTablosu.getColumnModel().getColumn(2).setPreferredWidth(220);
        yedekTablosu.getColumnModel().getColumn(3).setPreferredWidth(180);

        JScrollPane yedekScroll = new JScrollPane(yedekTablosu);
        Tema.scrollStili(yedekScroll);

        altKart.add(yedekBaslik, BorderLayout.NORTH);
        altKart.add(yedekScroll, BorderLayout.CENTER);

        sag.add(ustKart, BorderLayout.CENTER);
        sag.add(altKart, BorderLayout.SOUTH);
        return sag;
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
            dolulukBar.setYuzde(0);
            return;
        }

        kontenjanBilgiLabel.setText(
                "Kontenjan: " + secili.getKontenjan()
                        + "   •   Asil: " + secili.getAsilKayitSayisi()
                        + "   •   Yedek: " + secili.getYedekListesi().getBoyut()
        );
        dolulukBar.setYuzde((int) Math.round(secili.getDolulukOrani() * 100));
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

    // ASİL / YEDEK / İPTAL Renkli Hücre Renderer'ı
    private static class DurumHucreRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);

            String durum = (value == null) ? "" : value.toString();
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setFont(new Font(Tema.FONT_ADI, Font.BOLD, 12));
            lbl.setOpaque(true);

            if (isSelected) {
                lbl.setBackground(Tema.TABLO_SECIM_BG);
                lbl.setForeground(Tema.TABLO_SECIM_FG);
            } else {
                switch (durum) {
                    case "ASIL":
                        lbl.setBackground(new Color(220, 252, 231));
                        lbl.setForeground(new Color(22, 101, 52));
                        break;
                    case "YEDEK":
                        lbl.setBackground(new Color(254, 243, 199));
                        lbl.setForeground(new Color(180, 83, 9));
                        break;
                    case "IPTAL":
                        lbl.setBackground(new Color(254, 226, 226));
                        lbl.setForeground(new Color(153, 27, 27));
                        break;
                    default:
                        lbl.setBackground(Color.WHITE);
                        lbl.setForeground(Tema.YAZI_NORMAL);
                }
            }
            return lbl;
        }
    }
}