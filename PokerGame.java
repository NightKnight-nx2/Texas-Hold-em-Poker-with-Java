package Poker;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Texas Hold'em Poker oyun motoru.
 *
 * Faz 4 (GUI) özellikleri:
 *  - Scanner bağımlılığı tamamen kaldırıldı.
 *  - Event-Driven yapıya (GameUIListener ve HumanActionCallback) geçildi.
 *  - Oyun durumu güncellemeleri arayüze anında yansıtılır.
 */
public class PokerGame {

    private static final int BLIND_INCREASE_INTERVAL = 5;

    // ─── Durum ───────────────────────────────────────────────────────────────
    private Deck          deck;
    private List<Card>    tableCards;
    private int           pot;
    private int           dealerIndex;
    private int           smallBlind;
    private int           bigBlind;

    private final List<Player>         players;
    private final Statistics           statistics;
    private final HandHistory          handHistory;
    private       int                  totalHandsPlayed;

    // ─── GUI İletişimi ───────────────────────────────────────────────────────
    private GameUIListener       uiListener;
    private HumanActionCallback  actionCallback;

    public PokerGame(List<Player> players, int initialSmallBlind) {
        this.players     = players;
        this.smallBlind  = initialSmallBlind;
        this.bigBlind    = initialSmallBlind * 2;
        this.dealerIndex = players.size() - 1; // İlk elde dealer son oyuncu
        this.statistics  = new Statistics();
        this.handHistory = new HandHistory();
        this.tableCards  = new ArrayList<>();
    }

    public void setCallbacks(GameUIListener uiListener, HumanActionCallback actionCallback) {
        this.uiListener     = uiListener;
        this.actionCallback = actionCallback;
    }

    private void log(String msg) {
        System.out.println(msg); // Konsol logu
        if (uiListener != null) {
            uiListener.onLogMessage(msg);
        }
    }

    private void notifyStateChanged() {
        if (uiListener != null) {
            uiListener.onStateChanged();
        }
    }

    // ─── Ana Oyun Döngüsü ────────────────────────────────────────────────────

    public void playSession() {
        log("╔══════════════════════════════════════════════╗");
        log("║      🃏   TEXAS HOLD'EM POKER   🃏            ║");
        log("╚══════════════════════════════════════════════╝");
        log("  Small Blind: " + smallBlind + " | Big Blind: " + bigBlind);
        notifyStateChanged();

        while (true) {
            Player human = getHumanPlayer();
            if (human != null && human.getChips() <= 0) {
                log("\n  💸 You are out of chips! Game over.");
                if (uiListener != null) uiListener.onGameOver("You are out of chips! Game over.");
                break;
            }

            long activePlayers = players.stream().filter(p -> p.getChips() > 0).count();
            if (activePlayers <= 1) {
                String winnerName = players.stream()
                        .filter(p -> p.getChips() > 0)
                        .map(Player::getName)
                        .findFirst().orElse("?");
                log("\n  🏆 All opponents eliminated! Tournament winner: " + winnerName);
                if (uiListener != null) uiListener.onGameOver("All opponents eliminated! Tournament winner: " + winnerName);
                break;
            }

            playHand();
            totalHandsPlayed++;

            if (totalHandsPlayed % BLIND_INCREASE_INTERVAL == 0) {
                smallBlind = (int)(smallBlind * 1.5);
                bigBlind   = smallBlind * 2;
                log("\n  ⬆️ Blinds increased! SB: " + smallBlind + " | BB: " + bigBlind);
            }

            notifyStateChanged();
            
            boolean continueGame = true;
            if (uiListener != null) {
                continueGame = uiListener.onAskNewHand();
            } else {
                continueGame = false; // Scanner yoksa ve uiListener yoksa çık
            }
            
            if (!continueGame) break;
        }

        statistics.display();
    }

    // ─── Tek El Oynama ───────────────────────────────────────────────────────

    private void playHand() {
        deck       = new Deck();
        deck.shuffle();
        tableCards = new ArrayList<>();
        pot        = 0;

        for (Player p : players) {
            p.resetForNewRound();
            if (p.getChips() <= 0) p.fold();
        }

        statistics.incrementHands();
        handHistory.startNewHand();

        dealerIndex = nextWithChips(dealerIndex);
        log("\n" + "═".repeat(40));
        log("  NEW HAND #" + (totalHandsPlayed + 1) + " | Dealer: " + players.get(dealerIndex).getName());
        log("═".repeat(40));
        
        notifyStateChanged();

        int sbIdx = nextWithChips(dealerIndex);
        int bbIdx = nextWithChips(sbIdx);
        postBlinds(sbIdx, bbIdx);

        dealHoleCards();
        notifyStateChanged();

        log("\n  ━━━ PRE-FLOP BETTING ROUND ━━━");
        int startIdx = nextWithChips(bbIdx);
        doBettingRound(startIdx, bigBlind);
        if (countActive() <= 1) { awardPots(); return; }

        deck.drawCard(); // burn
        tableCards.add(deck.drawCard());
        tableCards.add(deck.drawCard());
        tableCards.add(deck.drawCard());
        log("\n  ━━━ FLOP ━━━");
        notifyStateChanged();
        resetBets();
        doBettingRound(nextWithChips(dealerIndex), 0);
        if (countActive() <= 1) { awardPots(); return; }

        deck.drawCard(); // burn
        tableCards.add(deck.drawCard());
        log("\n  ━━━ TURN ━━━");
        notifyStateChanged();
        resetBets();
        doBettingRound(nextWithChips(dealerIndex), 0);
        if (countActive() <= 1) { awardPots(); return; }

        deck.drawCard(); // burn
        tableCards.add(deck.drawCard());
        log("\n  ━━━ RIVER ━━━");
        notifyStateChanged();
        resetBets();
        doBettingRound(nextWithChips(dealerIndex), 0);
        if (countActive() <= 1) { awardPots(); return; }

        showdown();
    }

    private void postBlinds(int sbIdx, int bbIdx) {
        Player sb = players.get(sbIdx);
        Player bb = players.get(bbIdx);

        int sbAmt = Math.min(smallBlind, sb.getChips());
        int bbAmt = Math.min(bigBlind,   bb.getChips());

        sb.bet(sbAmt);
        bb.bet(bbAmt);
        pot += sbAmt + bbAmt;

        log("  " + sb.getName() + " → Small Blind: " + sbAmt);
        log("  " + bb.getName() + " → Big Blind:  " + bbAmt);
        notifyStateChanged();
    }

    private void dealHoleCards() {
        log("  🃏 Dealing cards...");
        for (int i = 0; i < 2; i++) {
            for (Player p : players) {
                if (!p.isFolded()) p.addCard(deck.drawCard());
            }
        }
    }

    private void doBettingRound(int startIdx, int highBet) {
        int n = players.size();
        boolean[] hasActed = new boolean[n];

        for (int i = 0; i < n; i++) {
            Player p = players.get(i);
            if (p.isFolded() || p.getChips() == 0) hasActed[i] = true;
        }

        int index = startIdx % n;
        int safeLimit = n * (n + 2);

        for (int iter = 0; iter < safeLimit; iter++) {
            if (isRoundComplete(hasActed, highBet) || countActive() <= 1) break;

            Player cur = players.get(index);

            if (!cur.isFolded() && !cur.isAllIn() && cur.getChips() > 0) {
                int callAmt = Math.max(0, highBet - cur.getCurrentBet());
                
                notifyStateChanged();
                
                GameAction action = getPlayerAction(cur, callAmt, highBet);
                hasActed[index] = true;

                switch (action.getType()) {
                    case FOLD -> {
                        cur.fold();
                        String msg = "  " + cur.getName() + " → FOLD";
                        log(msg);
                        handHistory.logEvent(msg);
                    }
                    case CHECK -> {
                        String msg = "  " + cur.getName() + " → CHECK";
                        log(msg);
                        handHistory.logEvent(msg);
                    }
                    case CALL -> {
                        int actual = Math.min(callAmt, cur.getChips());
                        cur.bet(actual);
                        pot += actual;
                        String tag = cur.isAllIn() ? " (ALL-IN)" : "";
                        String msg = "  " + cur.getName() + " → CALL " + actual + tag;
                        log(msg);
                        handHistory.logEvent(msg);
                    }
                    case RAISE -> {
                        int totalAdd = callAmt + action.getAmount();
                        int actual   = Math.min(totalAdd, cur.getChips());
                        cur.bet(actual);
                        pot    += actual;
                        highBet = Math.max(highBet, cur.getCurrentBet());
                        Arrays.fill(hasActed, false);
                        hasActed[index] = true;
                        markFoldedAllin(hasActed);
                        String tag = cur.isAllIn() ? " (ALL-IN)" : "";
                        String msg = "  " + cur.getName() + " → RAISE → " + cur.getCurrentBet() + tag;
                        log(msg);
                        handHistory.logEvent(msg);
                    }
                    case ALL_IN -> {
                        int allInAmt = cur.getChips();
                        cur.bet(allInAmt);
                        pot += allInAmt;
                        if (cur.getCurrentBet() > highBet) {
                            highBet = cur.getCurrentBet();
                            Arrays.fill(hasActed, false);
                            hasActed[index] = true;
                            markFoldedAllin(hasActed);
                        }
                        String msg = "  " + cur.getName() + " → ALL-IN! (" + allInAmt + ")";
                        log(msg);
                        handHistory.logEvent(msg);
                    }
                }
                notifyStateChanged();
                
                // Kısa bir bekleme ekleyelim ki GUI'de olaylar anında olup bitmesin (göz takip edebilsin)
                if (!cur.isHuman()) {
                    try { Thread.sleep(600); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                }
                
            } else {
                hasActed[index] = true;
            }

            index = (index + 1) % n;
        }
    }

    private void markFoldedAllin(boolean[] hasActed) {
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            if (p.isFolded() || p.getChips() == 0) hasActed[i] = true;
        }
    }

    private boolean isRoundComplete(boolean[] hasActed, int highBet) {
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            if (p.isFolded() || p.isAllIn() || p.getChips() == 0) continue;
            if (!hasActed[i] || p.getCurrentBet() < highBet) return false;
        }
        return true;
    }

    private GameAction getPlayerAction(Player player, int callAmount, int highBet) {
        if (player instanceof AIPlayer ai) {
            GameAction action = ai.decideAction(tableCards, callAmount, pot, bigBlind);
            if (action.getType() == GameAction.Type.CHECK && callAmount > 0) {
                return GameAction.call(callAmount);
            }
            if (action.getType() == GameAction.Type.RAISE) {
                int needed = callAmount + action.getAmount();
                if (needed >= player.getChips()) {
                    return GameAction.allIn(player.getChips());
                }
            }
            return action;
        }
        
        // İnsan oyuncu için GUI'yi bekle
        if (actionCallback != null) {
            return actionCallback.requestAction(player, callAmount, bigBlind);
        }
        return GameAction.fold(); // Fallback
    }

    private void showdown() {
        log("\n  ━━━ SHOWDOWN ━━━");

        List<Player> contenders = players.stream()
                .filter(p -> !p.isFolded())
                .collect(Collectors.toList());

        for (Player p : contenders) {
            List<Card> combined = new ArrayList<>(p.getHand());
            combined.addAll(tableCards);
            PokerHandEvaluator.HandResult result = PokerHandEvaluator.evaluateBestHand(combined);
            p.setHandResult(result);
            log("  " + p.getName() + ": " + p.getHand() + " → " + result.rank.getDisplayName());
        }

        distributePots(contenders);
        notifyStateChanged();
    }

    private void distributePots(List<Player> contenders) {
        List<Player> allPlayers = new ArrayList<>(players);
        allPlayers.sort(Comparator.comparingInt(Player::getTotalContributed));

        int remaining = pot;
        int previousLevel = 0;
        List<Player> eligiblePool = new ArrayList<>(contenders);

        while (remaining > 0 && !eligiblePool.isEmpty()) {
            int minContrib = eligiblePool.stream()
                    .mapToInt(Player::getTotalContributed)
                    .min()
                    .orElse(remaining);

            int levelContrib = minContrib - previousLevel;
            int layerPot = 0;
            for (Player p : allPlayers) {
                layerPot += Math.min(p.getTotalContributed() - previousLevel, levelContrib);
            }
            layerPot = Math.min(layerPot, remaining);

            Player winner = findBestHand(eligiblePool);
            if (winner != null && layerPot > 0) {
                winner.receiveChips(layerPot);
                remaining -= layerPot;
                log("\n  🏆 " + winner.getName() + " → +" + layerPot + " chip");

                Player human = getHumanPlayer();
                if (human != null) {
                    if (winner == human) {
                        String handName = winner.getHandResult() != null ? winner.getHandResult().rank.getDisplayName() : "?";
                        statistics.recordWin(layerPot, handName, human.getChips());
                    } else {
                        statistics.recordLoss(human.getChips());
                    }
                }

                handHistory.logEvent("Winner: " + winner.getName() + " +" + layerPot);
                handHistory.finalizeHand(winner.getName(), winner.getHandResult() != null ? winner.getHandResult().rank.getDisplayName() : "?", layerPot);
            }

            previousLevel = minContrib;
            final int levelSnapshot = previousLevel;
            eligiblePool.removeIf(p -> p.getTotalContributed() <= levelSnapshot);

            if (layerPot == 0) break;
        }

        pot = 0;
    }

    private Player awardPots() {
        List<Player> remaining = players.stream().filter(p -> !p.isFolded()).collect(Collectors.toList());

        if (remaining.size() == 1) {
            Player winner = remaining.get(0);
            log("\n  🏆 " + winner.getName() + " → +" + pot + " chip (others folded)");
            winner.receiveChips(pot);
            handHistory.logEvent("Winner: " + winner.getName() + " (won by fold) +" + pot);
            handHistory.finalizeHand(winner.getName(), "Won by fold", pot);

            Player human = getHumanPlayer();
            if (human != null) {
                if (winner == human) statistics.recordWin(pot, "Won by fold", human.getChips());
                else                 statistics.recordLoss(human.getChips());
            }

            pot = 0;
            notifyStateChanged();
            return winner;
        }
        showdown();
        return null;
    }

    private Player findBestHand(List<Player> candidates) {
        Player best = null;
        PokerHandEvaluator.HandResult bestResult = null;

        for (Player p : candidates) {
            PokerHandEvaluator.HandResult r = p.getHandResult();
            if (r == null) {
                List<Card> combined = new ArrayList<>(p.getHand());
                combined.addAll(tableCards);
                r = PokerHandEvaluator.evaluateBestHand(combined);
                p.setHandResult(r);
            }
            if (bestResult == null || r.compareTo(bestResult) > 0) {
                bestResult = r;
                best = p;
            }
        }
        return best;
    }

    private int countActive() { return (int) players.stream().filter(p -> !p.isFolded()).count(); }
    private void resetBets() { players.forEach(p -> p.setCurrentBet(0)); }
    
    private int nextWithChips(int from) {
        int n = players.size();
        for (int i = 1; i <= n; i++) {
            int idx = (from + i) % n;
            if (players.get(idx).getChips() > 0) return idx;
        }
        return (from + 1) % n;
    }

    // ─── Getter ──────────────────────────────────────────────────────────────
    public Player getHumanPlayer() { return players.stream().filter(Player::isHuman).findFirst().orElse(null); }
    public List<Player> getPlayers() { return players; }
    public List<Card> getTableCards() { return tableCards; }
    public int getPot() { return pot; }
}
