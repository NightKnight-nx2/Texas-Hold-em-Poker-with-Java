package Poker;

import java.util.ArrayList;
import java.util.List;

/**
 * Faz 3 — El geçmişi kaydeder.
 * Her elin önemli olaylarını (bahisler, kazanan, el türü) saklar.
 */
public class HandHistory {

    public static class HandRecord {
        public final int    handNumber;
        public final String winner;
        public final String winningHand;
        public final int    potSize;
        public final List<String> events;

        HandRecord(int num, String winner, String hand, int pot, List<String> events) {
            this.handNumber  = num;
            this.winner      = winner;
            this.winningHand = hand;
            this.potSize     = pot;
            this.events      = new ArrayList<>(events);
        }
    }

    private final List<HandRecord>  history = new ArrayList<>();
    private final List<String>      currentEvents = new ArrayList<>();
    private int                     handCounter = 0;

    /** Yeni el başında geçmiş eventlerini temizle. */
    public void startNewHand() {
        handCounter++;
        currentEvents.clear();
    }

    /** El içinde bir olay kaydet (örn. "Ali → RAISE 100"). */
    public void logEvent(String event) {
        currentEvents.add(event);
    }

    /** El sona erdiğinde kaydı tamamla. */
    public void finalizeHand(String winner, String winningHand, int pot) {
        history.add(new HandRecord(handCounter, winner, winningHand, pot, currentEvents));
    }

    /** Son N eli konsola yaz. */
    public void displayLastHands(int n) {
        System.out.println("\n  ━━━ Last " + n + " Hands History ━━━");
        int start = Math.max(0, history.size() - n);
        for (int i = start; i < history.size(); i++) {
            HandRecord r = history.get(i);
            System.out.printf("  Hand #%d → Winner: %-12s (%s) | Pot: %d%n",
                    r.handNumber, r.winner, r.winningHand, r.potSize);
        }
    }

    public List<HandRecord> getHistory()    { return history; }
    public int              getHandCount()  { return handCounter; }
}
