package model;

import veriYapilari.Kuyruk;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Etkinlik {

    private int id;
    private String ad;
    private String tarih;
    private String tur;
    private String konum;
    private int kontenjan;
    private String aciklama;

    private int asilKayitSayisi;
    private Kuyruk yedekListesi;

    private static final DateTimeFormatter TARIH_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public Etkinlik(int id, String ad, String tarih, String tur,
                    String konum, int kontenjan, String aciklama) {
        this.id = id;
        this.ad = ad;
        this.tarih = tarih;
        this.tur = tur;
        this.konum = konum;
        this.kontenjan = kontenjan;
        this.aciklama = (aciklama == null) ? "" : aciklama;
        this.asilKayitSayisi = 0;
        this.yedekListesi = new Kuyruk();
    }

    public static Etkinlik satirdanOlustur(String[] bilgiler) {
        return new Etkinlik(
                Integer.parseInt(bilgiler[0]),
                bilgiler[1],
                bilgiler[2],
                bilgiler[3],
                bilgiler[4],
                Integer.parseInt(bilgiler[5]),
                bilgiler[6]
        );
    }

    public LocalDate getTarihLocalDate() {
        try {
            return LocalDate.parse(tarih, TARIH_FORMAT);
        } catch (Exception e) {
            return LocalDate.MAX;
        }
    }

    public double getDolulukOrani() {
        if (kontenjan <= 0) {
            return 0.0;
        }
        return (double) asilKayitSayisi / kontenjan;
    }

    public int getId() { return id; }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public String getTarih() { return tarih; }
    public void setTarih(String tarih) { this.tarih = tarih; }

    public String getTur() { return tur; }
    public void setTur(String tur) { this.tur = tur; }

    public String getKonum() { return konum; }
    public void setKonum(String konum) { this.konum = konum; }

    public int getKontenjan() { return kontenjan; }
    public void setKontenjan(int kontenjan) { this.kontenjan = kontenjan; }

    public String getAciklama() { return aciklama; }
    public void setAciklama(String aciklama) {
        this.aciklama = (aciklama == null) ? "" : aciklama;
    }

    public int getAsilKayitSayisi() { return asilKayitSayisi; }
    public void setAsilKayitSayisi(int asilKayitSayisi) {
        this.asilKayitSayisi = asilKayitSayisi;
    }

    public Kuyruk getYedekListesi() { return yedekListesi; }
    public void setYedekListesi(Kuyruk yedekListesi) {
        this.yedekListesi = yedekListesi;
    }

    @Override
    public String toString() {
        return ad + " (" + asilKayitSayisi + "/" + kontenjan + ")";
    }
}
