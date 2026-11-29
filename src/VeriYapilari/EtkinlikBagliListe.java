package VeriYapilari;

import Model.Etkinlik;

import java.util.Locale;

public class EtkinlikBagliListe {

    private EtkinlikDugumu bas; // listenin ilk dugumu
    private int boyut;          // listedeki eleman sayisi

    public EtkinlikBagliListe() {
        this.bas = null;
        this.boyut = 0;
    }

    public EtkinlikDugumu getBas() { return bas; }

    public int getBoyut() { return boyut; }

    public boolean bosMu() { return bas == null; }


    public void sonaEkle(Etkinlik etkinlik) {
        EtkinlikDugumu yeni = new EtkinlikDugumu(etkinlik);

        if (bas == null) {
            // Liste bos: yeni dugum ilk dugum olur
            bas = yeni;
        } else {
            // Son dugume kadar ilerle
            EtkinlikDugumu gecici = bas;
            while (gecici.getSonraki() != null) {
                gecici = gecici.getSonraki();
            }
            gecici.setSonraki(yeni);
        }
        boyut++;
    }


    public EtkinlikBagliListe adaGoreAra(String aranan) {
        EtkinlikBagliListe sonuc = new EtkinlikBagliListe();
        Locale tr = Locale.forLanguageTag("tr-TR");
        String arananKucuk = aranan.toLowerCase(tr);

        EtkinlikDugumu gecici = bas;
        while (gecici != null) {
            String ad = gecici.getVeri().getAd().toLowerCase(tr);
            if (ad.contains(arananKucuk)) {
                sonuc.sonaEkle(gecici.getVeri());
            }
            gecici = gecici.getSonraki();
        }
        return sonuc;
    }


    public Etkinlik getir(int index) {
        if (index < 0 || index >= boyut) {
            return null;
        }
        EtkinlikDugumu gecici = bas;
        for (int i = 0; i < index; i++) {
            gecici = gecici.getSonraki();
        }
        return gecici.getVeri();
    }
}