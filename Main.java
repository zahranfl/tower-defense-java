import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * ============================================================
 *  Main.java — Entry Point (Titik Masuk Program)
 * ============================================================
 *  File ini adalah titik awal eksekusi game.
 *  Tugasnya hanya membuat jendela (JFrame) dan memasang
 *  GamePanel ke dalamnya, lalu memulai game loop.
 *
 *  Cara kerja:
 *   1. JFrame = jendela utama aplikasi
 *   2. GamePanel = semua logika + tampilan game ada di sini
 *   3. SwingUtilities.invokeLater = memastikan GUI dibuat
 *      di thread yang benar (Event Dispatch Thread)
 * ============================================================
 */
public class Main {
    public static void main(String[] args) {
        // Jalankan GUI di Event Dispatch Thread (standar Swing)
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Tower Defense — Stage Edition");
            GamePanel gamePanel = new GamePanel();

            frame.add(gamePanel);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);  // ukuran jendela tidak bisa diubah user
            frame.pack();               // sesuaikan ukuran frame ke preferredSize GamePanel
            frame.setLocationRelativeTo(null); // tampil di tengah layar
            frame.setVisible(true);

            gamePanel.startGame();           // mulai game loop (Timer 60fps)
            gamePanel.requestFocusInWindow(); // agar keyboard input langsung aktif
        });
    }
}
