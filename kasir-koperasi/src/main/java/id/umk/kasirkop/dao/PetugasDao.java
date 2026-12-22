package id.umk.kasirkop.dao;

import id.umk.kasirkop.model.Petugas;
import id.umk.kasirkop.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PetugasDao {

    /** Mengembalikan null kalau username atau password salah. */
    public Petugas cariLogin(String username, String password) throws SQLException {
        String sql = "SELECT * FROM petugas WHERE username=? AND BINARY password=?";
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Petugas(rs.getInt("id"), rs.getString("username"),
                            rs.getString("password"), rs.getString("nama"));
                }
                return null;
            }
        }
    }
}
