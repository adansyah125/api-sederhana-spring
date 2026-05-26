# Dokumentasi REST API Mahasiswa

## Ringkasan Proyek

Aplikasi REST API sederhana berbasis **Spring Boot 4.0.6** dengan Java 17. Tiga entitas dikelola:

| Entitas | Endpoint | Deskripsi |
|---------|----------|-----------|
| Buku | `/api/buku` | Data buku (judul, pengarang, penerbit, tahun terbit) |
| Dosen | `/api/dosen` | Data dosen (nidn, nama, email, no telepon) |
| Mata Kuliah | `/api/mata-kuliah` | Data mata kuliah (kode, nama, sks, dosen pengampu) |

## Struktur Paket

```
src/main/java/com/example/rest_api_mahasiswa/
├── RestApiMahasiswaApplication.java   # Entry point Spring Boot
├── model/                             # Model/entity classes
│   ├── Buku.java
│   ├── Dosen.java
│   └── MataKuliah.java
├── service/                           # Business logic layer
│   ├── BukuService.java
│   ├── DosenService.java
│   └── MataKuliahService.java
└── controller/                        # REST controller layer
    ├── BukuController.java
    ├── DosenController.java
    └── MataKuliahController.java
```

---

## 1. Entry Point — `RestApiMahasiswaApplication.java`

```java
@SpringBootApplication
public class RestApiMahasiswaApplication {
    public static void main(String[] args) {
        SpringApplication.run(RestApiMahasiswaApplication.class, args);
    }
}
```

- `@SpringBootApplication` adalah anotasi utama Spring Boot yang menggabungkan tiga anotasi:
  - `@Configuration` — menandai class ini sebagai sumber definisi bean
  - `@EnableAutoConfiguration` — mengaktifkan konfigurasi otomatis Spring Boot
  - `@ComponentScan` — memindai komponen (Service, Controller, dll) dalam paket ini
- `SpringApplication.run()` menjalankan aplikasi dan memulai embedded server (Tomcat)

---

## 2. Model Layer — Package `model`

Setiap model adalah **POJO (Plain Old Java Object)** dengan konstruktor, getter, dan setter.

### ApiResponse.java — Response Wrapper

```java
public class ApiResponse<T> {
    private int status;
    private String message;
    private T data;
}
```

`ApiResponse<T>` adalah kelas generic yang membungkus semua response JSON. Setiap response akan memiliki format:

| Field | Tipe | Deskripsi |
|-------|------|-----------|
| `status` | `int` | HTTP status code |
| `message` | `String` | Pesan notifikasi (misal: "Data berhasil ditambahkan") |
| `data` | `T` | Data yang diminta (bisa null untuk error) |

### Buku.java

| Field | Tipe | Deskripsi |
|-------|------|-----------|
| `id` | `Long` | Primary key (auto-generated) |
| `judul` | `String` | Judul buku |
| `pengarang` | `String` | Nama pengarang |
| `penerbit` | `String` | Nama penerbit |
| `tahunTerbit` | `int` | Tahun terbit |

### Dosen.java

| Field | Tipe | Deskripsi |
|-------|------|-----------|
| `id` | `Long` | Primary key (auto-generated) |
| `nidn` | `String` | Nomor Induk Dosen Nasional |
| `nama` | `String` | Nama lengkap dosen |
| `email` | `String` | Alamat email |
| `noTelp` | `String` | Nomor telepon |

### MataKuliah.java

| Field | Tipe | Deskripsi |
|-------|------|-----------|
| `id` | `Long` | Primary key (auto-generated) |
| `kode` | `String` | Kode mata kuliah (misal: MK101) |
| `nama` | `String` | Nama mata kuliah |
| `sks` | `int` | Jumlah SKS |
| `dosenPengampu` | `String` | Nama dosen pengampu |

Mengapa model perlu konstruktor kosong? Spring (Jackson) membutuhkan konstruktor default (`no-arg constructor`) saat melakukan deserialisasi JSON ke objek Java pada request body.

---

## 3. Service Layer — Package `service`

Service layer berisi **logika bisnis** dan **penyimpanan data in-memory**. Setiap service menggunakan:

| Komponen | Tujuan |
|----------|--------|
| `ConcurrentHashMap<Long, T>` | Menyimpan data dengan key ID — thread-safe |
| `AtomicLong` | Generator ID auto-increment — thread-safe |

### Contoh: BukuService.java

```java
@Service
public class BukuService {
    private final Map<Long, Buku> bukuMap = new ConcurrentHashMap<>();
    private final AtomicLong counter = new AtomicLong();
```

- `@Service` menandai class ini sebagai bean service Spring
- `ConcurrentHashMap` dipilih karena aman digunakan dalam lingkungan multi-thread (banyak request bersamaan)
- `AtomicLong` memberikan increment yang atomic untuk ID unik

**Method-method:**

| Method | Deskripsi |
|--------|-----------|
| `getAll()` | Mengembalikan semua data sebagai `List<T>` |
| `getById(id)` | Mencari data berdasarkan ID, mengembalikan `null` jika tidak ditemukan |
| `create(T)` | Men-generate ID baru, menyimpan, dan mengembalikan data |
| `update(id, T)` | Mencari data lama, memperbarui field, mengembalikan `null` jika ID tidak ditemukan |
| `delete(id)` | Menghapus data, mengembalikan `true` jika berhasil |

Pola yang digunakan adalah **tidak menggunakan database** — data disimpan di memory (RAM). Saat aplikasi di-restart, data akan hilang. Cocok untuk pembelajaran atau prototyping.

---

## 4. Controller Layer — Package `controller`

Controller mengekspos endpoint REST. Semua controller menggunakan pola yang sama.

### Anotasi Penting

| Anotasi | Fungsi |
|---------|--------|
| `@RestController` | Gabungan `@Controller` + `@ResponseBody` — mengembalikan data langsung sebagai JSON |
| `@RequestMapping("/api/buku")` | Prefix URL untuk semua endpoint di controller ini |
| `@GetMapping` | HTTP GET |
| `@PostMapping` | HTTP POST |
| `@PutMapping("/{id}")` | HTTP PUT dengan path variable |
| `@DeleteMapping("/{id}")` | HTTP DELETE dengan path variable |
| `@PathVariable` | Mengambil nilai dari URL path (contoh: `/api/buku/5` → `id=5`) |
| `@RequestBody` | Mengikat body JSON request ke objek Java |

### Endpoint Lengkap

#### Buku — `/api/buku`

| Method | Endpoint | Fungsi | Request Body | Response |
|--------|----------|--------|-------------|----------|
| GET | `/api/buku` | Ambil semua buku | - | `200 OK` + `ApiResponse` (array buku) |
| GET | `/api/buku/{id}` | Ambil buku by ID | - | `200 OK` atau `404 Not Found` |
| POST | `/api/buku` | Tambah buku baru | JSON buku | `201 Created` + `ApiResponse` |
| PUT | `/api/buku/{id}` | Update buku | JSON buku | `200 OK` atau `404 Not Found` |
| DELETE | `/api/buku/{id}` | Hapus buku | - | `200 OK` atau `404 Not Found` |

#### Contoh Request Body POST/PUT untuk Buku

```json
{
  "judul": "Belajar Spring Boot",
  "pengarang": "John Doe",
  "penerbit": "Penerbit Ilmu",
  "tahunTerbit": 2024
}
```

#### Response untuk GET /api/buku

```json
{
  "status": 200,
  "message": "Data berhasil ditemukan",
  "data": [
    {
      "id": 1,
      "judul": "Belajar Spring Boot",
      "pengarang": "John Doe",
      "penerbit": "Penerbit Ilmu",
      "tahunTerbit": 2024
    }
  ]
}
```

#### Response untuk POST /api/buku

```json
{
  "status": 201,
  "message": "Data berhasil ditambahkan",
  "data": {
    "id": 1,
    "judul": "Belajar Spring Boot",
    "pengarang": "John Doe",
    "penerbit": "Penerbit Ilmu",
    "tahunTerbit": 2024
  }
}
```

#### Response jika data tidak ditemukan

```json
{
  "status": 404,
  "message": "Data tidak ditemukan",
  "data": null
}
```

### Penjelasan Controller (BukuController.java)

```java
@RestController
@RequestMapping("/api/buku")
public class BukuController {

    private final BukuService service;

    public BukuController(BukuService service) {
        this.service = service;
    }
```

- **Constructor Injection**: Spring secara otomatis menyuntikkan (`@Autowired`) bean `BukuService` melalui constructor
- Lebih direkomendasikan daripada `@Autowired` langsung di field karena memudahkan testing dan immutable

```java
    @GetMapping
    public List<Buku> getAll() {
        return service.getAll();
    }
```

- `@GetMapping` tanpa path — menangani GET ke `/api/buku`
- Langsung mengembalikan `List<Buku>` — Spring Boot otomatis mengonversi ke JSON

```java
    @GetMapping("/{id}")
    public ResponseEntity<Buku> getById(@PathVariable Long id) {
        Buku buku = service.getById(id);
        if (buku == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(buku);
    }
```

- `@PathVariable Long id` mengambil nilai `{id}` dari URL
- `ResponseEntity` memberi kontrol penuh atas HTTP response (status code, body, headers)
- `ResponseEntity.notFound().build()` mengembalikan `404 Not Found`
- `ResponseEntity.ok(buku)` mengembalikan `200 OK` dengan body JSON

```java
    @PostMapping
    public ResponseEntity<ApiResponse<Buku>> create(@RequestBody Buku buku) {
        Buku created = service.create(buku);
        ApiResponse<Buku> response = new ApiResponse<>(201, "Data berhasil ditambahkan", created);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
```

- `@RequestBody` memetakan JSON request ke objek `Buku`
- `HttpStatus.CREATED` mengembalikan status `201 Created` — standar untuk resource baru
- Setiap response dibungkus `ApiResponse<T>` yang berisi `status`, `message`, dan `data`

```java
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
```

- `ApiResponse<Void>` — data bernilai `null` karena DELETE tidak mengembalikan data
- `new ApiResponse<>(200, "Data berhasil dihapus", null)` mengembalikan `200 OK` dengan pesan sukses
- `new ApiResponse<>(404, "Data tidak ditemukan", null)` mengembalikan `404 Not Found` dengan pesan error

---

## 5. Referensi Postman

Semua endpoint menggunakan `http://localhost:8080`. Untuk POST dan PUT, set **Headers** → `Content-Type: application/json` dan **Body** → **raw** → **JSON**.

### Buku — `/api/buku`

| Method | URL | Body (raw JSON) |
|--------|-----|-----------------|
| **GET** | `/api/buku` | - |
| **GET** | `/api/buku/{id}` | - |
| **POST** | `/api/buku` | `{"judul":"Belajar Spring Boot","pengarang":"John Doe","penerbit":"Penerbit Ilmu","tahunTerbit":2024}` |
| **PUT** | `/api/buku/{id}` | `{"judul":"Java Lanjutan","pengarang":"John Doe","penerbit":"Gramedia","tahunTerbit":2025}` |
| **DELETE** | `/api/buku/{id}` | - |

### Dosen — `/api/dosen`

| Method | URL | Body (raw JSON) |
|--------|-----|-----------------|
| **GET** | `/api/dosen` | - |
| **GET** | `/api/dosen/{id}` | - |
| **POST** | `/api/dosen` | `{"nidn":"1234567890","nama":"Dr. Budi Santoso","email":"budi@email.com","noTelp":"08123456789"}` |
| **PUT** | `/api/dosen/{id}` | `{"nidn":"1234567890","nama":"Dr. Budi Santoso, M.Kom.","email":"budi@univ.ac.id","noTelp":"08123456789"}` |
| **DELETE** | `/api/dosen/{id}` | - |

### Mata Kuliah — `/api/mata-kuliah`

| Method | URL | Body (raw JSON) |
|--------|-----|-----------------|
| **GET** | `/api/mata-kuliah` | - |
| **GET** | `/api/mata-kuliah/{id}` | - |
| **POST** | `/api/mata-kuliah` | `{"kode":"MK101","nama":"Pemrograman Java","sks":3,"dosenPengampu":"Dr. Budi Santoso"}` |
| **PUT** | `/api/mata-kuliah/{id}` | `{"kode":"MK101","nama":"Pemrograman Java Lanjutan","sks":4,"dosenPengampu":"Dr. Budi Santoso"}` |
| **DELETE** | `/api/mata-kuliah/{id}` | - |

---

## 6. Alur Request

```
Klien (Browser/Postman)
        │
        ▼
  HTTP Request (GET/POST/PUT/DELETE)
        │
        ▼
  DispatcherServlet (Spring)
        │
        ▼
  Controller (@RestController)
        │  Menerima request, memanggil service
        ▼
  Service (@Service)
        │  Logika bisnis, manipulasi data
        ▼
  Model (POJO)
        │  Struktur data
        ▼
  Response JSON (via Jackson)
        │
        ▼
  Klien menerima response
```

---

## 6. Cara Menjalankan

### Dengan Maven Wrapper (disertakan dalam proyek)

```bash
./mvnw spring-boot:run
```

### Dengan Maven (jika terinstall global)

```bash
mvn spring-boot:run
```

### Akses API

Gunakan **Postman**, **curl**, atau browser:

```bash
# GET semua buku
curl http://localhost:8080/api/buku

# POST buku baru
curl -X POST http://localhost:8080/api/buku \
  -H "Content-Type: application/json" \
  -d '{"judul":"Java Dasar","pengarang":"Budi","penerbit":"Gramedia","tahunTerbit":2023}'

# GET buku by ID
curl http://localhost:8080/api/buku/1

# PUT (update) buku
curl -X PUT http://localhost:8080/api/buku/1 \
  -H "Content-Type: application/json" \
  -d '{"judul":"Java Lanjutan","pengarang":"Budi","penerbit":"Gramedia","tahunTerbit":2024}'

# DELETE buku
curl -X DELETE http://localhost:8080/api/buku/1
```

Ulangi pola yang sama untuk `/api/dosen` dan `/api/mata-kuliah`.

---

## 7. Ringkasan Pola Arsitektur

| Layer | Peran | Contoh |
|-------|-------|--------|
| **Model** | Representasi data/entity | `Buku.java`, `Dosen.java`, `MataKuliah.java` |
| **Service** | Logika bisnis, penyimpanan data | `BukuService.java`, `DosenService.java`, `MataKuliahService.java` |
| **Controller** | Menangani HTTP request/response | `BukuController.java`, `DosenController.java`, `MataKuliahController.java` |

Pola ini dikenal sebagai **Layered Architecture** dan merupakan standar dalam pengembangan REST API dengan Spring Boot. Setiap layer memiliki tanggung jawab yang terpisah (separation of concerns), membuat kode lebih mudah diuji, dipelihara, dan dikembangkan.
