package veriTabani;

import model.Basvuru;
import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class BasvuruDosyaIslemleri {

    private final String dosyaYolu = "basvurular.txt";

    public ArrayList<Basvuru> BasvurulariOku() {
        ArrayList<Basvuru> basvurular = new ArrayList<>();
        File dosya = new File(dosyaYolu);

        if (!dosya.exists()) {
            return basvurular;
        }

        try (BufferedReader okuyucu = new BufferedReader(new FileReader(dosyaYolu))) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                if (satir.trim().isEmpty()) {
                    continue;
                }
                String[] bilgiler = satir.split(";", -1);
                if (bilgiler.length == 5) {
                    try {
                        Basvuru b = new Basvuru(
                                Integer.parseInt(bilgiler[0]),
                                Integer.parseInt(bilgiler[1]),
                                Integer.parseInt(bilgiler[2]),
                                LocalDateTime.parse(bilgiler[3]),
                                bilgiler[4]
                        );
                        basvurular.add(b);
                    } catch (Exception ex) {
                        System.out.println("Geçersiz başvuru satırı atlandı.");
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Başvuru dosyası okunamadı: " + e.getMessage());
        }

        return basvurular;
    }

    public void BasvurulariKaydet(ArrayList<Basvuru> basvurular) {
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(dosyaYolu))) {
            for (Basvuru b : basvurular) {
                String satir = b.getId() + ";"
                        + b.getEtkinlikId() + ";"
                        + b.getKatilimciId() + ";"
                        + b.getBasvuruZamani().toString() + ";"
                        + b.getDurum();
                yazici.write(satir);
                yazici.newLine();
            }
        } catch (IOException e) {
            System.out.println("Başvuru dosyası güncellenemedi: " + e.getMessage());
        }
    }
}
