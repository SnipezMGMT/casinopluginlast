package com.aidean.casinoplugin;

import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import java.util.ArrayList;
import java.util.List;

public class Blackjack {
    private final CasinoPlugin plugin;
    private final Player player;
    private double bet;
    private double perfectPairsBet;
    private double twentyOneThreeBet;
    private final Deck deck;
    private final List<Card> playerHand;
    private final List<Card> dealerHand;
    private boolean hideDealer;
    private double insuranceBet;

    public Blackjack(CasinoPlugin plugin, Player player, double bet, double perfectPairsBet, double twentyOneThreeBet) {
        this.plugin = plugin;
        this.player = player;
        this.bet = bet;
        this.perfectPairsBet = perfectPairsBet;
        this.twentyOneThreeBet = twentyOneThreeBet;
        this.deck = new Deck();
        this.playerHand = new ArrayList<>();
        this.dealerHand = new ArrayList<>();
        this.hideDealer = true;
        this.insuranceBet = 0;
    }

    public void start() {
        double totalBet = bet + perfectPairsBet + twentyOneThreeBet;
        EconomyResponse response = plugin.getEconomy().withdrawPlayer(player, totalBet);
        if (!response.transactionSuccess()) {
            player.sendMessage("§cFailed to place bet: " + response.errorMessage);
            return;
        }
        
        player.sendMessage("§e§l=== BLACKJACK ===");
        player.sendMessage("§aBet placed: $" + String.format("%.2f", bet));
        if (perfectPairsBet > 0) {
            player.sendMessage("§6Perfect Pairs bet: $" + String.format("%.2f", perfectPairsBet));
        }
        if (twentyOneThreeBet > 0) {
            player.sendMessage("§621+3 bet: $" + String.format("%.2f", twentyOneThreeBet));
        }
        
        playerHand.add(deck.draw());
        dealerHand.add(deck.draw());
        playerHand.add(deck.draw());
        dealerHand.add(deck.draw());

        checkSideBets();
        displayHands(true);

        int playerValue = getHandValue(playerHand);
        int dealerValue = getHandValue(dealerHand);

        if (playerValue == 21) {
            if (dealerValue == 21) {
                player.sendMessage("§e§lBoth have BLACKJACK! Push!");
                displayHands(false);
                win(bet);
                endGame();
                return;
            }
            player.sendMessage("§6§lBLACKJACK! You win!");
            displayHands(false);
            win(bet * 2.5);
            endGame();
            return;
        }

        GUIManager.openBlackjackGUI(player, this);
    }
    
    private void checkSideBets() {
        if (perfectPairsBet > 0) {
            String pairType = checkPerfectPairs();
            if (pairType != null) {
                double payout = 0;
                switch (pairType) {
                    case "PERFECT":
                        payout = perfectPairsBet * 26;
                        player.sendMessage("§6§l✦ PERFECT PAIR! §e+$" + String.format("%.2f", payout));
                        break;
                    case "COLORED":
                        payout = perfectPairsBet * 13;
                        player.sendMessage("§6§l✦ COLORED PAIR! §e+$" + String.format("%.2f", payout));
                        break;
                    case "MIXED":
                        payout = perfectPairsBet * 7;
                        player.sendMessage("§6§l✦ MIXED PAIR! §e+$" + String.format("%.2f", payout));
                        break;
                }
                if (payout > 0) {
                    plugin.getEconomy().depositPlayer(player, payout);
                }
            }
        }
        
        if (twentyOneThreeBet > 0 && dealerHand.size() > 0) {
            String handType = check21Plus3();
            if (handType != null) {
                double payout = 0;
                switch (handType) {
                    case "SUITED_TRIPS":
                        payout = twentyOneThreeBet * 101;
                        player.sendMessage("§6§l✦ SUITED TRIPS! §e+$" + String.format("%.2f", payout));
                        break;
                    case "STRAIGHT_FLUSH":
                        payout = twentyOneThreeBet * 41;
                        player.sendMessage("§6§l✦ STRAIGHT FLUSH! §e+$" + String.format("%.2f", payout));
                        break;
                    case "THREE_OF_KIND":
                        payout = twentyOneThreeBet * 31;
                        player.sendMessage("§6§l✦ THREE OF A KIND! §e+$" + String.format("%.2f", payout));
                        break;
                    case "STRAIGHT":
                        payout = twentyOneThreeBet * 11;
                        player.sendMessage("§6§l✦ STRAIGHT! §e+$" + String.format("%.2f", payout));
                        break;
                    case "FLUSH":
                        payout = twentyOneThreeBet * 6;
                        player.sendMessage("§6§l✦ FLUSH! §e+$" + String.format("%.2f", payout));
                        break;
                }
                if (payout > 0) {
                    plugin.getEconomy().depositPlayer(player, payout);
                }
            }
        }
    }
    
    private String checkPerfectPairs() {
        if (playerHand.size() != 2) return null;
        
        Card card1 = playerHand.get(0);
        Card card2 = playerHand.get(1);
        
        if (card1.getRank() != card2.getRank()) return null;
        
        if (card1.getSuit() == card2.getSuit()) {
            return "PERFECT";
        }
        
        boolean bothRed = (card1.getSuit() == Card.Suit.HEARTS || card1.getSuit() == Card.Suit.DIAMONDS) &&
                         (card2.getSuit() == Card.Suit.HEARTS || card2.getSuit() == Card.Suit.DIAMONDS);
        boolean bothBlack = (card1.getSuit() == Card.Suit.CLUBS || card1.getSuit() == Card.Suit.SPADES) &&
                           (card2.getSuit() == Card.Suit.CLUBS || card2.getSuit() == Card.Suit.SPADES);
        
        if (bothRed || bothBlack) {
            return "COLORED";
        }
        
        return "MIXED";
    }
    
    private String check21Plus3() {
        if (playerHand.size() != 2 || dealerHand.size() < 1) return null;
        
        Card p1 = playerHand.get(0);
        Card p2 = playerHand.get(1);
        Card d1 = dealerHand.get(0);
        
        boolean allSameSuit = (p1.getSuit() == p2.getSuit() && p2.getSuit() == d1.getSuit());
        boolean allSameRank = (p1.getRank() == p2.getRank() && p2.getRank() == d1.getRank());
        
        if (allSameSuit && allSameRank) {
            return "SUITED_TRIPS";
        }
        
        if (allSameRank) {
            return "THREE_OF_KIND";
        }
        
        int[] values = new int[]{
            getRankValue(p1.getRank()),
            getRankValue(p2.getRank()),
            getRankValue(d1.getRank())
        };
        java.util.Arrays.sort(values);
        
        boolean isStraight = (values[1] == values[0] + 1 && values[2] == values[1] + 1) ||
                            (values[0] == 1 && values[1] == 12 && values[2] == 13);
        
        if (allSameSuit && isStraight) {
            return "STRAIGHT_FLUSH";
        }
        
        if (isStraight) {
            return "STRAIGHT";
        }
        
        if (allSameSuit) {
            return "FLUSH";
        }
        
        return null;
    }
    
    private int getRankValue(Card.Rank rank) {
        switch (rank) {
            case ACE: return 1;
            case TWO: return 2;
            case THREE: return 3;
            case FOUR: return 4;
            case FIVE: return 5;
            case SIX: return 6;
            case SEVEN: return 7;
            case EIGHT: return 8;
            case NINE: return 9;
            case TEN: return 10;
            case JACK: return 11;
            case QUEEN: return 12;
            case KING: return 13;
            default: return 0;
        }
    }

    public void hit() {
        playerHand.add(deck.draw());
        displayHands(true);
        GUIManager.updateBlackjackGUI(player, this);

        int playerValue = getHandValue(playerHand);
        if (playerValue > 21) {
            player.sendMessage("§c§lBUST! You lose!");
            player.closeInventory();
            endGame();
        } else if (playerValue == 21) {
            stand();
        }
    }
    
    public void doubleDown() {
        if (!canDoubleDown()) {
            player.sendMessage("§cCannot double down!");
            return;
        }
        
        EconomyResponse response = plugin.getEconomy().withdrawPlayer(player, bet);
        if (!response.transactionSuccess()) {
            player.sendMessage("§cFailed to double down: " + response.errorMessage);
            return;
        }
        
        bet *= 2;
        player.sendMessage("§6Doubled down! New bet: $" + String.format("%.2f", bet));
        
        playerHand.add(deck.draw());
        displayHands(true);
        GUIManager.updateBlackjackGUI(player, this);
        player.sendMessage("§7Drew: " + playerHand.get(playerHand.size() - 1));
        
        new BukkitRunnable() {
            @Override
            public void run() {
                stand();
            }
        }.runTaskLater(plugin, 20L);
    }

    public void stand() {
        player.closeInventory();
        hideDealer = false;
        player.sendMessage("§eYou stand with " + getHandValue(playerHand));
        
        new BukkitRunnable() {
            @Override
            public void run() {
                dealerPlay();
            }
        }.runTaskLater(plugin, 20L);
    }

    private void dealerPlay() {
        hideDealer = false;
        displayHands(false);
        
        while (getHandValue(dealerHand) < 17) {
            dealerHand.add(deck.draw());
            player.sendMessage("§7Dealer draws: " + dealerHand.get(dealerHand.size() - 1));
        }

        int playerValue = getHandValue(playerHand);
        int dealerValue = getHandValue(dealerHand);

        player.sendMessage("§eDealer's final hand: " + dealerValue);
        
        if (dealerValue > 21) {
            player.sendMessage("§a§lDealer BUSTS! You win!");
            win(bet * 2);
        } else if (playerValue > dealerValue) {
            player.sendMessage("§a§lYou win!");
            win(bet * 2);
        } else if (playerValue == dealerValue) {
            player.sendMessage("§e§lPUSH! Bet returned.");
            win(bet);
        } else {
            player.sendMessage("§c§lDealer wins!");
        }
        
        endGame();
    }

    private void win(double amount) {
        EconomyResponse response = plugin.getEconomy().depositPlayer(player, amount);
        if (!response.transactionSuccess()) {
            player.sendMessage("§cWarning: Failed to deposit winnings: " + response.errorMessage);
            plugin.getLogger().severe("Failed to deposit " + amount + " to " + player.getName() + ": " + response.errorMessage);
            return;
        }
        
        double profit = amount - bet;
        player.sendMessage("§aWinnings: $" + String.format("%.2f", amount) + 
                         " §7(Profit: " + (profit >= 0 ? "§a+" : "§c") + 
                         String.format("%.2f", profit) + "§7)");
        player.sendMessage("§7New balance: $" + String.format("%.2f", plugin.getEconomy().getBalance(player)));
    }

    private void endGame() {
        GUIManager.removeActiveGame(player);
    }

    private void displayHands(boolean hideDealer) {
        player.sendMessage("§e§lYour hand: §f" + formatHand(playerHand) + " §7(" + getHandValue(playerHand) + ")");
        
        if (hideDealer) {
            player.sendMessage("§c§lDealer's hand: §f" + dealerHand.get(0) + " §8[Hidden]");
        } else {
            player.sendMessage("§c§lDealer's hand: §f" + formatHand(dealerHand) + " §7(" + getHandValue(dealerHand) + ")");
        }
    }

    private String formatHand(List<Card> hand) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < hand.size(); i++) {
            if (i > 0) sb.append(" ");
            sb.append(hand.get(i).toString());
        }
        return sb.toString();
    }

    public Player getPlayer() {
        return player;
    }
    
    public List<Card> getPlayerHand() {
        return playerHand;
    }
    
    public List<Card> getDealerHand() {
        return dealerHand;
    }
    
    public double getBet() {
        return bet;
    }
    
    public boolean isHidingDealer() {
        return hideDealer;
    }
    
    public int getHandValue(List<Card> hand) {
        int value = 0;
        int aces = 0;

        for (Card card : hand) {
            value += card.getValue();
            if (card.getRank() == Card.Rank.ACE) {
                aces++;
            }
        }

        while (value > 21 && aces > 0) {
            value -= 10;
            aces--;
        }

        return value;
    }
    
    public int getCardValue(Card card) {
        return card.getValue();
    }
    
    public boolean canDoubleDown() {
        return playerHand.size() == 2 && plugin.getEconomy().getBalance(player) >= bet;
    }
    
    public double getPerfectPairsBet() {
        return perfectPairsBet;
    }
    
    public double getTwentyOneThreeBet() {
        return twentyOneThreeBet;
    }
}
