package id.umk.kasirkop.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import id.umk.kasirkop.dao.LaporanDao;
import id.umk.kasirkop.model.AnggotaKoperasi;
import id.umk.kasirkop.model.Pelanggan;
import id.umk.kasirkop.model.Umum;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Menyusun isi laporan dan menyimpannya ke PDF. */
public class LaporanService {
    private final LaporanDao dao = new LaporanDao();

    /** Isi satu laporan: judul, keterangan, tabel, dan ringkasan. */
    public record Laporan(String nama, String judul, String keterangan,
                          String[] kolom, List<String[]> baris, String ringkasan) {
    }

    public Laporan nota(String no) throws SQLException {
        List<String[]> data = dao.nota(no.trim());
        if (data.isEmpty()) {
            throw new IllegalArgumentException("Transaksi " + no + " tidak ditemukan");
        }
        String[] awal = data.get(0);
        List<String[]> baris = new ArrayList<>();
        double total = 0;
        for (String[] d : data) {
            baris.add(new String[]{d[4], d[5], d[6]});
            total += Double.parseDouble(d[6]);
        }
        Pelanggan p = "ANGGOTA".equals(awal[3]) ? new AnggotaKoperasi() : new Umum();
        double diskon = total * p.getPersenDiskon() / 100;
        return new Laporan("L1-nota-" + awal[0], "Nota Penjualan SIKopma",
                "No: " + awal[0] + "   Tanggal: " + awal[1] + "   Pelanggan: " + awal[2],
                new String[]{"Produk", "Jumlah", "Subtotal"}, baris,
                String.format("Total: %.0f   Diskon: %.0f   Bayar: %.0f",
                        total, diskon, total - diskon));
    }

    public Laporan rekap(LocalDate awal, LocalDate akhir) throws SQLException {
        if (akhir.isBefore(awal)) {
            throw new IllegalArgumentException("Tanggal akhir tidak boleh sebelum tanggal awal");
        }
        List<String[]> data = dao.rekap(awal, akhir);
        if (data.isEmpty()) {
            throw new IllegalArgumentException("Tidak ada penjualan pada periode itu");
        }
        double total = 0;
        for (String[] d : data) {
            total += Double.parseDouble(d[3]);
        }
        return new Laporan("L2-rekap-" + awal + "-sd-" + akhir, "Rekap Penjualan per Periode",
                "Periode: " + awal + " s.d. " + akhir,
                new String[]{"Kode", "Produk", "Jumlah", "Total"}, data,
                String.format("Total penjualan sebelum diskon: %.0f", total));
    }

    public File simpanPdf(Laporan l) throws IOException, DocumentException {
        File folder = new File("laporan");
        folder.mkdirs();
        File file = new File(folder, l.nama() + ".pdf");
        try (OutputStream out = new FileOutputStream(file)) {
            Document dok = new Document();
            PdfWriter.getInstance(dok, out);
            dok.open();
            dok.add(new Paragraph(l.judul()));
            dok.add(new Paragraph(l.keterangan()));
            PdfPTable tabel = new PdfPTable(l.kolom().length);
            tabel.setSpacingBefore(10);
            tabel.setWidthPercentage(100);
            for (String k : l.kolom()) {
                tabel.addCell(k);
            }
            for (String[] baris : l.baris()) {
                for (String isi : baris) {
                    tabel.addCell(isi);
                }
            }
            dok.add(tabel);
            dok.add(new Paragraph(l.ringkasan()));
            dok.close();
        }
        return file;
    }
}
