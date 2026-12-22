package id.umk.kasirkop.dao;

import java.sql.SQLException;
import java.util.List;

/** Kontrak umum semua DAO. T diganti dengan class model. */
public interface Dao<T> {
    void simpan(T data) throws SQLException;

    void ubah(T data) throws SQLException;

    void hapus(T data) throws SQLException;

    List<T> cariSemua() throws SQLException;
}
