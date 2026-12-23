package id.umk.kasirkop.dao;

import id.umk.kasirkop.model.DetailPenjualan;
import id.umk.kasirkop.model.Penjualan;
import id.umk.kasirkop.util.Koneksi;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Semua SQL transaksi penjualan (master dan detail) ada di sini. */
public class PenjualanDao {

    public String nomorBaru() throws SQLException {
        String sql = "SELECT IFNULL(MAX(CAST(SUBSTRING(no, 3) AS UNSIGNED)), 0) + 1 FROM penjualan";
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return String.format("PJ%03d", rs.getInt(1));
        }
    }

    /** Header, detail, dan stok disimpan sekaligus: berhasil semua atau batal semua. */
    public void simpan(Penjualan p) throws SQLException {
        try (Connection con = Koneksi.buka()) {
            con.setAutoCommit(false);
            try {
                simpanHeader(con, p);
                for (DetailPenjualan d : p.getDaftarDetail()) {
                    kurangiStok(con, d);
                    simpanDetail(con, p.getNo(), d);
                }
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private void simpanHeader(Connection con, Penjualan p) throws SQLException {
        String sql = "INSERT INTO penjualan (no, tanggal, id_pelanggan, id_petugas, status) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNo());
            ps.setDate(2, Date.valueOf(p.getTanggal()));
            ps.setInt(3, p.getPelanggan().getId());
            ps.setInt(4, p.getPetugas().getId());
            ps.setString(5, p.getStatus());
            ps.executeUpdate();
        }
    }

    private void kurangiStok(Connection con, DetailPenjualan d) throws SQLException {
        String sql = "UPDATE produk SET stok = stok - ? WHERE kode = ? AND stok >= ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            BigDecimal jumlah = BigDecimal.valueOf(d.getJumlah());
            ps.setBigDecimal(1, jumlah);
            ps.setString(2, d.getProduk().getKode());
            ps.setBigDecimal(3, jumlah);
            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException("Stok " + d.getProduk().getNama()
                        + " tidak cukup. Transaksi dibatalkan.");
            }
        }
    }

    private void simpanDetail(Connection con, String no, DetailPenjualan d) throws SQLException {
        String sql = "INSERT INTO detail_penjualan (no_penjualan, kode_produk, jumlah, subtotal) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, no);
            ps.setString(2, d.getProduk().getKode());
            ps.setDouble(3, d.getJumlah());
            ps.setDouble(4, d.getSubtotal());
            ps.executeUpdate();
        }
    }
}
