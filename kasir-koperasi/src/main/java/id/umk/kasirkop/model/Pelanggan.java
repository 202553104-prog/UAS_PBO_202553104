package id.umk.kasirkop.model;

/** Superclass semua pembeli. abstract = tidak bisa dibuat langsung dengan new. */
public abstract class Pelanggan {
    private int id;
    private String nama;
    private String noHp;

    protected Pelanggan() {
    }

    protected Pelanggan(int id, String nama, String noHp) {
        setId(id);
        setNama(nama);
        setNoHp(noHp);
    }

    /** Diskon dalam persen. Diisi oleh subclass. */
    public abstract double getPersenDiskon();

    /** Jumlah baris produk maksimal dalam satu transaksi. Diisi oleh subclass. */
    public abstract int getBatasItem();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID pelanggan harus lebih dari 0");
        }
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        if (noHp == null || !noHp.matches("\\d{10,15}")) {
            throw new IllegalArgumentException("No HP harus 10-15 digit angka");
        }
        this.noHp = noHp;
    }
}
