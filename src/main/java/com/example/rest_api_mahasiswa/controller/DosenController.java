package com.example.rest_api_mahasiswa.controller;

import com.example.rest_api_mahasiswa.model.ApiResponse;
import com.example.rest_api_mahasiswa.model.Dosen;
import com.example.rest_api_mahasiswa.service.DosenService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dosen")
public class DosenController {

    private final DosenService service;

    public DosenController(DosenService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Dosen>>> getAll() {
        List<Dosen> list = service.getAll();
        ApiResponse<List<Dosen>> response = new ApiResponse<>(200, "Data berhasil ditemukan", list);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Dosen>> getById(@PathVariable Long id) {
        Dosen dosen = service.getById(id);
        if (dosen == null) {
            ApiResponse<Dosen> response = new ApiResponse<>(404, "Data tidak ditemukan", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        ApiResponse<Dosen> response = new ApiResponse<>(200, "Data berhasil ditemukan", dosen);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Dosen>> create(@RequestBody Dosen dosen) {
        Dosen created = service.create(dosen);
        ApiResponse<Dosen> response = new ApiResponse<>(201, "Data berhasil ditambahkan", created);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Dosen>> update(@PathVariable Long id, @RequestBody Dosen dosen) {
        Dosen updated = service.update(id, dosen);
        if (updated == null) {
            ApiResponse<Dosen> response = new ApiResponse<>(404, "Data tidak ditemukan", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        ApiResponse<Dosen> response = new ApiResponse<>(200, "Data berhasil diubah", updated);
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
