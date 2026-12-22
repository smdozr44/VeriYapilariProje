package form;

import model.Katilimci;
import service.BasvuruManager;
import veriTabani.KatilimciDosyaIslemleri;
import veriYapilari.KatilimciBagliListe;
import veriYapilari.KatilimciDugumu;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.ArrayList;
import java.util.regex.Pattern;

public class KatilimciPaneli extends JPanel {

    private enum AlanTipi {
        RAKAM,
        HARF,
        BOLUM,
        EPOSTA
    }

    private static final Pattern EPOSTA_DESENI = Pattern.compile(
            "^(?!.*\\.\\.)[a-zA-Z0-9](?:[a-zA-Z0-9._%+-]*[a-zA-Z0-9])?@[a-zA-Z0-9](?:[a-zA-Z0-9-]*[a-zA-Z0-9])?(?:\\.[a-zA-Z0-9](?:[a-zA-Z0-9-]*[a-zA-Z0-9])?)*\\.[a-zA-Z]{2,}$"
    );

    private final KatilimciDosyaIslemleri dosyaIslemleri = new KatilimciDosyaIslemleri();
    private final BasvuruManager basvuruManager;

    private final JTextField noField = new JTextField();
    private final JTextField adSoyadField = new JTextField();
    private final JTextField bolumField = new JTextField();
    private final JTextField epostaField = new JTextField();

    private final JButton ekleButonu = Tema.modernButon("Katılımcı Ekle", Tema.MAVI);
    private final JButton guncelleButonu = Tema.modernButon("Güncelle", Tema.TURUNCU);
    private final JButton silButonu = Tema.modernButon("Sil", Tema.KIRMIZI);
    private final JButton temizleButonu = Tema.modernButon("Temizle", Tema.GRI_BUTON);

    private final JTextField aramaField = new JTextField();
    private final JButton araButonu = Tema.modernButon("Numaraya Göre Ara", Tema.MAVI);
    private final JButton tumunuGosterButonu = Tema.modernButon("Tümünü Göster", Tema.GRI_BUTON);

    private DefaultTableModel tabloModel;
    private JTable katilimciTablosu;

    private int sonrakiID = 1;

    public KatilimciPaneli(BasvuruManager basvuruManager) {
        this.basvuruManager = basvuruManager;
        arayuzuOlustur();
        katilimcilariYukle();
    }

    private void arayuzuOlustur() {
        setLayout(new BorderLayout(0, 14));
        setBackground(Tema.ARKA_PLAN);
        setBorder(new EmptyBorder(22, 24, 24, 24));

        add(
                Tema.sayfaBasligi(
                        "Katılımcı Yönetimi",
                        "Öğrenci ve katılımcı kayıtlarını yönetin, numaraya göre hızlıca arama yapın"
                ),
                BorderLayout.NORTH
        );

        JPanel govde = new JPanel(new BorderLayout(18, 0));
        govde.setOpaque(false);
        govde.add(formPaneli(), BorderLayout.WEST);
        govde.add(tabloPaneli(), BorderLayout.CENTER);
        add(govde, BorderLayout.CENTER);

        ekleButonu.addActionListener(e -> katilimciEkle());
        guncelleButonu.addActionListener(e -> katilimciGuncelle());
        silButonu.addActionListener(e -> katilimciSil());
        temizleButonu.addActionListener(e -> {
            katilimciTablosu.clearSelection();
            alanlariTemizle();
        });

        araButonu.addActionListener(e -> numarayaGoreAra());
        aramaField.addActionListener(e -> numarayaGoreAra());
        tumunuGosterButonu.addActionListener(e -> {
            aramaField.setText("");
            katilimcilariYukle();
        });
    }

    private JPanel formPaneli() {
        Tema.KartPanel kart = new Tema.KartPanel();
        kart.setPreferredSize(new Dimension(360, 0));
        kart.setLayout(new BorderLayout());
        kart.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel formIcerik = new JPanel();
        formIcerik.setOpaque(false);
        formIcerik.setLayout(new BoxLayout(formIcerik, BoxLayout.Y_AXIS));

        JLabel baslik = new JLabel("KATILIMCI BİLGİLERİ");
        baslik.setFont(Tema.FONT_KART_BASLIK);
        baslik.setForeground(Tema.YAZI_KOYU);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        formIcerik.add(baslik);
        formIcerik.add(Box.createVerticalStrut(16));

        alanEkle(formIcerik, "Katılımcı / Öğrenci No", noField, AlanTipi.RAKAM);
        alanEkle(formIcerik, "Ad Soyad", adSoyadField, AlanTipi.HARF);
        alanEkle(formIcerik, "Bölüm", bolumField, AlanTipi.BOLUM);
        alanEkle(formIcerik, "E-posta", epostaField, AlanTipi.EPOSTA);

        JPanel butonAlani = new JPanel(new GridLayout(2, 2, 8, 8));
        butonAlani.setOpaque(false);
        ekleButonu.setPreferredSize(new Dimension(0, 38));
        guncelleButonu.setPreferredSize(new Dimension(0, 38));
        silButonu.setPreferredSize(new Dimension(0, 38));
        temizleButonu.setPreferredSize(new Dimension(0, 38));

        butonAlani.add(ekleButonu);
        butonAlani.add(guncelleButonu);
        butonAlani.add(silButonu);
        butonAlani.add(temizleButonu);

        kart.add(formIcerik, BorderLayout.NORTH);
        kart.add(butonAlani, BorderLayout.SOUTH);
        return kart;
    }

    private void alanEkle(JPanel hedef, String etiketMetni, JTextField alan, AlanTipi tip) {
        Tema.alanStili(alan);
        alan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        alan.setAlignmentX(Component.LEFT_ALIGNMENT);

        filtreUygula(alan, tip);

        hedef.add(Tema.formEtiketi(etiketMetni));
        hedef.add(Box.createVerticalStrut(4));
        hedef.add(alan);
        hedef.add(Box.createVerticalStrut(12));
    }

    private JPanel tabloPaneli() {
        Tema.KartPanel kart = new Tema.KartPanel();
        kart.setLayout(new BorderLayout(0, 12));
        kart.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel ustArama = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        ustArama.setOpaque(false);

        JLabel araEtiket = new JLabel("Katılımcı No:");
        araEtiket.setFont(Tema.FONT_ETIKET);
        araEtiket.setForeground(Tema.YAZI_NORMAL);

        Tema.alanStili(aramaField);
        aramaField.setPreferredSize(new Dimension(220, 34));
        filtreUygula(aramaField, AlanTipi.RAKAM);

        araButonu.setPreferredSize(new Dimension(170, 34));
        tumunuGosterButonu.setPreferredSize(new Dimension(140, 34));

        ustArama.add(araEtiket);
        ustArama.add(aramaField);
        ustArama.add(araButonu);
        ustArama.add(tumunuGosterButonu);

        String[] sutunlar = {"ID", "Katılımcı No", "Ad Soyad", "Bölüm", "E-posta"};
        tabloModel = new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        katilimciTablosu = new JTable(tabloModel);
        Tema.tabloStiliUygula(katilimciTablosu);
        Tema.sutunGizle(katilimciTablosu, 0);

        katilimciTablosu.getColumnModel().getColumn(1).setPreferredWidth(130);
        katilimciTablosu.getColumnModel().getColumn(2).setPreferredWidth(180);
        katilimciTablosu.getColumnModel().getColumn(3).setPreferredWidth(180);
        katilimciTablosu.getColumnModel().getColumn(4).setPreferredWidth(200);

        katilimciTablosu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                katilimciSec();
            }
        });

        JScrollPane scroll = new JScrollPane(katilimciTablosu);
        Tema.scrollStili(scroll);

        kart.add(ustArama, BorderLayout.NORTH);
        kart.add(scroll, BorderLayout.CENTER);
        return kart;
    }

    private void filtreUygula(JTextComponent alan, AlanTipi tip) {
        ((AbstractDocument) alan.getDocument()).setDocumentFilter(new DocumentFilter() {
            private String temizle(String metin) {
                if (metin == null) {
                    return "";
                }
                switch (tip) {
                    case RAKAM:
                        return metin.replaceAll("[^0-9]", "");
                    case HARF:
                        return metin.replaceAll("[^\\p{L} ]", "");
                    case BOLUM:
                        return metin.replaceAll("[^\\p{L} .,-]", "");
                    case EPOSTA:
                        return metin.replaceAll("[^a-zA-Z0-9._%+\\-@]", "");
                    default:
                        return metin.replace(";", "");
                }
            }

            @Override
            public void insertString(FilterBypass fb, int offset, String str, AttributeSet attr)
                    throws BadLocationException {
                replace(fb, offset, 0, str, attr);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                fb.replace(offset, length, temizle(text), attrs);
            }
        });
    }

    private boolean alanlariDogrula(String no, String adSoyad, String bolum, String eposta) {
        if (no.isEmpty() || adSoyad.isEmpty() || bolum.isEmpty() || eposta.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen tüm alanları doldurun!");
            return false;
        }

        if (no.matches("0+")) {
            JOptionPane.showMessageDialog(this, "Katılımcı numarası sıfır olamaz!");
            return false;
        }

        if (adSoyad.replace(" ", "").length() < 2) {
            JOptionPane.showMessageDialog(this, "Lütfen geçerli bir Ad Soyad girin!");
            return false;
        }

        if (!bolum.matches(".*\\p{L}.*")) {
            JOptionPane.showMessageDialog(this, "Bölüm adı geçerli harfler içermelidir!");
            return false;
        }

        if (!EPOSTA_DESENI.matcher(eposta).matches()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Lütfen geçerli bir e-posta adresi girin! (Örn: ad@ornek.com)"
            );
            return false;
        }

        return true;
    }

    public void katilimcilariYukle() {
        tabloModel.setRowCount(0);
        for (String[] k : dosyaIslemleri.KatilimcilariOku()) {
            try {
                int id = Integer.parseInt(k[0]);
                tabloModel.addRow(new Object[]{id, k[1], k[2], k[3], k[4]});
                if (id >= sonrakiID) {
                    sonrakiID = id + 1;
                }
            } catch (NumberFormatException e) {
                System.out.println("Geçersiz katılımcı kaydı atlandı.");
            }
        }
    }

    private KatilimciBagliListe dosyadanBagliListeyeYukle() {
        KatilimciBagliListe liste = new KatilimciBagliListe();
        for (String[] k : dosyaIslemleri.KatilimcilariOku()) {
            try {
                liste.sonaEkle(Katilimci.satirdanOlustur(k));
            } catch (NumberFormatException e) {
                System.out.println("Geçersiz katılımcı satırı atlandı.");
            }
        }
        return liste;
    }

    private boolean numaraVarMi(String no, int haricId) {
        for (String[] k : dosyaIslemleri.KatilimcilariOku()) {
            int id = Integer.parseInt(k[0]);
            if (id != haricId && k[1].equals(no)) {
                return true;
            }
        }
        return false;
    }

    private void katilimciEkle() {
        String no = noField.getText().trim();
        String adSoyad = adSoyadField.getText().trim();
        String bolum = bolumField.getText().trim();
        String eposta = epostaField.getText().trim();

        if (!alanlariDogrula(no, adSoyad, bolum, eposta)) {
            return;
        }

        if (numaraVarMi(no, -1)) {
            JOptionPane.showMessageDialog(this, "Bu katılımcı numarası zaten kayıtlı!");
            return;
        }

        dosyaIslemleri.KatilimciKaydet(sonrakiID + ";" + no + ";" + adSoyad + ";" + bolum + ";" + eposta);
        sonrakiID++;

        katilimcilariYukle();
        alanlariTemizle();
        JOptionPane.showMessageDialog(this, "Katılımcı başarıyla eklendi!");
    }

    private void katilimciGuncelle() {
        int seciliSatir = katilimciTablosu.getSelectedRow();
        if (seciliSatir == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen güncellenecek katılımcıyı seçiniz!");
            return;
        }

        int seciliId = Integer.parseInt(tabloModel.getValueAt(seciliSatir, 0).toString());
        String no = noField.getText().trim();
        String adSoyad = adSoyadField.getText().trim();
        String bolum = bolumField.getText().trim();
        String eposta = epostaField.getText().trim();

        if (!alanlariDogrula(no, adSoyad, bolum, eposta)) {
            return;
        }

        if (numaraVarMi(no, seciliId)) {
            JOptionPane.showMessageDialog(this, "Bu katılımcı numarası başka bir kayıtta kullanılıyor!");
            return;
        }

        ArrayList<String[]> tumKayitlar = dosyaIslemleri.KatilimcilariOku();
        for (String[] k : tumKayitlar) {
            if (Integer.parseInt(k[0]) == seciliId) {
                k[1] = no;
                k[2] = adSoyad;
                k[3] = bolum;
                k[4] = eposta;
                break;
            }
        }
        dosyaIslemleri.KatilimcilariKaydet(tumKayitlar);
        katilimcilariYukle();
        JOptionPane.showMessageDialog(this, "Katılımcı başarıyla güncellendi!");
    }

    private void katilimciSil() {
        int seciliSatir = katilimciTablosu.getSelectedRow();
        if (seciliSatir == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen silmek istediğiniz katılımcıyı seçin!");
            return;
        }

        int cevap = JOptionPane.showConfirmDialog(
                this,
                "Seçili katılımcıyı silmek istediğinize emin misiniz?\n(Aktif başvuruları iptal edilir ve yedeklerden sıradaki kişi asile alınır.)",
                "Katılımcı Sil",
                JOptionPane.YES_NO_OPTION
        );

        if (cevap == JOptionPane.YES_OPTION) {
            int silinenId = Integer.parseInt(tabloModel.getValueAt(seciliSatir, 0).toString());
            ArrayList<String[]> tumKayitlar = dosyaIslemleri.KatilimcilariOku();
            for (int i = tumKayitlar.size() - 1; i >= 0; i--) {
                if (Integer.parseInt(tumKayitlar.get(i)[0]) == silinenId) {
                    tumKayitlar.remove(i);
                }
            }
            dosyaIslemleri.KatilimcilariKaydet(tumKayitlar);
            basvuruManager.katilimciSilindigindeTemizle(silinenId);
            katilimcilariYukle();
            alanlariTemizle();
            JOptionPane.showMessageDialog(this, "Katılımcı başarıyla silindi!");
        }
    }

    private void katilimciSec() {
        int seciliSatir = katilimciTablosu.getSelectedRow();
        if (seciliSatir == -1) {
            return;
        }

        noField.setText(tabloModel.getValueAt(seciliSatir, 1).toString());
        adSoyadField.setText(tabloModel.getValueAt(seciliSatir, 2).toString());
        bolumField.setText(tabloModel.getValueAt(seciliSatir, 3).toString());
        epostaField.setText(tabloModel.getValueAt(seciliSatir, 4).toString());
    }

    private void numarayaGoreAra() {
        String aranan = aramaField.getText().trim();
        KatilimciBagliListe sonuc = dosyadanBagliListeyeYukle().numarayaGoreAra(aranan);

        tabloModel.setRowCount(0);
        KatilimciDugumu gecici = sonuc.getBas();
        while (gecici != null) {
            Katilimci k = gecici.getVeri();
            tabloModel.addRow(new Object[]{
                    k.getId(), k.getKatilimciNo(), k.getAdSoyad(), k.getBolum(), k.getEposta()
            });
            gecici = gecici.getSonraki();
        }
    }

    private void alanlariTemizle() {
        noField.setText("");
        adSoyadField.setText("");
        bolumField.setText("");
        epostaField.setText("");
    }
}