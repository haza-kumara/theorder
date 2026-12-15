package repository;

import java.util.*;
import model.Pesanan;

public class PesananMemoryRepository implements PesananRepository {
    private final Map<String, Pesanan> data = new LinkedHashMap<>();

    @Override 
    public void simpan(Pesanan p) {
        data.put(p.getIdPesanan(), p); 
    }

    @Override public Optional<Pesanan> cariById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override 
    public List<Pesanan> semua() {
        return new ArrayList<>(data.values()); 
    }

    @Override 
    public List<Pesanan> cariByPelanggan(String idPelanggan) {
        return data.values().stream()
            .filter(p -> p.getPelanggan().getId().equals(idPelanggan)).toList();
    }

    @Override 
    public List<Pesanan> cariByToko(String namaToko) {
        return data.values().stream()
            .filter(p -> p.getToko().getNamaToko().equals(namaToko)).toList();
    }
}