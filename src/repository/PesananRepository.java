package repository;

import java.util.List;
import java.util.Optional;
import model.Pesanan;

public interface PesananRepository {
    void simpan(Pesanan p);
    Optional<Pesanan> cariById(String id);
    List<Pesanan> semua();
    List<Pesanan> cariByPelanggan(String idPelanggan);
    List<Pesanan> cariByToko(String namaToko);
}