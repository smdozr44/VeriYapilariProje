package service;

import model.Basvuru;
import model.Etkinlik;
import veriTabani.BasvuruDosyaIslemleri;
import veriTabani.EtkinlikDosyaIslemleri;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class BasvuruManager {

    private final BasvuruDosyaIslemleri basvuruDosya = new BasvuruDosyaIslemleri();
    private final EtkinlikDosyaIslemleri etkinlikDosya = new EtkinlikDosyaIslemleri();

    private ArrayList<Basvuru> tumBasvurular = new ArrayList<>();
    private int sonrakiBasvuruId = 1;

    public ArrayList<Etkinlik> etkinlikleriVeBasvurulariYukle() {
        ArrayList<Etkinlik> etkinlikler = new ArrayList<>();
        for (String[] satir : etkinlikDosya.EtkinlikleriOku()) {
            try {
                etkinlikler.add(Etkinlik.satirdanOlustur(satir));
            } catch (NumberFormatException e) {
                System.out.println("Hatalı etkinlik satırı atlandı.");
            }
        }

        tumBasvurular = basvuruDosya.BasvurulariOku();
        basvurulariZamanaGoreSirala();

        sonrakiBasvuruId = 1;
        for (Basvuru b : tumBasvurular) {
            if (b.getId() >= sonrakiBasvuruId) {
                sonrakiBasvuruId = b.getId() + 1;
            }

            Etkinlik e = etkinlikBul(etkinlikler, b.getEtkinlikId());
            if (e == null) {
                continue;
            }

            if (b.getDurum().equals("ASIL")) {
                e.setAsilKayitSayisi(e.getAsilKayitSayisi() + 1);
            } else if (b.getDurum().equals("YEDEK")) {
                e.getYedekListesi().ekle(b);
            }
        }

        return etkinlikler;
    }

    // Basvuru zamanina gore artan siralama (en eski basvuru en basta)
    private void basvurulariZamanaGoreSirala() {
        for (int i = 0; i < tumBasvurular.size() - 1; i++) {
            for (int j = 0; j < tumBasvurular.size() - i - 1; j++) {
                Basvuru b1 = tumBasvurular.get(j);
                Basvuru b2 = tumBasvurular.get(j + 1);
                if (b1.getBasvuruZamani().isAfter(b2.getBasvuruZamani())) {
                    tumBasvurular.set(j, b2);
                    tumBasvurular.set(j + 1, b1);
                }
            }
        }
    }

    public Basvuru basvuruYap(Etkinlik etkinlik, int katilimciId) {
        if (aktifBasvuruVarMi(etkinlik.getId(), katilimciId)) {
            return null;
        }

        String durum;
        if (etkinlik.getAsilKayitSayisi() < etkinlik.getKontenjan()) {
            durum = "ASIL";
            etkinlik.setAsilKayitSayisi(etkinlik.getAsilKayitSayisi() + 1);
        } else {
            durum = "YEDEK";
        }

        Basvuru yeniBasvuru = new Basvuru(
                sonrakiBasvuruId++,
                etkinlik.getId(),
                katilimciId,
                LocalDateTime.now(),
                durum
        );

        if (durum.equals("YEDEK")) {
            etkinlik.getYedekListesi().ekle(yeniBasvuru);
        }

        tumBasvurular.add(yeniBasvuru);
        basvuruDosya.BasvurulariKaydet(tumBasvurular);
        return yeniBasvuru;
    }

    public Basvuru basvuruIptal(int basvuruId, Etkinlik etkinlik) {
        Basvuru iptalEdilen = basvuruBul(basvuruId);
        if (iptalEdilen == null || etkinlik == null) {
            return null;
        }

        Basvuru asileGecen = null;

        if (iptalEdilen.getDurum().equals("ASIL")) {
            iptalEdilen.setDurum("IPTAL");
            etkinlik.setAsilKayitSayisi(Math.max(0, etkinlik.getAsilKayitSayisi() - 1));
            asileGecen = yedektenAsileAl(etkinlik);
        } else if (iptalEdilen.getDurum().equals("YEDEK")) {
            iptalEdilen.setDurum("IPTAL");
            etkinlik.getYedekListesi().sil(iptalEdilen.getId());
        }

        basvuruDosya.BasvurulariKaydet(tumBasvurular);
        return asileGecen;
    }

    public boolean kontenjanGuncelle(Etkinlik etkinlik, int yeniKontenjan) {
        if (yeniKontenjan <= 0) {
            return false;
        }

        if (yeniKontenjan < etkinlik.getAsilKayitSayisi()) {
            return false;
        }

        etkinlik.setKontenjan(yeniKontenjan);
        while (etkinlik.getAsilKayitSayisi() < etkinlik.getKontenjan()
                && !etkinlik.getYedekListesi().isEmpty()) {
            yedektenAsileAl(etkinlik);
        }
        basvuruDosya.BasvurulariKaydet(tumBasvurular);
        return true;
    }

    private Basvuru yedektenAsileAl(Etkinlik etkinlik) {
        if (etkinlik.getAsilKayitSayisi() < etkinlik.getKontenjan()
                && !etkinlik.getYedekListesi().isEmpty()) {
            Basvuru yeniAsil = etkinlik.getYedekListesi().cikar();
            yeniAsil.setDurum("ASIL");
            etkinlik.setAsilKayitSayisi(etkinlik.getAsilKayitSayisi() + 1);
            return yeniAsil;
        }
        return null;
    }

    public void etkinlikSilindigindeTemizle(int etkinlikId) {
        for (int i = tumBasvurular.size() - 1; i >= 0; i--) {
            if (tumBasvurular.get(i).getEtkinlikId() == etkinlikId) {
                tumBasvurular.remove(i);
            }
        }
        basvuruDosya.BasvurulariKaydet(tumBasvurular);
    }

    public void katilimciSilindigindeTemizle(int katilimciId) {
        ArrayList<Etkinlik> etkinlikler = etkinlikleriVeBasvurulariYukle();
        for (Basvuru b : tumBasvurular) {
            if (b.getKatilimciId() == katilimciId && !b.getDurum().equals("IPTAL")) {
                Etkinlik e = etkinlikBul(etkinlikler, b.getEtkinlikId());
                if (e != null) {
                    if (b.getDurum().equals("ASIL")) {
                        b.setDurum("IPTAL");
                        e.setAsilKayitSayisi(Math.max(0, e.getAsilKayitSayisi() - 1));
                        yedektenAsileAl(e);
                    } else if (b.getDurum().equals("YEDEK")) {
                        b.setDurum("IPTAL");
                        e.getYedekListesi().sil(b.getId());
                    }
                } else {
                    b.setDurum("IPTAL");
                }
            }
        }
        basvuruDosya.BasvurulariKaydet(tumBasvurular);
    }

    public boolean aktifBasvuruVarMi(int etkinlikId, int katilimciId) {
        for (Basvuru b : tumBasvurular) {
            if (b.getEtkinlikId() == etkinlikId
                    && b.getKatilimciId() == katilimciId
                    && !b.getDurum().equals("IPTAL")) {
                return true;
            }
        }
        return false;
    }

    public Etkinlik etkinlikBul(ArrayList<Etkinlik> etkinlikler, int etkinlikId) {
        for (Etkinlik e : etkinlikler) {
            if (e.getId() == etkinlikId) {
                return e;
            }
        }
        return null;
    }

    public Basvuru basvuruBul(int basvuruId) {
        for (Basvuru b : tumBasvurular) {
            if (b.getId() == basvuruId) {
                return b;
            }
        }
        return null;
    }

    public ArrayList<Basvuru> getTumBasvurular() {
        return tumBasvurular;
    }
}
