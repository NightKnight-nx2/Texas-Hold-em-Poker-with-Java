package Poker;

import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * 52 kartlık standart deste.
 * ArrayDeque kullanılarak kart çekme O(1) karmaşıklığında çalışır
 * (ArrayList.remove(0)'ın O(n) maliyetine karşın).
 */
public class Deck {
    private final Deque<Card> cards;

    private static final String[] NAMES   = {"A", "2", "3", "4", "5", "6", "7",
                                              "8", "9", "10", "J", "Q", "K"};
    private static final String[] SUITS   = {"Spades", "Hearts", "Diamonds", "Clubs"};

    public Deck() {
        List<Card> list = new ArrayList<>(52);
        for (String suit : SUITS) {
            for (int i = 0; i < NAMES.length; i++) {
                list.add(new Card(i + 1, NAMES[i], suit));
            }
        }
        cards = new ArrayDeque<>(list);
    }

    /** Desteyi karıştırır. */
    public void shuffle() {
        List<Card> list = new ArrayList<>(cards);
        Collections.shuffle(list);
        cards.clear();
        cards.addAll(list);
    }

    /**
     * Desteden bir kart çeker (O(1)).
     * @throws IllegalStateException deste boşsa
     */
    public Card drawCard() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("All cards in the deck have been drawn!");
        }
        return cards.poll();
    }

    public int  remainingCards() { return cards.size(); }
    public List<Card> getCards() { return new ArrayList<>(cards); }
}
