package com.emcraft.factions;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.server.PlayerManager;

public class DBUtil {


    private static boolean INITIALIZED = false;
    private static Connection db;
    
    public static void initialize() {

        Map<String, String> dbConfig = ((Map<String, String>) ConfigLoader.getConfigEntry("database"));
        String url = dbConfig.get("url");
        String user = dbConfig.get("user");
        String pass = dbConfig.get("pass");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            db = DriverManager.getConnection(url, user, pass);
			Factions.LOGGER.info(String.format("Connected to Factions Database at %s Successfully!", url));
            INITIALIZED = true;
        } catch (SQLException | ClassNotFoundException e) {
            db = null;
			Factions.LOGGER.error("FACTIONS DATABASE CONNECTION FAILED! Player data will not be synchronized. Disallow client traffic and diagnose immediately.");
            Factions.LOGGER.error("Full Error: ", e);
            return;
        }

        try {
            db.createStatement().execute("""
                CREATE TABLE IF NOT EXISTS Bounties (
                    UUID varchar(255) NOT NULL,
                    FriendlyName varchar(255) NOT NULL,
                    BountyAmount int NOT NULL,
                    PRIMARY KEY (UUID)
                );
                """);
        } catch (SQLException e) {
            Factions.LOGGER.error("Error while creating Bounties table: {}", e.getMessage());
        }
    }

    public static boolean saveBountyList(HashMap<String, Integer> bountyList, PlayerManager playerManager) {

        if (db == null) {
            Factions.LOGGER.error("Could not save bounty list. Database connection failed.");
            return false;
        }

        for (Map.Entry<String, Integer> entry : bountyList.entrySet()){

            if (playerManager.getPlayer(UUID.fromString(entry.getKey())) == null) continue;

            try {
                PreparedStatement statement = db.prepareStatement("REPLACE INTO Bounties (UUID, FriendlyName, BountyAmount) VALUES (?, ?, ?)");

                statement.setString(1, entry.getKey());
                statement.setString(2, playerManager.getPlayer(UUID.fromString(entry.getKey())).getName().getString());
                statement.setInt(3, entry.getValue().intValue());

                statement.executeUpdate();
            } catch (SQLException e) {
                Factions.LOGGER.error("Error while updating BountyList: {}", e.getMessage());
                return false;
            }
        };
        
        return true;
    }

    public static HashMap<String, Integer> loadBountyList() {
        HashMap<String, Integer> bountyList = new HashMap<>();

        if (db == null) {
            Factions.LOGGER.error("Could not save bounty list. Database connection failed.");
            return bountyList;
        }

        try {
            ResultSet res = db.createStatement().executeQuery("SELECT * FROM Bounties");

            while (res.next()) {
                bountyList.put(res.getString("UUID"), res.getInt("BountyAmount"));
            }
            
        } catch (SQLException e) {
            Factions.LOGGER.error("Error loading bounty data: {}", e.getMessage());
        }

        return bountyList;

    }

    public static boolean isInitialized() {
        return INITIALIZED;
    }

}
