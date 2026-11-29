package Model;


public class Etkinlik {

    private final int id;
    private final String ad;
    private final String tarih;
    private final String konum;
    private final int kontenjan;
    private final String aciklama;

    public Etkinlik(int id, String ad, String tarih, String konum, int kontenjan, String aciklama) {
        this.id = id;
        this.ad = ad;
        this.tarih = tarih;
        this.konum = konum;
        this.kontenjan = kontenjan;
        this.aciklama = aciklama;
    }


    public static Etkinlik satirdanOlustur(String[] bilgiler) {
        return new Etkinlik(
                Integer.parseInt(bilgiler[0]),
                bilgiler[1],
                bilgiler[2],
                bilgiler[3],
                Integer.parseInt(bilgiler[4]),
                bilgiler[5]
        );
    }

    public int getId() { return id; }
    public String getAd() { return ad; }
    public String getTarih() { return tarih; }
    public String getKonum() { return konum; }
    public int getKontenjan() { return kontenjan; }
    public String getAciklama() { return aciklama; }
}