package id.umk.kasirkop.view;

import id.umk.kasirkop.model.AnggotaKoperasi;
import id.umk.kasirkop.model.Pelanggan;
import id.umk.kasirkop.model.Umum;
import id.umk.kasirkop.service.PelangganService;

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
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Form CRUD pelanggan. Tidak ada SQL di sini. */
public class PelangganFrame extends JFrame {
    private final PelangganService service = new PelangganService();

    private final JComboBox<String> cbJenis = new JComboBox<>(new String[]{"UMUM", "ANGGOTA"});
    private final JTextField txtNama = new JTextField();
    private final JTextField txtNoHp = new JTextField();
    private final JTextField txtAlamat = new JTextField();
    private final JTextField txtNomorAnggota = new JTextField();
    private final JTextField txtProdi = new JTextField();
    private final JTextField txtCari = new JTextField(20);
    private final JComboBox<String> cbFilter =
            new JComboBox<>(new String[]{"SEMUA", "UMUM", "ANGGOTA"});

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Jenis", "Nama", "No HP", "Alamat", "No Anggota", "Prodi"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    /** Data yang sedang tampil, urutannya sama dengan baris tabel. */
    private List<Pelanggan> data = new ArrayList<>();

    public PelangganFrame() {
        super("Data Pelanggan");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 6));
        tambahBaris(form, "Jenis", cbJenis);
        tambahBaris(form, "Nama", txtNama);
        tambahBaris(form, "No HP", txtNoHp);
        tambahBaris(form, "Alamat (umum)", txtAlamat);
        tambahBaris(form, "No Anggota (anggota)", txtNomorAnggota);
        tambahBaris(form, "Prodi (anggota)", txtProdi);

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
        pencarian.add(new JLabel("Cari nama / no anggota"));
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
        cbJenis.addActionListener(e -> aturInput());
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBatal.addActionListener(e -> bersihkan());
        btnCari.addActionListener(e -> muatData());
        txtCari.addActionListener(e -> muatData());

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        aturInput();
        muatData();
    }

    private void tambahBaris(JPanel panel, String label, java.awt.Component input) {
        panel.add(new JLabel(label));
        panel.add(input);
    }

    private boolean pilihAnggota() {
        return "ANGGOTA".equals(cbJenis.getSelectedItem());
    }

    private void aturInput() {
        txtAlamat.setEnabled(!pilihAnggota());
        txtNomorAnggota.setEnabled(pilihAnggota());
        txtProdi.setEnabled(pilihAnggota());
    }

    /** Membuat objek dari isian form. Validasi terjadi di setter model. */
    private Pelanggan bacaForm(int id) {
        if (pilihAnggota()) {
            return new AnggotaKoperasi(id, txtNama.getText(), txtNoHp.getText().trim(),
                    txtNomorAnggota.getText(), txtProdi.getText());
        }
        return new Umum(id, txtNama.getText(), txtNoHp.getText().trim(), txtAlamat.getText());
    }

    private Pelanggan terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            throw new IllegalArgumentException("Pilih dulu data di tabel");
        }
        return data.get(baris);
    }

    private void simpan() {
        try {
            service.simpan(bacaForm(0));
            selesai("Data tersimpan");
        } catch (IllegalArgumentException e) {
            Pesan.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Pesan.gagalDatabase(this, e);
        }
    }

    private void ubah() {
        try {
            service.ubah(bacaForm(terpilih().getId()));
            selesai("Data diubah");
        } catch (IllegalArgumentException e) {
            Pesan.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Pesan.gagalDatabase(this, e);
        }
    }

    private void hapus() {
        try {
            Pelanggan p = terpilih();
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

    private void muatData() {
        try {
            data = service.cari(txtCari.getText(), (String) cbFilter.getSelectedItem());
            model.setRowCount(0);
            for (Pelanggan p : data) {
                model.addRow(new Object[]{p.getId(), p.getJenis(), p.getNama(), p.getNoHp(),
                        p.getAlamat(), p.getNomorAnggota(), p.getProdi()});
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
        Pelanggan p = data.get(baris);
        cbJenis.setSelectedItem(p.getJenis());
        txtNama.setText(p.getNama());
        txtNoHp.setText(p.getNoHp());
        txtAlamat.setText(p.getAlamat());
        txtNomorAnggota.setText(p.getNomorAnggota());
        txtProdi.setText(p.getProdi());
    }

    private void bersihkan() {
        tabel.clearSelection();
        cbJenis.setSelectedIndex(0);
        txtNama.setText("");
        txtNoHp.setText("");
        txtAlamat.setText("");
        txtNomorAnggota.setText("");
        txtProdi.setText("");
    }
}
