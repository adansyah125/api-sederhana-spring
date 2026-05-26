package com.example.rest_api_mahasiswa.service;

import com.example.rest_api_mahasiswa.model.MataKuliah;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class MataKuliahService {

    private final Map<Long, MataKuliah> mkMap = new ConcurrentHashMap<>();
    private final AtomicLong counter = new AtomicLong();

    public List<MataKuliah> getAll() {
        return new ArrayList<>(mkMap.values());
    }

    public MataKuliah getById(Long id) {
        return mkMap.get(id);
    }

    public MataKuliah create(MataKuliah mk) {
        Long id = counter.incrementAndGet();
        mk.setId(id);
        mkMap.put(id, mk);
        return mk;
    }

    public MataKuliah update(Long id, MataKuliah updated) {
        MataKuliah existing = mkMap.get(id);
        if (existing == null) return null;

        existing.setKode(updated.getKode());
        existing.setNama(updated.getNama());
        existing.setSks(updated.getSks());
        existing.setDosenPengampu(updated.getDosenPengampu());
        return existing;
    }

    public boolean delete(Long id) {
        return mkMap.remove(id) != null;
    }
}
