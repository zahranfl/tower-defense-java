import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================
 *  WaveManager.java — Pengatur Kemunculan Musuh (Wave)
 * ============================================================
 *  WaveManager bertanggung jawab untuk:
 *   1. Melacak wave mana yang sedang berjalan
 *   2. Spawn (memunculkan) musuh satu per satu dengan jeda
 *   3. Memberi tahu GamePanel kapan wave selesai
 *
 *  Cara kerja spawning:
 *   - Musuh tidak muncul sekaligus (tidak fair)
 *   - Setiap SPAWN_INTERVAL frame, satu musuh muncul
 *   - Jika semua musuh sudah muncul → waveActive = false
 *   - Pemain tunggu sampai musuh habis, lalu bisa klik
 *     "NEXT WAVE" untuk mulai wave berikutnya
 *
 *  Data wave (HP, jumlah, speed) diambil dari StageConfig,
 *  sehingga WaveManager sendiri tidak perlu tahu detail tiap
 *  wave — dia hanya spawner.
 * ============================================================
 */
public class WaveManager {
    private int currentWave;          // wave yang sedang berjalan (1-based)
    private int spawnTimer;           // timer countdown antar spawn
    private int enemiesLeftToSpawn;   // berapa musuh yang belum muncul
    private boolean waveActive;       // sedang ada wave atau tidak
    private int[][] path;             // jalur yang dipakai musuh
    private int currentStage;         // stage sekarang (1/2/3)
    private StageConfig.WaveData currentWaveData; // data wave yang sedang berjalan

    private static final int SPAWN_INTERVAL = 38; // jeda frame antar spawn musuh

    public WaveManager(int[][] path, int stage) {
        this.path = path;
        this.currentStage = stage;
        this.currentWave = 0;
        this.waveActive = false;
    }

    /**
     * Mulai wave berikutnya.
     * Dipanggil saat pemain klik tombol "NEXT WAVE".
     * Mengambil data wave dari StageConfig sesuai stage & nomor wave.
     */
    public void startNextWave() {
        currentWave++;
        StageConfig.WaveData[] waves = StageConfig.getWaves(currentStage);
        // Ambil data wave (index 0-based = currentWave-1)
        currentWaveData = waves[currentWave - 1];
        enemiesLeftToSpawn = currentWaveData.count;
        waveActive = true;
        spawnTimer = 0;
    }

    /**
     * Update setiap frame.
     * Jika waveActive dan timer habis, spawn satu musuh baru.
     *
     * @return List musuh baru yang harus ditambahkan ke game
     */
    public List<Enemy> update() {
        List<Enemy> newEnemies = new ArrayList<>();
        if (!waveActive || currentWaveData == null) return newEnemies;

        spawnTimer++;
        if (spawnTimer >= SPAWN_INTERVAL && enemiesLeftToSpawn > 0) {
            newEnemies.add(spawnEnemy());
            enemiesLeftToSpawn--;
            spawnTimer = 0;

            // Semua musuh sudah di-spawn → wave spawning selesai
            if (enemiesLeftToSpawn == 0) {
                waveActive = false;
            }
        }

        return newEnemies;
    }

    /**
     * Buat satu objek Enemy baru berdasarkan data wave sekarang.
     * HP, kecepatan, tier, dan reward semuanya dari WaveData.
     */
    private Enemy spawnEnemy() {
        int sx = path[0][0]; // titik spawn = titik pertama jalur
        int sy = path[0][1];

        return new Enemy(
            sx, sy,
            currentWaveData.hp,
            currentWaveData.speed,
            currentWaveData.tier,
            currentWaveData.reward
        );
    }

    // ── Getter 

    public boolean isWaveActive()       { return waveActive; }
    public int getCurrentWave()         { return currentWave; }
    public int getEnemiesLeftToSpawn()  { return enemiesLeftToSpawn; }

    /** Total wave dalam stage ini */
    public int getTotalWaves() {
        return StageConfig.WAVES_PER_STAGE[currentStage];
    }

    /** True jika semua wave di stage ini sudah selesai di-spawn */
    public boolean isAllWavesDone() {
        return currentWave >= getTotalWaves() && !waveActive;
    }
}
