package Poker;

import javax.swing.*;
import java.awt.*;

/**
 * Tek bir kartı ekranda çizen Swing bileşeni.
 * Basit dikdörtgen ve metin çizimi kullanır.
 */
public class CardUI extends JPanel {
    private final Card card;
    private final boolean hidden;

    public CardUI(Card card, boolean hidden) {
        this.card = card;
        this.hidden = hidden;
        setPreferredSize(new Dimension(60, 85));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2, true));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        // Kenar yumuşatma (Antialiasing)
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (hidden) {
            // Arka yüz
            g2.setColor(new Color(40, 60, 150));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(Color.WHITE);
            g2.drawRect(5, 5, getWidth() - 10, getHeight() - 10);
            return;
        }

        if (card == null) return;

        // Kırmızı veya siyah renk seçimi
        Color textColor = (card.getSuit().equals("Hearts") || card.getSuit().equals("Diamonds")) 
                          ? new Color(200, 0, 0) : Color.BLACK;

        g2.setColor(textColor);
        g2.setFont(new Font("SansSerif", Font.BOLD, 20));

        // Sol üst köşe
        g2.drawString(card.getName(), 5, 20);
        g2.setFont(new Font("Dialog", Font.PLAIN, 24));
        g2.drawString(card.getSuitIcon(), 5, 45);

        // Sağ alt köşe (ters)
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        String text = card.getName() + card.getSuitIcon();
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, getWidth() - fm.stringWidth(text) - 5, getHeight() - 5);
    }
}
