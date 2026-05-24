package Poker;

import java.util.List;
import java.util.Random;

/**
 * Bilgisayar kontrollü AI oyuncusu.
 *
 * Karar mekanizması:
 *  1. El gücü hesapla (hole cards veya kombinasyon)
 *  2. Pot odds değerlendir
 *  3. Bluff şansı uygula (zorluk seviyesine göre)
 *  4. El gücüne ve çağrı miktarına göre aksiyon seç
 */
public class AIPlayer extends Player {

    public enum AIDifficulty { EASY, MEDIUM, HARD }

    private final AIDifficulty difficulty;
    private final Random       rng = new Random();

    public AIPlayer(String name, int startingChips, AIDifficulty difficulty) {
        super(name, false, startingChips);
        this.difficulty = difficulty;
    }

    /**
     * Mevcut duruma göre bir GameAction kararı verir.
     *
     * @param tableCards  Masadaki community kartlar (pre-flop'ta boş olabilir)
     * @param callAmount  Çağırmak için gereken ek chip miktarı
     * @param pot         Mevcut toplam pot
     * @param minRaise    Minimum raise miktarı
     */
    public GameAction decideAction(List<Card> tableCards, int callAmount, int pot, int minRaise) {
        int    strength = evaluateStrength(tableCards); // 1–10
        double potOdds  = (pot > 0 && callAmount > 0)
                          ? (double) callAmount / (pot + callAmount)
                          : 0.0;
        double equity   = strengthToEquity(strength);  // tahmini kazanma olasılığı

        // ── Bluff Kararı ─────────────────────────────────────────────────────
        if (callAmount > 0 && rng.nextDouble() < bluffChance()) {
            // Semi-bluff: raise yap
            int raiseAmt = minRaise + rng.nextInt(Math.max(1, minRaise));
            if (raiseAmt <= getChips()) {
                return GameAction.raise(raiseAmt);
            }
        }

        // ── Pozisyon bazlı agresiflik katsayısı ──────────────────────────────
        double aggression = switch (difficulty) {
            case EASY   -> 0.6;
            case MEDIUM -> 1.0;
            case HARD   -> 1.4;
        };

        // ── Ana Karar Ağacı ──────────────────────────────────────────────────
        if (strength >= 9) {
            // Monster el (Straight Flush, Royal Flush, Four of a Kind, Full House)
            if (callAmount == 0) {
                int raiseAmt = (int) (pot * 0.75 * aggression);
                raiseAmt = Math.max(minRaise, Math.min(raiseAmt, getChips()));
                return GameAction.raise(raiseAmt);
            }
            // Yükseltme yapılmış — re-raise veya call
            if (rng.nextDouble() < 0.65 * aggression) {
                int raiseAmt = Math.max(minRaise, Math.min(callAmount * 2, getChips() - callAmount));
                if (raiseAmt > 0 && callAmount + raiseAmt <= getChips())
                    return GameAction.raise(raiseAmt);
            }
            return callAmount <= getChips() ? GameAction.call(callAmount) : GameAction.allIn(getChips());

        } else if (strength >= 7) {
            // Güçlü el (Flush, Straight, Three of a Kind)
            if (callAmount == 0) {
                if (rng.nextDouble() < 0.55 * aggression) {
                    int raiseAmt = Math.max(minRaise, Math.min(pot / 2, getChips()));
                    return GameAction.raise(raiseAmt);
                }
                return GameAction.check();
            }
            // Pot odds iyi mi?
            if (equity > potOdds + 0.1) {
                if (callAmount <= getChips() / 3) return GameAction.call(callAmount);
            }
            return callAmount <= getChips() / 5 ? GameAction.call(callAmount) : GameAction.fold();

        } else if (strength >= 5) {
            // Orta el (Two Pair, Pair)
            if (callAmount == 0) return GameAction.check();
            if (equity > potOdds && callAmount <= getChips() / 8) {
                return GameAction.call(callAmount);
            }
            return GameAction.fold();

        } else {
            // Zayıf el (High Card veya düşük Pair)
            if (callAmount == 0) return GameAction.check();
            if (callAmount <= getChips() / 15 && rng.nextDouble() < 0.25) {
                return GameAction.call(callAmount); // küçük spekülatif call
            }
            return GameAction.fold();
        }
    }

    // ─── El Gücü Hesaplama ────────────────────────────────────────────────────

    /**
     * El gücünü 1–10 arasında bir tam sayı olarak döndürür.
     * Pre-flop'ta hole card analizine, post-flop'ta tam el değerlendirmesine dayanır.
     */
    private int evaluateStrength(List<Card> tableCards) {
        if (getHand().isEmpty()) return 1;

        if (tableCards.isEmpty()) {
            // Pre-flop: sadece hole card analizi
            return evaluateHoleCards();
        }

        List<Card> combined = new java.util.ArrayList<>(getHand());
        combined.addAll(tableCards);

        if (combined.size() < 5) {
            // Flop'un ilk 2 kartı gibi eksik kombinasyon — hole card analizine dön
            return evaluateHoleCards();
        }

        PokerHandEvaluator.HandResult result = PokerHandEvaluator.evaluateBestHand(combined);
        return result.rank.getRankValue();
    }

    /**
     * Pre-flop hole card değerlendirmesi.
     * Çift, konnektör, suited, yüksek kart gibi faktörlere bakılır.
     */
    private int evaluateHoleCards() {
        List<Card> h = getHand();
        if (h.size() < 2) return 1;

        int v1 = (h.get(0).getValue() == 1) ? 14 : h.get(0).getValue();
        int v2 = (h.get(1).getValue() == 1) ? 14 : h.get(1).getValue();
        boolean suited  = h.get(0).getSuit().equals(h.get(1).getSuit());
        boolean isPair  = (v1 == v2);
        int     highVal = Math.max(v1, v2);
        int     lowVal  = Math.min(v1, v2);

        int score;
        if (isPair) {
            // Pocket pair
            score = highVal >= 11 ? 9 : highVal >= 8 ? 7 : 5;
        } else {
            // Konnektör ve high card analizi
            score = highVal >= 13 ? 5 : highVal >= 10 ? 4 : 2;
            if (suited)             score++;    // suited bonus
            if (highVal - lowVal <= 3) score++; // connector bonus
        }
        return Math.min(Math.max(score, 1), 10);
    }

    // ─── Yardımcı ─────────────────────────────────────────────────────────────

    private double strengthToEquity(int strength) {
        // Basit lineer dönüşüm: güç 1→%10, güç 10→%90
        return 0.10 + (strength - 1) * (0.80 / 9.0);
    }

    private double bluffChance() {
        return switch (difficulty) {
            case EASY   -> 0.02;
            case MEDIUM -> 0.08;
            case HARD   -> 0.15;
        };
    }

    public AIDifficulty getDifficulty() { return difficulty; }
}
