# Kasir Koperasi Mahasiswa

UAS Praktek PBO (SOB213). NIM 202553104, varian digit 4.

## Kebutuhan
- JDK 17 atau lebih baru
- Visual Studio Code + Extension Pack for Java
- MySQL 8 (dipakai mulai Hari 2)

## Cara menjalankan
1. Buka folder ini di VS Code.
2. Buka `src/main/java/id/umk/kasirkop/Main.java`.
3. Klik **Run** di atas method `main`.

Kalau Maven sudah terpasang: `mvn package`, lalu `java -cp target/classes id.umk.kasirkop.Main`.

## Konfigurasi MySQL
Belum dipakai pada Hari 1. Pada Hari 2 ditambahkan `db.properties` (url, user, password)
dan script SQL untuk database `kasir_koperasi`.
