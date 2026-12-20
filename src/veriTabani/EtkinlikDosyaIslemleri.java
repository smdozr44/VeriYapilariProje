package veriTabani;

import java.io.*;
import java.util.ArrayList;

public class EtkinlikDosyaIslemleri {

    private final String dosyaYolu = "etkinlikler.txt";

    public void EtkinlikKaydet(String veri) {
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(dosyaYolu, true))) {
            yazici.write(veri);
            yazici.newLine();
        } catch (IOException e) {
            System.out.println("Dosyaya kayıt yapılamadı: " + e.getMessage());
        }
    }

    public ArrayList<String[]> EtkinlikleriOku() {
        ArrayList<String[]> etkinlikler = new ArrayList<>();
        File dosya = new File(dosyaYolu);

        if (!dosya.exists()) {
            return etkinlikler;
        }

        try (BufferedReader okuyucu = new BufferedReader(new FileReader(dosyaYolu))) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                if (satir.trim().isEmpty()) {
                    continue;
                }
                String[] bilgiler = satir.split(";", -1);

                if (bilgiler.length == 6) {
                    String[] yeniBilgiler = new String[7];
                    yeniBilgiler[0] = bilgiler[0];
                    yeniBilgiler[1] = bilgiler[1];
                    yeniBilgiler[2] = bilgiler[2];
                    yeniBilgiler[3] = "Seminer";
                    yeniBilgiler[4] = bilgiler[3];
                    yeniBilgiler[5] = bilgiler[4];
                    yeniBilgiler[6] = bilgiler[5];
                    etkinlikler.add(yeniBilgiler);
                } else if (bilgiler.length == 7) {
                    etkinlikler.add(bilgiler);
                }
            }
        } catch (IOException e) {
            System.out.println("Dosya okunamadı: " + e.getMessage());
        }

        return etkinlikler;
    }

    public void EtkinlikleriKaydet(ArrayList<String[]> etkinlikler) {
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(dosyaYolu))) {
            for (String[] etkinlik : etkinlikler) {
                String satir = String.join(";", etkinlik);
                yazici.write(satir);
                yazici.newLine();
            }
        } catch (IOException e) {
            System.out.println("Dosya güncellenemedi: " + e.getMessage());
        }
    }
}
