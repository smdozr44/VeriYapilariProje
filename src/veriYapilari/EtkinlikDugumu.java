package veriYapilari;

import model.Etkinlik;

public class EtkinlikDugumu {

    private Etkinlik veri;
    private EtkinlikDugumu sonraki;

    public EtkinlikDugumu(Etkinlik veri) {
        this.veri = veri;
        this.sonraki = null;
    }

    public Etkinlik getVeri() { return veri; }
    public void setVeri(Etkinlik veri) { this.veri = veri; }

    public EtkinlikDugumu getSonraki() { return sonraki; }
    public void setSonraki(EtkinlikDugumu sonraki) { this.sonraki = sonraki; }
}
