package Poker;

/**
 * Bir oyun kartını temsil eder.
 * Değer 1–13 arasında (As=1, ..., Kral=13).
 */
public class Card {
    private final int    value;  // 1=As, 2-10=Sayılar, 11=J, 12=Q, 13=K
    private final String name;
    private final String suit;   // "Spades", "Hearts", "Diamonds", "Clubs"

    public Card(int value, String name, String suit) {
        this.value = value;
        this.name  = name;
        this.suit  = suit;
    }

    public int    getValue() { return value; }
    public String getName()  { return name; }
    public String getSuit()  { return suit; }

    /** Geriye dönük uyumluluk için — eski kod getSymbol() kullanıyordu. */
    public String getSymbol() { return getSuitIcon(); }

    /** Rengi Unicode sembol olarak döndürür (♠ ♥ ♦ ♣). */
    public String getSuitIcon() {
        return switch (suit) {
            case "Spades"   -> "♠";
            case "Hearts"   -> "♥";
            case "Diamonds" -> "♦";
            case "Clubs"    -> "♣";
            default         -> suit;
        };
    }

    @Override
    public String toString() {
        return name + getSuitIcon();
    }
}
