# tower-defense-java 
Dibuat dengan Java Swing

[ CARA MENJALANKAN ]

CARA OTOMATIS

- Windows:
    Double-click  run.bat
    atau buka CMD, masuk ke folder ini, ketik: run.bat

- Mac / Linux:
    Buka Terminal, masuk ke folder ini:
      cd /path/ke/folder/TowerDefense_v3
      chmod +x run.sh
      ./run.sh

CARA MANUAL (via Terminal/Command Prompt)

  1. Buka Terminal / Command Prompt
  2. Masuk ke folder TowerDefense_v3/src:
       cd path/ke/TowerDefense_v3/src

  3. Kompilasi semua file Java:
       javac *.java

  4. Jalankan game:
       java Main

Syarat:
    Java JDK 8 atau lebih baru harus terinstal.
    Cek dengan: java -version
    Download JDK: https://adoptium.net/


[ CARA MAIN ]

  1. Klik kartu tower di panel KANAN untuk memilih tower
  2. Klik di PETA (area kiri) untuk menempatkan tower
  3. Klik "> NEXT WAVE <" untuk memulai gelombang musuh
  4. Pertahankan nyawa (LIVES) jangan sampai habis!
  5. ESC = batalkan pilihan tower

  Tower tidak boleh ditempatkan di atas jalur musuh.


[ TIPE TOWER ]

  ARCHER  (50 gold)
    Jangkauan sedang, tembak cepat, damage rendah.
    Warna biru muda. Cocok untuk musuh banyak & cepat.

  CANNON  (100 gold)
    Jangkauan pendek, tembak lambat, damage tinggi.
    Warna merah tua. Efektif untuk musuh ber-HP besar.

  SNIPER  (80 gold)
    Jangkauan sangat jauh, peluru cepat, damage sedang.
    Warna ungu gelap. Bagus ditempatkan jauh dari jalur.


[ SISTEM STAGE ]

  STAGE 1 — "Meadow" — 2 Wave
    Jalur: S-shape sederhana
    Musuh: Tier 1 (hijau), HP rendah
    Gold awal: 160 | Lives: 25

  STAGE 2 — "Valley" — 5 Wave
    Jalur: Zigzag W-shape, lebih banyak tikungan
    Musuh: Tier 1 & 2 (teal), lalu Boss pink di wave 5
    Gold awal: 140 | Lives: 20

  STAGE 3 — "Labyrinth" — 8 Wave
    Jalur: Spiral panjang dan rapat
    Musuh: Tier 1 → Tier 2 → Boss banyak di akhir
    Gold awal: 120 | Lives: 15

  PENTING: Setiap stage = RESET TOTAL
    Tower, posisi musuh, gold, lives semuanya direset.
    Skor tetap akumulasi dari stage sebelumnya.


[ TIPE MUSUH ]

  Normal (hijau #30ab62)  — Tier 1
    HP rendah, kecepatan standar

  Elite  (teal #1e7f82)   — Tier 2
    HP lebih tinggi, sedikit lebih cepat

  BOSS   (pink #ff76d7)   — Tier 3
    HP sangat tinggi, memakai mahkota, lebih besar


[ STRUKTUR FILE SOURCE CODE ]

  src/
  ├── Main.java         — Titik masuk program (entry point)
  ├── Palette.java      — Semua konstanta warna game
  ├── StageConfig.java  — Konfigurasi jalur & wave tiap stage
  ├── GamePanel.java    — Panel utama: game loop, render, input
  ├── WaveManager.java  — Manajemen spawn musuh per wave
  ├── Enemy.java        — Objek musuh (HP, gerak, gambar)
  ├── Tower.java        — Objek tower (tembak, range, gambar)
  ├── Bullet.java       — Peluru yang dihasilkan tower
  └── FloatText.java    — Teks mengambang (+gold, -1 lives)

  Setiap file berisi komentar panjang di atas yang menjelaskan
  fungsi dan cara kerja kode tersebut. Baca dari atas ke bawah!


[ COLOR PALETTE ]

  #0a0c1f  — background utama (navy gelap)
  #263264  — panel info kanan
  #a0abb6  — teks sekunder / border
  #b2efeb  — highlight/mint
  #3fb0f1  — tower archer (biru langit)
  #3548a3  — royal blue / panel header
  #420241  — tower sniper (ungu gelap)
  #6a3e49  — tower cannon (coklat merah)
  #c22d44  — bahaya / game over
  #e08355  — peluru cannon / orange
  #ffc763  — gold / koin / aksen utama
  #a7d171  — tombol wave / lime
  #30ab62  — musuh tier 1
  #1e7f82  — musuh tier 2
  #ff76d7  — musuh boss (pink)
  #f4f4f4  — teks putih

