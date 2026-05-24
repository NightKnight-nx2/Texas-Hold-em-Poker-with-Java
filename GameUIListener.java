package Poker;

/**
 * Oyun motorunun arayüze (GUI) durum değişikliklerini
 * ve log mesajlarını iletmesini sağlayan arabirim.
 */
public interface GameUIListener {
    /** Ekrana (log paneline) yazdırılacak bir mesaj. */
    void onLogMessage(String msg);

    /** Masa kartları, oyuncu chipleri vb. değiştiğinde arayüzü yenilemek için çağrılır. */
    void onStateChanged();

    /** Oyun tamamen bittiğinde veya yeni bir el sorusu geldiğinde çağrılır.
     * GUI'de "Yeni oyun başlatılsın mı?" diye sorabilir. */
    boolean onAskNewHand();
    
    /** Oyun bittiği zaman çağırılır. */
    void onGameOver(String message);
}
