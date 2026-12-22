package id.umk.kasirkop.service;

import id.umk.kasirkop.dao.PelangganDao;
import id.umk.kasirkop.model.Pelanggan;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

/** Aturan aplikasi untuk pelanggan, berada di antara form dan DAO. */
public class PelangganService {
    private final PelangganDao dao = new PelangganDao();

    public void simpan(Pelanggan p) throws SQLException {
        try {
            dao.simpan(p);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Nomor anggota sudah dipakai");
        }
    }

    public void ubah(Pelanggan p) throws SQLException {
        try {
            dao.ubah(p);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Nomor anggota sudah dipakai");
        }
    }

    public void hapus(Pelanggan p) throws SQLException {
        try {
            dao.hapus(p);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException(
                    "Pelanggan sudah punya transaksi, tidak bisa dihapus");
        }
    }

    public List<Pelanggan> cari(String kata, String jenis) throws SQLException {
        return dao.cari(kata.trim(), jenis);
    }
}
