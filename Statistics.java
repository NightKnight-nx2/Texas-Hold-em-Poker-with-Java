package Poker;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Oyun oturumu istatistiklerini takip eder.
 * Faz 3 kapsamında: el türü bazlı kazanma, chip geçmişi.
 */
public class Statistics {

    private int    handsPlayed;
    private int    handsWon;
    private int    handsLost;
    private int    biggestPot;
    private String biggestPotHand;
    private int    totalChipsWon;
    private int    totalChipsLost;

    /** El türü → kazanma sayısı (ör. "Bir Çift" → 5) */
    private final Map<String, Integer> winsByHandType = new LinkedHashMap<>();

    /** Chip geçmişi: her el sonundaki chip miktarı */
    private final List<Integer> chipHistory = new ArrayList<>();

    // ─── Kayıt Metotları ──────────────────────────────────────────────────────

    public void incrementHands() { handsPlayed++; }

    /**
     * Kazanılan el kaydeder.
     * @param potAmount   Kazanılan pot büyüklüğü
     * @param handName    Kazanılan el türü (ör. "Royal Flush")
     * @param chipsAfter  El sonunda oyuncunun chip miktarı
     */
    public void recordWin(int potAmount, String handName, int chipsAfter) {
        handsWon++;
        totalChipsWon += potAmount;
        chipHistory.add(chipsAfter);

        if (potAmount > biggestPot) {
            biggestPot     = potAmount;
            biggestPotHand = handName;
        }

        winsByHandType.merge(handName, 1, Integer::sum);
    }

    /**
     * Kaybedilen el kaydeder.
     * @param chipsAfter El sonunda oyuncunun chip miktarı
     */
    public void recordLoss(int chipsAfter) {
        handsLost++;
        chipHistory.add(chipsAfter);
    }

    // ─── Görüntüleme ──────────────────────────────────────────────────────────

    public void display() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║           📊  SESSION STATISTICS             ║");
        System.out.println("╠══════════════════════════════════════════════╣");
        System.out.printf( "║  Hands Played   : %-26d║%n", handsPlayed);
        System.out.printf( "║  Hands Won      : %-26d║%n", handsWon);
        System.out.printf( "║  Hands Lost     : %-26d║%n", handsLost);

        if (handsPlayed > 0) {
            double winRate = (handsWon * 100.0) / handsPlayed;
            System.out.printf("║  Win Rate       : %-25.1f%%%n║", winRate);
        }

        if (biggestPot > 0) {
            System.out.printf("║  Biggest Pot    : %-5d %-21s║%n",
                    biggestPot, "(" + (biggestPotHand != null ? biggestPotHand : "") + ")");
        }

        if (!winsByHandType.isEmpty()) {
            System.out.println("╠══════════════════════════════════════════════╣");
            System.out.println("║  Wins by Hand Type:                          ║");
            winsByHandType.forEach((hand, count) ->
                System.out.printf("║    %-20s: %-21d║%n", hand, count)
            );
        }

        if (chipHistory.size() >= 2) {
            System.out.println("╠══════════════════════════════════════════════╣");
            int first = chipHistory.get(0);
            int last  = chipHistory.get(chipHistory.size() - 1);
            int diff  = last - first;
            String trend = diff >= 0 ? "▲ +" + diff : "▼ " + diff;
            System.out.printf("║  Chip Trend     : %-26s║%n", trend);
        }

        System.out.println("╚══════════════════════════════════════════════╝");
    }

    // ─── Getter'lar ──────────────────────────────────────────────────────────

    public int    getHandsPlayed()  { return handsPlayed; }
    public int    getHandsWon()     { return handsWon; }
    public double getWinRate()      {
        return handsPlayed == 0 ? 0 : (handsWon * 100.0) / handsPlayed;
    }
}
