package id.umk.kasirkop.view;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.sql.SQLException;

/** Kotak pesan yang dipakai semua form. */
final class Pesan {

    private Pesan() {
    }

    static void info(Component induk, String isi) {
        JOptionPane.showMessageDialog(induk, isi, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    static void peringatan(Component induk, String isi) {
        JOptionPane.showMessageDialog(induk, isi, "Periksa input", JOptionPane.WARNING_MESSAGE);
    }

    static void gagalDatabase(Component induk, SQLException e) {
        JOptionPane.showMessageDialog(induk,
                "Gagal mengakses MySQL.\nPastikan MySQL menyala dan db.properties benar.\n\n"
                        + "Detail: " + e.getMessage(),
                "Database", JOptionPane.ERROR_MESSAGE);
    }
}
