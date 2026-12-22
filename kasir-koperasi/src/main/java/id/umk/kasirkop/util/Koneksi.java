package id.umk.kasirkop.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Satu-satunya tempat membuat koneksi MySQL. */
public final class Koneksi {

    private Koneksi() {
    }

    public static Connection buka() throws SQLException {
        Properties config = bacaKonfigurasi();
        return DriverManager.getConnection(
                config.getProperty("db.url"),
                config.getProperty("db.user"),
                config.getProperty("db.password"));
    }

    private static Properties bacaKonfigurasi() throws SQLException {
        // VS Code bisa dibuka di folder proyek atau satu folder di atasnya
        Path file = Path.of("db.properties");
        if (!Files.exists(file)) {
            file = Path.of("kasir-koperasi", "db.properties");
        }
        try (InputStream in = Files.newInputStream(file)) {
            Properties config = new Properties();
            config.load(in);
            return config;
        } catch (IOException e) {
            throw new SQLException("File db.properties tidak ditemukan atau tidak bisa dibaca", e);
        }
    }
}
