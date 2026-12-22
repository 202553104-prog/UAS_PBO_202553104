package id.umk.kasirkop.service;

import id.umk.kasirkop.dao.ProdukDao;
import id.umk.kasirkop.model.Produk;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

/** Aturan aplikasi untuk produk, berada di antara form dan DAO. */
public class ProdukService {
    private final ProdukDao dao = new ProdukDao();

    public void simpan(Produk p) throws SQLException {
        periksa(p);
        try {
            dao.simpan(p);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Kode produk sudah dipakai");
        }
    }

    public void ubah(Produk p) throws SQLException {
        periksa(p);
        dao.ubah(p);
    }

    public void hapus(Produk p) throws SQLException {
        try {
            dao.hapus(p);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Produk sudah punya transaksi, tidak bisa dihapus");
        }
    }

    public List<Produk> cari(String kata, String jenis) throws SQLException {
        return dao.cari(kata.trim(), jenis);
    }

    private void periksa(Produk p) {
        if (p.getKode().length() > 10) {
            throw new IllegalArgumentException("Kode maksimal 10 karakter");
        }
        if ("pcs".equals(p.getSatuan()) && p.getStok() != Math.floor(p.getStok())) {
            throw new IllegalArgumentException("Stok produk satuan harus bilangan bulat");
        }
    }
}
