import java.awt.Color;

/**
 * ============================================================
 *  Palette.java — Warna Utama Game (Color Palette)
 * ============================================================
 *  File ini menyimpan SEMUA konstanta warna yang dipakai
 *  di seluruh game, berdasarkan color palette yang diberikan.
 *
 *  Keuntungan memisahkan warna di satu file:
 *   - Gampang ganti tema warna tanpa cari-cari di banyak file
 *   - Konsisten: semua komponen pakai warna yang sama
 *   - Mudah dibaca dan dipelajari
 *
 *  Color Palette:
 *   Dark Navy   #0a0c1f    — background utama
 *   Dark Blue   #263264    — panel samping
 *   Silver      #a0abb6    — teks sekunder / border
 *   Mint        #b2efeb    — aksen terang / highlight
 *   Sky Blue    #3fb0f1    — tower archer / info
 *   Royal Blue  #3548a3    — panel header / badge
 *   Deep Purple #420241    — tower sniper / dark accent
 *   Mahogany    #6a3e49    — tower cannon / warm dark
 *   Crimson     #c22d44    — bahaya / lives / game over
 *   Orange      #e08355    — peluru cannon / warm accent
 *   Gold        #ffc763    — koin emas / score / aksen utama
 *   Lime        #a7d171    — aksen hijau / wave btn
 *   Teal        #30ab62    — enemy tier 1
 *   Emerald     #1e7f82    — enemy tier 2
 *   Pink        #ff76d7    — enemy boss / tier 3
 *   White       #f4f4f4    — teks utama
 * ============================================================
 */
public class Palette {
    // ── Background & Panel
    public static final Color BG          = new Color(0x0a, 0x0c, 0x1f); // #0a0c1f — latar utama
    public static final Color PANEL       = new Color(0x26, 0x32, 0x64); // #263264 — panel kanan
    public static final Color PANEL_DARK  = new Color(0x10, 0x16, 0x32); // lebih gelap dari panel
    public static final Color ROYAL       = new Color(0x35, 0x48, 0xa3); // #3548a3 — header panel

    // ── Text & Border 
    public static final Color SILVER      = new Color(0xa0, 0xab, 0xb6); // #a0abb6 — teks sekunder
    public static final Color WHITE       = new Color(0xf4, 0xf4, 0xf4); // #f4f4f4 — teks utama
    public static final Color BORDER      = new Color(0x35, 0x48, 0xa3); // #3548a3 — garis border

    // ── Aksen Utama 
    public static final Color GOLD        = new Color(0xff, 0xc7, 0x63); // #ffc763 — koin / score
    public static final Color MINT        = new Color(0xb2, 0xef, 0xeb); // #b2efeb — highlight terang
    public static final Color LIME        = new Color(0xa7, 0xd1, 0x71); // #a7d171 — tombol wave / oke
    public static final Color SKY         = new Color(0x3f, 0xb0, 0xf1); // #3fb0f1 — info / archer

    // ── Bahaya & Nyawa 
    public static final Color RED         = new Color(0xc2, 0x2d, 0x44); // #c22d44 — lives / game over
    public static final Color ORANGE      = new Color(0xe0, 0x83, 0x55); // #e08355 — cannon / warm

    // ── Tower Colors 
    public static final Color TOWER_ARCHER_BODY    = SKY;                         // #3fb0f1
    public static final Color TOWER_ARCHER_ACCENT  = MINT;                        // #b2efeb
    public static final Color TOWER_ARCHER_DARK    = new Color(0x18, 0x50, 0x70);
    public static final Color TOWER_ARCHER_BULLET  = MINT;

    public static final Color TOWER_CANNON_BODY    = new Color(0x6a, 0x3e, 0x49); // #6a3e49
    public static final Color TOWER_CANNON_ACCENT  = ORANGE;                       // #e08355
    public static final Color TOWER_CANNON_DARK    = new Color(0x30, 0x18, 0x1e);
    public static final Color TOWER_CANNON_BULLET  = ORANGE;

    public static final Color TOWER_SNIPER_BODY    = new Color(0x42, 0x02, 0x41); // #420241
    public static final Color TOWER_SNIPER_ACCENT  = new Color(0xff, 0x76, 0xd7); // #ff76d7
    public static final Color TOWER_SNIPER_DARK    = new Color(0x20, 0x01, 0x20);
    public static final Color TOWER_SNIPER_BULLET  = new Color(0xff, 0x76, 0xd7);

    // ── Enemy Colors (per tier) 
    public static final Color ENEMY_T1    = new Color(0x30, 0xab, 0x62); // #30ab62 — teal
    public static final Color ENEMY_T2    = new Color(0x1e, 0x7f, 0x82); // #1e7f82 — emerald
    public static final Color ENEMY_T3    = new Color(0xff, 0x76, 0xd7); // #ff76d7 — pink boss

    // ── Path / Map 
    public static final Color PATH_FILL   = new Color(0x26, 0x32, 0x64); // #263264
    public static final Color PATH_EDGE   = new Color(0x35, 0x48, 0xa3); // #3548a3
    public static final Color GRASS       = new Color(0x08, 0x0a, 0x18); // gelap biru-navy
    public static final Color GRID        = new Color(0x10, 0x14, 0x2e); // grid tipis
}
