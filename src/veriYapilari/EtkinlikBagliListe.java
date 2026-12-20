package veriYapilari;

import model.Etkinlik;
import java.util.Locale;

public class EtkinlikBagliListe {

    private EtkinlikDugumu bas;
    private int boyut;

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
            bas = yeni;
        } else {
            EtkinlikDugumu gecici = bas;
            while (gecici.getSonraki() != null) {
                gecici = gecici.getSonraki();
            }
            gecici.setSonraki(yeni);
        }
        boyut++;
    }

    // Etkinlik adi ve turune gore arama
    public EtkinlikBagliListe adaVeTureGoreAra(String arananAd, String secilenTur) {
        EtkinlikBagliListe sonuc = new EtkinlikBagliListe();
        Locale tr = Locale.forLanguageTag("tr-TR");
        String arananKucuk = (arananAd == null) ? "" : arananAd.trim().toLowerCase(tr);

        EtkinlikDugumu gecici = bas;
        while (gecici != null) {
            Etkinlik e = gecici.getVeri();
            boolean adUygun = arananKucuk.isEmpty() || e.getAd().toLowerCase(tr).contains(arananKucuk);
            boolean turUygun = secilenTur == null || secilenTur.equals("Tümü") || e.getTur().equals(secilenTur);

            if (adUygun && turUygun) {
                sonuc.sonaEkle(e);
            }
            gecici = gecici.getSonraki();
        }
        return sonuc;
    }

    // Tarihe gore artan siralama (Bubble Sort)
    public void tariheGoreSirala() {
        if (boyut < 2) {
            return;
        }

        boolean degisti;
        do {
            degisti = false;
            EtkinlikDugumu suAn = bas;

            while (suAn != null && suAn.getSonraki() != null) {
                EtkinlikDugumu sonraki = suAn.getSonraki();
                if (suAn.getVeri().getTarihLocalDate().isAfter(sonraki.getVeri().getTarihLocalDate())) {
                    Etkinlik gecici = suAn.getVeri();
                    suAn.setVeri(sonraki.getVeri());
                    sonraki.setVeri(gecici);
                    degisti = true;
                }
                suAn = suAn.getSonraki();
            }
        } while (degisti);
    }

    // Doluluk oranina gore azalan siralama (En dolu en ustte)
    public void dolulukOraninaGoreSirala() {
        if (boyut < 2) {
            return;
        }

        boolean degisti;
        do {
            degisti = false;
            EtkinlikDugumu suAn = bas;

            while (suAn != null && suAn.getSonraki() != null) {
                EtkinlikDugumu sonraki = suAn.getSonraki();
                if (suAn.getVeri().getDolulukOrani() < sonraki.getVeri().getDolulukOrani()) {
                    Etkinlik gecici = suAn.getVeri();
                    suAn.setVeri(sonraki.getVeri());
                    sonraki.setVeri(gecici);
                    degisti = true;
                }
                suAn = suAn.getSonraki();
            }
        } while (degisti);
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
