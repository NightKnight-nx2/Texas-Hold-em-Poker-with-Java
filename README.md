# Texas Hold'em Poker Engine & GUI 🃏

![Java](https://img.shields.io/badge/Java-21%2B-ED8B00?style=for-the-badge&logo=java&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Java_Swing-blue?style=for-the-badge)

A standalone, zero-dependency Texas Hold'em Poker engine and graphical user interface built entirely with Java SE. Play against 3 AI bots with varying difficulty levels, track your session statistics, and review hand histories.

> **🇹🇷 Türkçe sürüm aşağıdadır / Turkish version is available below.**

---

## 🚀 English

### What is this project?
This project is a complete simulation of Texas Hold'em Poker. It started as a console-based application and evolved into a fully Event-Driven Graphical User Interface (GUI) using Java Swing. It features:
*   **Complete Poker Rules:** Pre-Flop, Flop, Turn, and River betting rounds.
*   **Advanced Hand Evaluation:** Accurately evaluates 10 different hand categories (including Royal Flush and wheel straights) using `C(7,5)` combinatorial logic to find the best possible 5-card hand out of 7 available cards.
*   **Side Pot Logic:** Precisely handles complex all-in scenarios and splits pots proportionally among multiple eligible players.
*   **Rule-Based AI:** Includes 3 difficulty levels (Easy, Medium, Hard) that dynamically calculate pot-odds, evaluate their hole cards, and perform semi-bluffs.

### Technologies Tested
The main purpose of this repository is not just to build a game, but to demonstrate and test several core software engineering concepts:
1.  **Event-Driven Architecture Refactoring:** Transforming a deeply nested, blocking synchronous `while(true)` game loop into an asynchronous, GUI-friendly architecture without freezing the Event Dispatch Thread (EDT). We implemented a `CompletableFuture`/BlockingQueue pattern to bridge the game thread with the UI thread.
2.  **Algorithmic Combinatorics:** Hand evaluation is completely hard-coded without external libraries. The algorithm generates 21 combinations (choosing 5 cards from 7) on the fly and utilizes a highly efficient `Comparable` sorting system (`HandResult`) to resolve tiebreakers (kickers).
3.  **State Management & Memory:** Managing chip states, betting minimums, and circular player turns (dealer, small blind, big blind) efficiently using modular POJO classes (`Player`, `Deck`, `GameAction`).

### Potential Variations & Use Cases
Because the core engine (`PokerGame.java`) is completely decoupled from the UI (`PokerGUI.java`), this repository can easily be adapted into various other forms:
*   **Multiplayer Server:** The engine can be plugged into a Spring Boot backend or a Netty/WebSocket server to handle real-time multiplayer games over the web.
*   **Reinforcement Learning Environment:** The `HumanActionCallback` can be replaced with an RL agent (like OpenAI Gym environments). Bots can be trained using self-play to find GTO (Game Theory Optimal) strategies.
*   **Web App Backend:** The Java code can be compiled to an API that feeds JSON states to a modern React or Next.js frontend.

### How to Run
Open your terminal in the project directory and run:
```bash
# Compile all files into a local 'Poker' package directory
javac -d . *.java

# Run the game
java Poker.Main
```

---

## 🇹🇷 Türkçe

### Bu Proje Nedir?
Bu proje, Texas Hold'em Poker'in eksiksiz bir simülasyonudur. Konsol tabanlı bir uygulama olarak başlayıp, Java Swing kullanılarak tamamen Olay-Güdümlü (Event-Driven) bir Grafiksel Arayüze (GUI) dönüştürülmüştür. İçerdikleri:
*   **Tam Poker Kuralları:** Pre-Flop, Flop, Turn ve River bahis turları.
*   **Gelişmiş El Değerlendirme:** Masadaki 5 kart ve elinizdeki 2 kart olmak üzere 7 kart arasından *en iyi 5'liyi* bulmak için `C(7,5)` kombinasyon mantığını kullanır. 10 farklı el kategorisini (Royal Flush dahil) ve karmaşık eşitlik bozmaları (kicker) doğru bir şekilde hesaplar.
*   **Yan Pot (Side Pot) Mantığı:** Birden fazla oyuncunun farklı çip miktarlarıyla "All-In" (rest) dediği karmaşık senaryoları yönetir ve potu hak edenler arasında paylaştırır.
*   **Kural Tabanlı Yapay Zeka:** Pot-odds (pot oranları) hesaplayan, elindeki kartların gücünü analiz eden ve blöf yapabilen 3 farklı zorluk seviyesinde yapay zeka (Bot) barındırır.

### Test Edilen Teknolojiler
Bu deponun asıl amacı sadece bir oyun yapmak değil, çeşitli temel yazılım mühendisliği konseptlerini test etmektir:
1.  **Olay-Güdümlü Mimari (Event-Driven) Refaktörü:** Normalde `Scanner` ile sistemi bloklayarak çalışan senkron bir oyun döngüsünün, arayüzü (EDT - Event Dispatch Thread) dondurmadan asenkron bir yapıya dönüştürülmesi sınanmıştır. Oyun motoru ile arayüz haberleşmesi için `BlockingQueue` tabanlı bir köprü kurulmuştur.
2.  **Algoritmik Kombinatorik:** El değerlendirmesi hiçbir harici kütüphane kullanılmadan sıfırdan yazılmıştır. 7 karttan 5'inin seçildiği 21 kombinasyon dinamik olarak üretilir ve `Comparable` arayüzü ile son derece verimli bir eşitlik çözücü (tiebreaker) sistemi işletilir.
3.  **Durum (State) Yönetimi:** Çipler, bahis minimumları ve döngüsel oyuncu sıraları (dealer, small blind, big blind) nesne yönelimli modüler sınıflarla yönetilmiştir.

### Başka Ne Tür Varyasyonlarda Kullanılabilir?
Çekirdek oyun motoru (`PokerGame.java`) arayüzden (`PokerGUI.java`) tamamen izole yazıldığı için, bu proje aşağıdaki gibi farklı sistemlere kolayca entegre edilebilir:
*   **Çok Oyunculu (Multiplayer) Sunucu:** Motor kısmı bir Spring Boot veya WebSocket (Netty) sunucusuna yerleştirilerek internet üzerinden gerçek zamanlı oynanan bir online pokere dönüştürülebilir.
*   **Yapay Zeka (Reinforcement Learning) Ortamı:** `HumanActionCallback` kısmı bir yapay zeka ajanına bağlanarak, OpenAI Gym benzeri bir pekiştirmeli öğrenme (RL) antrenman ortamı yaratılabilir.
*   **Web Uygulaması Arka Planı (Backend):** Java kodu, React veya Vue.js ile yazılmış modern bir web arayüzüne JSON formatında veri besleyen bir API motoru olarak kullanılabilir.

### Nasıl Çalıştırılır?
Terminalinizi proje klasöründe açın ve şu komutları çalıştırın:
```bash
# Dosyaları derleyerek bulunduğu yere bir 'Poker' paket klasörü oluşturur
javac -d . *.java

# Oyunu Başlat
java Poker.Main
```
