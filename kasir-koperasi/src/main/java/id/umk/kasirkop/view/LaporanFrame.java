package id.umk.kasirkop.view;

import com.lowagie.text.DocumentException;
import id.umk.kasirkop.service.LaporanService;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Preview laporan L1 dan L2, lalu simpan ke PDF. */
public class LaporanFrame extends JFrame {
    private final LaporanService service = new LaporanService();
    private final JTextField txtNo = new JTextField("PJ004", 8);
    private final JTextField txtAwal = new JTextField("2026-12-20", 9);
    private final JTextField txtAkhir = new JTextField(LocalDate.now().toString(), 9);
    private final JLabel lblKeterangan = new JLabel(" ");
    private final JLabel lblRingkasan = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel();
    private LaporanService.Laporan laporan;

    public LaporanFrame() {
        super("Laporan");
        JButton btnNota = new JButton("Tampilkan Nota (L1)");
        JButton btnRekap = new JButton("Tampilkan Rekap (L2)");
        JButton btnPdf = new JButton("Simpan PDF");

        JPanel nota = new JPanel();
        nota.add(new JLabel("No transaksi"));
        nota.add(txtNo);
        nota.add(btnNota);
        JPanel rekap = new JPanel();
        rekap.add(new JLabel("Dari"));
        rekap.add(txtAwal);
        rekap.add(new JLabel("Sampai"));
        rekap.add(txtAkhir);
        rekap.add(btnRekap);
        JPanel atas = new JPanel(new GridLayout(0, 1));
        atas.add(nota);
        atas.add(rekap);
        atas.add(lblKeterangan);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(lblRingkasan, BorderLayout.CENTER);
        bawah.add(btnPdf, BorderLayout.EAST);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        btnNota.addActionListener(e -> tampilkan(true));
        btnRekap.addActionListener(e -> tampilkan(false));
        btnPdf.addActionListener(e -> simpanPdf());

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
    }

    private void tampilkan(boolean nota) {
        try {
            laporan = null;
            model.setRowCount(0);
            lblKeterangan.setText(" ");
            lblRingkasan.setText(" ");
            laporan = nota ? service.nota(txtNo.getText())
                    : service.rekap(LocalDate.parse(txtAwal.getText().trim()),
                            LocalDate.parse(txtAkhir.getText().trim()));
            model.setColumnIdentifiers(laporan.kolom());
            for (String[] baris : laporan.baris()) {
                model.addRow(baris);
            }
            lblKeterangan.setText("  " + laporan.judul() + " - " + laporan.keterangan());
            lblRingkasan.setText("  " + laporan.ringkasan());
        } catch (DateTimeParseException e) {
            Pesan.peringatan(this, "Tanggal harus berformat tahun-bulan-hari, contoh 2026-12-23");
        } catch (IllegalArgumentException e) {
            Pesan.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Pesan.gagalDatabase(this, e);
        }
    }

    private void simpanPdf() {
        if (laporan == null) {
            Pesan.peringatan(this, "Tampilkan laporan dulu");
            return;
        }
        try {
            File file = service.simpanPdf(laporan);
            Pesan.info(this, "PDF tersimpan di:\n" + file.getAbsolutePath());
            Desktop.getDesktop().open(file);
        } catch (IOException | DocumentException e) {
            Pesan.peringatan(this, "PDF gagal dibuat atau dibuka. Tutup file PDF yang masih "
                    + "terbuka lalu coba lagi.\n" + e.getMessage());
        }
    }
}
