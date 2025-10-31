package com.aidean.casinoplugin;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class GUIManager implements Listener {
    private final CasinoPlugin plugin;
    private final CoinflipManager coinflipManager;
    
    private static final Map<Player, Blackjack> activeBlackjackGames = new ConcurrentHashMap<>();
    private static final Map<Player, Baccarat> activeBaccaratGames = new ConcurrentHashMap<>();
    private static final Map<Player, String> awaitingBetInput = new ConcurrentHashMap<>();
    private static final Map<Player, String> awaitingGameType = new ConcurrentHashMap<>();
    private static final Map<Player, Double> tempBetAmounts = new ConcurrentHashMap<>();
    private static final Map<Player, Map<String, Double>> tempSideBets = new ConcurrentHashMap<>();
    private static final Map<Player, String> tempBaccaratBetType = new ConcurrentHashMap<>();
    private static final Map<Player, Set<Integer>> tempKenoNumbers = new ConcurrentHashMap<>();
    private static final Map<Player, ItemStack> awaitingShopPrice = new ConcurrentHashMap<>();
    
    public GUIManager(CasinoPlugin plugin) {
        this.plugin = plugin;
        this.coinflipManager = new CoinflipManager(plugin);
    }
    
    public CoinflipManager getCoinflipManager() {
        return coinflipManager;
    }
    
    public void openCasinoMenu(Player player) {
        plugin.getSoundService().playClickSound(player);
        Inventory gui = Bukkit.createInventory(null, 54, "§6§l⭐ §c§lSNIPEZ CASINO §6§l⭐");
        
        ItemStack slots = createGameItem(Material.GOLD_BLOCK, "§e§lSLOTS", 
            "§7Spin the reels!",
            "§7Match symbols to win",
            "§7",
            "§6Best Payout: §e10x",
            "§7",
            "§aClick to play!");
        
        ItemStack roulette = createGameItem(Material.RED_CONCRETE, "§c§lROULETTE",
            "§7European Roulette!",
            "§7Bet on numbers or colors",
            "§7",
            "§6Best Payout: §e35x",
            "§7",
            "§aClick to play!");
        
        ItemStack blackjack = createGameItem(Material.EMERALD_BLOCK, "§a§lBLACKJACK",
            "§7The classic card game!",
            "§7Try to get 21 without busting",
            "§7",
            "§e§lSide Bets Available:",
            "§6• Perfect Pairs (25x)",
            "§6• 21+3 (100x)",
            "§7",
            "§aClick to play!");
        
        ItemStack baccarat = createGameItem(Material.DIAMOND_BLOCK, "§b§lBACCARAT",
            "§7The elegant casino game!",
            "§7Bet on Player, Banker, or Tie",
            "§7",
            "§e§lSide Bets Available:",
            "§6• Dragon Bonus (30x)",
            "§6• Perfect Pairs (25x)",
            "§7",
            "§aClick to play!");
        
        ItemStack keno = createGameItem(Material.NETHER_STAR, "§d§lKENO",
            "§7Pick your lucky numbers!",
            "§7Match more to win more",
            "§7",
            "§6Best Payout: §e250x",
            "§7",
            "§aClick to play!");
        
        ItemStack coinflip = createGameItem(Material.SUNFLOWER, "§6§lCOINFLIP",
            "§7Challenge other players!",
            "§7Heads or tails for double or nothing",
            "§7",
            "§eMultiplayer PvP betting",
            "§7",
            "§aClick to play!");
        
        ItemStack caseBattle = createGameItem(Material.ENDER_CHEST, "§5§lCASE BATTLE",
            "§7Open cases against other players!",
            "§7Highest value wins all",
            "§7",
            "§eMultiplayer Case Opening",
            "§6Basic • Premium • Elite",
            "§7",
            "§aClick to play!");
        
        PlayerData stats = plugin.getDataService().getPlayerData(player.getUniqueId());
        ItemStack myStats = createGameItem(Material.BOOK, "§e§lMY STATS",
            "§7View your casino statistics",
            "§7",
            "§6Total Wagered: §e$" + String.format("%.2f", stats.getTotalWagered()),
            "§aTotal Won: §e$" + String.format("%.2f", stats.getTotalWon()),
            "§cTotal Lost: §e$" + String.format("%.2f", stats.getTotalLost()),
            "§7Net Profit: §f$" + String.format("%.2f", stats.getNetProfit()),
            "§7",
            "§aClick to view details!");
        
        double rakeback = plugin.getRakebackService().getRakebackBalance(player.getUniqueId());
        ItemStack rakebackItem = createGameItem(Material.GOLD_INGOT, "§6§lRAKEBACK",
            "§7Get 3% of your losses back!",
            "§7Claim every 24 hours",
            "§7",
            "§6Available: §e$" + String.format("%.2f", rakeback),
            "§7",
            stats.canClaimRakeback(plugin.getConfigManager().getRakebackCooldownHours()) ? "§aClick to claim!" : "§cCooldown active");
        
        ItemStack leaderboard = createGameItem(Material.BEACON, "§6§lLEADERBOARD",
            "§7Top Winners",
            "§7See who's winning big!",
            "§7",
            "§aClick to view!");
        
        ItemStack nextPage = createGameItem(Material.ARROW, "§aMore Options →",
            "§7View shops & actions");
        
        gui.setItem(10, slots);
        gui.setItem(12, roulette);
        gui.setItem(14, blackjack);
        gui.setItem(16, baccarat);
        gui.setItem(19, keno);
        gui.setItem(21, coinflip);
        gui.setItem(23, caseBattle);
        gui.setItem(25, myStats);
        gui.setItem(37, rakebackItem);
        gui.setItem(41, leaderboard);
        gui.setItem(53, nextPage);
        
        fillEmpty(gui, Material.BLACK_STAINED_GLASS_PANE);
        player.openInventory(gui);
    }
    
    public void openStatsMenu(Player player) {
        plugin.getSoundService().playClickSound(player);
        PlayerData stats = plugin.getDataService().getPlayerData(player.getUniqueId());
        
        Inventory gui = Bukkit.createInventory(null, 27, "§e§lMy Casino Stats");
        
        ItemStack totalWagered = createGameItem(Material.GOLD_BLOCK, "§6§lTotal Wagered",
            "§e$" + String.format("%.2f", stats.getTotalWagered()));
        
        ItemStack totalWon = createGameItem(Material.EMERALD_BLOCK, "§a§lTotal Won",
            "§e$" + String.format("%.2f", stats.getTotalWon()));
        
        ItemStack totalLost = createGameItem(Material.REDSTONE_BLOCK, "§c§lTotal Lost",
            "§e$" + String.format("%.2f", stats.getTotalLost()));
        
        double netProfit = stats.getNetProfit();
        Material profitMat = netProfit >= 0 ? Material.DIAMOND : Material.COAL;
        String profitColor = netProfit >= 0 ? "§a§l" : "§c§l";
        ItemStack netProfitItem = createGameItem(profitMat, profitColor + "Net Profit",
            (netProfit >= 0 ? "§a+" : "§c") + "$" + String.format("%.2f", netProfit));
        
        ItemStack rakebackBalance = createGameItem(Material.GOLD_INGOT, "§6§lRakeback Balance",
            "§e$" + String.format("%.2f", stats.getRakebackBalance()),
            "§7",
            stats.canClaimRakeback(plugin.getConfigManager().getRakebackCooldownHours()) ? "§aClick to claim!" : "§cAvailable in " + getTimeUntilClaim(stats) + " hours");
        
        ItemStack back = createGameItem(Material.BARRIER, "§cBack to Casino");
        
        gui.setItem(10, totalWagered);
        gui.setItem(12, totalWon);
        gui.setItem(14, totalLost);
        gui.setItem(16, netProfitItem);
        gui.setItem(22, rakebackBalance);
        gui.setItem(18, back);
        
        fillEmpty(gui, Material.GRAY_STAINED_GLASS_PANE);
        player.openInventory(gui);
    }
    
    private long getTimeUntilClaim(PlayerData stats) {
        long timeLeft = 24 * 60 * 60 * 1000 - (System.currentTimeMillis() - stats.getLastRakebackClaim());
        return timeLeft / (60 * 60 * 1000);
    }
    
    public void openLeaderboardMenu(Player player) {
        plugin.getSoundService().playClickSound(player);
        Inventory gui = Bukkit.createInventory(null, 54, "§6§lTop Winners Leaderboard");
        
        List<LeaderboardService.LeaderboardEntry> topPlayers = plugin.getLeaderboardService().getTopPlayers();
        
        int slot = 10;
        int rank = 1;
        for (LeaderboardService.LeaderboardEntry entry : topPlayers) {
            if (slot >= 35) break;
            
            Material mat = rank == 1 ? Material.GOLD_BLOCK : 
                          rank == 2 ? Material.IRON_BLOCK :
                          rank == 3 ? Material.COPPER_BLOCK : Material.PAPER;
            
            String rankColor = rank == 1 ? "§6§l" : 
                              rank == 2 ? "§7§l" :
                              rank == 3 ? "§c§l" : "§e";
            
            ItemStack playerItem = createGameItem(mat, rankColor + "#" + rank + " " + entry.getPlayerName(),
                "§6Net Profit: §e$" + String.format("%.2f", entry.getNetProfit()),
                "§7Total Wagered: §f$" + String.format("%.2f", entry.getTotalWagered()));
            
            gui.setItem(slot++, playerItem);
            rank++;
        }
        
        ItemStack back = createGameItem(Material.BARRIER, "§cBack to Casino");
        gui.setItem(45, back);
        
        fillEmpty(gui, Material.GRAY_STAINED_GLASS_PANE);
        player.openInventory(gui);
    }
    
    public void openCaseBattleMenu(Player player) {
        plugin.getSoundService().playClickSound(player);
        Inventory gui = Bukkit.createInventory(null, 54, "§5§lCase Battle Arena");
        
        ItemStack basic = createGameItem(Material.CHEST, "§e§lBASIC CASE",
            "§7Cost: §6$50",
            "§7Items: §fCoal to Emerald",
            "§7",
            "§aClick to create battle!");
        
        ItemStack premium = createGameItem(Material.ENDER_CHEST, "§b§lPREMIUM CASE",
            "§7Cost: §6$150",
            "§7Items: §fIron to Netherite",
            "§7",
            "§aClick to create battle!");
        
        ItemStack elite = createGameItem(Material.SHULKER_BOX, "§d§lELITE CASE",
            "§7Cost: §6$500",
            "§7Items: §fDiamond to Nether Star",
            "§7",
            "§aClick to create battle!");
        
        ItemStack activeBattles = createGameItem(Material.BOOK, "§e§lActive Battles",
            "§7Join an existing battle!",
            "§7",
            "§aClick to view!");
        
        ItemStack back = createGameItem(Material.BARRIER, "§cBack to Casino");
        
        gui.setItem(11, basic);
        gui.setItem(13, premium);
        gui.setItem(15, elite);
        gui.setItem(31, activeBattles);
        gui.setItem(45, back);
        
        fillEmpty(gui, Material.PURPLE_STAINED_GLASS_PANE);
        player.openInventory(gui);
    }
    
    public void openActiveCaseBattlesMenu(Player player) {
        plugin.getSoundService().playClickSound(player);
        Inventory gui = Bukkit.createInventory(null, 54, "§e§lActive Case Battles");
        
        List<CaseBattle> battles = plugin.getCaseBattleManager().getActiveBattles();
        
        int slot = 10;
        for (CaseBattle battle : battles) {
            if (slot >= 35 || battle.isStarted()) continue;
            
            ItemStack battleItem = createGameItem(Material.ENDER_CHEST, 
                "§6§l" + battle.getCreator().getName() + "'s Battle",
                "§7Case: §e" + battle.getCaseType(),
                "§7Cost: §6$" + String.format("%.2f", battle.getCost()),
                "§7Players: §a" + battle.getParticipants().size() + "/" + battle.getSlots(),
                "§7",
                "§aClick to join!");
            
            gui.setItem(slot++, battleItem);
        }
        
        if (battles.isEmpty()) {
            ItemStack noBattles = createGameItem(Material.BARRIER, "§cNo Active Battles",
                "§7Create one to get started!");
            gui.setItem(22, noBattles);
        }
        
        ItemStack back = createGameItem(Material.BARRIER, "§cBack");
        gui.setItem(45, back);
        
        fillEmpty(gui, Material.GRAY_STAINED_GLASS_PANE);
        player.openInventory(gui);
    }
    
    public void openShopMenu(Player player) {
        plugin.getSoundService().playClickSound(player);
        Inventory gui = Bukkit.createInventory(null, 54, "§a§lShops & Actions");
        
        ItemStack playerShops = createGameItem(Material.CHEST, "§6§lPlayer Shops",
            "§7Browse items from other players",
            "§7Buy unique items!",
            "§7",
            "§aClick to browse!");
        
        ItemStack myShop = createGameItem(Material.ENDER_CHEST, "§5§lMy Shop",
            "§7Manage your shop",
            "§7List items for sale",
            "§7Remove listings",
            "§7",
            "§aClick to manage!");
        
        ItemStack tutorial = createGameItem(Material.BOOK, "§e§lCasino Tutorial",
            "§7Learn how to play all games",
            "§7Perfect for beginners!",
            "§7",
            "§aClick to view!");
        
        ItemStack back = createGameItem(Material.ARROW, "§c← Back to Casino");
        
        gui.setItem(11, playerShops);
        gui.setItem(13, myShop);
        gui.setItem(15, tutorial);
        gui.setItem(45, back);
        
        fillEmpty(gui, Material.CYAN_STAINED_GLASS_PANE);
        player.openInventory(gui);
    }
    
    public void openBrowseShopsMenu(Player player) {
        plugin.getSoundService().playClickSound(player);
        Inventory gui = Bukkit.createInventory(null, 54, "§6§lBrowse Player Shops");
        
        Map<String, List<ShopListing>> shops = plugin.getShopService().getShopsByPlayer();
        int slot = 10;
        
        for (Map.Entry<String, List<ShopListing>> entry : shops.entrySet()) {
            if (slot >= 43) break;
            
            String shopOwner = entry.getKey();
            int itemCount = entry.getValue().size();
            
            ItemStack shopItem = createGameItem(Material.PLAYER_HEAD, 
                "§6" + shopOwner + "'s Shop",
                "§7Items: §e" + itemCount,
                "§7",
                "§aClick to browse!");
            
            gui.setItem(slot++, shopItem);
        }
        
        if (shops.isEmpty()) {
            ItemStack noShops = createGameItem(Material.BARRIER, "§cNo Shops Available",
                "§7Be the first to create one!");
            gui.setItem(22, noShops);
        }
        
        ItemStack back = createGameItem(Material.ARROW, "§c← Back");
        gui.setItem(45, back);
        
        fillEmpty(gui, Material.GRAY_STAINED_GLASS_PANE);
        player.openInventory(gui);
    }
    
    public void openPlayerShop(Player player, String shopOwnerName) {
        plugin.getSoundService().playClickSound(player);
        UUID shopOwnerUUID = null;
        
        Player onlineOwner = Bukkit.getPlayer(shopOwnerName);
        if (onlineOwner != null) {
            shopOwnerUUID = onlineOwner.getUniqueId();
        } else {
            shopOwnerUUID = Bukkit.getOfflinePlayer(shopOwnerName).getUniqueId();
        }
        
        Inventory gui = Bukkit.createInventory(null, 54, "§6" + shopOwnerName + "'s Shop");
        
        List<ShopListing> listings = plugin.getShopService().getPlayerListings(shopOwnerUUID);
        int slot = 10;
        
        for (ShopListing listing : listings) {
            if (slot >= 43) break;
            
            ItemStack displayItem = listing.getItem().clone();
            ItemMeta meta = displayItem.getItemMeta();
            if (meta != null) {
                List<String> lore = meta.hasLore() ? meta.getLore() : new ArrayList<>();
                lore.add("§7");
                lore.add("§7Price: §6$" + String.format("%.2f", listing.getPrice()));
                lore.add("§7Seller: §e" + listing.getSellerName());
                lore.add("§7");
                lore.add("§aClick to purchase!");
                meta.setLore(lore);
                displayItem.setItemMeta(meta);
            }
            
            gui.setItem(slot++, displayItem);
        }
        
        ItemStack back = createGameItem(Material.ARROW, "§c← Back");
        gui.setItem(45, back);
        
        fillEmpty(gui, Material.GRAY_STAINED_GLASS_PANE);
        player.openInventory(gui);
    }
    
    public void openMyShopMenu(Player player) {
        plugin.getSoundService().playClickSound(player);
        Inventory gui = Bukkit.createInventory(null, 54, "§5§lMy Shop");
        
        ItemStack addItem = createGameItem(Material.LIME_DYE, "§a§lAdd Item to Shop",
            "§7Hold an item and click here",
            "§7to list it for sale",
            "§7",
            "§7Listing fee: §6$" + String.format("%.2f", plugin.getConfigManager().getListingFee()),
            "§7",
            "§aClick with item in hand!");
        
        List<ShopListing> myListings = plugin.getShopService().getPlayerListings(player.getUniqueId());
        
        gui.setItem(4, addItem);
        
        int slot = 19;
        for (ShopListing listing : myListings) {
            if (slot >= 43) break;
            
            ItemStack displayItem = listing.getItem().clone();
            ItemMeta meta = displayItem.getItemMeta();
            if (meta != null) {
                List<String> lore = meta.hasLore() ? meta.getLore() : new ArrayList<>();
                lore.add("§7");
                lore.add("§7Price: §6$" + String.format("%.2f", listing.getPrice()));
                lore.add("§7");
                lore.add("§c§lRight-click to remove!");
                meta.setLore(lore);
                displayItem.setItemMeta(meta);
            }
            
            gui.setItem(slot++, displayItem);
        }
        
        ItemStack back = createGameItem(Material.ARROW, "§c← Back");
        gui.setItem(45, back);
        
        fillEmpty(gui, Material.PURPLE_STAINED_GLASS_PANE);
        player.openInventory(gui);
    }
    
    private void openBettingMenu(Player player, String gameType) {
        String title = "§6§lPlace Your Bet - " + gameType.toUpperCase();
        Inventory gui = Bukkit.createInventory(null, 27, title);
        
        ItemStack bet10 = createBetItem(Material.GOLD_NUGGET, "§6Bet §e$10");
        ItemStack bet50 = createBetItem(Material.GOLD_INGOT, "§6Bet §e$50");
        ItemStack bet100 = createBetItem(Material.GOLD_BLOCK, "§6Bet §e$100");
        ItemStack bet500 = createBetItem(Material.DIAMOND, "§6Bet §e$500");
        ItemStack customBet = createBetItem(Material.EMERALD, "§aCustom Bet", "§7Click to type amount");
        
        gui.setItem(10, bet10);
        gui.setItem(11, bet50);
        gui.setItem(12, bet100);
        gui.setItem(13, bet500);
        gui.setItem(16, customBet);
        
        ItemStack back = createBetItem(Material.BARRIER, "§cBack to Casino");
        gui.setItem(22, back);
        
        fillEmpty(gui, Material.GRAY_STAINED_GLASS_PANE);
        player.openInventory(gui);
    }
    
    private void openBlackjackBettingMenu(Player player, double mainBet) {
        Inventory gui = Bukkit.createInventory(null, 27, "§a§lBlackjack - Side Bets");
        
        ItemStack mainBetItem = createGameItem(Material.EMERALD_BLOCK, "§aMain Bet",
            "§7Amount: §6$" + String.format("%.2f", mainBet));
        
        ItemStack perfectPairs = createGameItem(Material.YELLOW_DYE, "§6Perfect Pairs",
            "§7Bet if your first 2 cards are a pair",
            "§7",
            "§6Payouts:",
            "§e• Perfect Pair: 25x",
            "§e• Colored Pair: 12x",
            "§e• Mixed Pair: 6x",
            "§7",
            "§aClick to add side bet!");
        
        ItemStack twentyOne = createGameItem(Material.ORANGE_DYE, "§621+3",
            "§7Bet on your 2 cards + dealer's up card",
            "§7",
            "§6Payouts:",
            "§e• Suited Trips: 100x",
            "§e• Straight Flush: 40x",
            "§e• Three of a Kind: 30x",
            "§e• Straight: 10x",
            "§e• Flush: 5x",
            "§7",
            "§aClick to add side bet!");
        
        ItemStack play = createGameItem(Material.LIME_WOOL, "§a§lSTART GAME");
        ItemStack back = createGameItem(Material.BARRIER, "§cCancel");
        
        gui.setItem(4, mainBetItem);
        gui.setItem(11, perfectPairs);
        gui.setItem(15, twentyOne);
        gui.setItem(22, play);
        gui.setItem(18, back);
        
        fillEmpty(gui, Material.GRAY_STAINED_GLASS_PANE);
        player.openInventory(gui);
    }
    
    private void openBaccaratBetTypeMenu(Player player, double mainBet) {
        Inventory gui = Bukkit.createInventory(null, 27, "§b§lBaccarat - Choose Bet");
        
        ItemStack betPlayer = createGameItem(Material.BLUE_WOOL, "§b§lBet on PLAYER",
            "§7Payout: 1:1");
        ItemStack betBanker = createGameItem(Material.RED_WOOL, "§c§lBet on BANKER",
            "§7Payout: 0.95:1");
        ItemStack betTie = createGameItem(Material.YELLOW_WOOL, "§e§lBet on TIE",
            "§7Payout: 8:1");
        
        ItemStack back = createGameItem(Material.BARRIER, "§cBack");
        
        gui.setItem(11, betPlayer);
        gui.setItem(13, betBanker);
        gui.setItem(15, betTie);
        gui.setItem(22, back);
        
        fillEmpty(gui, Material.GRAY_STAINED_GLASS_PANE);
        player.openInventory(gui);
    }
    
    private void openBaccaratSideBetsMenu(Player player, double mainBet, String betType) {
        Inventory gui = Bukkit.createInventory(null, 27, "§b§lBaccarat - Side Bets");
        
        ItemStack mainBetItem = createGameItem(Material.DIAMOND_BLOCK, "§bBetting on: §f" + betType.toUpperCase(),
            "§7Amount: §6$" + String.format("%.2f", mainBet));
        
        ItemStack dragonBonus = createGameItem(Material.RED_DYE, "§cDragon Bonus",
            "§7Bet on winning by a large margin",
            "§7",
            "§6Payouts up to 30x",
            "§7",
            "§aClick to add side bet!");
        
        ItemStack perfectPairs = createGameItem(Material.YELLOW_DYE, "§6Perfect Pairs",
            "§7Bet if first 2 cards are a pair",
            "§7",
            "§6Payouts up to 25x",
            "§7",
            "§aClick to add side bet!");
        
        ItemStack play = createGameItem(Material.LIME_WOOL, "§a§lSTART GAME");
        ItemStack back = createGameItem(Material.BARRIER, "§cCancel");
        
        gui.setItem(4, mainBetItem);
        gui.setItem(11, dragonBonus);
        gui.setItem(15, perfectPairs);
        gui.setItem(22, play);
        gui.setItem(18, back);
        
        fillEmpty(gui, Material.GRAY_STAINED_GLASS_PANE);
        player.openInventory(gui);
    }
    
    private void openRouletteTypeMenu(Player player, double bet) {
        Inventory gui = Bukkit.createInventory(null, 54, "§c§lRoulette - Choose Bet");
        
        ItemStack red = createGameItem(Material.RED_WOOL, "§c§lRed",
            "§7Payout: 1:1");
        ItemStack black = createGameItem(Material.BLACK_WOOL, "§8§lBlack",
            "§7Payout: 1:1");
        ItemStack even = createGameItem(Material.IRON_INGOT, "§7§lEven",
            "§7Payout: 1:1");
        ItemStack odd = createGameItem(Material.GOLD_INGOT, "§6§lOdd",
            "§7Payout: 1:1");
        ItemStack low = createGameItem(Material.BLUE_WOOL, "§9§l1-18",
            "§7Payout: 1:1");
        ItemStack high = createGameItem(Material.PURPLE_WOOL, "§5§l19-36",
            "§7Payout: 1:1");
        ItemStack number = createGameItem(Material.NETHER_STAR, "§e§lSpecific Number",
            "§7Payout: 35:1",
            "§7Click to choose number");
        
        ItemStack back = createGameItem(Material.BARRIER, "§cBack");
        
        gui.setItem(19, red);
        gui.setItem(21, black);
        gui.setItem(23, even);
        gui.setItem(25, odd);
        gui.setItem(28, low);
        gui.setItem(34, high);
        gui.setItem(31, number);
        gui.setItem(49, back);
        
        fillEmpty(gui, Material.GRAY_STAINED_GLASS_PANE);
        player.openInventory(gui);
    }
    
    private void openRouletteNumberSelection(Player player, double bet) {
        Inventory gui = Bukkit.createInventory(null, 54, "§c§lRoulette - Pick Number");
        
        for (int i = 0; i <= 36; i++) {
            Material mat = Material.GOLD_BLOCK;
            if (i == 0) mat = Material.LIME_WOOL;
            else if (isRedNumber(i)) mat = Material.RED_WOOL;
            else mat = Material.BLACK_WOOL;
            
            String color = i == 0 ? "§a" : (isRedNumber(i) ? "§c" : "§8");
            ItemStack num = createGameItem(mat, color + "§l" + i,
                "§7Click to bet on " + i,
                "§6Payout: 35:1");
            gui.setItem(i < 27 ? i + 9 : i + 9, num);
        }
        
        ItemStack back = createGameItem(Material.BARRIER, "§cBack");
        gui.setItem(53, back);
        
        fillEmpty(gui, Material.GRAY_STAINED_GLASS_PANE);
        player.openInventory(gui);
    }
    
    private boolean isRedNumber(int number) {
        int[] redNumbers = {1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36};
        for (int red : redNumbers) {
            if (red == number) return true;
        }
        return false;
    }
    
    private void openCoinflipMenu(Player player) {
        Inventory gui = Bukkit.createInventory(null, 54, "§6§lCoinflip Menu");
        
        ItemStack create = createGameItem(Material.SUNFLOWER, "§6§lCreate Challenge",
            "§7Challenge another player",
            "§7",
            "§aClick to set bet amount");
        
        ItemStack viewActive = createGameItem(Material.BOOK, "§e§lActive Challenges",
            "§7View and accept challenges",
            "§7from other players");
        
        List<Coinflip> active = coinflipManager.getActiveFlips();
        int slot = 18;
        for (Coinflip flip : active) {
            if (slot >= 44) break;
            ItemStack challenge = createGameItem(Material.GOLD_BLOCK, 
                "§6Challenge from " + flip.getChallenger().getName(),
                "§7Bet: §6$" + String.format("%.2f", flip.getBet()),
                "§7",
                "§aClick to accept!");
            gui.setItem(slot++, challenge);
        }
        
        ItemStack back = createGameItem(Material.BARRIER, "§cBack to Casino");
        
        gui.setItem(20, create);
        gui.setItem(24, viewActive);
        gui.setItem(49, back);
        
        fillEmpty(gui, Material.GRAY_STAINED_GLASS_PANE);
        player.openInventory(gui);
    }
    
    private void openKenoNumberSelection(Player player, double bet) {
        Inventory gui = Bukkit.createInventory(null, 54, "§d§lKeno - Pick Numbers (Max 10)");
        
        Set<Integer> selected = tempKenoNumbers.getOrDefault(player, new HashSet<>());
        
        for (int i = 1; i <= 40 && i + 9 < 54; i++) {
            Material mat = selected.contains(i) ? Material.LIME_WOOL : Material.WHITE_WOOL;
            ItemStack num = createGameItem(mat, 
                selected.contains(i) ? "§a§l" + i + " ✓" : "§f" + i,
                selected.contains(i) ? "§aSelected" : "§7Click to select");
            gui.setItem(i + 9, num);
        }
        
        ItemStack play = createGameItem(Material.EMERALD_BLOCK, "§a§lPLAY KENO",
            "§7Selected: " + selected.size() + "/10");
        ItemStack back = createGameItem(Material.BARRIER, "§cCancel");
        
        gui.setItem(52, play);
        gui.setItem(53, back);
        
        player.openInventory(gui);
    }
    
    public void openSlotsGUI(Player player, double bet) {
        Inventory gui = Bukkit.createInventory(null, 27, "§e§lSlots Machine");
        
        ItemStack spinning = createGameItem(Material.PAPER, "§7§l???", "§7Spinning...");
        gui.setItem(11, spinning);
        gui.setItem(13, spinning);
        gui.setItem(15, spinning);
        
        ItemStack info = createGameItem(Material.GOLD_BLOCK, "§6§lSLOTS",
            "§7Bet: §e$" + String.format("%.2f", bet),
            "§7",
            "§7Spinning the reels...");
        gui.setItem(4, info);
        
        fillEmpty(gui, Material.BLACK_STAINED_GLASS_PANE);
        player.openInventory(gui);
    }
    
    public void updateSlotsGUI(Player player, Material[] reels, double bet, boolean finished) {
        Inventory gui = Bukkit.createInventory(null, 27, "§e§lSlots Machine");
        
        for (int i = 0; i < 3; i++) {
            Material reel = reels[i];
            ItemStack reelItem;
            
            if (reel == null) {
                reelItem = createGameItem(Material.PAPER, "§7§l???", "§7Spinning...");
            } else {
                String symbol = getSymbolName(reel);
                reelItem = new ItemStack(reel);
                ItemMeta meta = reelItem.getItemMeta();
                meta.setDisplayName("§e§l" + symbol);
                reelItem.setItemMeta(meta);
            }
            
            gui.setItem(11 + (i * 2), reelItem);
        }
        
        String status = finished ? "§7Results are in!" : "§7Spinning...";
        ItemStack info = createGameItem(Material.GOLD_BLOCK, "§6§lSLOTS",
            "§7Bet: §e$" + String.format("%.2f", bet),
            "§7",
            status);
        gui.setItem(4, info);
        
        fillEmpty(gui, Material.BLACK_STAINED_GLASS_PANE);
        player.openInventory(gui);
    }
    
    private String getSymbolName(Material material) {
        switch (material) {
            case DIAMOND: return "Diamond";
            case EMERALD: return "Emerald";
            case GOLD_INGOT: return "Gold";
            case IRON_INGOT: return "Iron";
            case REDSTONE: return "Redstone";
            case COAL: return "Coal";
            default: return "???";
        }
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        
        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getTitle();
        ItemStack clicked = event.getCurrentItem();
        
        if (clicked == null || clicked.getType() == Material.AIR) return;
        
        if (title.contains("SNIPEZ CASINO")) {
            event.setCancelled(true);
            handleCasinoMenuClick(player, clicked);
        } else if (title.contains("Place Your Bet")) {
            event.setCancelled(true);
            handleBettingMenuClick(player, title, clicked);
        } else if (title.contains("Blackjack - Side Bets")) {
            event.setCancelled(true);
            handleBlackjackSideBetsClick(player, clicked);
        } else if (title.contains("Baccarat - Choose Bet")) {
            event.setCancelled(true);
            handleBaccaratBetTypeClick(player, clicked);
        } else if (title.contains("Baccarat - Side Bets")) {
            event.setCancelled(true);
            handleBaccaratSideBetsClick(player, clicked);
        } else if (title.contains("Roulette - Choose Bet")) {
            event.setCancelled(true);
            handleRouletteTypeClick(player, clicked);
        } else if (title.contains("Roulette - Pick Number")) {
            event.setCancelled(true);
            handleRouletteNumberClick(player, event.getSlot(), clicked);
        } else if (title.contains("Slots Machine")) {
            event.setCancelled(true);
        } else if (title.contains("Coinflip Menu")) {
            event.setCancelled(true);
            handleCoinflipMenuClick(player, clicked);
        } else if (title.contains("Keno - Pick Numbers")) {
            event.setCancelled(true);
            handleKenoNumberClick(player, event.getSlot(), clicked);
        } else if (title.equals("§0§lBlackjack Table")) {
            event.setCancelled(true);
            handleBlackjackGameClick(player, clicked);
        } else if (title.equals("§0§lBaccarat Table")) {
            event.setCancelled(true);
        } else if (title.contains("My Casino Stats")) {
            event.setCancelled(true);
            handleStatsMenuClick(player, clicked);
        } else if (title.contains("Top Winners Leaderboard")) {
            event.setCancelled(true);
            handleLeaderboardClick(player, clicked);
        } else if (title.contains("Case Battle Arena")) {
            event.setCancelled(true);
            handleCaseBattleMenuClick(player, clicked);
        } else if (title.contains("Active Case Battles")) {
            event.setCancelled(true);
            handleActiveCaseBattlesClick(player, event.getSlot(), clicked);
        } else if (title.contains("Shops & Actions")) {
            event.setCancelled(true);
            handleShopMenuClick(player, clicked);
        } else if (title.contains("Browse Player Shops")) {
            event.setCancelled(true);
            handleBrowseShopsClick(player, event.getSlot(), clicked);
        } else if (title.contains("'s Shop")) {
            event.setCancelled(true);
            handlePlayerShopClick(player, title, event.getSlot(), clicked);
        } else if (title.contains("My Shop")) {
            event.setCancelled(true);
            handleMyShopClick(player, event.getSlot(), clicked, event);
        }
    }
    
    private void handleCasinoMenuClick(Player player, ItemStack clicked) {
        switch (clicked.getType()) {
            case GOLD_BLOCK:
                awaitingGameType.put(player, "slots");
                openBettingMenu(player, "Slots");
                break;
            case RED_CONCRETE:
                awaitingGameType.put(player, "roulette");
                openBettingMenu(player, "Roulette");
                break;
            case EMERALD_BLOCK:
                awaitingGameType.put(player, "blackjack");
                openBettingMenu(player, "Blackjack");
                break;
            case DIAMOND_BLOCK:
                awaitingGameType.put(player, "baccarat");
                openBettingMenu(player, "Baccarat");
                break;
            case NETHER_STAR:
                awaitingGameType.put(player, "keno");
                openBettingMenu(player, "Keno");
                break;
            case SUNFLOWER:
                openCoinflipMenu(player);
                break;
            case ENDER_CHEST:
                openCaseBattleMenu(player);
                break;
            case BOOK:
                openStatsMenu(player);
                break;
            case GOLD_INGOT:
                double rakeback = plugin.getRakebackService().claimRakeback(player);
                if (rakeback > 0) {
                    plugin.getSoundService().playWinSound(player);
                }
                openCasinoMenu(player);
                break;
            case BEACON:
                openLeaderboardMenu(player);
                break;
            case ARROW:
                openShopMenu(player);
                break;
            case BARRIER:
                player.closeInventory();
                break;
        }
    }
    
    private void handleStatsMenuClick(Player player, ItemStack clicked) {
        if (clicked.getType() == Material.BARRIER) {
            openCasinoMenu(player);
        } else if (clicked.getType() == Material.GOLD_INGOT) {
            double rakeback = plugin.getRakebackService().claimRakeback(player);
            if (rakeback > 0) {
                plugin.getSoundService().playWinSound(player);
            }
            openStatsMenu(player);
        }
    }
    
    private void handleLeaderboardClick(Player player, ItemStack clicked) {
        if (clicked.getType() == Material.BARRIER) {
            openCasinoMenu(player);
        }
    }
    
    private void handleCaseBattleMenuClick(Player player, ItemStack clicked) {
        if (clicked.getType() == Material.BARRIER) {
            openCasinoMenu(player);
        } else if (clicked.getType() == Material.CHEST) {
            createCaseBattle(player, "BASIC", 2);
        } else if (clicked.getType() == Material.ENDER_CHEST) {
            createCaseBattle(player, "PREMIUM", 2);
        } else if (clicked.getType() == Material.SHULKER_BOX) {
            createCaseBattle(player, "ELITE", 2);
        } else if (clicked.getType() == Material.BOOK) {
            openActiveCaseBattlesMenu(player);
        }
    }
    
    private void createCaseBattle(Player player, String caseType, int slots) {
        double cost = plugin.getCaseBattleManager().getCaseCost(caseType);
        if (plugin.getEconomy().getBalance(player) < cost) {
            player.sendMessage("§c§lCASE BATTLE §7» §cYou need §6$" + String.format("%.2f", cost) + "§c!");
            plugin.getSoundService().playLossSound(player);
            return;
        }
        
        plugin.getEconomy().withdrawPlayer(player, cost);
        CaseBattle battle = plugin.getCaseBattleManager().createBattle(player, caseType, slots);
        plugin.getSoundService().playBetSound(player);
        player.sendMessage("§a§lCASE BATTLE §7» §aCreated! Waiting for players...");
        openCaseBattleMenu(player);
    }
    
    private void handleActiveCaseBattlesClick(Player player, int slot, ItemStack clicked) {
        if (clicked.getType() == Material.BARRIER) {
            openCaseBattleMenu(player);
            return;
        }
        
        if (clicked.getType() == Material.ENDER_CHEST && slot >= 10 && slot < 35) {
            List<CaseBattle> battles = plugin.getCaseBattleManager().getActiveBattles();
            int index = slot - 10;
            
            if (index < battles.size()) {
                CaseBattle battle = battles.get(index);
                if (!battle.isStarted()) {
                    boolean joined = plugin.getCaseBattleManager().joinBattle(battle.getId(), player);
                    if (joined) {
                        plugin.getSoundService().playBetSound(player);
                    } else {
                        plugin.getSoundService().playLossSound(player);
                    }
                    openActiveCaseBattlesMenu(player);
                }
            }
        }
    }
    
    private void handleShopMenuClick(Player player, ItemStack clicked) {
        if (clicked.getType() == Material.ARROW) {
            openCasinoMenu(player);
        } else if (clicked.getType() == Material.CHEST) {
            openBrowseShopsMenu(player);
        } else if (clicked.getType() == Material.ENDER_CHEST) {
            openMyShopMenu(player);
        } else if (clicked.getType() == Material.BOOK) {
            showTutorial(player);
        }
    }
    
    private void handleBrowseShopsClick(Player player, int slot, ItemStack clicked) {
        if (clicked.getType() == Material.ARROW) {
            openShopMenu(player);
        } else if (clicked.getType() == Material.PLAYER_HEAD) {
            String shopOwner = clicked.getItemMeta().getDisplayName().replace("§6", "").replace("'s Shop", "");
            openPlayerShop(player, shopOwner);
        }
    }
    
    private void handlePlayerShopClick(Player player, String title, int slot, ItemStack clicked) {
        if (clicked.getType() == Material.ARROW) {
            openBrowseShopsMenu(player);
            return;
        }
        
        if (slot >= 10 && slot < 43 && clicked.getType() != Material.GRAY_STAINED_GLASS_PANE) {
            String shopOwnerName = title.replace("§6", "").replace("'s Shop", "");
            UUID shopOwnerUUID = null;
            
            Player onlineOwner = Bukkit.getPlayer(shopOwnerName);
            if (onlineOwner != null) {
                shopOwnerUUID = onlineOwner.getUniqueId();
            } else {
                shopOwnerUUID = Bukkit.getOfflinePlayer(shopOwnerName).getUniqueId();
            }
            
            List<ShopListing> listings = plugin.getShopService().getPlayerListings(shopOwnerUUID);
            int index = slot - 10;
            
            if (index < listings.size()) {
                boolean success = plugin.getShopService().purchaseItem(player, shopOwnerUUID, index);
                if (success) {
                    plugin.getSoundService().playWinSound(player);
                    openPlayerShop(player, shopOwnerName);
                } else {
                    plugin.getSoundService().playLossSound(player);
                }
            }
        }
    }
    
    private void handleMyShopClick(Player player, int slot, ItemStack clicked, InventoryClickEvent event) {
        if (clicked.getType() == Material.ARROW) {
            openShopMenu(player);
            return;
        }
        
        if (clicked.getType() == Material.LIME_DYE) {
            ItemStack heldItem = player.getInventory().getItemInMainHand();
            if (heldItem == null || heldItem.getType() == Material.AIR) {
                player.sendMessage("§c§lSHOP §7» §cHold an item to list it!");
                plugin.getSoundService().playLossSound(player);
                return;
            }
            
            player.closeInventory();
            player.sendMessage("§e§lSHOP §7» §eType the price for your item in chat:");
            player.sendMessage("§7Item: §f" + heldItem.getType().name());
            awaitingShopPrice.put(player, heldItem.clone());
            return;
        }
        
        if (slot >= 19 && slot < 43 && clicked.getType() != Material.PURPLE_STAINED_GLASS_PANE) {
            if (event.getClick().isRightClick()) {
                List<ShopListing> myListings = plugin.getShopService().getPlayerListings(player.getUniqueId());
                int index = slot - 19;
                
                if (index < myListings.size()) {
                    boolean success = plugin.getShopService().removeListing(player, index);
                    if (success) {
                        plugin.getSoundService().playClickSound(player);
                        openMyShopMenu(player);
                    }
                }
            }
        }
    }
    
    private void showTutorial(Player player) {
        player.sendMessage("§6§l━━━━━━━━━━━━ CASINO TUTORIAL ━━━━━━━━━━━━");
        player.sendMessage("§e§lWelcome to Snipez Casino!");
        player.sendMessage("§7");
        player.sendMessage("§6How to Play:");
        player.sendMessage("§7• Use §a/casino §7to open the main menu");
        player.sendMessage("§7• Click on any game to start playing");
        player.sendMessage("§7• Choose your bet amount from the options");
        player.sendMessage("§7• Some games offer side bets for bigger wins!");
        player.sendMessage("§7");
        player.sendMessage("§6Special Features:");
        player.sendMessage("§7• §eRakeback: §7Get 3% of losses back daily");
        player.sendMessage("§7• §eStats: §7Track your gambling performance");
        player.sendMessage("§7• §eLeaderboard: §7Compete with other players");
        player.sendMessage("§7• §eCase Battles: §7PvP case opening");
        player.sendMessage("§7");
        player.sendMessage("§aGood luck and gamble responsibly!");
        player.sendMessage("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        plugin.getSoundService().playClickSound(player);
    }
    
    private void handleBettingMenuClick(Player player, String title, ItemStack clicked) {
        double betAmount = 0;
        
        switch (clicked.getType()) {
            case GOLD_NUGGET:
                betAmount = 10;
                break;
            case GOLD_INGOT:
                betAmount = 50;
                break;
            case GOLD_BLOCK:
                betAmount = 100;
                break;
            case DIAMOND:
                betAmount = 500;
                break;
            case EMERALD:
                player.closeInventory();
                player.sendMessage("§aType your bet amount in chat:");
                awaitingBetInput.put(player, awaitingGameType.get(player));
                return;
            case BARRIER:
                openCasinoMenu(player);
                return;
        }
        
        if (betAmount > 0) {
            String gameType = awaitingGameType.get(player);
            tempBetAmounts.put(player, betAmount);
            
            switch (gameType) {
                case "slots":
                    player.closeInventory();
                    new Slots(plugin, player, betAmount, this).spin();
                    break;
                case "roulette":
                    openRouletteTypeMenu(player, betAmount);
                    break;
                case "blackjack":
                    openBlackjackBettingMenu(player, betAmount);
                    break;
                case "baccarat":
                    openBaccaratBetTypeMenu(player, betAmount);
                    break;
                case "keno":
                    tempKenoNumbers.put(player, new HashSet<>());
                    openKenoNumberSelection(player, betAmount);
                    break;
            }
        }
    }
    
    private void handleBlackjackSideBetsClick(Player player, ItemStack clicked) {
        double mainBet = tempBetAmounts.get(player);
        Map<String, Double> sideBets = tempSideBets.computeIfAbsent(player, k -> new HashMap<>());
        
        if (clicked.getType() == Material.YELLOW_DYE) {
            player.closeInventory();
            player.sendMessage("§aType Perfect Pairs side bet amount:");
            awaitingBetInput.put(player, "blackjack_pp");
        } else if (clicked.getType() == Material.ORANGE_DYE) {
            player.closeInventory();
            player.sendMessage("§aType 21+3 side bet amount:");
            awaitingBetInput.put(player, "blackjack_21");
        } else if (clicked.getType() == Material.LIME_WOOL) {
            player.closeInventory();
            double ppBet = sideBets.getOrDefault("perfectpairs", 0.0);
            double twentyOneBet = sideBets.getOrDefault("21+3", 0.0);
            
            Blackjack game = new Blackjack(plugin, player, mainBet, ppBet, twentyOneBet);
            game.start();
            
            tempBetAmounts.remove(player);
            tempSideBets.remove(player);
        } else if (clicked.getType() == Material.BARRIER) {
            openCasinoMenu(player);
            tempBetAmounts.remove(player);
            tempSideBets.remove(player);
        }
    }
    
    private void handleBaccaratBetTypeClick(Player player, ItemStack clicked) {
        double mainBet = tempBetAmounts.get(player);
        
        String betType = null;
        if (clicked.getType() == Material.BLUE_WOOL) {
            betType = "player";
        } else if (clicked.getType() == Material.RED_WOOL) {
            betType = "banker";
        } else if (clicked.getType() == Material.YELLOW_WOOL) {
            betType = "tie";
        } else if (clicked.getType() == Material.BARRIER) {
            openBettingMenu(player, "Baccarat");
            return;
        }
        
        if (betType != null) {
            tempBaccaratBetType.put(player, betType);
            openBaccaratSideBetsMenu(player, mainBet, betType);
        }
    }
    
    private void handleBaccaratSideBetsClick(Player player, ItemStack clicked) {
        double mainBet = tempBetAmounts.get(player);
        String betType = tempBaccaratBetType.get(player);
        Map<String, Double> sideBets = tempSideBets.computeIfAbsent(player, k -> new HashMap<>());
        
        if (clicked.getType() == Material.RED_DYE) {
            player.closeInventory();
            player.sendMessage("§aType Dragon Bonus side bet amount:");
            awaitingBetInput.put(player, "baccarat_dragon");
        } else if (clicked.getType() == Material.YELLOW_DYE) {
            player.closeInventory();
            player.sendMessage("§aType Perfect Pairs side bet amount:");
            awaitingBetInput.put(player, "baccarat_pairs");
        } else if (clicked.getType() == Material.LIME_WOOL) {
            player.closeInventory();
            double dragonBet = sideBets.getOrDefault("dragon", 0.0);
            double pairsBet = sideBets.getOrDefault("pairs", 0.0);
            
            Baccarat game = new Baccarat(plugin, player, betType, mainBet, dragonBet, pairsBet);
            game.start();
            
            tempBetAmounts.remove(player);
            tempSideBets.remove(player);
            tempBaccaratBetType.remove(player);
        } else if (clicked.getType() == Material.BARRIER) {
            openCasinoMenu(player);
            tempBetAmounts.remove(player);
            tempSideBets.remove(player);
            tempBaccaratBetType.remove(player);
        }
    }
    
    private void handleRouletteTypeClick(Player player, ItemStack clicked) {
        double bet = tempBetAmounts.get(player);
        String betType = null;
        int number = 0;
        
        switch (clicked.getType()) {
            case RED_WOOL:
                betType = "red";
                break;
            case BLACK_WOOL:
                betType = "black";
                break;
            case IRON_INGOT:
                betType = "even";
                break;
            case GOLD_INGOT:
                betType = "odd";
                break;
            case BLUE_WOOL:
                betType = "low";
                break;
            case PURPLE_WOOL:
                betType = "high";
                break;
            case NETHER_STAR:
                openRouletteNumberSelection(player, bet);
                return;
            case BARRIER:
                openCasinoMenu(player);
                tempBetAmounts.remove(player);
                return;
        }
        
        if (betType != null) {
            player.closeInventory();
            new Roulette(plugin, player, betType, bet, number).spin();
            tempBetAmounts.remove(player);
        }
    }
    
    private void handleRouletteNumberClick(Player player, int slot, ItemStack clicked) {
        double bet = tempBetAmounts.get(player);
        
        if (clicked.getType() == Material.BARRIER) {
            openRouletteTypeMenu(player, bet);
            return;
        }
        
        if (clicked.getType() == Material.RED_WOOL || clicked.getType() == Material.BLACK_WOOL || clicked.getType() == Material.LIME_WOOL) {
            int number = slot - 9;
            if (number >= 0 && number <= 36) {
                player.closeInventory();
                new Roulette(plugin, player, "number", bet, number).spin();
                tempBetAmounts.remove(player);
            }
        }
    }
    
    private void handleCoinflipMenuClick(Player player, ItemStack clicked) {
        if (clicked.getType() == Material.SUNFLOWER) {
            player.closeInventory();
            player.sendMessage("§aType your coinflip bet amount:");
            awaitingBetInput.put(player, "coinflip_create");
        } else if (clicked.getType() == Material.GOLD_BLOCK && clicked.hasItemMeta()) {
            String name = clicked.getItemMeta().getDisplayName();
            if (name.contains("Challenge from")) {
                String challengerName = name.replace("§6Challenge from ", "");
                Player challenger = Bukkit.getPlayer(challengerName);
                if (challenger != null) {
                    Coinflip flip = coinflipManager.getPlayerChallenge(challenger);
                    if (flip != null) {
                        player.closeInventory();
                        flip.accept(player);
                    }
                }
            }
        } else if (clicked.getType() == Material.BARRIER) {
            openCasinoMenu(player);
        }
    }
    
    private void handleKenoNumberClick(Player player, int slot, ItemStack clicked) {
        if (clicked.getType() == Material.EMERALD_BLOCK) {
            Set<Integer> selected = tempKenoNumbers.get(player);
            if (selected == null || selected.isEmpty()) {
                player.sendMessage("§cYou must select at least 1 number!");
                return;
            }
            player.closeInventory();
            double bet = tempBetAmounts.get(player);
            new Keno(plugin, player, bet, selected).draw();
            tempKenoNumbers.remove(player);
            tempBetAmounts.remove(player);
        } else if (clicked.getType() == Material.BARRIER) {
            openCasinoMenu(player);
            tempKenoNumbers.remove(player);
            tempBetAmounts.remove(player);
        } else if (clicked.getType() == Material.WHITE_WOOL || clicked.getType() == Material.LIME_WOOL) {
            int number = slot - 9;
            if (number >= 1 && number <= 40) {
                Set<Integer> selected = tempKenoNumbers.computeIfAbsent(player, k -> new HashSet<>());
                if (selected.contains(number)) {
                    selected.remove(number);
                } else if (selected.size() < 10) {
                    selected.add(number);
                }
                openKenoNumberSelection(player, tempBetAmounts.get(player));
            }
        }
    }
    
    private void handleBlackjackGameClick(Player player, ItemStack clicked) {
        Blackjack game = activeBlackjackGames.get(player);
        if (game == null) {
            player.closeInventory();
            return;
        }

        if (clicked.getType() == Material.LIME_WOOL) {
            game.hit();
        } else if (clicked.getType() == Material.RED_WOOL) {
            activeBlackjackGames.remove(player);
            game.stand();
        } else if (clicked.getType() == Material.GOLD_INGOT && game.canDoubleDown()) {
            activeBlackjackGames.remove(player);
            game.doubleDown();
        }
    }
    
    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        
        if (awaitingShopPrice.containsKey(player)) {
            event.setCancelled(true);
            String input = event.getMessage();
            ItemStack item = awaitingShopPrice.remove(player);
            
            double price;
            try {
                price = Double.parseDouble(input);
                if (price <= 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                player.sendMessage("§c§lSHOP §7» §cInvalid price! Please enter a positive number.");
                plugin.getSoundService().playLossSound(player);
                return;
            }
            
            boolean success = plugin.getShopService().addListing(player, item, price);
            if (success) {
                plugin.getSoundService().playWinSound(player);
                player.getInventory().setItemInMainHand(null);
            }
            return;
        }
        
        if (!awaitingBetInput.containsKey(player)) return;
        
        event.setCancelled(true);
        String input = event.getMessage();
        String type = awaitingBetInput.remove(player);
        
        double amount;
        try {
            amount = Double.parseDouble(input);
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            player.sendMessage("§cInvalid amount! Please enter a positive number.");
            return;
        }
        
        if (plugin.getEconomy().getBalance(player) < amount) {
            player.sendMessage("§cInsufficient funds!");
            return;
        }
        
        switch (type) {
            case "blackjack_pp":
                tempSideBets.computeIfAbsent(player, k -> new HashMap<>()).put("perfectpairs", amount);
                player.sendMessage("§aPerfect Pairs bet set to $" + String.format("%.2f", amount));
                Bukkit.getScheduler().runTask(plugin, () -> 
                    openBlackjackBettingMenu(player, tempBetAmounts.get(player)));
                break;
            case "blackjack_21":
                tempSideBets.computeIfAbsent(player, k -> new HashMap<>()).put("21+3", amount);
                player.sendMessage("§a21+3 bet set to $" + String.format("%.2f", amount));
                Bukkit.getScheduler().runTask(plugin, () -> 
                    openBlackjackBettingMenu(player, tempBetAmounts.get(player)));
                break;
            case "baccarat_dragon":
                tempSideBets.computeIfAbsent(player, k -> new HashMap<>()).put("dragon", amount);
                player.sendMessage("§aDragon Bonus bet set to $" + String.format("%.2f", amount));
                Bukkit.getScheduler().runTask(plugin, () -> 
                    openBaccaratSideBetsMenu(player, tempBetAmounts.get(player), tempBaccaratBetType.get(player)));
                break;
            case "baccarat_pairs":
                tempSideBets.computeIfAbsent(player, k -> new HashMap<>()).put("pairs", amount);
                player.sendMessage("§aPerfect Pairs bet set to $" + String.format("%.2f", amount));
                Bukkit.getScheduler().runTask(plugin, () -> 
                    openBaccaratSideBetsMenu(player, tempBetAmounts.get(player), tempBaccaratBetType.get(player)));
                break;
            case "roulette_number":
                int num;
                try {
                    num = Integer.parseInt(input);
                    if (num < 0 || num > 36) throw new NumberFormatException();
                } catch (NumberFormatException e) {
                    player.sendMessage("§cInvalid number! Must be 0-36.");
                    return;
                }
                player.sendMessage("§aPlaying roulette on number " + num);
                new Roulette(plugin, player, "number", tempBetAmounts.get(player), num).spin();
                tempBetAmounts.remove(player);
                break;
            case "coinflip_create":
                Coinflip flip = coinflipManager.createChallenge(player, amount);
                if (flip != null) {
                    Bukkit.broadcastMessage("§e" + player.getName() + " §7created a coinflip for §6$" + 
                        String.format("%.2f", amount) + "§7! Type /casino to accept!");
                    player.sendMessage("§aChallenge created! Waiting for someone to accept...");
                }
                break;
            default:
                String gameType = type;
                tempBetAmounts.put(player, amount);
                awaitingGameType.put(player, gameType);
                Bukkit.getScheduler().runTask(plugin, () -> {
                    switch (gameType) {
                        case "slots":
                            new Slots(plugin, player, amount, this).spin();
                            break;
                        case "roulette":
                            openRouletteTypeMenu(player, amount);
                            break;
                        case "blackjack":
                            openBlackjackBettingMenu(player, amount);
                            break;
                        case "baccarat":
                            openBaccaratBetTypeMenu(player, amount);
                            break;
                        case "keno":
                            tempKenoNumbers.put(player, new HashSet<>());
                            openKenoNumberSelection(player, amount);
                            break;
                    }
                });
                break;
        }
    }
    
    public static void openBlackjackGUI(Player player, Blackjack game) {
        activeBlackjackGames.put(player, game);
        
        Inventory gui = Bukkit.createInventory(null, 54, "§0§lBlackjack Table");

        ItemStack divider = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta dividerMeta = divider.getItemMeta();
        dividerMeta.setDisplayName(" ");
        divider.setItemMeta(dividerMeta);

        for (int i = 0; i < 9; i++) {
            gui.setItem(i + 18, divider);
        }

        updateBlackjackDisplay(gui, game);

        ItemStack hit = new ItemStack(Material.LIME_WOOL);
        ItemMeta hitMeta = hit.getItemMeta();
        hitMeta.setDisplayName("§a§lHIT");
        hitMeta.setLore(Arrays.asList("§7Draw another card"));
        hit.setItemMeta(hitMeta);

        ItemStack stand = new ItemStack(Material.RED_WOOL);
        ItemMeta standMeta = stand.getItemMeta();
        standMeta.setDisplayName("§c§lSTAND");
        standMeta.setLore(Arrays.asList("§7Keep your current hand"));
        stand.setItemMeta(standMeta);

        ItemStack doubleDown = new ItemStack(Material.GOLD_INGOT);
        ItemMeta doubleMeta = doubleDown.getItemMeta();
        doubleMeta.setDisplayName("§6§lDOUBLE DOWN");
        doubleMeta.setLore(Arrays.asList(
            "§7Double your bet",
            "§7Get one more card",
            "§7Then auto-stand"
        ));
        doubleDown.setItemMeta(doubleMeta);

        gui.setItem(47, hit);
        gui.setItem(49, stand);
        if (game.canDoubleDown()) {
            gui.setItem(51, doubleDown);
        }

        player.openInventory(gui);
    }

    private static void updateBlackjackDisplay(Inventory gui, Blackjack game) {
        List<Card> dealerHand = game.getDealerHand();
        List<Card> playerHand = game.getPlayerHand();
        boolean hideDealer = game.isHidingDealer();

        int dealerSlot = 2;
        for (int i = 0; i < dealerHand.size(); i++) {
            if (i == 1 && hideDealer) {
                gui.setItem(dealerSlot++, CardItem.createHiddenCard());
            } else {
                gui.setItem(dealerSlot++, CardItem.createCard(dealerHand.get(i)));
            }
        }

        ItemStack dealerInfo = new ItemStack(Material.PAPER);
        ItemMeta dealerMeta = dealerInfo.getItemMeta();
        dealerMeta.setDisplayName("§c§lDealer's Hand");
        int dealerValue = hideDealer ? game.getCardValue(dealerHand.get(0)) : game.getHandValue(dealerHand);
        dealerMeta.setLore(Arrays.asList("§7Value: §f" + (hideDealer ? dealerValue + " + ?" : dealerValue)));
        dealerInfo.setItemMeta(dealerMeta);
        gui.setItem(0, dealerInfo);

        int playerSlot = 29;
        for (Card card : playerHand) {
            gui.setItem(playerSlot++, CardItem.createCard(card));
        }

        ItemStack playerInfo = new ItemStack(Material.EMERALD);
        ItemMeta playerMeta = playerInfo.getItemMeta();
        playerMeta.setDisplayName("§a§lYour Hand");
        List<String> lore = new java.util.ArrayList<>();
        lore.add("§7Value: §f" + game.getHandValue(playerHand));
        lore.add("§7Main Bet: §6$" + String.format("%.2f", game.getBet()));
        if (game.getPerfectPairsBet() > 0) {
            lore.add("§6Perfect Pairs: §e$" + String.format("%.2f", game.getPerfectPairsBet()));
        }
        if (game.getTwentyOneThreeBet() > 0) {
            lore.add("§621+3: §e$" + String.format("%.2f", game.getTwentyOneThreeBet()));
        }
        playerMeta.setLore(lore);
        playerInfo.setItemMeta(playerMeta);
        gui.setItem(27, playerInfo);
    }

    public static void openBaccaratGUI(Player player, Baccarat game) {
        activeBaccaratGames.put(player, game);
        
        Inventory gui = Bukkit.createInventory(null, 54, "§0§lBaccarat Table");

        ItemStack divider = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta dividerMeta = divider.getItemMeta();
        dividerMeta.setDisplayName(" ");
        divider.setItemMeta(dividerMeta);

        for (int i = 0; i < 9; i++) {
            gui.setItem(i + 22, divider);
        }

        updateBaccaratDisplay(gui, game);

        player.openInventory(gui);
    }

    private static void updateBaccaratDisplay(Inventory gui, Baccarat game) {
        List<Card> playerHand = game.getPlayerHand();
        List<Card> bankerHand = game.getBankerHand();

        int playerSlot = 2;
        for (Card card : playerHand) {
            gui.setItem(playerSlot++, CardItem.createCard(card));
        }

        ItemStack playerInfo = new ItemStack(Material.BLUE_CONCRETE);
        ItemMeta playerMeta = playerInfo.getItemMeta();
        playerMeta.setDisplayName("§b§lPlayer's Hand");
        playerMeta.setLore(Arrays.asList("§7Value: §f" + game.getHandValue(playerHand)));
        playerInfo.setItemMeta(playerMeta);
        gui.setItem(0, playerInfo);

        int bankerSlot = 11;
        for (Card card : bankerHand) {
            gui.setItem(bankerSlot++, CardItem.createCard(card));
        }

        ItemStack bankerInfo = new ItemStack(Material.RED_CONCRETE);
        ItemMeta bankerMeta = bankerInfo.getItemMeta();
        bankerMeta.setDisplayName("§c§lBanker's Hand");
        bankerMeta.setLore(Arrays.asList("§7Value: §f" + game.getHandValue(bankerHand)));
        bankerInfo.setItemMeta(bankerMeta);
        gui.setItem(9, bankerInfo);

        ItemStack betInfo = new ItemStack(Material.GOLD_INGOT);
        ItemMeta betMeta = betInfo.getItemMeta();
        betMeta.setDisplayName("§e§lYour Bet");
        List<String> betLore = new java.util.ArrayList<>();
        betLore.add("§7Betting on: §f" + game.getBetType().toUpperCase());
        betLore.add("§7Main Bet: §6$" + String.format("%.2f", game.getBet()));
        if (game.getDragonBonusBet() > 0) {
            betLore.add("§6Dragon Bonus: §e$" + String.format("%.2f", game.getDragonBonusBet()));
        }
        if (game.getPerfectPairsBet() > 0) {
            betLore.add("§6Perfect Pairs: §e$" + String.format("%.2f", game.getPerfectPairsBet()));
        }
        betMeta.setLore(betLore);
        betInfo.setItemMeta(betMeta);
        gui.setItem(49, betInfo);
    }
    
    public static void removeActiveGame(Player player) {
        activeBlackjackGames.remove(player);
        activeBaccaratGames.remove(player);
    }
    
    public static void updateBlackjackGUI(Player player, Blackjack game) {
        if (player.getOpenInventory() != null && 
            player.getOpenInventory().getTitle().equals("§0§lBlackjack Table")) {
            updateBlackjackDisplay(player.getOpenInventory().getTopInventory(), game);
        }
    }
    
    public static void updateBaccaratGUI(Player player, Baccarat game) {
        if (player.getOpenInventory() != null && 
            player.getOpenInventory().getTitle().equals("§0§lBaccarat Table")) {
            updateBaccaratDisplay(player.getOpenInventory().getTopInventory(), game);
        }
    }
    
    private ItemStack createGameItem(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Arrays.asList(lore));
        item.setItemMeta(meta);
        return item;
    }
    
    private ItemStack createBetItem(Material material, String name, String... lore) {
        return createGameItem(material, name, lore);
    }
    
    public void openSpinningWheel(Player player, String betType, double bet, int betNumber, int finalResult) {
        plugin.getSoundService().playSpinSound(player);
        Inventory gui = Bukkit.createInventory(null, 54, "§c§lRoulete Wheel Spinning...");
        
        int[] rouletteWheel = {0, 32, 15, 19, 4, 21, 2, 25, 17, 34, 6, 27, 13, 36, 11, 30, 8, 23, 10, 
                              5, 24, 16, 33, 1, 20, 14, 31, 9, 22, 18, 29, 7, 28, 12, 35, 3, 26};
        
        final int[] spinCount = {0};
        final int maxSpins = 40;
        final int slowDownAt = 30;
        
        new BukkitRunnable() {
            @Override
            public void run() {
                if (spinCount[0] >= maxSpins) {
                    cancel();
                    player.closeInventory();
                    showRouletteResult(player, betType, bet, betNumber, finalResult);
                    return;
                }
                
                int delay = spinCount[0] < slowDownAt ? 2 : 4 + (spinCount[0] - slowDownAt);
                int currentIndex = spinCount[0] % rouletteWheel.length;
                int displayNumber = spinCount[0] >= maxSpins - 3 ? finalResult : rouletteWheel[currentIndex];
                
                updateWheelDisplay(gui, displayNumber, spinCount[0], maxSpins);
                spinCount[0]++;
            }
        }.runTaskTimer(plugin, 0L, 3L);
        
        player.openInventory(gui);
    }
    
    private void updateWheelDisplay(Inventory gui, int currentNumber, int spinCount, int maxSpins) {
        gui.clear();
        
        Material numberMaterial = getRouletteNumberMaterial(currentNumber);
        String numberColor = getRouletteNumberColor(currentNumber);
        
        ItemStack centerNumber = createGameItem(numberMaterial, 
            numberColor + "§l" + currentNumber,
            "§7Spinning...",
            "§7Progress: " + spinCount + "/" + maxSpins);
        
        ItemStack wheel1 = createGameItem(Material.RED_CONCRETE, "§c●");
        ItemStack wheel2 = createGameItem(Material.BLACK_CONCRETE, "§0●");
        ItemStack wheel3 = createGameItem(Material.LIME_CONCRETE, "§a●");
        
        gui.setItem(22, centerNumber);
        
        int[] wheelSlots = {12, 13, 14, 21, 23, 30, 31, 32};
        for (int i = 0; i < wheelSlots.length; i++) {
            ItemStack wheelPiece = i % 3 == 0 ? wheel1 : (i % 3 == 1 ? wheel2 : wheel3);
            gui.setItem(wheelSlots[i], wheelPiece);
        }
        
        fillEmpty(gui, Material.GRAY_STAINED_GLASS_PANE);
    }
    
    private void showRouletteResult(Player player, String betType, double bet, int betNumber, int result) {
        Inventory resultGui = Bukkit.createInventory(null, 27, "§6§lRoulette Result");
        
        Material resultMaterial = getRouletteNumberMaterial(result);
        String resultColor = getRouletteNumberColor(result);
        
        ItemStack resultItem = createGameItem(resultMaterial,
            resultColor + "§l" + result,
            "§7Your bet: §e" + betType,
            "§7Amount: §6$" + String.format("%.2f", bet));
        
        resultGui.setItem(13, resultItem);
        fillEmpty(resultGui, Material.BLACK_STAINED_GLASS_PANE);
        
        player.openInventory(resultGui);
        
        new BukkitRunnable() {
            @Override
            public void run() {
                player.closeInventory();
                Roulette roulette = new Roulette(plugin, player, betType, bet, betNumber);
                roulette.completeSpin(result);
            }
        }.runTaskLater(plugin, 40L);
    }
    
    private Material getRouletteNumberMaterial(int number) {
        if (number == 0) return Material.LIME_WOOL;
        Set<Integer> redNumbers = new HashSet<>(Arrays.asList(
            1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36
        ));
        return redNumbers.contains(number) ? Material.RED_WOOL : Material.BLACK_WOOL;
    }
    
    private String getRouletteNumberColor(int number) {
        if (number == 0) return "§a";
        Set<Integer> redNumbers = new HashSet<>(Arrays.asList(
            1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36
        ));
        return redNumbers.contains(number) ? "§c" : "§0";
    }
    
    private void fillEmpty(Inventory gui, Material material) {
        ItemStack filler = new ItemStack(material);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.setDisplayName(" ");
        filler.setItemMeta(fillerMeta);
        
        for (int i = 0; i < gui.getSize(); i++) {
            if (gui.getItem(i) == null) {
                gui.setItem(i, filler);
            }
        }
    }
}
