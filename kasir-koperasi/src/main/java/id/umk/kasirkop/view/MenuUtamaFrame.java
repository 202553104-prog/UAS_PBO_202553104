package id.umk.kasirkop.view;

import id.umk.kasirkop.model.Petugas;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.GridLayout;

public class MenuUtamaFrame extends JFrame {

    public MenuUtamaFrame(Petugas petugas) {
        super("Menu Utama - SIKopma");
        JButton btnPelanggan = new JButton("Data Pelanggan");
        JButton btnProduk = new JButton("Data Produk (Hari 3)");
        JButton btnTransaksi = new JButton("Transaksi (Hari 4)");
        JButton btnLaporan = new JButton("Laporan (Hari 5)");
        JButton btnLogout = new JButton("Logout");

        btnProduk.setEnabled(false);
        btnTransaksi.setEnabled(false);
        btnLaporan.setEnabled(false);

        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));
        panel.add(new JLabel("Selamat datang, " + petugas.getNama(), JLabel.CENTER));
        panel.add(btnPelanggan);
        panel.add(btnProduk);
        panel.add(btnTransaksi);
        panel.add(btnLaporan);
        panel.add(btnLogout);
        add(panel);

        btnPelanggan.addActionListener(e -> new PelangganFrame().setVisible(true));
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }
}
