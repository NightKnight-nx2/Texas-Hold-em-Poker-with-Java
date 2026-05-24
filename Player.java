package Poker;

import java.util.ArrayList;
import java.util.List;

/**
 * Bir poker oyuncusunu temsil eder.
 * Hem insan hem de AI oyuncular bu sınıfı miras alabilir.
 */
public class Player {
    private final String  name;
    private final boolean human;

    // El durumu (her tur sıfırlanır)
    private List<Card>  hand;
    private boolean     folded;
    private boolean     allIn;

    // Bahis durumu
    private int chips;
    private int currentBet;      // Bu turdaki bahis miktarı
    private int totalContributed; // Bu elde toplam koyulan miktar (side pot için)

    // Değerlendirme sonucu
    private PokerHandEvaluator.HandResult handResult;

    public Player(String name, boolean human, int startingChips) {
        this.name   = name;
        this.human  = human;
        this.chips  = startingChips;
        this.hand   = new ArrayList<>();
    }

    // ─── Kart Yönetimi ───────────────────────────────────────────────────────

    public void addCard(Card card) {
        hand.add(card);
    }

    // ─── Bahis İşlemleri ─────────────────────────────────────────────────────

    /**
     * Oyuncudan belirtilen miktarı bahis olarak keser.
     * Chip'leri yetmiyorsa tamamını koyar ve all-in yapar.
     *
     * @return true → All-In oldu, false → normal bahis
     */
    public boolean bet(int amount) {
        int actual = Math.min(amount, chips);
        chips            -= actual;
        currentBet       += actual;
        totalContributed += actual;
        if (chips == 0) {
            allIn = true;
        }
        return allIn;
    }

    /** Kazanılan pot'u oyuncuya ekle. */
    public void receiveChips(int amount) {
        chips += amount;
    }

    /** Oyuncuyu fold yaptır. */
    public void fold() { folded = true; }

    // ─── Tur Sıfırlama ───────────────────────────────────────────────────────

    /** Her yeni el başında çağrılır. Chip'ler korunur. */
    public void resetForNewRound() {
        hand             = new ArrayList<>();
        folded           = false;
        allIn            = false;
        currentBet       = 0;
        totalContributed = 0;
        handResult       = null;
    }

    // ─── Durum Sorguları ─────────────────────────────────────────────────────

    public boolean isFolded()  { return folded; }
    public boolean isAllIn()   { return allIn; }
    public boolean isHuman()   { return human; }

    /** Aktif: fold yapmamış ve all-in değil (hareket edebilir). */
    public boolean isActive()  { return !folded && !allIn && chips > 0; }

    // ─── Getter / Setter ─────────────────────────────────────────────────────

    public String             getName()            { return name; }
    public int                getChips()           { return chips; }
    public int                getCurrentBet()      { return currentBet; }
    public void               setCurrentBet(int b) { currentBet = b; }
    public int                getTotalContributed(){ return totalContributed; }
    public List<Card>         getHand()            { return hand; }
    public PokerHandEvaluator.HandResult getHandResult() { return handResult; }
    public void               setHandResult(PokerHandEvaluator.HandResult r) { handResult = r; }

    // ─── Görüntüleme ─────────────────────────────────────────────────────────

    public void showHand() {
        System.out.print("  " + name + ": ");
        for (Card c : hand) {
            System.out.print("[" + c + "] ");
        }
        if (handResult != null) {
            System.out.print(" → " + handResult.rank.getDisplayName());
        }
        System.out.println();
    }
}
