package id.umk.kasirkop.dao;

import id.umk.kasirkop.model.AnggotaKoperasi;
import id.umk.kasirkop.model.Pelanggan;
import id.umk.kasirkop.model.Umum;
import id.umk.kasirkop.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Semua SQL tabel pelanggan ada di sini. */
public class PelangganDao implements Dao<Pelanggan> {

    @Override
    public void simpan(Pelanggan p) throws SQLException {
        String sql = "INSERT INTO pelanggan (jenis, nama, no_hp, alamat, nomor_anggota, prodi) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql)) {
            isiParameter(ps, p);
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Pelanggan p) throws SQLException {
        String sql = "UPDATE pelanggan SET jenis=?, nama=?, no_hp=?, alamat=?, "
                + "nomor_anggota=?, prodi=? WHERE id=?";
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql)) {
            isiParameter(ps, p);
            ps.setInt(7, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Pelanggan p) throws SQLException {
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement("DELETE FROM pelanggan WHERE id=?")) {
            ps.setInt(1, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Pelanggan> cariSemua() throws SQLException {
        return cari("");
    }

    /** Overloading: cari berdasarkan nama atau nomor anggota. */
    public List<Pelanggan> cari(String kata) throws SQLException {
        return cari(kata, "SEMUA");
    }

    /** Overloading: cari berdasarkan kata dan jenis. */
    public List<Pelanggan> cari(String kata, String jenis) throws SQLException {
        String sql = "SELECT * FROM pelanggan "
                + "WHERE (nama LIKE ? OR IFNULL(nomor_anggota, '') LIKE ?) "
                + "AND (? = 'SEMUA' OR jenis = ?) ORDER BY id";
        List<Pelanggan> hasil = new ArrayList<>();
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + kata + "%");
            ps.setString(2, "%" + kata + "%");
            ps.setString(3, jenis);
            ps.setString(4, jenis);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(bacaBaris(rs));
                }
            }
        }
        return hasil;
    }

    private void isiParameter(PreparedStatement ps, Pelanggan p) throws SQLException {
        ps.setString(1, p.getJenis());
        ps.setString(2, p.getNama());
        ps.setString(3, p.getNoHp());
        ps.setString(4, p.getAlamat());
        ps.setString(5, p.getNomorAnggota());
        ps.setString(6, p.getProdi());
    }

    /** Mengubah satu baris tabel menjadi objek yang sesuai. */
    private Pelanggan bacaBaris(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nama = rs.getString("nama");
        String noHp = rs.getString("no_hp");
        if ("ANGGOTA".equals(rs.getString("jenis"))) {
            return new AnggotaKoperasi(id, nama, noHp,
                    rs.getString("nomor_anggota"), rs.getString("prodi"));
        }
        return new Umum(id, nama, noHp, rs.getString("alamat"));
    }
}
