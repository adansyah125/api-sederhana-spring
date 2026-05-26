package com.example.rest_api_mahasiswa.controller;

import com.example.rest_api_mahasiswa.model.ApiResponse;
import com.example.rest_api_mahasiswa.model.Buku;
import com.example.rest_api_mahasiswa.service.BukuService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/buku")
public class BukuController {

    private final BukuService service;

    public BukuController(BukuService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Buku>>> getAll() {
        List<Buku> list = service.getAll();
        ApiResponse<List<Buku>> response = new ApiResponse<>(200, "Data berhasil ditemukan", list);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Buku>> getById(@PathVariable Long id) {
        Buku buku = service.getById(id);
        if (buku == null) {
            ApiResponse<Buku> response = new ApiResponse<>(404, "Data tidak ditemukan", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        ApiResponse<Buku> response = new ApiResponse<>(200, "Data berhasil ditemukan", buku);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Buku>> create(@RequestBody Buku buku) {
        Buku created = service.create(buku);
        ApiResponse<Buku> response = new ApiResponse<>(201, "Data berhasil ditambahkan", created);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Buku>> update(@PathVariable Long id, @RequestBody Buku buku) {
        Buku updated = service.update(id, buku);
        if (updated == null) {
            ApiResponse<Buku> response = new ApiResponse<>(404, "Data tidak ditemukan", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        ApiResponse<Buku> response = new ApiResponse<>(200, "Data berhasil diubah", updated);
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
