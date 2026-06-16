import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================
 *  Tower.java — Tower Pertahanan
 * ============================================================
 *  Tower adalah unit yang ditempatkan pemain di peta untuk
 *  menyerang musuh yang melewati jalur.
 *
 *  3 Tipe Tower:
 *  ┌─────────┬───────┬────────┬───────┬──────┬────────┐
 *  │  Tipe   │ Range │ Damage │ Rate  │ Cost │ Warna  │
 *  ├─────────┼───────┼────────┼───────┼──────┼────────┤
 *  │ ARCHER  │  110  │   18   │ fast  │  50g │ Biru   │
 *  │ CANNON  │   85  │   60   │ slow  │ 100g │ Merah  │
 *  │ SNIPER  │  200  │   35   │ med   │  80g │ Purple │
 *  └─────────┴───────┴────────┴───────┴──────┴────────┘
 *
 *  Sistem Targeting:
 *   Tower mencari musuh yang ada dalam range, lalu memilih
 *   musuh yang paling jauh di jalur (paling depan / pathIndex
 *   terbesar) agar diprioritaskan karena paling dekat ke END.
 *
 *  Sistem Cooldown:
 *   Tower tidak bisa terus menembak — ada cooldown (jeda)
 *   setelah tiap tembakan. fireRate = berapa frame jeda.
 *   Makin kecil fireRate, makin cepat menembak.
 *
 *  Kelas ini juga punya method static drawPreviewTower()
 *  yang dipakai GamePanel untuk menampilkan preview saat
 *  pemain memilih tower sebelum menempatkannya.
 * ============================================================
 */
public class Tower {
    private int x, y;           // posisi tower di peta
    private int range;          // jangkauan serangan (radius pixel)
    private int damage;         // damage per peluru
    private int fireRate;       // interval tembak (dalam frame)
    private int cooldown;       // sisa frame sebelum boleh tembak lagi
    private double bulletSpeed; // kecepatan peluru
    private String type;        // "archer" / "cannon" / "sniper"

    public Tower(int x, int y, String type) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.cooldown = 0;
        setupStats();
    }

    /**
     * Set statistik tower sesuai tipenya.
     * Dipanggil sekali saat tower dibuat.
     */
    private void setupStats() {
        switch (type) {
            case "archer":
                range = 110; damage = 18; fireRate = 18; bulletSpeed = 7;
                break;
            case "cannon":
                range = 85;  damage = 60; fireRate = 50; bulletSpeed = 4;
                break;
            case "sniper":
                range = 200; damage = 35; fireRate = 32; bulletSpeed = 12;
                break;
            default:
                range = 110; damage = 18; fireRate = 20; bulletSpeed = 6;
        }
    }

    /**
     * Update tower setiap frame.
     * Jika cooldown habis dan ada musuh dalam range, tembak!
     *
     * @param enemies Daftar semua musuh yang aktif
     * @return List peluru baru yang harus ditambahkan ke game
     */
    public List<Bullet> update(List<Enemy> enemies) {
        List<Bullet> newBullets = new ArrayList<>();

        if (cooldown > 0) {
            cooldown--;
            return newBullets; // masih cooldown, belum bisa tembak
        }

        Enemy target = findTarget(enemies);
        if (target != null) {
            // Buat peluru baru dari posisi tower ke target
            newBullets.add(new Bullet(x, y, target, damage, bulletSpeed, getBulletColor()));
            cooldown = fireRate; // reset cooldown
        }

        return newBullets;
    }

    /**
     * Cari target terbaik dalam jangkauan.
     * Prioritas: musuh yang paling jauh di jalur (pathIndex terbesar)
     * karena dia paling dekat ke END dan paling berbahaya.
     */
    private Enemy findTarget(List<Enemy> enemies) {
        Enemy best = null;
        int bestPathIdx = -1;

        for (Enemy e : enemies) {
            if (!e.isAlive()) continue;

            double dx = e.getX() - x;
            double dy = e.getY() - y;
            double dist = Math.sqrt(dx * dx + dy * dy);

            if (dist <= range && e.getPathIndex() > bestPathIdx) {
                best = e;
                bestPathIdx = e.getPathIndex();
            }
        }
        return best;
    }

    /** Warna peluru sesuai tipe tower */
    private Color getBulletColor() {
        switch(type) {
            case "archer": return Palette.TOWER_ARCHER_BULLET;
            case "cannon": return Palette.TOWER_CANNON_BULLET;
            case "sniper": return Palette.TOWER_SNIPER_BULLET;
            default: return Color.WHITE;
        }
    }

    /** Gambar tower di posisinya (delegasi ke drawPreviewTower) */
    public void draw(Graphics g) {
        drawPreviewTower((Graphics2D) g, x, y, type, true);
    }

    /**
     * Static method untuk menggambar visual tower.
     * Dipakai oleh: Tower.draw(), GamePanel preview, dan kartu shop.
     *
     * @param g        Graphics2D untuk menggambar
     * @param x,y      Posisi tengah tower
     * @param type     Tipe tower
     * @param colored  true = warna normal; false = abu-abu (preview tidak bisa beli)
     */
    public static void drawPreviewTower(Graphics2D g, int x, int y, String type, boolean colored) {
        Color body, accent, dark;

        if (!colored) {
            // Warna abu-abu jika tidak terjangkau / tidak bisa ditempatkan
            body = new Color(60, 60, 80);
            accent = new Color(90, 90, 110);
            dark = new Color(30, 30, 45);
        } else {
            switch(type) {
                case "archer":
                    body   = Palette.TOWER_ARCHER_BODY;
                    accent = Palette.TOWER_ARCHER_ACCENT;
                    dark   = Palette.TOWER_ARCHER_DARK;
                    break;
                case "cannon":
                    body   = Palette.TOWER_CANNON_BODY;
                    accent = Palette.TOWER_CANNON_ACCENT;
                    dark   = Palette.TOWER_CANNON_DARK;
                    break;
                case "sniper":
                    body   = Palette.TOWER_SNIPER_BODY;
                    accent = Palette.TOWER_SNIPER_ACCENT;
                    dark   = Palette.TOWER_SNIPER_DARK;
                    break;
                default:
                    body = Palette.SILVER; accent = Palette.WHITE; dark = Palette.BG;
            }
        }

        // ── Platform / alas tower 
        g.setColor(new Color(0x10, 0x16, 0x32));
        g.fillRect(x - 15, y - 15, 30, 30);
        g.setColor(Palette.PANEL);
        g.drawRect(x - 15, y - 15, 30, 30);

        // ── Badan tower 
        g.setColor(body);
        g.fillRect(x - 11, y - 11, 22, 22);

        // ── Detail pojok gelap (pixel art feel) 
        g.setColor(dark);
        g.fillRect(x - 11, y - 11, 5, 5);
        g.fillRect(x + 6,  y - 11, 5, 5);
        g.fillRect(x - 11, y + 6,  5, 5);
        g.fillRect(x + 6,  y + 6,  5, 5);

        // ── Titik tengah (simbol laras / cannon) 
        g.setColor(accent);
        g.fillOval(x - 4, y - 4, 8, 8);
        g.setColor(dark);
        g.fillOval(x - 2, y - 2, 4, 4);

        // ── Border luar tower 
        g.setColor(accent.darker());
        g.drawRect(x - 11, y - 11, 22, 22);
    }

    // ── Static helper: info tower tanpa instance 

    /** Dapatkan range tower berdasarkan tipe (dipakai preview) */
    public static int getRangeFor(String type) {
        switch(type) {
            case "archer": return 110;
            case "cannon": return 85;
            case "sniper": return 200;
            default: return 110;
        }
    }

    /** Harga tower berdasarkan tipe */
    public static int getCost(String type) {
        switch(type) {
            case "archer": return 50;
            case "cannon": return 100;
            case "sniper": return 80;
            default: return 50;
        }
    }

    // ── Getter 
    public int getX()      { return x; }
    public int getY()      { return y; }
    public String getType(){ return type; }
}
