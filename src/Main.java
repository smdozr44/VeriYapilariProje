import form.formUI;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            formUI calistir = new formUI();
            calistir.FormCalistir();
        });
    }
}