package com.example.rest_api_mahasiswa.controller;

import com.example.rest_api_mahasiswa.model.ApiResponse;
import com.example.rest_api_mahasiswa.model.MataKuliah;
import com.example.rest_api_mahasiswa.service.MataKuliahService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mata-kuliah")
public class MataKuliahController {

    private final MataKuliahService service;

    public MataKuliahController(MataKuliahService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MataKuliah>>> getAll() {
        List<MataKuliah> list = service.getAll();
        ApiResponse<List<MataKuliah>> response = new ApiResponse<>(200, "Data berhasil ditemukan", list);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MataKuliah>> getById(@PathVariable Long id) {
        MataKuliah mk = service.getById(id);
        if (mk == null) {
            ApiResponse<MataKuliah> response = new ApiResponse<>(404, "Data tidak ditemukan", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        ApiResponse<MataKuliah> response = new ApiResponse<>(200, "Data berhasil ditemukan", mk);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MataKuliah>> create(@RequestBody MataKuliah mk) {
        MataKuliah created = service.create(mk);
        ApiResponse<MataKuliah> response = new ApiResponse<>(201, "Data berhasil ditambahkan", created);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MataKuliah>> update(@PathVariable Long id, @RequestBody MataKuliah mk) {
        MataKuliah updated = service.update(id, mk);
        if (updated == null) {
            ApiResponse<MataKuliah> response = new ApiResponse<>(404, "Data tidak ditemukan", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        ApiResponse<MataKuliah> response = new ApiResponse<>(200, "Data berhasil diubah", updated);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        boolean deleted = service.delete(id);
        if (!deleted) {
            ApiResponse<Void> response = new ApiResponse<>(404, "Data tidak ditemukan", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        ApiResponse<Void> response = new ApiResponse<>(200, "Data berhasil dihapus", null);
        return ResponseEntity.ok(response);
    }
}
