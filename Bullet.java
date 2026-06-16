import java.awt.*;

/**
 * ============================================================
 *  Bullet.java — Peluru yang Ditembakkan Tower
 * ============================================================
 *  Setiap peluru melacak SATU musuh target (homing bullet).
 *  Artinya peluru akan terus mengejar musuh target sampai kena.
 *
 *  Mengapa homing?
 *  Supaya tower tidak "buang peluru" ke arah yang salah ketika
 *  musuh bergerak — ini lebih fair dan terasa memuaskan.
 *
 *  Siklus hidup peluru:
 *   1. Dibuat oleh Tower saat cooldown habis dan ada target
 *   2. Setiap frame bergerak menuju target (update)
 *   3. Jika sudah sangat dekat / target mati → hit = true
 *   4. GamePanel menghapus peluru yang isHit() == true
 *
 *  Setiap tower punya peluru dengan warna dan damage berbeda.
 * ============================================================
 */
public class Bullet {
    private double x, y;   // posisi peluru sekarang
    private Enemy target;  // musuh yang dikejar
    private int damage;    // damage yang diberikan saat kena
    private double speed;  // kecepatan peluru (pixel/frame)
    private boolean hit;   // sudah kena atau belum
    private Color color;   // warna peluru

    public Bullet(double sx, double sy, Enemy target, int damage, double speed, Color color) {
        this.x = sx;
        this.y = sy;
        this.target = target;
        this.damage = damage;
        this.speed = speed;
        this.color = color;
        this.hit = false;
    }

    /**
     * Update posisi peluru setiap frame.
     * Peluru bergerak menuju posisi target sekarang (homing).
     */
    public void update() {
        // Jika sudah kena atau target sudah mati, tandai selesai
        if (hit || !target.isAlive()) {
            hit = true;
            return;
        }

        double dx = target.getX() - x;
        double dy = target.getY() - y;
        double dist = Math.sqrt(dx * dx + dy * dy);

        if (dist < speed) {
            // Peluru sudah cukup dekat — anggap kena dan beri damage
            target.takeDamage(damage);
            hit = true;
        } else {
            // Gerak menuju target
            x += (dx / dist) * speed;
            y += (dy / dist) * speed;
        }
    }

    /**
     * Gambar peluru: lingkaran berwarna dengan titik putih di tengah.
     * Ukuran sedikit berbeda berdasarkan warna (cannon lebih besar).
     */
    public void draw(Graphics g) {
        if (hit) return;

        // inti peluru
        g.setColor(color);
        g.fillOval((int) x - 4, (int) y - 4, 8, 8);

        // titik putih di tengah (efek berkilau)
        g.setColor(new Color(255, 255, 255, 160));
        g.fillOval((int) x - 2, (int) y - 2, 4, 4);
    }

    /** True jika peluru sudah mengenai target atau target mati */
    public boolean isHit() { return hit; }
}
