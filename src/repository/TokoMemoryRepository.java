package repository;

import java.util.*;
import model.Toko;

public class TokoMemoryRepository implements TokoRepository {
    private final Map<String, Toko> data = new LinkedHashMap<>(); // HashMap = collection framework

    @Override 
    public void simpan(Toko t) {
        data.put(t.getNamaToko(), t); 
    }
    @Override 
    public List<Toko> semua() {
        return new ArrayList<>(data.values());
    }
    @Override 
    public Optional<Toko> cariByNama(String nama) {
        return Optional.ofNullable(data.get(nama)); 
    }
}