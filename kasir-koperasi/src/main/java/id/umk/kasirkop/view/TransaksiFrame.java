package id.umk.kasirkop.view;

import id.umk.kasirkop.model.DetailPenjualan;
import id.umk.kasirkop.model.Pelanggan;
import id.umk.kasirkop.model.Penjualan;
import id.umk.kasirkop.model.Petugas;
import id.umk.kasirkop.model.Produk;
import id.umk.kasirkop.service.PelangganService;
import id.umk.kasirkop.service.ProdukService;
import id.umk.kasirkop.service.TransaksiService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Form penjualan. Tidak ada SQL di sini. */
public class TransaksiFrame extends JFrame {
    private final Petugas petugas;
    private final TransaksiService service = new TransaksiService();
    private final JComboBox<String> cbPelanggan = new JComboBox<>();
    private final JComboBox<String> cbProduk = new JComboBox<>();
    private final JTextField txtJumlah = new JTextField("1");
    private final JLabel lblTotal = new JLabel();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Kode", "Nama", "Jumlah", "Satuan", "Subtotal"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private List<Pelanggan> pelanggan = new ArrayList<>();
    private List<Produk> produk = new ArrayList<>();
    private Penjualan keranjang = new Penjualan();

    public TransaksiFrame(Petugas petugas) {
        super("Transaksi Penjualan");
        this.petugas = petugas;

        JButton btnTambah = new JButton("Tambah Barang");
        JButton btnKosong = new JButton("Kosongkan");
        JButton btnSimpan = new JButton("Simpan Transaksi");

        JPanel atas = new JPanel(new GridLayout(0, 2, 8, 6));
        atas.add(new JLabel("Pelanggan"));
        atas.add(cbPelanggan);
        atas.add(new JLabel("Produk"));
        atas.add(cbProduk);
        atas.add(new JLabel("Jumlah"));
        atas.add(txtJumlah);
        atas.add(btnTambah);
        atas.add(btnKosong);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(lblTotal, BorderLayout.CENTER);
        bawah.add(btnSimpan, BorderLayout.EAST);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        cbPelanggan.addActionListener(e -> tampilkan());
        btnTambah.addActionListener(e -> tambah());
        btnKosong.addActionListener(e -> kosongkan());
        btnSimpan.addActionListener(e -> simpan());

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        muatPilihan();
    }

    private void muatPilihan() {
        try {
            pelanggan = new PelangganService().cari("", "SEMUA");
            produk = new ProdukService().cari("", "SEMUA");
            for (Pelanggan p : pelanggan) {
                cbPelanggan.addItem(p.getNama() + " (" + p.getJenis() + ")");
            }
            for (Produk p : produk) {
                cbProduk.addItem(p.getKode() + " - " + p.getNama() + " (" + p.getSatuan() + ")");
            }
            tampilkan();
        } catch (SQLException e) {
            Pesan.gagalDatabase(this, e);
        }
    }

    private void tambah() {
        try {
            int i = cbProduk.getSelectedIndex();
            String isi = txtJumlah.getText().trim().replace(',', '.');
            if (i < 0 || !isi.matches("\\d{1,7}(\\.\\d{1,2})?")) {
                throw new IllegalArgumentException("Pilih produk dan isi jumlah dengan angka");
            }
            keranjang.tambahDetail(produk.get(i), Double.parseDouble(isi));
            tampilkan();
        } catch (IllegalArgumentException e) {
            Pesan.peringatan(this, e.getMessage());
        }
    }

    private void tampilkan() {
        int i = cbPelanggan.getSelectedIndex();
        if (i < 0) {
            return;
        }
        keranjang.setPelanggan(pelanggan.get(i));
        model.setRowCount(0);
        for (DetailPenjualan d : keranjang.getDaftarDetail()) {
            model.addRow(new Object[]{d.getProduk().getKode(), d.getProduk().getNama(),
                    d.getJumlah(), d.getProduk().getSatuan(),
                    String.format("%.0f", d.getSubtotal())});
        }
        lblTotal.setText(String.format("  Total: %.0f   Diskon: %.0f   Bayar: %.0f",
                keranjang.getTotalBelanja(), keranjang.getPotongan(), keranjang.getTotalBayar()));
    }

    private void kosongkan() {
        keranjang = new Penjualan();
        txtJumlah.setText("1");
        tampilkan();
    }

    private void simpan() {
        try {
            keranjang.setPetugas(petugas);
            String no = service.simpan(keranjang);
            Pesan.info(this, "Transaksi " + no + " tersimpan");
            kosongkan();
        } catch (IllegalArgumentException e) {
            Pesan.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Pesan.gagalDatabase(this, e);
        }
    }
}
