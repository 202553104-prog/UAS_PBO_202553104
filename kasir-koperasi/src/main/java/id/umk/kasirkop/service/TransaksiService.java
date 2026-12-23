package id.umk.kasirkop.service;

import id.umk.kasirkop.dao.PenjualanDao;
import id.umk.kasirkop.model.Penjualan;

import java.sql.SQLException;

/** Aturan transaksi, berada di antara form dan DAO. */
public class TransaksiService {
    private final PenjualanDao dao = new PenjualanDao();

    public String simpan(Penjualan p) throws SQLException {
        if (p.getPelanggan() == null) {
            throw new IllegalArgumentException("Pelanggan wajib dipilih");
        }
        if (p.getDaftarDetail().isEmpty()) {
            throw new IllegalArgumentException("Belum ada barang");
        }
        // Polimorfisme: batasnya mengikuti jenis pelanggan
        int batas = p.getPelanggan().getBatasItem();
        if (p.getDaftarDetail().size() > batas) {
            throw new IllegalArgumentException("Maksimal " + batas + " baris produk");
        }
        p.setNo(dao.nomorBaru());
        p.setStatus("SELESAI");
        dao.simpan(p);
        return p.getNo();
    }
}
