package Poker;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.List;

/**
 * Poker oyununun grafiksel arayüzü.
 * Arayüz EDT'de (Event Dispatch Thread) çalışırken, oyun motoru arkaplan
 * thread'inde çalışır. İnsan hamlesi gerektiğinde actionQueue ile beklenir.
 */
public class PokerGUI extends JFrame implements GameUIListener, HumanActionCallback {

    private final PokerGame game;

    // UI Bileşenleri
    private JTextArea logArea;
    private JPanel tablePanel;
    private JPanel centerPanel;
    private JLabel potLabel;
    
    private JPanel[] playerPanels;
    private JLabel[] playerLabels;
    private JPanel[] playerCardPanels;

    // Kontroller
    private JButton btnFold, btnCheck, btnCall, btnRaise, btnAllIn;
    private JTextField txtRaiseAmount;

    // İnsan hamlesi bekleme kuyruğu
    private final BlockingQueue<GameAction> actionQueue = new ArrayBlockingQueue<>(1);

    public PokerGUI(PokerGame game) {
        this.game = game;
        this.game.setCallbacks(this, this);
        
        setTitle("Texas Hold'em Poker");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        initUI();
    }

    private void initUI() {
        // ─── Log Paneli (Sağ Taraf) ─────────────────────────────
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setPreferredSize(new Dimension(300, 0));
        add(scrollPane, BorderLayout.EAST);

        // ─── Ana Oyun Alanı (Orta) ──────────────────────────────
        centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(30, 100, 50)); // Masa yeşili
        add(centerPanel, BorderLayout.CENTER);

        // Masa Kartları ve Pot
        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setOpaque(false);
        
        tablePanel = new JPanel(new FlowLayout());
        tablePanel.setOpaque(false);
        
        potLabel = new JLabel("Pot: 0", SwingConstants.CENTER);
        potLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        potLabel.setForeground(Color.YELLOW);
        
        tableWrapper.add(potLabel, BorderLayout.NORTH);
        tableWrapper.add(tablePanel, BorderLayout.CENTER);
        centerPanel.add(tableWrapper, BorderLayout.CENTER);

        // ─── Oyuncular ──────────────────────────────────────────
        List<Player> players = game.getPlayers();
        int n = players.size();
        playerPanels = new JPanel[n];
        playerLabels = new JLabel[n];
        playerCardPanels = new JPanel[n];

        for (int i = 0; i < n; i++) {
            Player p = players.get(i);
            JPanel pPanel = new JPanel(new BorderLayout());
            pPanel.setOpaque(false);
            
            JLabel pLabel = new JLabel("<html><center>" + p.getName() + "<br>Chips: " + p.getChips() + "</center></html>", SwingConstants.CENTER);
            pLabel.setForeground(Color.WHITE);
            pLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
            
            JPanel cPanel = new JPanel(new FlowLayout());
            cPanel.setOpaque(false);

            pPanel.add(pLabel, BorderLayout.NORTH);
            pPanel.add(cPanel, BorderLayout.CENTER);

            playerPanels[i] = pPanel;
            playerLabels[i] = pLabel;
            playerCardPanels[i] = cPanel;

            // Basit yerleşim: 0 (insan) aşağı, 1 sol, 2 üst, 3 sağ
            if (p.isHuman()) {
                // Altta kontrollerle birlikte
            } else if (i == 1) {
                centerPanel.add(pPanel, BorderLayout.WEST);
            } else if (i == 2) {
                centerPanel.add(pPanel, BorderLayout.NORTH);
            } else if (i == 3) {
                centerPanel.add(pPanel, BorderLayout.EAST);
            }
        }

        // ─── Alt Panel (İnsan Oyuncu + Kontroller) ──────────────
        JPanel bottomWrapper = new JPanel(new BorderLayout());
        bottomWrapper.setBackground(new Color(40, 40, 40));

        // Oyuncu Kartları
        Player human = game.getHumanPlayer();
        if (human != null) {
            int hIdx = players.indexOf(human);
            bottomWrapper.add(playerPanels[hIdx], BorderLayout.WEST);
        }

        // Kontroller
        JPanel controlPanel = new JPanel(new FlowLayout());
        controlPanel.setOpaque(false);

        btnFold = new JButton("Fold");
        btnCheck = new JButton("Check");
        btnCall = new JButton("Call");
        btnRaise = new JButton("Raise");
        btnAllIn = new JButton("All-In");
        txtRaiseAmount = new JTextField(5);

        // Stil
        Font btnFont = new Font("SansSerif", Font.BOLD, 14);
        for (JButton b : new JButton[]{btnFold, btnCheck, btnCall, btnRaise, btnAllIn}) {
            b.setFont(btnFont);
            b.setEnabled(false); // Oyun sırası gelene kadar devre dışı
            controlPanel.add(b);
        }
        controlPanel.add(new JLabel(" "));
        controlPanel.add(txtRaiseAmount);

        bottomWrapper.add(controlPanel, BorderLayout.CENTER);
        centerPanel.add(bottomWrapper, BorderLayout.SOUTH);

        // ─── Buton Olayları ─────────────────────────────────────
        btnFold.addActionListener(e -> sendAction(GameAction.fold()));
        btnCheck.addActionListener(e -> sendAction(GameAction.check()));
        btnCall.addActionListener(e -> {
            try {
                // Son bilinen callAmount'u actionQueue'dan önce kaydedebilirdik, 
                // ama doğrudan requestAction içinde buton aksiyonu tanımlamak yerine
                // sınıf düzeyinde bir callAmount tutabiliriz.
                // Burada basitçe call miktarını parseInt yapmaya gerek yok çünkü GameAction.call(amount)
                // kısmı için amount'u listener içindeki geçici değişkenden almalıyız.
                // Çözüm: Buton eventleri sadece kuyruğa string/komut atsın,
                // veya buton listener'ları requestAction içinde dinamik atansın.
            } catch (Exception ex) {}
        });
    }

    // Seçilen aksiyonu kuyruğa atıp arkaplan thread'ini uyandırır
    private void sendAction(GameAction action) {
        setControlsEnabled(false);
        actionQueue.offer(action);
    }

    private void setControlsEnabled(boolean enabled) {
        btnFold.setEnabled(enabled);
        btnCheck.setEnabled(enabled);
        btnCall.setEnabled(enabled);
        btnRaise.setEnabled(enabled);
        btnAllIn.setEnabled(enabled);
        txtRaiseAmount.setEnabled(enabled);
    }

    // ─── GameUIListener Metotları (Arkaplan Thread'inden çağrılır) ──

    @Override
    public void onLogMessage(String msg) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(msg + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    @Override
    public void onStateChanged() {
        SwingUtilities.invokeLater(() -> {
            // Pot güncelle
            potLabel.setText("Pot: " + game.getPot());

            // Masa kartlarını güncelle
            tablePanel.removeAll();
            for (Card c : game.getTableCards()) {
                tablePanel.add(new CardUI(c, false));
            }
            tablePanel.revalidate();
            tablePanel.repaint();

            // Oyuncu durumlarını güncelle
            List<Player> players = game.getPlayers();
            for (int i = 0; i < players.size(); i++) {
                Player p = players.get(i);
                
                String statusText = p.isFolded() ? "<font color='red'>FOLD</font>" : 
                                    p.isAllIn() ? "<font color='yellow'>ALL-IN</font>" : 
                                    "Bet: " + p.getCurrentBet();
                                    
                String handInfo = p.getHandResult() != null ? "<br><font color='yellow'>" + p.getHandResult().rank.getDisplayName() + "</font>" : "";

                playerLabels[i].setText("<html><center><b>" + p.getName() + "</b><br>Chips: " + p.getChips() + "<br>" + statusText + handInfo + "</center></html>");

                // Kartları çiz
                JPanel cPanel = playerCardPanels[i];
                cPanel.removeAll();
                if (!p.isFolded() && !p.getHand().isEmpty()) {
                    boolean showCards = p.isHuman() || game.getTableCards().size() >= 5 || p.getHandResult() != null;
                    for (Card c : p.getHand()) {
                        cPanel.add(new CardUI(c, !showCards)); // Rakiplerin kartlarını showdown'a kadar gizle
                    }
                }
                cPanel.revalidate();
                cPanel.repaint();
            }
        });
    }

    @Override
    public boolean onAskNewHand() {
        // Bloklayan bir JOptionPane göster (Bu arkaplan thread'inde çağrılır, EDT'de göstermek lazım)
        int[] result = new int[1];
        try {
            SwingUtilities.invokeAndWait(() -> {
                result[0] = JOptionPane.showConfirmDialog(
                        this, "Start a new hand?", "New Hand", JOptionPane.YES_NO_OPTION
                );
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result[0] == JOptionPane.YES_OPTION;
    }

    @Override
    public void onGameOver(String message) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this, message, "Game Over", JOptionPane.INFORMATION_MESSAGE);
            System.exit(0);
        });
    }

    // ─── HumanActionCallback Metodu ─────────────────────────────────────────

    @Override
    public GameAction requestAction(Player player, int callAmount, int minRaise) {
        // Dinamik olarak buton eventlerini güncellememiz gerek.
        // Mevcut listener'ları temizlemek yerine aksiyonları burada atayalım.
        // Ama en temizi: butonlar her seferinde eylemi gerçekleştirecek şekilde kuyruğa obje atar.
        
        // Önce eski event listenerları temizleyelim
        for (var al : btnCall.getActionListeners()) btnCall.removeActionListener(al);
        for (var al : btnRaise.getActionListeners()) btnRaise.removeActionListener(al);
        for (var al : btnAllIn.getActionListeners()) btnAllIn.removeActionListener(al);
        for (var al : btnFold.getActionListeners()) btnFold.removeActionListener(al);
        for (var al : btnCheck.getActionListeners()) btnCheck.removeActionListener(al);

        // Yeni Listener'lar
        btnFold.addActionListener(e -> sendAction(GameAction.fold()));
        
        if (callAmount == 0) {
            btnCheck.addActionListener(e -> sendAction(GameAction.check()));
            btnCall.addActionListener(e -> sendAction(GameAction.check())); // Check butonu mantığı
        } else {
            btnCheck.addActionListener(e -> {
                // Geçersiz
            });
            btnCall.addActionListener(e -> sendAction(GameAction.call(callAmount)));
        }

        btnRaise.addActionListener(e -> {
            try {
                int amount = Integer.parseInt(txtRaiseAmount.getText().trim());
                if (amount >= minRaise) {
                    if (amount + callAmount >= player.getChips()) {
                        sendAction(GameAction.allIn(player.getChips()));
                    } else {
                        sendAction(GameAction.raise(amount));
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Minimum raise: " + minRaise);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number.");
            }
        });

        btnAllIn.addActionListener(e -> sendAction(GameAction.allIn(player.getChips())));

        // GUI'yi güncelle ve aktif et
        SwingUtilities.invokeLater(() -> {
            btnFold.setEnabled(true);
            btnCheck.setEnabled(callAmount == 0);
            
            btnCall.setText(callAmount > 0 ? "Call " + callAmount : "Call");
            btnCall.setEnabled(callAmount > 0 && player.getChips() >= callAmount); // Yetersiz chip varsa sadece All-In
            
            btnRaise.setEnabled(player.getChips() > callAmount + minRaise);
            txtRaiseAmount.setEnabled(btnRaise.isEnabled());
            if (btnRaise.isEnabled()) txtRaiseAmount.setText(String.valueOf(minRaise));
            
            btnAllIn.setEnabled(true);
            
            // Pencereye odaklan
            this.toFront();
            this.requestFocus();
        });

        // Kullanıcının butona basıp actionQueue'ya GameAction atmasını bekle
        try {
            return actionQueue.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return GameAction.fold();
        }
    }
}
