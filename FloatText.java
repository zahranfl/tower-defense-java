import java.awt.*;

/**
 * ============================================================
 *  FloatText.java — Teks Mengambang (Popup Damage/Gold)
 * ============================================================
 *  Dipakai untuk menampilkan teks kecil yang muncul dan
 *  perlahan menghilang ke atas, misalnya:
 *   - "+10g"  saat musuh mati (dapat gold)
 *   - "-1"    saat musuh lolos (nyawa berkurang)
 *
 *  Cara kerja:
 *   1. Teks dibuat dengan posisi x,y dan warna tertentu
 *   2. Setiap frame, y berkurang (gerak ke atas) dan
 *      "life" berkurang (mendekati transparan)
 *   3. Saat life habis (isDone()==true), teks dihapus
 *      dari daftar di GamePanel
 *
 *  Ini teknik umum dalam game 2D yang disebut "damage number"
 *  atau "floating text".
 * ============================================================
 */
public class FloatText {
    private int x, y;        // posisi teks di layar
    private String text;     // isi teks yang ditampilkan
    private Color color;     // warna teks
    private int life;        // sisa "umur" teks (countdown)

    private static final int MAX_LIFE = 50; // berapa frame teks terlihat

    public FloatText(String text, int x, int y, Color color) {
        this.text  = text;
        this.x     = x;
        this.y     = y;
        this.color = color;
        this.life  = MAX_LIFE;
    }

    /**
     * Update dipanggil setiap frame.
     * Teks bergerak ke atas (y--) dan makin transparan.
     */
    public void update() {
        y -= 1;    // gerak ke atas 1 pixel per frame
        life--;    // kurangi sisa umur
    }

    /**
     * Gambar teks dengan alpha (transparansi) yang berkurang
     * seiring berkurangnya life.
     */
    public void draw(Graphics g) {
        float alpha = (float) life / MAX_LIFE;       // 1.0 = opak, 0.0 = hilang
        int a = (int)(alpha * 210);                  // konversi ke 0-255
        g.setColor(new Color(
            color.getRed(), color.getGreen(), color.getBlue(), a));
        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.drawString(text, x - 12, y);
    }

    /** Kembalikan true jika teks sudah harus dihapus */
    public boolean isDone() { return life <= 0; }
}
