package id.umk.kasirkop.model;

/** Barang yang dijual per kilogram. Berat dibulatkan ke atas per 0,1 kg. */
public class ProdukTimbang extends Produk {

    public ProdukTimbang() {
        super();
    }

    public ProdukTimbang(String kode, String nama, double stok, double hargaPerKg) {
        super(kode, nama, stok, hargaPerKg);
    }

    @Override
    public double hitungSubtotal(double jumlah) {
        validasiJumlah(jumlah);
        double beratDitagih = Math.ceil(jumlah * 10 - 1e-9) / 10;
        return getHarga() * beratDitagih;
    }

    @Override
    public String getSatuan() {
        return "kg";
    }
}
