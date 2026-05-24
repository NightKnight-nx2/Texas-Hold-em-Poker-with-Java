package Poker;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Texas Hold'em el değerlendirici.
 *
 * Düzeltilen hatalar:
 *  - Flush tespiti: suits.containsValue(5) → herhangi bir renkte >= 5 kart
 *  - Straight + Flush → artık ayrı STRAIGHT_FLUSH kategorisi
 *  - As hem 1 hem 14 olarak değerlendiriliyor (Wheel straight: A-2-3-4-5)
 *  - Eksik kategoriler eklendi: FULL_HOUSE, FOUR_OF_A_KIND, STRAIGHT_FLUSH, ROYAL_FLUSH
 *  - 7 karttan en iyi 5'li kombinasyon seçiliyor (C(7,5) = 21 kombinasyon)
 *  - Eşitlik durumu: HandResult.compareTo() ile kicker karşılaştırması
 */
public class PokerHandEvaluator {

    // ─── El Kategorileri ──────────────────────────────────────────────────────

    public enum HandRank {
        HIGH_CARD       (1,  "High Card"),
        PAIR            (2,  "One Pair"),
        TWO_PAIR        (3,  "Two Pair"),
        THREE_OF_A_KIND (4,  "Three of a Kind"),
        STRAIGHT        (5,  "Straight"),
        FLUSH           (6,  "Flush"),
        FULL_HOUSE      (7,  "Full House"),
        FOUR_OF_A_KIND  (8,  "Four of a Kind"),
        STRAIGHT_FLUSH  (9,  "Straight Flush"),
        ROYAL_FLUSH     (10, "Royal Flush");

        private final int    rankValue;
        private final String displayName;

        HandRank(int v, String name) {
            this.rankValue   = v;
            this.displayName = name;
        }

        public int    getRankValue()   { return rankValue; }
        public String getDisplayName() { return displayName; }

        @Override
        public String toString() { return displayName; }
    }

    // ─── El Sonucu (sıralama + tiebreaker) ───────────────────────────────────

    /**
     * HandResult hem el kategorisini hem de tiebreaker değerlerini tutar.
     * compareTo() ile doğrudan karşılaştırılabilir.
     */
    public static class HandResult implements Comparable<HandResult> {
        public final HandRank rank;
        public final int[]    tiebreakers; // Azalan sıralı kicker değerleri

        public HandResult(HandRank rank, int[] tiebreakers) {
            this.rank        = rank;
            this.tiebreakers = tiebreakers;
        }

        @Override
        public int compareTo(HandResult other) {
            // Önce el kategorisini karşılaştır
            int cmp = Integer.compare(this.rank.getRankValue(),
                                      other.rank.getRankValue());
            if (cmp != 0) return cmp;

            // Eşit kategoride tiebreaker'ları sırayla karşılaştır
            int len = Math.min(this.tiebreakers.length, other.tiebreakers.length);
            for (int i = 0; i < len; i++) {
                cmp = Integer.compare(this.tiebreakers[i], other.tiebreakers[i]);
                if (cmp != 0) return cmp;
            }
            return 0;
        }

        @Override
        public String toString() { return rank.getDisplayName(); }
    }

    // ─── Genel API ───────────────────────────────────────────────────────────

    /**
     * 7 karttan (2 hole + 5 community) en iyi 5'li eli bulur.
     * C(7,5) = 21 kombinasyonu değerlendirip en yüksek HandResult'u döndürür.
     */
    public static HandResult evaluateBestHand(List<Card> sevenCards) {
        HandResult best = null;
        for (List<Card> combo : getCombinations(sevenCards, 5)) {
            HandResult result = evaluateFiveCards(combo);
            if (best == null || result.compareTo(best) > 0) {
                best = result;
            }
        }
        return best;
    }

    /** Geriye dönük uyumluluk — yalnızca HandRank döndürür. */
    public static HandRank evaluateHand(List<Card> hand) {
        return evaluateBestHand(hand).rank;
    }

    // ─── 5 Kartlık El Değerlendirme ──────────────────────────────────────────

    private static HandResult evaluateFiveCards(List<Card> hand) {
        // Değerleri As=14 olarak normalleştir, suit sayımı
        Map<Integer, Integer> counts = new TreeMap<>(Collections.reverseOrder());
        Map<String, Integer>  suits  = new HashMap<>();
        List<Integer>         vals   = new ArrayList<>();

        for (Card c : hand) {
            int v = (c.getValue() == 1) ? 14 : c.getValue(); // As → 14
            counts.merge(v, 1, Integer::sum);
            suits.merge(c.getSuit(), 1, Integer::sum);
            vals.add(v);
        }

        vals.sort(Collections.reverseOrder());

        // Flush: bir renkte 5 veya daha fazla kart (7 kartlı değerlendirmede >= 5)
        boolean isFlush    = suits.values().stream().anyMatch(n -> n >= 5);
        int     straightHi = getStraightHigh(vals);
        boolean isStraight = (straightHi > 0);

        // En çok tekrar eden değerleri bul (örn. Dörtlü, Üçlü, Çift...)
        List<Map.Entry<Integer, Integer>> sorted = new ArrayList<>(counts.entrySet());
        sorted.sort((a, b) -> {
            int c1 = b.getValue().compareTo(a.getValue()); // önce sayıya göre azalan
            if (c1 != 0) return c1;
            return b.getKey().compareTo(a.getKey());       // eşit sayıda yüksek değer önce
        });

        int primaryCount = sorted.get(0).getValue();
        int primaryVal   = sorted.get(0).getKey();
        int secondCount  = (sorted.size() > 1) ? sorted.get(1).getValue() : 0;
        int secondVal    = (sorted.size() > 1) ? sorted.get(1).getKey()   : 0;

        // Kickers: primaryVal dışındaki kartlar, azalan sıralı
        List<Integer> kickers = vals.stream()
                .filter(v -> !v.equals(primaryVal))
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());

        // ── Royal Flush ──────────────────────────────────────────────────────
        if (isFlush && isStraight && straightHi == 14) {
            return new HandResult(HandRank.ROYAL_FLUSH, new int[]{14});
        }

        // ── Straight Flush ───────────────────────────────────────────────────
        if (isFlush && isStraight) {
            return new HandResult(HandRank.STRAIGHT_FLUSH, new int[]{straightHi});
        }

        // ── Four of a Kind ───────────────────────────────────────────────────
        if (primaryCount == 4) {
            int kicker = kickers.isEmpty() ? 0 : kickers.get(0);
            return new HandResult(HandRank.FOUR_OF_A_KIND, new int[]{primaryVal, kicker});
        }

        // ── Full House ───────────────────────────────────────────────────────
        if (primaryCount == 3 && secondCount == 2) {
            return new HandResult(HandRank.FULL_HOUSE, new int[]{primaryVal, secondVal});
        }

        // ── Flush ────────────────────────────────────────────────────────────
        if (isFlush) {
            return new HandResult(HandRank.FLUSH,
                    vals.stream().mapToInt(Integer::intValue).toArray());
        }

        // ── Straight ─────────────────────────────────────────────────────────
        if (isStraight) {
            return new HandResult(HandRank.STRAIGHT, new int[]{straightHi});
        }

        // ── Three of a Kind ──────────────────────────────────────────────────
        if (primaryCount == 3) {
            return new HandResult(HandRank.THREE_OF_A_KIND,
                    new int[]{primaryVal,
                               kickers.size() > 0 ? kickers.get(0) : 0,
                               kickers.size() > 1 ? kickers.get(1) : 0});
        }

        // ── Two Pair ─────────────────────────────────────────────────────────
        if (primaryCount == 2 && secondCount == 2) {
            int kicker = vals.stream()
                    .filter(v -> !v.equals(primaryVal) && !v.equals(secondVal))
                    .max(Comparator.naturalOrder())
                    .orElse(0);
            return new HandResult(HandRank.TWO_PAIR,
                    new int[]{primaryVal, secondVal, kicker});
        }

        // ── Pair ─────────────────────────────────────────────────────────────
        if (primaryCount == 2) {
            return new HandResult(HandRank.PAIR,
                    new int[]{primaryVal,
                               kickers.size() > 0 ? kickers.get(0) : 0,
                               kickers.size() > 1 ? kickers.get(1) : 0,
                               kickers.size() > 2 ? kickers.get(2) : 0});
        }

        // ── High Card ────────────────────────────────────────────────────────
        return new HandResult(HandRank.HIGH_CARD,
                vals.stream().mapToInt(Integer::intValue).toArray());
    }

    // ─── Yardımcı: Straight tespiti ──────────────────────────────────────────

    /**
     * Verilen değerler arasında en yüksek straight'in üst kartını döndürür.
     * As hem 14 (yüksek) hem 1 (düşük) olarak değerlendirilir:
     *   A-2-3-4-5 (Wheel) → straightHi = 5
     *   10-J-Q-K-A        → straightHi = 14
     *
     * @return Straight varsa en yüksek kart değeri, yoksa 0
     */
    private static int getStraightHigh(List<Integer> values) {
        Set<Integer> set = new HashSet<>(values);

        // As'ı düşük (1) olarak da ekle
        if (set.contains(14)) set.add(1);

        List<Integer> distinct = new ArrayList<>(set);
        distinct.sort(Collections.reverseOrder());

        for (int high : distinct) {
            boolean straight = true;
            for (int offset = 1; offset < 5; offset++) {
                if (!set.contains(high - offset)) {
                    straight = false;
                    break;
                }
            }
            if (straight) return high;
        }
        return 0;
    }

    // ─── Yardımcı: C(n,k) Kombinasyonları ────────────────────────────────────

    private static List<List<Card>> getCombinations(List<Card> cards, int k) {
        List<List<Card>> result = new ArrayList<>();
        combine(cards, k, 0, new ArrayList<>(), result);
        return result;
    }

    private static void combine(List<Card> cards, int k, int start,
                                List<Card> current, List<List<Card>> result) {
        if (current.size() == k) {
            result.add(new ArrayList<>(current));
            return;
        }
        for (int i = start; i < cards.size(); i++) {
            current.add(cards.get(i));
            combine(cards, k, i + 1, current, result);
            current.remove(current.size() - 1);
        }
    }
}
