package veriYapilari;

import model.Katilimci;
import java.util.Locale;

public class KatilimciBagliListe {

    private KatilimciDugumu bas;
    private int boyut;

    public KatilimciBagliListe() {
        this.bas = null;
        this.boyut = 0;
    }

    public KatilimciDugumu getBas() { return bas; }
    public int getBoyut() { return boyut; }
    public boolean bosMu() { return bas == null; }

    public void sonaEkle(Katilimci katilimci) {
        KatilimciDugumu yeni = new KatilimciDugumu(katilimci);

        if (bas == null) {
            bas = yeni;
        } else {
            KatilimciDugumu gecici = bas;
            while (gecici.getSonraki() != null) {
                gecici = gecici.getSonraki();
            }
            gecici.setSonraki(yeni);
        }
        boyut++;
    }

    public KatilimciBagliListe numarayaGoreAra(String arananNo) {
        KatilimciBagliListe sonuc = new KatilimciBagliListe();
        Locale tr = Locale.forLanguageTag("tr-TR");
        String arananKucuk = (arananNo == null) ? "" : arananNo.trim().toLowerCase(tr);

        KatilimciDugumu gecici = bas;
        while (gecici != null) {
            String no = gecici.getVeri().getKatilimciNo().toLowerCase(tr);
            if (arananKucuk.isEmpty() || no.contains(arananKucuk)) {
                sonuc.sonaEkle(gecici.getVeri());
            }
            gecici = gecici.getSonraki();
        }
        return sonuc;
    }

    public Katilimci idIleBul(int id) {
        KatilimciDugumu gecici = bas;
        while (gecici != null) {
            if (gecici.getVeri().getId() == id) {
                return gecici.getVeri();
            }
            gecici = gecici.getSonraki();
        }
        return null;
    }
}
