package model;

public class Katilimci {

    private int id;
    private String katilimciNo;
    private String adSoyad;
    private String bolum;
    private String eposta;

    public Katilimci(int id, String katilimciNo, String adSoyad, String bolum, String eposta) {
        this.id = id;
        this.katilimciNo = katilimciNo;
        this.adSoyad = adSoyad;
        this.bolum = bolum;
        this.eposta = (eposta == null) ? "" : eposta;
    }

    public static Katilimci satirdanOlustur(String[] bilgiler) {
        return new Katilimci(
                Integer.parseInt(bilgiler[0]),
                bilgiler[1],
                bilgiler[2],
                bilgiler[3],
                bilgiler[4]
        );
    }

    public int getId() { return id; }

    public String getKatilimciNo() { return katilimciNo; }
    public void setKatilimciNo(String katilimciNo) { this.katilimciNo = katilimciNo; }

    public String getAdSoyad() { return adSoyad; }
    public void setAdSoyad(String adSoyad) { this.adSoyad = adSoyad; }

    public String getBolum() { return bolum; }
    public void setBolum(String bolum) { this.bolum = bolum; }

    public String getEposta() { return eposta; }
    public void setEposta(String eposta) {
        this.eposta = (eposta == null) ? "" : eposta;
    }

    @Override
    public String toString() {
        return katilimciNo + " - " + adSoyad;
    }
}
