package id.umk.kasirkop;

import id.umk.kasirkop.view.LoginFrame;

import javax.swing.SwingUtilities;

/** Titik awal aplikasi: membuka form login. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
