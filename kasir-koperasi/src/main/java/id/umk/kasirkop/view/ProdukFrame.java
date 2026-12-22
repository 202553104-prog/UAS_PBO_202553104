package id.umk.kasirkop.view;

import id.umk.kasirkop.model.Produk;
import id.umk.kasirkop.model.ProdukSatuan;
import id.umk.kasirkop.model.ProdukTimbang;
import id.umk.kasirkop.service.ProdukService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Form CRUD produk. Tidak ada SQL di sini. */
public class ProdukFrame extends JFrame {
    private final ProdukService service = new ProdukService();

    private final JComboBox<String> cbJenis = new JComboBox<>(new String[]{"SATUAN", "TIMBANG"});
    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtStok = new JTextField();
    private final JTextField txtHarga = new JTextField();
    private final JTextField txtCari = new JTextField(20);
    private final JComboBox<String> cbFilter =
            new JComboBox<>(new String[]{"SEMUA", "SATUAN", "TIMBANG"});

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Kode", "Nama", "Stok", "Satuan", "Harga"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private List<Produk> data = new ArrayList<>();

    public ProdukFrame() {
        super("Data Produk");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 6));
        Object[][] isian = {{"Jenis", cbJenis}, {"Kode", txtKode}, {"Nama", txtNama},
                {"Stok", txtStok}, {"Harga (per pcs / kg)", txtHarga}};
        for (Object[] baris : isian) {
            form.add(new JLabel((String) baris[0]));
            form.add((java.awt.Component) baris[1]);
        }

        JButton btnSimpan = new JButton("Simpan");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBatal = new JButton("Batal");
        JButton btnCari = new JButton("Cari");

        JPanel tombol = new JPanel();
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBatal);

        JPanel pencarian = new JPanel();
        pencarian.add(new JLabel("Cari kode / nama"));
        pencarian.add(txtCari);
        pencarian.add(cbFilter);
        pencarian.add(btnCari);

        JPanel atas = new JPanel(new BorderLayout(0, 8));
        atas.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        atas.add(form, BorderLayout.NORTH);
        atas.add(tombol, BorderLayout.CENTER);
        atas.add(pencarian, BorderLayout.SOUTH);
        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> tampilkanPilihan());
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBatal.addActionListener(e -> bersihkan());
        btnCari.addActionListener(e -> muatData());
        txtCari.addActionListener(e -> muatData());

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        muatData();
    }

    private double angka(JTextField input, String nama) {
        String isi = input.getText().trim().replace(',', '.');
        if (!isi.matches("\\d{1,8}(\\.\\d{1,2})?")) {
            throw new IllegalArgumentException(
                    nama + " harus angka, tanpa titik ribuan. Contoh: 16000 atau 1,5");
        }
        return Double.parseDouble(isi);
    }

    private Produk bacaForm(String kode) {
        double stok = angka(txtStok, "Stok");
        String hargaIsi = txtHarga.getText().trim();
        if (!hargaIsi.matches("\\d{1,10}")) {
            throw new IllegalArgumentException("Harga harus angka bulat tanpa titik. Contoh: 3000");
        }
        double harga = Double.parseDouble(hargaIsi);
        if ("TIMBANG".equals(cbJenis.getSelectedItem())) {
            return new ProdukTimbang(kode, txtNama.getText(), stok, harga);
        }
        return new ProdukSatuan(kode, txtNama.getText(), stok, harga);
    }

    private Produk terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            throw new IllegalArgumentException("Pilih dulu data di tabel");
        }
        return data.get(baris);
    }

    private void simpan() {
        try {
            service.simpan(bacaForm(txtKode.getText()));
            selesai("Data tersimpan");
        } catch (IllegalArgumentException e) {
            Pesan.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Pesan.gagalDatabase(this, e);
        }
    }

    private void ubah() {
        try {
            service.ubah(bacaForm(terpilih().getKode()));
            selesai("Data diubah");
        } catch (IllegalArgumentException e) {
            Pesan.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Pesan.gagalDatabase(this, e);
        }
    }

    private void hapus() {
        try {
            Produk p = terpilih();
            int jawab = JOptionPane.showConfirmDialog(this, "Hapus " + p.getNama() + "?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (jawab == JOptionPane.YES_OPTION) {
                service.hapus(p);
                selesai("Data dihapus");
            }
        } catch (IllegalArgumentException e) {
            Pesan.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Pesan.gagalDatabase(this, e);
        }
    }

    private void selesai(String pesan) {
        Pesan.info(this, pesan);
        bersihkan();
        muatData();
    }

    private String teks(double nilai) {
        return BigDecimal.valueOf(nilai).stripTrailingZeros().toPlainString();
    }

    private void muatData() {
        try {
            data = service.cari(txtCari.getText(), (String) cbFilter.getSelectedItem());
            model.setRowCount(0);
            for (Produk p : data) {
                model.addRow(new Object[]{p.getKode(), p.getNama(), teks(p.getStok()),
                        p.getSatuan(), teks(p.getHarga())});
            }
        } catch (SQLException e) {
            Pesan.gagalDatabase(this, e);
        }
    }

    private void tampilkanPilihan() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return;
        }
        Produk p = data.get(baris);
        cbJenis.setSelectedItem("kg".equals(p.getSatuan()) ? "TIMBANG" : "SATUAN");
        txtKode.setText(p.getKode());
        txtKode.setEditable(false); // kode adalah primary key, tidak boleh diubah
        txtNama.setText(p.getNama());
        txtStok.setText(teks(p.getStok()));
        txtHarga.setText(teks(p.getHarga()));
    }

    private void bersihkan() {
        tabel.clearSelection();
        cbJenis.setSelectedIndex(0);
        txtKode.setEditable(true);
        txtKode.setText("");
        txtNama.setText("");
        txtStok.setText("");
        txtHarga.setText("");
    }
}
