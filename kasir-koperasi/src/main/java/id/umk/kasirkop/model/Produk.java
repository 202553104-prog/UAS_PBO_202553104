package id.umk.kasirkop.model;

/** Superclass semua barang yang dijual. */
public abstract class Produk {
    private String kode;
    private String nama;
    private double stok;
    private double harga;

    protected Produk() {
    }

    protected Produk(String kode, String nama, double stok, double harga) {
        setKode(kode);
        setNama(nama);
        setStok(stok);
        setHarga(harga);
    }

    /** Harga untuk sejumlah barang. Cara menghitungnya beda di tiap subclass. */
    public abstract double hitungSubtotal(double jumlah);

    /** Nama satuan barang, misalnya pcs atau kg. */
    public abstract String getSatuan();

    /** Aturan dasar jumlah beli. Subclass boleh menambah aturan. */
    public void validasiJumlah(double jumlah) {
        if (!Double.isFinite(jumlah) || jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah beli harus lebih dari 0");
        }
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        if (kode == null || kode.isBlank()) {
            throw new IllegalArgumentException("Kode produk tidak boleh kosong");
        }
        this.kode = kode.trim();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama produk tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public double getStok() {
        return stok;
    }

    public void setStok(double stok) {
        if (!Double.isFinite(stok) || stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
        this.stok = stok;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        if (!Double.isFinite(harga) || harga <= 0) {
            throw new IllegalArgumentException("Harga harus lebih dari 0");
        }
        this.harga = harga;
    }
}
