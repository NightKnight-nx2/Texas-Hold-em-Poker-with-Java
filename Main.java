package Poker;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Giriş noktası.
 * Kullanıcıdan bilgileri JOptionPane ile alır, GUI'yi başlatır
 * ve oyun motorunu arkaplan Thread'inde (arka planda) çalıştırır.
 */
public class Main {
    public static void main(String[] args) {
        // İşletim sistemine uygun görünüm (Look and Feel)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Hata olursa varsayılan temayla devam et
        }

        SwingUtilities.invokeLater(() -> {
            // ── İsim ─────────────────────────────────────────────────────────────
            String playerName = JOptionPane.showInputDialog(null, "Your Name:", "Texas Hold'em Poker", JOptionPane.QUESTION_MESSAGE);
            if (playerName == null || playerName.trim().isEmpty()) {
                playerName = "Player";
            }

            // ── Zorluk Seviyesi ───────────────────────────────────────────────────
            String[] options = {"Easy (Passive)", "Medium (Balanced)", "Hard (Aggressive)"};
            int diffSelection = JOptionPane.showOptionDialog(null, "Select Difficulty",
                    "Texas Hold'em Poker - Difficulty", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                    null, options, options[1]);

            AIPlayer.AIDifficulty difficulty = switch (diffSelection) {
                case 0  -> AIPlayer.AIDifficulty.EASY;
                case 2  -> AIPlayer.AIDifficulty.HARD;
                default -> AIPlayer.AIDifficulty.MEDIUM;
            };

            // ── Başlangıç Ayarları ────────────────────────────────────────────────
            final int STARTING_CHIPS = 1000;
            final int SMALL_BLIND    = 10;

            List<Player> players = new ArrayList<>();
            players.add(new Player(playerName, true,  STARTING_CHIPS));
            players.add(new AIPlayer("Bot 1",  STARTING_CHIPS, difficulty));
            players.add(new AIPlayer("Bot 2",  STARTING_CHIPS, difficulty));
            players.add(new AIPlayer("Bot 3",  STARTING_CHIPS, difficulty));

            // Oyun motorunu oluştur
            PokerGame game = new PokerGame(players, SMALL_BLIND);
            
            // GUI'yi oluştur ve ekranda göster
            PokerGUI gui = new PokerGUI(game);
            gui.setVisible(true);

            // Oyun motorunu arkaplan Thread'inde başlat ki GUI donmasın (EDT)
            new Thread(() -> game.playSession()).start();
        });
    }
}
