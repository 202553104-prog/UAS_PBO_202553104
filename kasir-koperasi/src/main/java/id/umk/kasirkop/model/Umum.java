package id.umk.kasirkop.model;

/** Pembeli biasa: tanpa diskon. */
public class Umum extends Pelanggan {
    private String alamat;

    public Umum() {
        super();
    }

    public Umum(int id, String nama, String noHp, String alamat) {
        super(id, nama, noHp);
        setAlamat(alamat);
    }

    @Override
    public String getJenis() {
        return "UMUM";
    }

    @Override
    public double getPersenDiskon() {
        return 0;
    }

    @Override
    public int getBatasItem() {
        return 10;
    }

    @Override
    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        if (alamat == null || alamat.isBlank()) {
            throw new IllegalArgumentException("Alamat tidak boleh kosong");
        }
        this.alamat = alamat.trim();
    }
}
