package veriYapilari;

import model.Etkinlik;

public class EtkinlikHashTablosu {

    private final EtkinlikBagliListe[] kovalar;
    private final int kapasite;

    public EtkinlikHashTablosu(int kapasite) {
        this.kapasite = kapasite;
        this.kovalar = new EtkinlikBagliListe[kapasite];
        for (int i = 0; i < kapasite; i++) {
            kovalar[i] = new EtkinlikBagliListe();
        }
    }

    private int hash(int id) {
        return Math.abs(id) % kapasite;
    }

    public void ekle(Etkinlik etkinlik) {
        int indeks = hash(etkinlik.getId());
        kovalar[indeks].sonaEkle(etkinlik);
    }

    public Etkinlik idIleBul(int id) {
        int indeks = hash(id);
        EtkinlikDugumu gecici = kovalar[indeks].getBas();
        while (gecici != null) {
            if (gecici.getVeri().getId() == id) {
                return gecici.getVeri();
            }
            gecici = gecici.getSonraki();
        }
        return null;
    }
}