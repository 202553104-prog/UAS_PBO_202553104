package id.umk.kasirkop.model;

/** Anggota koperasi: dapat diskon dan batas belanja lebih besar. */
public class AnggotaKoperasi extends Pelanggan {
    private String nomorAnggota;
    private String prodi;

    public AnggotaKoperasi() {
        super();
    }

    public AnggotaKoperasi(int id, String nama, String noHp, String nomorAnggota, String prodi) {
        super(id, nama, noHp);
        setNomorAnggota(nomorAnggota);
        setProdi(prodi);
    }

    @Override
    public String getJenis() {
        return "ANGGOTA";
    }

    @Override
    public double getPersenDiskon() {
        return 5;
    }

    @Override
    public int getBatasItem() {
        return 20;
    }

    @Override
    public String getNomorAnggota() {
        return nomorAnggota;
    }

    public void setNomorAnggota(String nomorAnggota) {
        if (nomorAnggota == null || nomorAnggota.isBlank()) {
            throw new IllegalArgumentException("Nomor anggota tidak boleh kosong");
        }
        this.nomorAnggota = nomorAnggota.trim();
    }

    @Override
    public String getProdi() {
        return prodi;
    }

    public void setProdi(String prodi) {
        if (prodi == null || prodi.isBlank()) {
            throw new IllegalArgumentException("Prodi tidak boleh kosong");
        }
        this.prodi = prodi.trim();
    }
}
