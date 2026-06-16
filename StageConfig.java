/**
 * ============================================================
 *  StageConfig.java — Konfigurasi Stage & Wave
 * ============================================================
 *  File ini mendefinisikan:
 *   1. Jalur (PATH) untuk masing-masing Stage (1, 2, 3)
 *      Jalur = array titik [x,y] yang dilalui musuh dari
 *      START ke END.
 *
 *   2. Jumlah wave per stage:
 *      Stage 1 = 2 wave  (intro, mudah)
 *      Stage 2 = 5 wave  (menengah)
 *      Stage 3 = 8 wave  (sulit, banyak musuh)
 *
 *   3. Data tiap wave: jumlah musuh, HP musuh, tipe musuh.
 *      HP dan kekuatan musuh BERBEDA tiap wave, tidak hanya
 *      jumlahnya yang bertambah.
 *
 *  Cara PATH dibaca:
 *   Setiap elemen adalah {x, y} dalam pixel.
 *   Musuh bergerak dari titik ke titik secara berurutan.
 *   Titik pertama = spawn, titik terakhir = tujuan.
 * ============================================================
 */
public class StageConfig {

    // ── Jumlah wave per stage ────────────────────────────────
    public static final int[] WAVES_PER_STAGE = {0, 2, 5, 8};
    // index 0 tidak dipakai, stage 1=2wave, 2=5wave, 3=8wave

    // ── Gold awal per stage ──────────────────────────────────
    public static final int[] START_GOLD = {0, 160, 140, 120};
    // Makin susah stage-nya, gold awal sedikit dikurangi

    // ── Lives awal per stage ─────────────────────────────────
    public static final int[] START_LIVES = {0, 25, 20, 15};

    // ===========================================================
    //  JALUR STAGE 1 — Huruf "S" terbalik, lurus-mudah
    //  Musuh masuk dari kiri atas, belok-belok, keluar kanan
    // ===========================================================
    public static final int[][] PATH_STAGE1 = {
        {0,   110},  // masuk dari tepi kiri
        {180, 110},  // lurus ke kanan
        {180, 260},  // turun
        {350, 260},  // lurus ke kanan
        {350,  90},  // naik
        {520,  90},  // lurus ke kanan
        {520, 360},  // turun jauh
        {640, 360}   // keluar ke kanan (END)
    };

    // ===========================================================
    //  JALUR STAGE 2 — Zigzag lebih banyak (bentuk W)
    //  Jalur lebih panjang, lebih banyak tikungan
    // ===========================================================
    public static final int[][] PATH_STAGE2 = {
        {0,   80},   // masuk kiri atas
        {130, 80},   // kanan
        {130, 300},  // turun
        {270, 300},  // kanan
        {270, 140},  // naik
        {400, 140},  // kanan
        {400, 420},  // turun dalam
        {530, 420},  // kanan
        {530, 200},  // naik
        {640, 200}   // keluar kanan (END)
    };

    // ===========================================================
    //  JALUR STAGE 3 — Spiral ketat (bentuk spiral)
    //  Jalur paling panjang dan rumit, membuat penempatan
    //  tower lebih menantang
    // ===========================================================
    public static final int[][] PATH_STAGE3 = {
        {0,   300},  // masuk dari tengah kiri
        {100, 300},  // kanan
        {100, 80},   // naik
        {540, 80},   // panjang ke kanan
        {540, 520},  // turun ke bawah
        {200, 520},  // kiri
        {200, 400},  // naik sedikit
        {380, 400},  // kanan
        {380, 200},  // naik
        {460, 200},  // kanan
        {460, 560},  // ke bawah (keluar bawah)
        {640, 560}   // keluar kanan (END)
    };

    // ===========================================================
    //  DATA WAVE PER STAGE
    //  Format WaveData: (jumlahMusuh, hpMusuh, tierMusuh, reward)
    //  Tier: 1=normal, 2=kuat, 3=boss
    // ===========================================================

    /** Stage 1: 2 Wave — intro, mudah */
    public static final WaveData[] WAVES_STAGE1 = {
        // Wave 1: 6 musuh lemah, HP 60, tier 1 (hijau)
        new WaveData(6,  60,  1, 10, 1.1),
        // Wave 2: 9 musuh, HP lebih tebal, masih tier 1
        new WaveData(9,  90,  1, 12, 1.2),
    };

    /** Stage 2: 5 Wave — menengah */
    public static final WaveData[] WAVES_STAGE2 = {
        // Wave 1: 8 musuh tier 1, HP standar
        new WaveData(8,  100, 1, 12, 1.2),
        // Wave 2: 10 musuh tier 1, HP lebih tebal + lebih cepat
        new WaveData(10, 130, 1, 14, 1.4),
        // Wave 3: 8 musuh tier 2 (biru teal), HP jauh lebih tinggi
        new WaveData(8,  200, 2, 18, 1.3),
        // Wave 4: 12 musuh tier 2, HP lebih tinggi, cepat
        new WaveData(12, 240, 2, 20, 1.6),
        // Wave 5: 6 musuh BOSS tier 3 (pink), HP sangat tinggi
        new WaveData(6,  400, 3, 30, 1.2),
    };

    /** Stage 3: 8 Wave — keras */
    public static final WaveData[] WAVES_STAGE3 = {
        // Wave 1: banyak tier 1, langsung lumayan banyak
        new WaveData(12, 150, 1, 14, 1.3),
        // Wave 2: lebih banyak, HP naik signifikan
        new WaveData(14, 200, 1, 16, 1.5),
        // Wave 3: mulai tier 2, HP tinggi
        new WaveData(10, 280, 2, 20, 1.4),
        // Wave 4: tier 2 makin banyak + cepat
        new WaveData(15, 300, 2, 22, 1.7),
        // Wave 5: campur tier 1 banyak + tier 2
        new WaveData(18, 260, 2, 20, 1.6),
        // Wave 6: tier 3 boss pertama muncul
        new WaveData(8,  500, 3, 35, 1.3),
        // Wave 7: lebih banyak boss + cepat
        new WaveData(10, 600, 3, 40, 1.5),
        // Wave 8: FINAL — banyak, HP sangat tinggi, cepat
        new WaveData(14, 750, 3, 50, 1.7),
    };

    /** Ambil data semua wave sesuai stage yang sedang aktif */
    public static WaveData[] getWaves(int stage) {
        switch(stage) {
            case 1: return WAVES_STAGE1;
            case 2: return WAVES_STAGE2;
            case 3: return WAVES_STAGE3;
            default: return WAVES_STAGE1;
        }
    }

    /** Ambil jalur path sesuai stage */
    public static int[][] getPath(int stage) {
        switch(stage) {
            case 1: return PATH_STAGE1;
            case 2: return PATH_STAGE2;
            case 3: return PATH_STAGE3;
            default: return PATH_STAGE1;
        }
    }

    // ===========================================================
    //  WaveData — inner class untuk menyimpan info 1 wave
    // ===========================================================
    public static class WaveData {
        public final int    count;   // jumlah musuh dalam wave ini
        public final int    hp;      // HP tiap musuh
        public final int    tier;    // tier visual musuh (1/2/3)
        public final int    reward;  // gold didapat per musuh mati
        public final double speed;   // kecepatan gerak musuh (pixel/tick)

        public WaveData(int count, int hp, int tier, int reward, double speed) {
            this.count  = count;
            this.hp     = hp;
            this.tier   = tier;
            this.reward = reward;
            this.speed  = speed;
        }
    }
}
