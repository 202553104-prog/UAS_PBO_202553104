package id.umk.kasirkop.dao;

import id.umk.kasirkop.model.Produk;
import id.umk.kasirkop.model.ProdukSatuan;
import id.umk.kasirkop.model.ProdukTimbang;
import id.umk.kasirkop.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Semua SQL tabel produk ada di sini. */
public class ProdukDao implements Dao<Produk> {

    @Override
    public void simpan(Produk p) throws SQLException {
        jalankan("INSERT INTO produk (jenis, nama, stok, harga, kode) VALUES (?, ?, ?, ?, ?)", p);
    }

    @Override
    public void ubah(Produk p) throws SQLException {
        jalankan("UPDATE produk SET jenis=?, nama=?, stok=?, harga=? WHERE kode=?", p);
    }

    private void jalankan(String sql, Produk p) throws SQLException {
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "kg".equals(p.getSatuan()) ? "TIMBANG" : "SATUAN");
            ps.setString(2, p.getNama());
            ps.setDouble(3, p.getStok());
            ps.setDouble(4, p.getHarga());
            ps.setString(5, p.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Produk p) throws SQLException {
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement("DELETE FROM produk WHERE kode=?")) {
            ps.setString(1, p.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Produk> cariSemua() throws SQLException {
        return cari("", "SEMUA");
    }

    public List<Produk> cari(String kata, String jenis) throws SQLException {
        String sql = "SELECT * FROM produk WHERE (kode LIKE ? OR nama LIKE ?) "
                + "AND (? = 'SEMUA' OR jenis = ?) ORDER BY kode";
        List<Produk> hasil = new ArrayList<>();
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + kata + "%");
            ps.setString(2, "%" + kata + "%");
            ps.setString(3, jenis);
            ps.setString(4, jenis);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String kode = rs.getString("kode");
                    String nama = rs.getString("nama");
                    double stok = rs.getDouble("stok");
                    double harga = rs.getDouble("harga");
                    hasil.add("TIMBANG".equals(rs.getString("jenis"))
                            ? new ProdukTimbang(kode, nama, stok, harga)
                            : new ProdukSatuan(kode, nama, stok, harga));
                }
            }
        }
        return hasil;
    }
}
