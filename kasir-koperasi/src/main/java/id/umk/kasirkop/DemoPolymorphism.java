package id.umk.kasirkop;

import id.umk.kasirkop.model.AnggotaKoperasi;
import id.umk.kasirkop.model.DetailPenjualan;
import id.umk.kasirkop.model.Pelanggan;
import id.umk.kasirkop.model.Penjualan;
import id.umk.kasirkop.model.Petugas;
import id.umk.kasirkop.model.Produk;
import id.umk.kasirkop.model.ProdukSatuan;
import id.umk.kasirkop.model.ProdukTimbang;
import id.umk.kasirkop.model.Umum;

import java.time.LocalDate;

/** Contoh polymorphism di konsol (target Hari 1). */
public class DemoPolymorphism {

    public static void main(String[] args) {
        Petugas kasir = new Petugas(1, "kasir", "kasir123", "Sari");

        // Upcasting: objek subclass disimpan di variabel bertipe superclass
        Pelanggan anggota = new AnggotaKoperasi(1, "Dina", "081234567890", "KOP001", "Sistem Informasi");
        Pelanggan umum = new Umum(2, "Rudi", "082345678901", "Kudus");

        Produk pulpen = new ProdukSatuan("P001", "Pulpen", 100, 3000);
        Produk gula = new ProdukTimbang("T001", "Gula Pasir", 50, 16000);

        cetakStruk(buatContoh("PJ001", anggota, kasir, pulpen, gula));
        cetakStruk(buatContoh("PJ002", umum, kasir, pulpen, gula));

        System.out.println("=== Contoh validasi ===");
        try {
            pulpen.setStok(-5);
        } catch (IllegalArgumentException e) {
            System.out.println("Ditolak: " + e.getMessage());
        }
        try {
            pulpen.hitungSubtotal(1.5);
        } catch (IllegalArgumentException e) {
            System.out.println("Ditolak: " + e.getMessage());
        }
    }

    private static Penjualan buatContoh(String no, Pelanggan pelanggan, Petugas kasir,
                                        Produk pulpen, Produk gula) {
        Penjualan penjualan = new Penjualan(no, LocalDate.now(), pelanggan, kasir);
        penjualan.tambahDetail(pulpen);
        penjualan.tambahDetail(gula, 1.5);
        return penjualan;
    }

    private static void cetakStruk(Penjualan penjualan) {
        Pelanggan pelanggan = penjualan.getPelanggan();
        System.out.println("=== " + penjualan.getNo() + " | " + penjualan.getTanggal() + " ===");
        System.out.println("Pelanggan : " + pelanggan.getNama()
                + " (diskon " + pelanggan.getPersenDiskon() + "%, batas "
                + pelanggan.getBatasItem() + " item)");

        // Dynamic binding: method yang dijalankan mengikuti objek aslinya
        for (DetailPenjualan detail : penjualan.getDaftarDetail()) {
            Produk produk = detail.getProduk();
            System.out.printf("- %-10s %.1f %-3s = Rp%.0f%n",
                    produk.getNama(), detail.getJumlah(), produk.getSatuan(), detail.getSubtotal());
        }
        System.out.printf("Total belanja : Rp%.0f%n", penjualan.getTotalBelanja());
        System.out.printf("Potongan      : Rp%.0f%n", penjualan.getPotongan());
        System.out.printf("Total bayar   : Rp%.0f%n%n", penjualan.getTotalBayar());
    }
}
