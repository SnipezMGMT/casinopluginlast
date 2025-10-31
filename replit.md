## Overview
SnipezCasino is a premium Minecraft server plugin that delivers a comprehensive casino experience to Minecraft servers. It features a variety of popular casino games like Slots, Roulette, Blackjack, Baccarat, Keno, player-vs-player Coinflip, and competitive Case Battles. The plugin boasts stunning chest-based GUIs, exciting side bets, seamless Vault economy integration, realistic game mechanics, persistent player statistics, daily rakeback rewards, leaderboards, and immersive sound effects. The project aims to provide a high-quality, engaging, and feature-rich casino platform for Minecraft server communities.

## User Preferences
I prefer iterative development with a focus on delivering robust, tested features in stages. Please use clear and concise language in explanations, and provide code examples where appropriate. I value modular and well-structured code. Before making any significant architectural changes or adding new major features, please present the proposed plan for my review. Ensure all new features are thoroughly tested and integrate seamlessly with existing systems. I also prefer detailed explanations of complex implementations.

## System Architecture
SnipezCasino is a Minecraft server plugin built on the Paper 1.20.4 API using Java 19 and Apache Maven. The core architecture is modular, with dedicated services for various functionalities.

**UI/UX Decisions:**
- **Chest-based GUIs:** All games and menus utilize interactive Minecraft inventory GUIs for a native and intuitive user experience.
- **Visual Feedback:** Animated elements (e.g., Roulette wheel, Slot reels) and sound effects provide engaging and realistic gameplay.
- **Unified Casino Menu:** A single `/casino` command provides access to all games and features through a professional, easy-to-navigate main menu.
- **Clear Information Display:** GUIs clearly show betting options, payouts, game status, and player-specific data like selected numbers in Keno.
- **Beginner-Friendly:** Menus are designed to be intuitive, with clear descriptions and navigation.

**Technical Implementations & System Design:**
- **Game Logic Encapsulation:** Each game (Blackjack, Baccarat, Slots, Roulette, Keno, Coinflip) has its own dedicated class, encapsulating its rules and mechanics.
- **Service-Oriented Design:** Key functionalities like player data persistence, balance display, rakeback, statistics, leaderboards, sound management, case battles, and player shops are handled by dedicated services (`PlayerDataService`, `BalanceDisplayService`, `RakebackService`, `StatsService`, `LeaderboardService`, `SoundService`, `CaseBattleManager`, `PlayerShopService`).
- **GUI Management:** A central `GUIManager` handles the creation and updates of all in-game GUIs, managing inventory click events and chat input for custom amounts.
- **Economy Integration:** Full integration with Vault for managing in-game currency, including balance checks, automatic win/loss processing, and real-time balance updates via an action bar.
- **Data Persistence:** Player statistics and other persistent data are stored using SQLite via `PlayerDataService` with thread-safe access and connection pooling. Player shops are managed by `PlayerShopService`.
- **Configurability:** An editable `config.yml` (managed by `ConfigManager`) allows server administrators to customize various plugin settings, including rakeback percentage, cooldowns, sound effects, and case battle parameters.
- **Multiplayer Features:** `CoinflipManager` facilitates player-to-player challenges with server-wide broadcasts and fair odds. `CaseBattleManager` handles multiplayer case opening.
- **Sound Effects:** A `SoundService` centralizes the playback of various in-game sound effects for wins, losses, bets, spins, etc.
- **Card System:** Dedicated `Card` and `Deck` classes provide realistic card game mechanics for Blackjack and Baccarat, including shuffling and drawing.
- **Event Handling:** `PlayerListener` and `ChatHandler` manage player join/quit events and chat input processing.

**Feature Specifications:**
- **Slots:** 3-reel machine with symbol matching, cascading animations, and multiple payout tiers.
- **Roulette:** European-style (0-36) with multiple bet types, animated spinning wheel, and gradual slowdown effect.
- **Blackjack:** Interactive GUI, Hit/Stand/Double Down, dealer AI, automatic Ace value adjustment, and side bets (Perfect Pairs, 21+3).
- **Baccarat:** Interactive GUI, Player/Banker/Tie bets, third-card drawing rules, and side bets (Dragon Bonus, Perfect Pairs).
- **Keno:** Lottery-style game where players pick numbers and match against drawn numbers.
- **Coinflip:** Player-vs-player betting with challenges, 50/50 odds, and server-wide system.
- **Case Battles:** CSGO-style case opening with configurable tiers and item rewards.
- **Player Shops:** Player-owned shops for item trading with custom prices, browsable server-wide, and offline purchasing.
- **Player Statistics:** Tracks total wagered, won, lost, net profit, with daily rakeback and top winners leaderboard.

## External Dependencies
- **Paper API:** The core Minecraft server API (version 1.20.4) for plugin development.
- **VaultAPI:** Essential for integrating with the server's economy system.
- **Economy Plugin (e.g., EssentialsX):** Required for Vault to function; handles the actual in-game currency.
- **SQLite JDBC:** Used for database connectivity to persist player statistics and other data.