package repository;

import model.Toko;
import java.util.List;
import java.util.Optional;

public interface TokoRepository {
    void simpan(Toko t);
    List<Toko> semua();
    Optional<Toko> cariByNama(String nama);
}