package com.aidean.casinoplugin;

import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import java.util.ArrayList;
import java.util.List;

public class Baccarat {
    private final CasinoPlugin plugin;
    private final Player player;
    private final String betType;
    private final double bet;
    private double dragonBonusBet;
    private double perfectPairsBet;
    private final Deck deck;
    private final List<Card> playerHand;
    private final List<Card> bankerHand;

    public Baccarat(CasinoPlugin plugin, Player player, String betType, double bet, double dragonBonusBet, double perfectPairsBet) {
        this.plugin = plugin;
        this.player = player;
        this.betType = betType;
        this.bet = bet;
        this.dragonBonusBet = dragonBonusBet;
        this.perfectPairsBet = perfectPairsBet;
        this.deck = new Deck();
        this.playerHand = new ArrayList<>();
        this.bankerHand = new ArrayList<>();
    }

    public void start() {
        double totalBet = bet + dragonBonusBet + perfectPairsBet;
        EconomyResponse response = plugin.getEconomy().withdrawPlayer(player, totalBet);
        if (!response.transactionSuccess()) {
            player.sendMessage("§cFailed to place bet: " + response.errorMessage);
            return;
        }
        
        player.sendMessage("§e§l=== BACCARAT ===");
        player.sendMessage("§aBet: $" + String.format("%.2f", bet) + " on §e" + betType.toUpperCase());
        if (dragonBonusBet > 0) {
            player.sendMessage("§6Dragon Bonus bet: $" + String.format("%.2f", dragonBonusBet));
        }
        if (perfectPairsBet > 0) {
            player.sendMessage("§6Perfect Pairs bet: $" + String.format("%.2f", perfectPairsBet));
        }
        
        new BukkitRunnable() {
            @Override
            public void run() {
                dealInitialCards();
            }
        }.runTaskLater(plugin, 20L);
    }

    private void dealInitialCards() {
        playerHand.add(deck.draw());
        bankerHand.add(deck.draw());
        playerHand.add(deck.draw());
        bankerHand.add(deck.draw());

        GUIManager.openBaccaratGUI(player, this);
        
        player.sendMessage("§bPlayer's hand: " + formatHand(playerHand) + " §7(" + getHandValue(playerHand) + ")");
        player.sendMessage("§cBanker's hand: " + formatHand(bankerHand) + " §7(" + getHandValue(bankerHand) + ")");

        int playerValue = getHandValue(playerHand);
        int bankerValue = getHandValue(bankerHand);

        if (playerValue >= 8 || bankerValue >= 8) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    player.closeInventory();
                    determineWinner();
                }
            }.runTaskLater(plugin, 40L);
            return;
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                applyThirdCardRules();
            }
        }.runTaskLater(plugin, 40L);
    }

    private void applyThirdCardRules() {
        int playerValue = getHandValue(playerHand);
        int bankerValue = getHandValue(bankerHand);

        Card playerThirdCard = null;

        if (playerValue <= 5) {
            playerThirdCard = deck.draw();
            playerHand.add(playerThirdCard);
            player.sendMessage("§bPlayer draws: " + playerThirdCard);
            GUIManager.updateBaccaratGUI(player, this);
            playerValue = getHandValue(playerHand);
        } else {
            player.sendMessage("§bPlayer stands with " + playerValue);
        }

        if (playerThirdCard == null) {
            if (bankerValue <= 5) {
                Card bankerThirdCard = deck.draw();
                bankerHand.add(bankerThirdCard);
                player.sendMessage("§cBanker draws: " + bankerThirdCard);
            } else {
                player.sendMessage("§cBanker stands with " + bankerValue);
            }
        } else {
            int thirdCardValue = playerThirdCard.getValue() % 10;
            boolean bankerDraws = false;

            if (bankerValue <= 2) {
                bankerDraws = true;
            } else if (bankerValue == 3 && thirdCardValue != 8) {
                bankerDraws = true;
            } else if (bankerValue == 4 && thirdCardValue >= 2 && thirdCardValue <= 7) {
                bankerDraws = true;
            } else if (bankerValue == 5 && thirdCardValue >= 4 && thirdCardValue <= 7) {
                bankerDraws = true;
            } else if (bankerValue == 6 && thirdCardValue >= 6 && thirdCardValue <= 7) {
                bankerDraws = true;
            }

            if (bankerDraws) {
                Card bankerThirdCard = deck.draw();
                bankerHand.add(bankerThirdCard);
                player.sendMessage("§cBanker draws: " + bankerThirdCard);
                GUIManager.updateBaccaratGUI(player, this);
            } else {
                player.sendMessage("§cBanker stands with " + bankerValue);
            }
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                player.closeInventory();
                determineWinner();
            }
        }.runTaskLater(plugin, 40L);
    }

    private void determineWinner() {
        int playerValue = getHandValue(playerHand);
        int bankerValue = getHandValue(bankerHand);

        player.sendMessage("§e§l=== FINAL RESULTS ===");
        player.sendMessage("§bPlayer's final: " + formatHand(playerHand) + " §7(" + playerValue + ")");
        player.sendMessage("§cBanker's final: " + formatHand(bankerHand) + " §7(" + bankerValue + ")");

        String result;
        double payout = 0;
        double sideBetWinnings = 0;

        if (playerValue == bankerValue) {
            result = "tie";
            if (betType.equals("tie")) {
                payout = bet * 9;
                player.sendMessage("§6§lTIE! You win!");
            } else {
                payout = bet;
                player.sendMessage("§e§lTIE! Bet returned.");
            }
        } else if (playerValue > bankerValue) {
            result = "player";
            if (betType.equals("player")) {
                payout = bet * 2;
                player.sendMessage("§a§lPLAYER WINS! You win!");
            } else {
                player.sendMessage("§c§lPLAYER WINS! You lose.");
            }
        } else {
            result = "banker";
            if (betType.equals("banker")) {
                payout = bet * 1.95;
                player.sendMessage("§a§lBANKER WINS! You win!");
            } else {
                player.sendMessage("§c§lBANKER WINS! You lose.");
            }
        }
        
        sideBetWinnings = checkSideBets(result);

        double totalPayout = payout + sideBetWinnings;
        if (totalPayout > 0) {
            EconomyResponse response = plugin.getEconomy().depositPlayer(player, totalPayout);
            if (!response.transactionSuccess()) {
                player.sendMessage("§cWarning: Failed to deposit winnings: " + response.errorMessage);
                plugin.getLogger().severe("Failed to deposit " + totalPayout + " to " + player.getName() + ": " + response.errorMessage);
            } else {
                double totalBet = bet + dragonBonusBet + perfectPairsBet;
                double profit = totalPayout - totalBet;
                player.sendMessage("§aTotal Winnings: $" + String.format("%.2f", totalPayout) + 
                                 " §7(Profit: " + (profit >= 0 ? "§a+" : "§c") + 
                                 String.format("%.2f", profit) + "§7)");
            }
        }
        
        player.sendMessage("§7New balance: $" + String.format("%.2f", plugin.getEconomy().getBalance(player)));
    }
    
    private double checkSideBets(String winner) {
        double totalSideBetWinnings = 0;
        
        if (perfectPairsBet > 0) {
            String playerPair = checkPairs(playerHand);
            String bankerPair = checkPairs(bankerHand);
            
            if (playerPair != null) {
                double payout = 0;
                switch (playerPair) {
                    case "PERFECT":
                        payout = perfectPairsBet * 26;
                        player.sendMessage("§6§l✦ PLAYER PERFECT PAIR! §e+$" + String.format("%.2f", payout));
                        break;
                    case "COLORED":
                        payout = perfectPairsBet * 13;
                        player.sendMessage("§6§l✦ PLAYER COLORED PAIR! §e+$" + String.format("%.2f", payout));
                        break;
                    case "MIXED":
                        payout = perfectPairsBet * 7;
                        player.sendMessage("§6§l✦ PLAYER MIXED PAIR! §e+$" + String.format("%.2f", payout));
                        break;
                }
                totalSideBetWinnings += payout;
            }
            
            if (bankerPair != null) {
                double payout = 0;
                switch (bankerPair) {
                    case "PERFECT":
                        payout = perfectPairsBet * 26;
                        player.sendMessage("§6§l✦ BANKER PERFECT PAIR! §e+$" + String.format("%.2f", payout));
                        break;
                    case "COLORED":
                        payout = perfectPairsBet * 13;
                        player.sendMessage("§6§l✦ BANKER COLORED PAIR! §e+$" + String.format("%.2f", payout));
                        break;
                    case "MIXED":
                        payout = perfectPairsBet * 7;
                        player.sendMessage("§6§l✦ BANKER MIXED PAIR! §e+$" + String.format("%.2f", payout));
                        break;
                }
                totalSideBetWinnings += payout;
            }
        }
        
        if (dragonBonusBet > 0 && !winner.equals("tie")) {
            int margin = Math.abs(getHandValue(playerHand) - getHandValue(bankerHand));
            boolean naturalWin = (winner.equals("player") && getHandValue(playerHand) >= 8 && playerHand.size() == 2) ||
                                (winner.equals("banker") && getHandValue(bankerHand) >= 8 && bankerHand.size() == 2);
            
            if ((winner.equals("player") || winner.equals("banker")) && margin > 0) {
                double payout = 0;
                if (naturalWin && margin >= 4) {
                    payout = dragonBonusBet * 31;
                    player.sendMessage("§6§l✦ DRAGON BONUS (Natural 9+4)! §e+$" + String.format("%.2f", payout));
                } else if (naturalWin) {
                    payout = dragonBonusBet * 11;
                    player.sendMessage("§6§l✦ DRAGON BONUS (Natural)! §e+$" + String.format("%.2f", payout));
                } else if (margin == 9) {
                    payout = dragonBonusBet * 31;
                    player.sendMessage("§6§l✦ DRAGON BONUS (9 margin)! §e+$" + String.format("%.2f", payout));
                } else if (margin == 8) {
                    payout = dragonBonusBet * 11;
                    player.sendMessage("§6§l✦ DRAGON BONUS (8 margin)! §e+$" + String.format("%.2f", payout));
                } else if (margin == 7) {
                    payout = dragonBonusBet * 7;
                    player.sendMessage("§6§l✦ DRAGON BONUS (7 margin)! §e+$" + String.format("%.2f", payout));
                } else if (margin == 6) {
                    payout = dragonBonusBet * 5;
                    player.sendMessage("§6§l✦ DRAGON BONUS (6 margin)! §e+$" + String.format("%.2f", payout));
                } else if (margin == 5) {
                    payout = dragonBonusBet * 3;
                    player.sendMessage("§6§l✦ DRAGON BONUS (5 margin)! §e+$" + String.format("%.2f", payout));
                } else if (margin == 4) {
                    payout = dragonBonusBet * 2;
                    player.sendMessage("§6§l✦ DRAGON BONUS (4 margin)! §e+$" + String.format("%.2f", payout));
                }
                totalSideBetWinnings += payout;
            }
        }
        
        return totalSideBetWinnings;
    }
    
    private String checkPairs(List<Card> hand) {
        if (hand.size() < 2) return null;
        
        Card card1 = hand.get(0);
        Card card2 = hand.get(1);
        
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

    private String formatHand(List<Card> hand) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < hand.size(); i++) {
            if (i > 0) sb.append(" ");
            sb.append(hand.get(i).toString());
        }
        return sb.toString();
    }

    public int getHandValue(List<Card> hand) {
        int value = 0;
        for (Card card : hand) {
            value += card.getValue();
        }
        return value % 10;
    }
    
    public List<Card> getPlayerHand() {
        return playerHand;
    }
    
    public List<Card> getBankerHand() {
        return bankerHand;
    }
    
    public double getBet() {
        return bet;
    }
    
    public String getBetType() {
        return betType;
    }
    
    public double getDragonBonusBet() {
        return dragonBonusBet;
    }
    
    public double getPerfectPairsBet() {
        return perfectPairsBet;
    }
}
