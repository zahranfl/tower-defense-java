import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * ============================================================
 *  GamePanel.java — Panel Utama Game (Jantung dari Semua)
 * ============================================================
 *  GamePanel adalah kelas terbesar dan terpenting.
 *  Dia mengatur SEMUA hal dalam game:
 *
 *  1. GAME LOOP (startGame)
 *     Timer 60fps yang terus memanggil update() + repaint()
 *
 *  2. UPDATE (update)
 *     Logika game: gerak musuh, tembak tower, cek win/lose
 *
 *  3. RENDER (paintComponent)
 *     Gambar semua elemen: peta, tower, musuh, UI panel
 *
 *  4. INPUT (MouseListener)
 *     Terima klik mouse dari pemain
 *
 *  5. STAGE SYSTEM
 *     3 Stage berbeda dengan jalur, wave, dan musuh berbeda
 *     Tiap stage = reset total (tower, musuh, gold, lives)
 *
 *  Struktur Data Utama:
 *   towers    — daftar tower yang sudah ditempatkan
 *   enemies   — daftar musuh yang sedang aktif di peta
 *   bullets   — daftar peluru yang sedang terbang
 *   floatTexts— daftar teks mengambang (+gold, -lives)
 * ============================================================
 */
public class GamePanel extends JPanel implements MouseListener, MouseMotionListener {

    // Dimensi Layar 
    static final int WIDTH  = 880;  // lebar total jendela
    static final int HEIGHT = 620;  // tinggi jendela
    static final int GAME_W = 650;  // lebar area peta
    static final int GAME_H = 620;  // tinggi area peta
    static final int SIDE_W = 230;  // lebar panel kanan (shop + info)

    // ── Struktur Data Game 
    private List<Tower>     towers;     // tower yang ditempatkan pemain
    private List<Enemy>     enemies;    // musuh aktif di peta
    private List<Bullet>    bullets;    // peluru yang sedang terbang
    private List<FloatText> floatTexts; // teks mengambang (+gold, -1)
    private WaveManager     waveManager;

    // ── State Game 
    private int gold, lives, score;        // sumber daya pemain
    private boolean gameOver, gameWon;     // kondisi akhir game
    private boolean stageClear;            // stage selesai, lanjut ke stage berikutnya
    private int currentStage;             // stage yang sedang dimainkan (1/2/3)
    private int[][] currentPath;          // jalur musuh di stage ini

    // ── Input 
    private String selectedTowerType;     // tower yang dipilih dari shop
    private Point  mousePos;              // posisi mouse untuk preview tower

    // ── Efek Visual Bintang 
    private int[] starX, starY, starBright; // koordinat & kecerahan bintang
    private int tick = 0;                   // counter frame global

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Palette.BG);
        addMouseListener(this);
        addMouseMotionListener(this);
        setFocusable(true);

        // Tekan ESC untuk membatalkan pilihan tower
        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE)
                    selectedTowerType = null;
            }
        });

        initStars();
        initStage(1); // mulai dari stage 1
    }

    // ===========================================================
    //  INISIALISASI
    // ===========================================================

    /**
     * Buat bintang-bintang di background secara acak.
     * Dipanggil sekali saat GamePanel dibuat.
     */
    private void initStars() {
        starX = new int[70]; starY = new int[70]; starBright = new int[70];
        for (int i = 0; i < 70; i++) {
            starX[i] = (int)(Math.random() * GAME_W);
            starY[i] = (int)(Math.random() * GAME_H);
            starBright[i] = 60 + (int)(Math.random() * 100);
        }
    }

    /**
     * Inisialisasi stage baru.
     * Dipanggil saat: game pertama kali, pindah stage, atau restart.
     *
     * Reset yang dilakukan:
     *  - Hapus semua tower, musuh, peluru
     *  - Reset gold & lives sesuai stage
     *  - Load path baru sesuai stage
     *  - Buat WaveManager baru untuk stage ini
     *
     * @param stage Nomor stage (1, 2, atau 3)
     */
    private void initStage(int stage) {
        currentStage = stage;
        currentPath  = StageConfig.getPath(stage);

        towers     = new ArrayList<>();
        enemies    = new ArrayList<>();
        bullets    = new ArrayList<>();
        floatTexts = new ArrayList<>();

        waveManager = new WaveManager(currentPath, stage);

        gold  = StageConfig.START_GOLD[stage];
        lives = StageConfig.START_LIVES[stage];
        // Score tidak direset antar stage — akumulasi
        if (stage == 1) score = 0;

        gameOver   = false;
        gameWon    = false;
        stageClear = false;
        selectedTowerType = null;
    }

    // ===========================================================
    //  GAME LOOP
    // ===========================================================

    /**
     * Mulai game loop menggunakan Swing Timer.
     * Timer memanggil update() + repaint() setiap ~16ms (60fps).
     *
     * Swing Timer lebih aman dari Thread biasa karena
     * berjalan di Event Dispatch Thread (thread yang sama
     * dengan rendering GUI Swing).
     */
    public void startGame() {
        Timer timer = new Timer(16, e -> {
            if (!gameOver && !gameWon && !stageClear) {
                update();
            }
            repaint();
        });
        timer.start();
    }

    // ===========================================================
    //  UPDATE — Logika Game (dipanggil tiap frame)
    // ===========================================================

    /**
     * Update semua elemen game satu frame.
     * Urutan penting: spawn → gerak musuh → tembak tower →
     * gerak peluru → cek kondisi menang/kalah.
     */
    private void update() {
        tick++;

        // 1. Spawn musuh baru dari WaveManager
        List<Enemy> newEnemies = waveManager.update();
        enemies.addAll(newEnemies);

        // 2. Update tiap musuh (bergerak, cek lolos/mati)
        Iterator<Enemy> ei = enemies.iterator();
        while (ei.hasNext()) {
            Enemy en = ei.next();
            en.update(currentPath);

            if (en.hasReachedEnd(currentPath)) {
                // Musuh lolos → kurangi nyawa
                lives--;
                floatTexts.add(new FloatText("-1", (int)en.getX(), (int)en.getY(), Palette.RED));
                ei.remove();
                if (lives <= 0) { gameOver = true; return; }

            } else if (!en.isAlive()) {
                // Musuh mati → dapat gold & score
                int reward = en.getReward();
                gold  += reward;
                score += reward * 10;
                floatTexts.add(new FloatText("+" + reward + "g", (int)en.getX(), (int)en.getY(), Palette.GOLD));
                ei.remove();
            }
        }

        // 3. Update tower → hasilkan peluru baru
        for (Tower tower : towers) {
            bullets.addAll(tower.update(enemies));
        }

        // 4. Update peluru → hapus yang sudah kena
        Iterator<Bullet> bi = bullets.iterator();
        while (bi.hasNext()) {
            Bullet b = bi.next();
            b.update();
            if (b.isHit()) bi.remove();
        }

        // 5. Update float text (teks mengambang)
        Iterator<FloatText> fi = floatTexts.iterator();
        while (fi.hasNext()) {
            FloatText ft = fi.next();
            ft.update();
            if (ft.isDone()) fi.remove();
        }

        // 6. Cek kondisi stage selesai
        checkStageComplete();
    }

    /**
     * Cek apakah stage sudah selesai (semua wave selesai &
     * semua musuh sudah habis).
     */
    private void checkStageComplete() {
        boolean allWavesDone   = waveManager.isAllWavesDone();
        boolean noEnemiesLeft  = enemies.isEmpty();

        if (allWavesDone && noEnemiesLeft) {
            if (currentStage < 3) {
                stageClear = true;  // ada stage berikutnya
            } else {
                gameWon = true;     // stage 3 selesai = menang total
            }
        }
    }

    // ===========================================================
    //  RENDERING — Gambar semua elemen
    // ===========================================================

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        // Aktifkan anti-aliasing untuk tampilan lebih halus
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        drawGameArea(g2);   // area peta kiri
        drawSidePanel(g2);  // panel info kanan
        drawFloatTexts(g2); // teks mengambang

        // Overlay layar akhir
        if (gameOver)    drawGameOverlay(g2, false);
        else if (gameWon) drawGameOverlay(g2, true);
        else if (stageClear) drawStageClearOverlay(g2);
    }

    // AREA PETA

    /** Gambar area peta (kiri): background, jalur, tower, musuh, peluru */
    private void drawGameArea(Graphics2D g) {
        g.setClip(0, 0, GAME_W, GAME_H);

        // Background gelap navy
        g.setColor(Palette.GRASS);
        g.fillRect(0, 0, GAME_W, GAME_H);

        // Bintang berkelip (efek langit malam)
        for (int i = 0; i < starX.length; i++) {
            int br = starBright[i] + (int)(12 * Math.sin(tick * 0.05 + i * 0.7));
            br = Math.max(30, Math.min(200, br));
            g.setColor(new Color(br, br, br + 30));
            g.fillRect(starX[i], starY[i], 1, 1);
        }

        // Grid tipis
        g.setColor(Palette.GRID);
        for (int x = 0; x < GAME_W; x += 40) g.drawLine(x, 0, x, GAME_H);
        for (int y = 0; y < GAME_H; y += 40) g.drawLine(0, y, GAME_W, y);

        drawPath(g);

        // Tower, musuh, peluru
        for (Tower t  : towers)  t.draw(g);
        for (Enemy e  : enemies) e.draw(g);
        for (Bullet b : bullets) b.draw(g);

        // Preview tower saat mouse hover
        drawPreview(g);

        // Garis pemisah kiri-kanan
        g.setClip(null);
        g.setColor(Palette.BORDER);
        g.setStroke(new BasicStroke(2));
        g.drawLine(GAME_W, 0, GAME_W, HEIGHT);
        g.setStroke(new BasicStroke(1));
    }

    /**
     * Gambar jalur musuh berdasarkan PATH stage sekarang.
     * Jalur digambar sebagai garis tebal dengan shadow dan
     * garis putus-putus di tengah untuk efek jalan.
     */
    private void drawPath(Graphics2D g) {
        // Shadow jalur
        g.setStroke(new BasicStroke(36, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0, 0, 0, 50));
        for (int i = 0; i < currentPath.length - 1; i++)
            g.drawLine(currentPath[i][0]+2, currentPath[i][1]+3,
                       currentPath[i+1][0]+2, currentPath[i+1][1]+3);

        // Tepi jalur (sedikit lebih terang)
        g.setStroke(new BasicStroke(34, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(Palette.PATH_EDGE);
        for (int i = 0; i < currentPath.length - 1; i++)
            g.drawLine(currentPath[i][0], currentPath[i][1],
                       currentPath[i+1][0], currentPath[i+1][1]);

        // Badan jalur (warna panel)
        g.setStroke(new BasicStroke(28, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(Palette.PATH_FILL);
        for (int i = 0; i < currentPath.length - 1; i++)
            g.drawLine(currentPath[i][0], currentPath[i][1],
                       currentPath[i+1][0], currentPath[i+1][1]);

        // Garis putus-putus tengah (marka jalan)
        float[] dash = {7f, 9f};
        g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1, dash, tick * 0.5f));
        g.setColor(new Color(0x35, 0x48, 0xa3, 120));
        for (int i = 0; i < currentPath.length - 1; i++)
            g.drawLine(currentPath[i][0], currentPath[i][1],
                       currentPath[i+1][0], currentPath[i+1][1]);

        g.setStroke(new BasicStroke(1));

        // Badge START dan END
        int[] p0 = currentPath[0];
        int[] pe = currentPath[currentPath.length - 1];
        drawBadge(g, p0[0] + 5,  p0[1] - 26, "START", Palette.LIME);
        drawBadge(g, pe[0] - 36, pe[1] - 26, "END",   Palette.RED);
    }

    /** Gambar badge teks kecil (START / END / STAGE) */
    private void drawBadge(Graphics2D g, int x, int y, String text, Color col) {
        Font f = new Font("Monospaced", Font.BOLD, 9);
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(text) + 10;
        g.setColor(col.darker().darker());
        g.fillRect(x, y, w, 14);
        g.setColor(col);
        g.drawRect(x, y, w, 14);
        g.drawString(text, x + 5, y + 10);
    }

    /**
     * Gambar preview tower di posisi mouse saat memilih tower.
     * Menampilkan lingkaran range dan warna merah jika tidak bisa ditempatkan.
     */
    private void drawPreview(Graphics2D g) {
        if (selectedTowerType == null || mousePos == null) return;
        if (mousePos.x >= GAME_W || mousePos.y >= GAME_H)  return;

        int range = Tower.getRangeFor(selectedTowerType);
        boolean canPlace = canPlaceTower(mousePos.x, mousePos.y);
        Color rangeCol = canPlace ? Palette.MINT : Palette.RED;

        // Lingkaran range (transparan)
        AlphaComposite ac = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.25f);
        g.setComposite(ac);
        g.setColor(new Color(rangeCol.getRed(), rangeCol.getGreen(), rangeCol.getBlue(), 20));
        g.fillOval(mousePos.x - range, mousePos.y - range, range*2, range*2);

        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f));
        g.setColor(rangeCol);
        g.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                                    1, new float[]{4, 4}, 0));
        g.drawOval(mousePos.x - range, mousePos.y - range, range*2, range*2);
        g.setStroke(new BasicStroke(1));

        // Gambar tower preview
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.75f));
        Tower.drawPreviewTower(g, mousePos.x, mousePos.y, selectedTowerType, canPlace);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
    }

    //  SIDE PANEL (kanan) 

    /**
     * Gambar panel kanan yang berisi:
     *  - Judul game & nomor stage
     *  - Progress bar wave
     *  - Statistik (gold, lives, score)
     *  - Kartu shop tower (archer, cannon, sniper)
     *  - Tombol Next Wave / status wave
     *  - Hint kontrol
     */
    private void drawSidePanel(Graphics2D g) {
        int sx = GAME_W + 1;

        // ── Background panel
        g.setColor(Palette.PANEL_DARK);
        g.fillRect(sx, 0, SIDE_W, HEIGHT);

        // ── Header 
        g.setColor(Palette.ROYAL);
        g.fillRect(sx, 0, SIDE_W, 60);

        g.setFont(new Font("Monospaced", Font.BOLD, 14));
        g.setColor(Palette.GOLD);
        g.drawString("TOWER  DEFENSE", sx + 12, 20);

        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(Palette.MINT);
        g.drawString("STAGE " + currentStage + " / 3", sx + 12, 36);

        // ── Progress bar wave
        int totalWaves = waveManager.getTotalWaves();
        int curWave    = waveManager.getCurrentWave();
        drawWaveBar(g, sx + 12, 44, SIDE_W - 24, curWave, totalWaves);

        // ── Stats 
        int sy = 68;
        drawStatRow(g, sx, sy,      "GOLD",  "" + gold,  Palette.GOLD);
        drawStatRow(g, sx, sy + 38, "LIVES", "" + lives, lives > 5 ? Palette.LIME : Palette.RED);
        drawStatRow(g, sx, sy + 76, "SCORE", "" + score, Palette.SKY);

        // ── Divider 
        int divY = sy + 118;
        g.setColor(Palette.BORDER);
        g.drawLine(sx + 8, divY, sx + SIDE_W - 8, divY);

        // ── Tower Shop 
        int shopY = divY + 12;
        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(Palette.SILVER);
        g.drawString("▸ TOWERS", sx + 12, shopY);

        drawTowerCard(g, sx + 6, shopY + 8,   "archer", "ARCHER", "50g",  "fast, low dmg");
        drawTowerCard(g, sx + 6, shopY + 68,  "cannon", "CANNON", "100g", "slow, high dmg");
        drawTowerCard(g, sx + 6, shopY + 128, "sniper", "SNIPER", "80g",  "long range");

        // ── Divider 2 
        int div2Y = shopY + 194;
        g.setColor(Palette.BORDER);
        g.drawLine(sx + 8, div2Y, sx + SIDE_W - 8, div2Y);

        // ── Wave Button / Status 
        int btnY = div2Y + 10;
        boolean waveActive = waveManager.isWaveActive();

        if (!waveActive && enemies.isEmpty() && curWave < totalWaves) {
            drawNextWaveBtn(g, sx + 6, btnY);
        } else if (waveActive || !enemies.isEmpty()) {
            int left = waveManager.getEnemiesLeftToSpawn() + enemies.size();
            drawWaveStatus(g, sx + 6, btnY, left, curWave, totalWaves);
        } else {
            // Semua wave selesai, menunggu musuh terakhir mati
            g.setFont(new Font("Monospaced", Font.BOLD, 9));
            g.setColor(Palette.LIME);
            g.drawString("clearing enemies...", sx + 12, btnY + 18);
        }

        // ── Wave Detail Info 
        if (curWave > 0 && curWave <= totalWaves) {
            StageConfig.WaveData[] waves = StageConfig.getWaves(currentStage);
            if (curWave <= waves.length) {
                StageConfig.WaveData wd = waves[curWave - 1];
                int infoY = btnY + 54;
                g.setColor(Palette.BORDER);
                g.drawLine(sx + 8, infoY - 4, sx + SIDE_W - 8, infoY - 4);
                g.setFont(new Font("Monospaced", Font.PLAIN, 9));
                g.setColor(Palette.SILVER);
                g.drawString("enemy HP  : " + wd.hp,    sx + 12, infoY + 8);
                g.drawString("count     : " + wd.count, sx + 12, infoY + 20);
                String tierName = wd.tier == 3 ? "BOSS" : wd.tier == 2 ? "Elite" : "Normal";
                Color tierCol   = wd.tier == 3 ? Palette.ENEMY_T3 : wd.tier == 2 ? Palette.ENEMY_T2 : Palette.ENEMY_T1;
                g.setColor(tierCol);
                g.drawString("type      : " + tierName, sx + 12, infoY + 32);
            }
        }

        // ── Hint Kontrol 
        int hintY = HEIGHT - 40;
        g.setColor(Palette.BORDER);
        g.drawLine(sx + 8, hintY - 8, sx + SIDE_W - 8, hintY - 8);
        g.setFont(new Font("Monospaced", Font.PLAIN, 9));
        if (selectedTowerType != null) {
            g.setColor(Palette.GOLD);
            g.drawString("click map to place", sx + 12, hintY + 6);
            g.setColor(Palette.SILVER);
            g.drawString("[ESC] cancel", sx + 12, hintY + 20);
        } else {
            g.setColor(Palette.SILVER);
            g.drawString("select tower above", sx + 12, hintY + 6);
            g.drawString("[ESC] deselect", sx + 12, hintY + 20);
        }
    }

    /** Progress bar menunjukkan wave sekarang dari total wave */
    private void drawWaveBar(Graphics2D g, int x, int y, int w, int cur, int total) {
        float progress = total > 0 ? (float) cur / total : 0;
        g.setColor(new Color(0x10, 0x14, 0x30));
        g.fillRect(x, y, w, 6);
        g.setColor(Palette.GOLD);
        g.fillRect(x, y, (int)(w * progress), 6);
        g.setColor(Palette.BORDER);
        g.drawRect(x, y, w, 6);
        g.setFont(new Font("Monospaced", Font.PLAIN, 9));
        g.setColor(Palette.SILVER);
        g.drawString("wave " + cur + "/" + total, x + w + 4, y + 7);
    }

    /** Satu baris statistik (label + nilai berwarna) */
    private void drawStatRow(Graphics2D g, int sx, int y, String label, String val, Color valCol) {
        g.setColor(new Color(0x10, 0x14, 0x30));
        g.fillRect(sx + 6, y, SIDE_W - 12, 32);
        g.setColor(Palette.BORDER);
        g.drawRect(sx + 6, y, SIDE_W - 12, 32);

        g.setFont(new Font("Monospaced", Font.PLAIN, 9));
        g.setColor(Palette.SILVER);
        g.drawString(label, sx + 14, y + 12);

        g.setFont(new Font("Monospaced", Font.BOLD, 15));
        g.setColor(valCol);
        g.drawString(val, sx + 14, y + 28);
    }

    /** Kartu tower di shop panel */
    private void drawTowerCard(Graphics2D g, int x, int y, String type,
                               String name, String cost, String desc) {
        int cardW = SIDE_W - 12;
        boolean selected  = type.equals(selectedTowerType);
        boolean canAfford = gold >= Tower.getCost(type);

        // Background kartu
        g.setColor(selected ? new Color(0x20, 0x2c, 0x60) : new Color(0x10, 0x14, 0x30));
        g.fillRect(x, y, cardW, 54);

        // Border kartu (emas jika selected)
        g.setStroke(new BasicStroke(selected ? 2f : 1f));
        g.setColor(selected ? Palette.GOLD : Palette.BORDER);
        g.drawRect(x, y, cardW, 54);
        g.setStroke(new BasicStroke(1));

        // Ikon tower mini di kiri
        Tower.drawPreviewTower(g, x + 27, y + 27, type, canAfford);

        // Nama tower
        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        g.setColor(canAfford ? Palette.WHITE : Palette.SILVER);
        g.drawString(name, x + 54, y + 17);

        // Deskripsi singkat
        g.setFont(new Font("Monospaced", Font.PLAIN, 9));
        g.setColor(Palette.SILVER);
        g.drawString(desc, x + 54, y + 29);

        // Harga
        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(canAfford ? Palette.GOLD : Palette.RED);
        g.drawString(cost, x + 54, y + 43);

        // Label "SELECTED"
        if (selected) {
            g.setColor(Palette.GOLD);
            g.setFont(new Font("Monospaced", Font.BOLD, 8));
            g.drawString("▶SELECTED", x + cardW - 68, y + 43);
        }
    }

    /** Tombol NEXT WAVE dengan efek glow berdenyut */
    private void drawNextWaveBtn(Graphics2D g, int x, int y) {
        int btnW = SIDE_W - 12;
        float pulse = (float)(0.7 + 0.3 * Math.sin(tick * 0.08));
        Color col = new Color(
            (int)(Palette.LIME.getRed()   * pulse),
            (int)(Palette.LIME.getGreen() * pulse),
            (int)(Palette.LIME.getBlue()  * pulse)
        );
        g.setColor(new Color(0x08, 0x18, 0x10));
        g.fillRect(x, y, btnW, 38);
        g.setColor(col);
        g.setStroke(new BasicStroke(1.5f));
        g.drawRect(x, y, btnW, 38);
        g.setStroke(new BasicStroke(1));
        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.setColor(col);
        String txt = "▶  NEXT WAVE  ◀";
        FontMetrics fm = g.getFontMetrics();
        g.drawString(txt, x + (btnW - fm.stringWidth(txt)) / 2, y + 24);
    }

    /** Status saat wave sedang berjalan */
    private void drawWaveStatus(Graphics2D g, int x, int y, int left, int cur, int total) {
        int barW = SIDE_W - 12;
        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(Palette.RED);
        g.drawString("WAVE " + cur + "/" + total + " ACTIVE", x + 4, y + 13);

        // Bar progress enemy tersisa
        g.setColor(new Color(0x30, 0x08, 0x10));
        g.fillRect(x, y + 18, barW, 8);
        g.setColor(Palette.RED);
        g.fillRect(x, y + 18, (int)(barW * Math.min(1f, left / 20f)), 8);
        g.setColor(Palette.BORDER);
        g.drawRect(x, y + 18, barW, 8);

        g.setFont(new Font("Monospaced", Font.PLAIN, 9));
        g.setColor(Palette.SILVER);
        g.drawString("enemies left: " + left, x + 4, y + 40);
    }

    /** Gambar semua FloatText (teks mengambang) */
    private void drawFloatTexts(Graphics2D g) {
        for (FloatText ft : floatTexts) ft.draw(g);
    }

    // ── OVERLAY LAYAR AKHIR 

    /** Overlay Game Over atau Game Won */
    private void drawGameOverlay(Graphics2D g, boolean won) {
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        int bw = 360, bh = 200;
        int bx = WIDTH/2 - bw/2, by = HEIGHT/2 - bh/2;
        g.setColor(new Color(0x08, 0x0a, 0x1e));
        g.fillRect(bx, by, bw, bh);
        Color borderCol = won ? Palette.GOLD : Palette.RED;
        g.setColor(borderCol);
        g.setStroke(new BasicStroke(2));
        g.drawRect(bx, by, bw, bh);
        g.setStroke(new BasicStroke(1));

        g.setFont(new Font("Monospaced", Font.BOLD, 30));
        g.setColor(borderCol);
        String title = won ? "YOU  WIN!" : "GAME  OVER";
        FontMetrics fm = g.getFontMetrics();
        g.drawString(title, bx + (bw - fm.stringWidth(title))/2, by + 50);

        g.setFont(new Font("Monospaced", Font.PLAIN, 12));
        g.setColor(Palette.WHITE);
        String s1 = "FINAL SCORE : " + score;
        fm = g.getFontMetrics();
        g.drawString(s1, bx + (bw - fm.stringWidth(s1))/2, by + 78);

        if (won) {
            g.setColor(Palette.LIME);
            String s2 = "LIVES LEFT  : " + lives;
            fm = g.getFontMetrics();
            g.drawString(s2, bx + (bw - fm.stringWidth(s2))/2, by + 98);
        }

        // Tombol Play Again
        int btnX = bx + bw/2 - 85, btnY = by + 128;
        g.setColor(new Color(0x10, 0x14, 0x30));
        g.fillRect(btnX, btnY, 170, 38);
        g.setColor(borderCol);
        g.setStroke(new BasicStroke(1.5f));
        g.drawRect(btnX, btnY, 170, 38);
        g.setStroke(new BasicStroke(1));
        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        String btn = "▶  PLAY AGAIN  ◀";
        fm = g.getFontMetrics();
        g.setColor(borderCol);
        g.drawString(btn, btnX + (170 - fm.stringWidth(btn))/2, btnY + 24);
    }

    /**
     * Overlay Stage Clear — muncul saat stage selesai dan
     * masih ada stage berikutnya.
     * Pemain bisa klik "NEXT STAGE" untuk lanjut.
     */
    private void drawStageClearOverlay(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 155));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        int bw = 380, bh = 210;
        int bx = WIDTH/2 - bw/2, by = HEIGHT/2 - bh/2;
        g.setColor(new Color(0x08, 0x0c, 0x22));
        g.fillRect(bx, by, bw, bh);
        g.setColor(Palette.MINT);
        g.setStroke(new BasicStroke(2));
        g.drawRect(bx, by, bw, bh);
        g.setStroke(new BasicStroke(1));

        // Judul
        g.setFont(new Font("Monospaced", Font.BOLD, 26));
        g.setColor(Palette.LIME);
        String title = "STAGE  " + currentStage + "  CLEAR!";
        FontMetrics fm = g.getFontMetrics();
        g.drawString(title, bx + (bw - fm.stringWidth(title))/2, by + 48);

        g.setFont(new Font("Monospaced", Font.PLAIN, 11));
        g.setColor(Palette.WHITE);
        String s1 = "SCORE  : " + score;
        String s2 = "LIVES  : " + lives;
        fm = g.getFontMetrics();
        g.drawString(s1, bx + (bw - fm.stringWidth(s1))/2, by + 75);
        g.setColor(Palette.LIME);
        g.drawString(s2, bx + (bw - fm.stringWidth(s2))/2, by + 93);

        g.setFont(new Font("Monospaced", Font.PLAIN, 10));
        g.setColor(Palette.SILVER);
        String info = "Stage " + (currentStage+1) + " has new path, " +
            StageConfig.WAVES_PER_STAGE[currentStage+1] + " waves";
        fm = g.getFontMetrics();
        g.drawString(info, bx + (bw - fm.stringWidth(info))/2, by + 112);

        // Tombol Next Stage
        int btnX = bx + bw/2 - 90, btnY = by + 130;
        g.setColor(new Color(0x08, 0x20, 0x18));
        g.fillRect(btnX, btnY, 180, 38);
        g.setColor(Palette.LIME);
        g.setStroke(new BasicStroke(2));
        g.drawRect(btnX, btnY, 180, 38);
        g.setStroke(new BasicStroke(1));
        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.setColor(Palette.LIME);
        String btn = "▶  NEXT STAGE  ◀";
        fm = g.getFontMetrics();
        g.drawString(btn, btnX + (180 - fm.stringWidth(btn))/2, btnY + 24);
    }

    // ===========================================================
    //  INPUT HANDLING
    // ===========================================================

    @Override
    public void mouseClicked(MouseEvent e) {
        int mx = e.getX(), my = e.getY();

        // ── Klik di overlay Game Over / Game Won 
        if (gameOver || gameWon) {
            // Tombol "Play Again" — restart dari stage 1
            int bx = WIDTH/2 - 85, by = HEIGHT/2 + 28;
            if (mx >= bx && mx <= bx+170 && my >= by && my <= by+38)
                initStage(1);
            return;
        }

        // ── Klik di overlay Stage Clear 
        if (stageClear) {
            int bx = WIDTH/2 - 90, by = HEIGHT/2 + 30;
            if (mx >= bx && mx <= bx+180 && my >= by && my <= by+38)
                initStage(currentStage + 1);
            return;
        }

        // ── Klik di panel kanan (shop / tombol) 
        if (mx >= GAME_W) {
            handleSidePanelClick(mx, my);
            return;
        }

        // ── Klik di peta — tempatkan tower 
        if (selectedTowerType != null) {
            int cost = Tower.getCost(selectedTowerType);
            if (gold >= cost && canPlaceTower(mx, my)) {
                towers.add(new Tower(mx, my, selectedTowerType));
                gold -= cost;
            }
        }
    }

    /** Handle klik di area panel kanan */
    private void handleSidePanelClick(int mx, int my) {
        int sx = GAME_W + 1;

        // Kartu tower di shop
        int shopY = 68 + 118 + 12 + 8; // hitung offset sama seperti drawSidePanel
        checkCardClick(mx, my, sx + 6, shopY,       "archer");
        checkCardClick(mx, my, sx + 6, shopY + 60,  "cannon");
        checkCardClick(mx, my, sx + 6, shopY + 120, "sniper");

        // Tombol Next Wave
        int div2Y  = shopY + 194;
        int btnY   = div2Y + 10;
        int totalW = waveManager.getTotalWaves();
        int curW   = waveManager.getCurrentWave();

        if (!waveManager.isWaveActive() && enemies.isEmpty() && curW < totalW) {
            int btnX = sx + 6;
            int btnW = SIDE_W - 12;
            if (my >= btnY && my <= btnY + 38 && mx >= btnX && mx <= btnX + btnW) {
                waveManager.startNextWave();
            }
        }
    }

    /**
     * Cek apakah klik mengenai kartu tower.
     * Klik pada tower yang sama = deselect.
     */
    private void checkCardClick(int mx, int my, int cx, int cy, String type) {
        if (mx >= cx && mx <= cx + SIDE_W - 12 && my >= cy && my <= cy + 54) {
            selectedTowerType = type.equals(selectedTowerType) ? null : type;
        }
    }

    /**
     * Cek apakah posisi (mx, my) boleh ditempati tower.
     * Tidak boleh:
     *  - Terlalu dekat jalur (jarak < 28 px dari segmen path)
     *  - Terlalu dekat tower lain (jarak < 36 px)
     *  - Di tepi peta (< 10px dari batas)
     */
    private boolean canPlaceTower(int mx, int my) {
        // Cek jarak dari jalur
        for (int i = 0; i < currentPath.length - 1; i++) {
            if (distToSegment(mx, my,
                currentPath[i][0], currentPath[i][1],
                currentPath[i+1][0], currentPath[i+1][1]) < 28)
                return false;
        }
        // Cek jarak dari tower lain
        for (Tower t : towers) {
            int dx = t.getX() - mx, dy = t.getY() - my;
            if (Math.sqrt(dx*dx + dy*dy) < 36) return false;
        }
        // Cek batas peta
        return mx > 10 && mx < GAME_W - 10 && my > 10 && my < GAME_H - 10;
    }

    /**
     * Hitung jarak dari titik (px, py) ke segmen garis (x1,y1)-(x2,y2).
     * Dipakai untuk cek apakah posisi tower terlalu dekat jalur.
     */
    private double distToSegment(int px, int py, int x1, int y1, int x2, int y2) {
        double dx = x2 - x1, dy = y2 - y1;
        if (dx == 0 && dy == 0) return Math.hypot(px-x1, py-y1);
        double t = Math.max(0, Math.min(1,
            ((px-x1)*dx + (py-y1)*dy) / (dx*dx + dy*dy)));
        return Math.hypot(px - (x1 + t*dx), py - (y1 + t*dy));
    }

    // MouseListener wajib diimplementasikan 
    @Override public void mouseMoved(MouseEvent e)    { mousePos = e.getPoint(); }
    @Override public void mouseDragged(MouseEvent e)  { mousePos = e.getPoint(); }
    @Override public void mousePressed(MouseEvent e)  {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e)  {}
    @Override public void mouseExited(MouseEvent e)   {}
}
