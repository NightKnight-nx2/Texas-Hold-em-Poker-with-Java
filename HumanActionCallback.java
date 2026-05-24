package Poker;

/**
 * İnsan oyuncudan aksiyon almak için kullanılan callback arayüzü.
 * Arayüz (GUI) bu arayüzü uygulayarak kullanıcının butonlara
 * basmasını bekler ve sonucu oyun motoruna döndürür.
 */
public interface HumanActionCallback {
    /**
     * Kullanıcının hamlesini bekler (Bu metot oyun thread'ini bloklamalıdır).
     * 
     * @param player İnsan oyuncu objesi
     * @param callAmount Çağrı (call) için gereken miktar (0 ise check edilebilir)
     * @param minRaise Minimum yükseltme miktarı (big blind vb.)
     * @return Kullanıcının seçtiği GameAction
     */
    GameAction requestAction(Player player, int callAmount, int minRaise);
}
