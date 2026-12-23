package id.umk.kasirkop.dao;

import id.umk.kasirkop.util.Koneksi;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Query laporan L1 dan L2. */
public class LaporanDao {

    /** L1: nota satu transaksi. */
    public List<String[]> nota(String no) throws SQLException {
        String sql = "SELECT j.no, j.tanggal, p.nama AS pelanggan, p.jenis, r.nama AS produk, "
                + "d.jumlah, d.subtotal FROM penjualan j "
                + "JOIN pelanggan p ON p.id = j.id_pelanggan "
                + "JOIN detail_penjualan d ON d.no_penjualan = j.no "
                + "JOIN produk r ON r.kode = d.kode_produk "
                + "WHERE j.no = ? ORDER BY d.id";
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, no);
            return baca(ps);
        }
    }

    /** L2: rekap penjualan per produk dalam satu periode. */
    public List<String[]> rekap(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT r.kode, r.nama, SUM(d.jumlah) AS jumlah, SUM(d.subtotal) AS total "
                + "FROM penjualan j "
                + "JOIN detail_penjualan d ON d.no_penjualan = j.no "
                + "JOIN produk r ON r.kode = d.kode_produk "
                + "WHERE j.tanggal BETWEEN ? AND ? "
                + "GROUP BY r.kode, r.nama ORDER BY r.kode";
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));
            return baca(ps);
        }
    }

    private List<String[]> baca(PreparedStatement ps) throws SQLException {
        List<String[]> hasil = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            int kolom = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                String[] baris = new String[kolom];
                for (int i = 0; i < kolom; i++) {
                    baris[i] = rs.getString(i + 1);
                }
                hasil.add(baris);
            }
        }
        return hasil;
    }
}
