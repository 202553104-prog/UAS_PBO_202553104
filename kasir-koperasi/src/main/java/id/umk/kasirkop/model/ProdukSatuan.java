package id.umk.kasirkop.model;

/** Barang yang dijual per buah. Jumlah beli harus bilangan bulat. */
public class ProdukSatuan extends Produk {

    public ProdukSatuan() {
        super();
    }

    public ProdukSatuan(String kode, String nama, double stok, double harga) {
        super(kode, nama, stok, harga);
    }

    @Override
    public void validasiJumlah(double jumlah) {
        super.validasiJumlah(jumlah);
        if (jumlah != Math.floor(jumlah)) {
            throw new IllegalArgumentException("Jumlah produk satuan harus bilangan bulat");
        }
    }

    @Override
    public double hitungSubtotal(double jumlah) {
        validasiJumlah(jumlah);
        return getHarga() * jumlah;
    }

    @Override
    public String getSatuan() {
        return "pcs";
    }
}
