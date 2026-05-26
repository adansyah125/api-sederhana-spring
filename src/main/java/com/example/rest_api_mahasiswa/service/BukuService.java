package com.example.rest_api_mahasiswa.service;

import com.example.rest_api_mahasiswa.model.Buku;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class BukuService {

    private final Map<Long, Buku> bukuMap = new ConcurrentHashMap<>();
    private final AtomicLong counter = new AtomicLong();

    public List<Buku> getAll() {
        return new ArrayList<>(bukuMap.values());
    }

    public Buku getById(Long id) {
        return bukuMap.get(id);
    }

    public Buku create(Buku buku) {
        Long id = counter.incrementAndGet();
        buku.setId(id);
        bukuMap.put(id, buku);
        return buku;
    }

    public Buku update(Long id, Buku updated) {
        Buku existing = bukuMap.get(id);
        if (existing == null) return null;

        existing.setJudul(updated.getJudul());
        existing.setPengarang(updated.getPengarang());
        existing.setPenerbit(updated.getPenerbit());
        existing.setTahunTerbit(updated.getTahunTerbit());
        return existing;
    }

    public boolean delete(Long id) {
        return bukuMap.remove(id) != null;
    }
}
