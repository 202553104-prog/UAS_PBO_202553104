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
        JButton btnProduk = new JButton("Data Produk");
        JButton btnTransaksi = new JButton("Transaksi");
        JButton btnLaporan = new JButton("Laporan");
        JButton btnLogout = new JButton("Logout");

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
        btnProduk.addActionListener(e -> new ProdukFrame().setVisible(true));
        btnTransaksi.addActionListener(e -> new TransaksiFrame(petugas).setVisible(true));
        btnLaporan.addActionListener(e -> new LaporanFrame().setVisible(true));
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }
}
