package VeriYapilari;

import Model.Etkinlik;

public class EtkinlikDugumu {

    private final Etkinlik veri;
    private EtkinlikDugumu sonraki;

    public EtkinlikDugumu(Etkinlik veri) {
        this.veri = veri;
        this.sonraki = null;
    }

    public Etkinlik getVeri() { return veri; }

    public EtkinlikDugumu getSonraki() { return sonraki; }

    public void setSonraki(EtkinlikDugumu sonraki) { this.sonraki = sonraki; }
}