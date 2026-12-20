package veriTabani;

import java.io.*;
import java.util.ArrayList;

public class KatilimciDosyaIslemleri {

    private final String dosyaYolu = "katilimcilar.txt";

    public void KatilimciKaydet(String veri) {
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(dosyaYolu, true))) {
            yazici.write(veri);
            yazici.newLine();
        } catch (IOException e) {
            System.out.println("Katılımcı kaydedilemedi: " + e.getMessage());
        }
    }

    public ArrayList<String[]> KatilimcilariOku() {
        ArrayList<String[]> katilimcilar = new ArrayList<>();
        File dosya = new File(dosyaYolu);

        if (!dosya.exists()) {
            return katilimcilar;
        }

        try (BufferedReader okuyucu = new BufferedReader(new FileReader(dosyaYolu))) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                if (satir.trim().isEmpty()) {
                    continue;
                }
                String[] bilgiler = satir.split(";", -1);
                if (bilgiler.length == 5) {
                    katilimcilar.add(bilgiler);
                }
            }
        } catch (IOException e) {
            System.out.println("Katılımcı dosyası okunamadı: " + e.getMessage());
        }

        return katilimcilar;
    }

    public void KatilimcilariKaydet(ArrayList<String[]> katilimcilar) {
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(dosyaYolu))) {
            for (String[] katilimci : katilimcilar) {
                yazici.write(String.join(";", katilimci));
                yazici.newLine();
            }
        } catch (IOException e) {
            System.out.println("Katılımcı dosyası güncellenemedi: " + e.getMessage());
        }
    }
}
