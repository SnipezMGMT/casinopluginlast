package com.aidean.casinoplugin;

import org.bukkit.Bukkit;

import java.io.File;
import java.sql.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerDataService {
    private final CasinoPlugin plugin;
    private final String dbPath;
    private final Map<UUID, PlayerData> cache = new ConcurrentHashMap<>();
    private final Object dbLock = new Object();
    
    public PlayerDataService(CasinoPlugin plugin) {
        this.plugin = plugin;
        File dataFolder = plugin.getDataFolder();
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
        this.dbPath = "jdbc:sqlite:" + dataFolder.getAbsolutePath() + "/playerdata.db";
        initializeDatabase();
    }
    
    private void initializeDatabase() {
        synchronized (dbLock) {
            try (Connection conn = DriverManager.getConnection(dbPath)) {
                String createTable = "CREATE TABLE IF NOT EXISTS player_data (" +
                    "uuid TEXT PRIMARY KEY," +
                    "total_wagered REAL DEFAULT 0," +
                    "total_won REAL DEFAULT 0," +
                    "total_lost REAL DEFAULT 0," +
                    "rakeback_balance REAL DEFAULT 0," +
                    "last_rakeback_claim INTEGER DEFAULT 0" +
                    ")";
                
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(createTable);
                }
                
                plugin.getLogger().info("Player database initialized successfully!");
            } catch (SQLException e) {
                plugin.getLogger().severe("Failed to initialize database: " + e.getMessage());
            }
        }
    }
    
    public CompletableFuture<PlayerData> loadPlayerData(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            if (cache.containsKey(uuid)) {
                return cache.get(uuid);
            }
            
            synchronized (dbLock) {
                try (Connection conn = DriverManager.getConnection(dbPath)) {
                    String query = "SELECT * FROM player_data WHERE uuid = ?";
                    try (PreparedStatement stmt = conn.prepareStatement(query)) {
                        stmt.setString(1, uuid.toString());
                        ResultSet rs = stmt.executeQuery();
                        
                        if (rs.next()) {
                            PlayerData data = new PlayerData(
                                uuid,
                                rs.getDouble("total_wagered"),
                                rs.getDouble("total_won"),
                                rs.getDouble("total_lost"),
                                rs.getDouble("rakeback_balance"),
                                rs.getLong("last_rakeback_claim")
                            );
                            cache.put(uuid, data);
                            return data;
                        } else {
                            PlayerData data = new PlayerData(uuid);
                            cache.put(uuid, data);
                            return data;
                        }
                    }
                } catch (SQLException e) {
                    plugin.getLogger().warning("Error loading player data: " + e.getMessage());
                    PlayerData data = new PlayerData(uuid);
                    cache.put(uuid, data);
                    return data;
                }
            }
        });
    }
    
    public void savePlayerData(PlayerData data) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            synchronized (dbLock) {
                try (Connection conn = DriverManager.getConnection(dbPath)) {
                    String upsert = "INSERT OR REPLACE INTO player_data " +
                        "(uuid, total_wagered, total_won, total_lost, rakeback_balance, last_rakeback_claim) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";
                    
                    try (PreparedStatement stmt = conn.prepareStatement(upsert)) {
                        stmt.setString(1, data.getUUID().toString());
                        stmt.setDouble(2, data.getTotalWagered());
                        stmt.setDouble(3, data.getTotalWon());
                        stmt.setDouble(4, data.getTotalLost());
                        stmt.setDouble(5, data.getRakebackBalance());
                        stmt.setLong(6, data.getLastRakebackClaim());
                        stmt.executeUpdate();
                    }
                } catch (SQLException e) {
                    plugin.getLogger().warning("Error saving player data: " + e.getMessage());
                }
            }
        });
    }
    
    public PlayerData getPlayerData(UUID uuid) {
        return cache.computeIfAbsent(uuid, key -> {
            try {
                return loadPlayerData(key).join();
            } catch (Exception e) {
                plugin.getLogger().warning("Failed to load player data for " + key + ": " + e.getMessage());
                return new PlayerData(key);
            }
        });
    }
    
    public List<PlayerData> getTopPlayers(int limit) {
        List<PlayerData> topPlayers = new ArrayList<>();
        synchronized (dbLock) {
            try (Connection conn = DriverManager.getConnection(dbPath)) {
                String query = "SELECT * FROM player_data ORDER BY (total_won - total_lost) DESC LIMIT ?";
                try (PreparedStatement stmt = conn.prepareStatement(query)) {
                    stmt.setInt(1, limit);
                    ResultSet rs = stmt.executeQuery();
                    
                    while (rs.next()) {
                        UUID uuid = UUID.fromString(rs.getString("uuid"));
                        PlayerData data = new PlayerData(
                            uuid,
                            rs.getDouble("total_wagered"),
                            rs.getDouble("total_won"),
                            rs.getDouble("total_lost"),
                            rs.getDouble("rakeback_balance"),
                            rs.getLong("last_rakeback_claim")
                        );
                        topPlayers.add(data);
                    }
                }
            } catch (SQLException e) {
                plugin.getLogger().warning("Error getting top players: " + e.getMessage());
            }
        }
        return topPlayers;
    }
    
    public void saveAll() {
        for (PlayerData data : cache.values()) {
            savePlayerData(data);
        }
    }
    
    public void close() {
        saveAll();
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
