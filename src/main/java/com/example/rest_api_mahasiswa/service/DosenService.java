package com.example.rest_api_mahasiswa.service;

import com.example.rest_api_mahasiswa.model.Dosen;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class DosenService {

    private final Map<Long, Dosen> dosenMap = new ConcurrentHashMap<>();
    private final AtomicLong counter = new AtomicLong();

    public List<Dosen> getAll() {
        return new ArrayList<>(dosenMap.values());
    }

    public Dosen getById(Long id) {
        return dosenMap.get(id);
    }

    public Dosen create(Dosen dosen) {
        Long id = counter.incrementAndGet();
        dosen.setId(id);
        dosenMap.put(id, dosen);
        return dosen;
    }

    public Dosen update(Long id, Dosen updated) {
        Dosen existing = dosenMap.get(id);
        if (existing == null) return null;

        existing.setNidn(updated.getNidn());
        existing.setNama(updated.getNama());
        existing.setEmail(updated.getEmail());
        existing.setNoTelp(updated.getNoTelp());
        return existing;
    }

    public boolean delete(Long id) {
        return dosenMap.remove(id) != null;
    }
}
