package Poker;

/**
 * Bir poker turundaki oyuncu aksiyonunu temsil eder.
 * Statik fabrika metotlarıyla oluşturulur.
 */
public class GameAction {

    public enum Type {
        FOLD, CHECK, CALL, RAISE, ALL_IN
    }

    private final Type type;
    private final int amount; // RAISE için raise miktarı, CALL için call miktarı

    private GameAction(Type type, int amount) {
        this.type = type;
        this.amount = amount;
    }

    public static GameAction fold()              { return new GameAction(Type.FOLD,   0); }
    public static GameAction check()             { return new GameAction(Type.CHECK,  0); }
    public static GameAction call(int amount)    { return new GameAction(Type.CALL,   amount); }
    public static GameAction raise(int amount)   { return new GameAction(Type.RAISE,  amount); }
    public static GameAction allIn(int amount)   { return new GameAction(Type.ALL_IN, amount); }

    public Type getType()   { return type; }
    public int  getAmount() { return amount; }

    @Override
    public String toString() {
        return switch (type) {
            case FOLD   -> "FOLD";
            case CHECK  -> "CHECK";
            case CALL   -> "CALL " + amount;
            case RAISE  -> "RAISE " + amount;
            case ALL_IN -> "ALL-IN " + amount;
        };
    }
}
