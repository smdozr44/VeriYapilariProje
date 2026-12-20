package veriYapilari;

import model.Katilimci;

public class KatilimciDugumu {

    private Katilimci veri;
    private KatilimciDugumu sonraki;

    public KatilimciDugumu(Katilimci veri) {
        this.veri = veri;
        this.sonraki = null;
    }

    public Katilimci getVeri() { return veri; }
    public void setVeri(Katilimci veri) { this.veri = veri; }

    public KatilimciDugumu getSonraki() { return sonraki; }
    public void setSonraki(KatilimciDugumu sonraki) { this.sonraki = sonraki; }
}
