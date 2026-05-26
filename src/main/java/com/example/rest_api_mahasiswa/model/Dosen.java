package com.example.rest_api_mahasiswa.model;

public class Dosen {
    private Long id;
    private String nidn;
    private String nama;
    private String email;
    private String noTelp;

    public Dosen() {}

    public Dosen(Long id, String nidn, String nama, String email, String noTelp) {
        this.id = id;
        this.nidn = nidn;
        this.nama = nama;
        this.email = email;
        this.noTelp = noTelp;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNidn() { return nidn; }
    public void setNidn(String nidn) { this.nidn = nidn; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNoTelp() { return noTelp; }
    public void setNoTelp(String noTelp) { this.noTelp = noTelp; }
}
