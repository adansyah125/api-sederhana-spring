package com.example.rest_api_mahasiswa.model;

public class MataKuliah {
    private Long id;
    private String kode;
    private String nama;
    private int sks;
    private String dosenPengampu;

    public MataKuliah() {}

    public MataKuliah(Long id, String kode, String nama, int sks, String dosenPengampu) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.sks = sks;
        this.dosenPengampu = dosenPengampu;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getKode() { return kode; }
    public void setKode(String kode) { this.kode = kode; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public int getSks() { return sks; }
    public void setSks(int sks) { this.sks = sks; }

    public String getDosenPengampu() { return dosenPengampu; }
    public void setDosenPengampu(String dosenPengampu) { this.dosenPengampu = dosenPengampu; }
}
