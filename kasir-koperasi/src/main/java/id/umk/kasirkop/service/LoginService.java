package id.umk.kasirkop.service;

import id.umk.kasirkop.dao.PetugasDao;
import id.umk.kasirkop.model.Petugas;

import java.sql.SQLException;

public class LoginService {
    private final PetugasDao petugasDao = new PetugasDao();

    public Petugas login(String username, String password) throws SQLException {
        if (username.isBlank() || password.isBlank()) {
            throw new IllegalArgumentException("Username dan password wajib diisi");
        }
        Petugas petugas = petugasDao.cariLogin(username.trim(), password);
        if (petugas == null) {
            throw new IllegalArgumentException("Username atau password salah");
        }
        return petugas;
    }
}
