package com.emcraft.macguffin;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;

public class DBConnector {

    public final Connection db;

    public DBConnector() {

        try {
            Path dbPath = resolveDbPath();
            db = DriverManager.getConnection(String.format("jdbc:sqlite:%s", dbPath.toAbsolutePath()));
            Macguffin.LOGGER.info("Connection to SQLITE DB @ {} successful.", dbPath);
        } catch (SQLException e) {
            Macguffin.LOGGER.error("Connection to database FAILED w/ error: \n {}", e.getMessage());
            throw new RuntimeException("SQLite Connection Failed.");
        } catch (IOException e) {
            Macguffin.LOGGER.error("I/O Exception while trying to create mod database.");
            throw new RuntimeException("I/O Exception");
        }

        try {
            firstTimeSetup();
        } catch (SQLException e) {
            Macguffin.LOGGER.error("Failure during database first-time setup.");
            throw new RuntimeException("SQLite Setup Failed.");
        }

    }

    private static Path resolveDbPath() throws IOException {
        Path dir = FabricLoader.getInstance().getConfigDir().resolve(Macguffin.MOD_ID);
        Files.createDirectories(dir);
        return dir.resolve("data.sqlite");
    }

    /**
     * Creates the database schema for a fresh mod install.
     * Schema includes a table for handoffs, stashes, and usages.
     * @throws SQLException If execution fails.
     */
    private void firstTimeSetup() throws SQLException {
        Statement s = db.createStatement();

        s.execute("""
                CREATE TABLE IF NOT EXISTS Handoffs (
                    Timestamp int NOT NULL,
                    HandoffToUUID varchar(255) NOT NULL,
                    HandoffToFriendlyName varchar(255) NOT NULL
                );
                """);

        s.execute("""
                CREATE TABLE IF NOT EXISTS Stashes (
                    Timestamp int NOT NULL,
                    StashX int NOT NULL,
                    StashY int NOT NULL,
                    StashZ int NOT NULL,
                    StashType varchar(255) NOT NULL
                );
                """);

        s.execute("""
                CREATE TABLE IF NOT EXISTS Usages (
                    Timestamp int NOT NULL,
                    PlayerUUID varchar(255) NOT NULL,
                    PlayerFriendlyName varchar(255) NOT NULL
                );
                """);

    }

}
