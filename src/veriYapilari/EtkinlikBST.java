package veriYapilari;

import model.Etkinlik;
import java.time.LocalDate;

public class EtkinlikBST {

    private static class AgacDugumu {
        Etkinlik veri;
        AgacDugumu sol;
        AgacDugumu sag;

        AgacDugumu(Etkinlik veri) {
            this.veri = veri;
        }
    }

    private AgacDugumu kok;

    public void ekle(Etkinlik etkinlik) {
        kok = ekleRekursif(kok, etkinlik);
    }

    private AgacDugumu ekleRekursif(AgacDugumu dugum, Etkinlik etkinlik) {
        if (dugum == null) {
            return new AgacDugumu(etkinlik);
        }

        int karsilastirma = karsilastir(etkinlik, dugum.veri);
        if (karsilastirma < 0) {
            dugum.sol = ekleRekursif(dugum.sol, etkinlik);
        } else {
            dugum.sag = ekleRekursif(dugum.sag, etkinlik);
        }
        return dugum;
    }

    private int karsilastir(Etkinlik a, Etkinlik b) {
        LocalDate t1 = a.getTarihLocalDate();
        LocalDate t2 = b.getTarihLocalDate();
        int tarihFarki = t1.compareTo(t2);
        if (tarihFarki != 0) {
            return tarihFarki;
        }
        return Integer.compare(a.getId(), b.getId());
    }

    public EtkinlikBagliListe tariheGoreSiraliListe() {
        EtkinlikBagliListe sonuc = new EtkinlikBagliListe();
        inorderEkle(kok, sonuc);
        return sonuc;
    }

    private void inorderEkle(AgacDugumu dugum, EtkinlikBagliListe sonuc) {
        if (dugum == null) {
            return;
        }
        inorderEkle(dugum.sol, sonuc);
        sonuc.sonaEkle(dugum.veri);
        inorderEkle(dugum.sag, sonuc);
    }

    public int dugumSayisi() {
        return dugumSayisiRekursif(kok);
    }

    private int dugumSayisiRekursif(AgacDugumu dugum) {
        if (dugum == null) {
            return 0;
        }
        return 1 + dugumSayisiRekursif(dugum.sol) + dugumSayisiRekursif(dugum.sag);
    }

    public int yukseklik() {
        return yukseklikRekursif(kok);
    }

    private int yukseklikRekursif(AgacDugumu dugum) {
        if (dugum == null) {
            return 0;
        }
        return 1 + Math.max(yukseklikRekursif(dugum.sol), yukseklikRekursif(dugum.sag));
    }
}