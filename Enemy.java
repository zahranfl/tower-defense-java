import java.awt.*;

/**
 * ============================================================
 *  Enemy.java — Musuh (Objek yang Bergerak di Jalur)
 * ============================================================
 *  Class ini merepresentasikan SATU musuh di dalam game.
 *
 *  Setiap musuh punya:
 *   - Posisi (x, y) — koordinat di layar
 *   - HP (health points) — nyawa, habis = mati
 *   - Speed — seberapa cepat bergerak (pixel per frame)
 *   - PathIndex — sedang menuju titik ke-berapa di jalur
 *   - Tier — tampilan visual (1=hijau, 2=teal, 3=pink boss)
 *   - Reward — gold yang didapat pemain jika musuh mati
 *
 *  Mekanisme Pergerakan:
 *   Musuh bergerak menuju PATH[pathIndex], titik berikutnya
 *   di jalur. Jika sudah sampai, pathIndex++ (ke titik
 *   selanjutnya). Jika sudah melewati semua titik = lolos.
 *
 *  HP Bar:
 *   Bar di atas kepala musuh menunjukkan sisa HP.
 *   Warna berubah: hijau > kuning > merah seiring HP turun.
 * ============================================================
 */
public class Enemy {
    private double x, y;     // posisi sekarang (float untuk gerakan halus)
    private int hp, maxHp;   // HP sekarang dan HP maksimum
    private double speed;    // kecepatan dalam pixel/frame
    private int pathIndex;   // sedang menuju titik ke-berapa
    private boolean alive;   // masih hidup atau tidak
    private int reward;      // gold yang diberikan saat mati
    private int tier;        // tier visual (1/2/3)

    // Warna berdasarkan tier (dari Palette)
    private Color bodyColor;
    private Color accentColor;

    public Enemy(int startX, int startY, int hp, double speed, int tier, int reward) {
        this.x = startX;
        this.y = startY;
        this.hp = hp;
        this.maxHp = hp;
        this.speed = speed;
        this.tier = tier;
        this.reward = reward;
        this.pathIndex = 0;
        this.alive = true;

        // Set warna sesuai tier musuh
        setTierColors(tier);
    }

    /**
     * Tentukan warna musuh berdasarkan tier-nya.
     * Tier lebih tinggi = musuh lebih berbahaya dan berwarna berbeda.
     */
    private void setTierColors(int tier) {
        switch(tier) {
            case 1: // normal — teal hijau
                bodyColor   = Palette.ENEMY_T1;
                accentColor = new Color(0x60, 0xd0, 0x90);
                break;
            case 2: // kuat — biru teal
                bodyColor   = Palette.ENEMY_T2;
                accentColor = new Color(0x50, 0xc0, 0xc0);
                break;
            case 3: // boss — pink menyala
                bodyColor   = Palette.ENEMY_T3;
                accentColor = new Color(0xff, 0xaa, 0xe8);
                break;
            default:
                bodyColor   = Palette.ENEMY_T1;
                accentColor = Color.WHITE;
        }
    }

    /**
     * Update posisi musuh setiap frame.
     * Musuh bergerak menuju titik PATH[pathIndex] secara bertahap.
     *
     * @param path Jalur yang diikuti musuh (array titik [x,y])
     */
    public void update(int[][] path) {
        if (!alive || pathIndex >= path.length) return;

        int tx = path[pathIndex][0]; // target x
        int ty = path[pathIndex][1]; // target y
        double dx = tx - x;
        double dy = ty - y;
        double dist = Math.sqrt(dx * dx + dy * dy); // jarak ke titik tujuan

        if (dist < speed) {
            // Sudah sangat dekat ke titik — langsung snap ke titik
            x = tx;
            y = ty;
            pathIndex++; // maju ke titik selanjutnya
        } else {
            // Gerak menuju titik dengan kecepatan konstan
            x += (dx / dist) * speed;
            y += (dy / dist) * speed;
        }
    }

    /** Kembalikan true jika musuh sudah melewati titik terakhir jalur */
    public boolean hasReachedEnd(int[][] path) {
        return pathIndex >= path.length;
    }

    /**
     * Gambar musuh ke layar.
     * Termasuk: shadow, body, highlight, mata pixel art, HP bar.
     */
    public void draw(Graphics g) {
        if (!alive) return;
        Graphics2D g2 = (Graphics2D) g;

        int ix = (int) x, iy = (int) y;

        // Shadow bawah
        g2.setColor(new Color(0, 0, 0, 45));
        g2.fillOval(ix - 12, iy - 8, 24, 16);

        // Badan utama 
        g2.setColor(bodyColor.darker());
        g2.fillOval(ix - 13, iy - 13, 26, 26); // outline
        g2.setColor(bodyColor);
        g2.fillOval(ix - 11, iy - 11, 22, 22); // isi

        // Boss punya ukuran lebih besar 
        if (tier == 3) {
            g2.setColor(accentColor.darker());
            g2.fillOval(ix - 15, iy - 15, 30, 30);
            g2.setColor(bodyColor);
            g2.fillOval(ix - 13, iy - 13, 26, 26);
        }

        // Highlight kecil pojok kiri atas
        g2.setColor(new Color(255, 255, 255, 55));
        g2.fillOval(ix - 8, iy - 9, 7, 5);

        // "Mata" pixel art 
        g2.setColor(new Color(10, 10, 20));
        g2.fillRect(ix - 5, iy - 3, 3, 3);
        g2.fillRect(ix + 2, iy - 3, 3, 3);

        // Aksesori tier 3: mahkota kecil 
        if (tier == 3) {
            g2.setColor(Palette.GOLD);
            g2.fillRect(ix - 6, iy - 18, 3, 5);
            g2.fillRect(ix - 1, iy - 20, 3, 7);
            g2.fillRect(ix + 4, iy - 18, 3, 5);
        }

        // HP Bar
        int barW = (tier == 3) ? 30 : 26;
        int barX = ix - barW / 2;
        int barY = iy - (tier == 3 ? 26 : 22);

        // background bar (gelap)
        g2.setColor(new Color(20, 20, 30));
        g2.fillRect(barX, barY, barW, 5);

        // isi bar sesuai persentase HP
        int hpW = (int)(barW * (double) hp / maxHp);
        float ratio = (float) hp / maxHp;
        Color hpCol = ratio > 0.6f
            ? new Color(0x1e, 0x7f, 0x82)   // banyak HP — teal
            : ratio > 0.3f
            ? Palette.GOLD                   // setengah — gold
            : Palette.RED;                   // sedikit — merah
        g2.setColor(hpCol);
        g2.fillRect(barX, barY, hpW, 5);

        // border bar
        g2.setColor(new Color(60, 60, 80));
        g2.drawRect(barX, barY, barW, 5);
    }

    /**
     * Kurangi HP musuh sebesar dmg.
     * Jika HP habis, musuh mati (alive = false).
     */
    public void takeDamage(int dmg) {
        hp -= dmg;
        if (hp <= 0) { hp = 0; alive = false; }
    }

    // Getter methods 
    public boolean isAlive()    { return alive; }
    public double getX()        { return x; }
    public double getY()        { return y; }
    public int getReward()      { return reward; }
    public int getPathIndex()   { return pathIndex; }
    public int getTier()        { return tier; }
}
