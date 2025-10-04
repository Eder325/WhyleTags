package com.soares.whyletags.managers;

import com.soares.whyletags.Main;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.File;
import java.sql.*;
import java.util.UUID;

public class DatabaseManager {

    private Connection connection;
    private final Main plugin;

    private String host;
    private String username;
    private String password;
    private String database;
    private int port;

    private int maxPoolSize;
    private int minIdle;
    private int idleTimeout;
    private int maxLifetime;

    private HikariDataSource dataSource;

    public DatabaseManager(Main plugin) {
        this.plugin = plugin;

        host = plugin.getConfig().getString("mysql.host");
        username = plugin.getConfig().getString("mysql.username");
        password = plugin.getConfig().getString("mysql.password");
        database = plugin.getConfig().getString("mysql.database");
        port = plugin.getConfig().getInt("mysql.port");

        maxPoolSize = plugin.getConfig().getInt("mysql.pool.maximum-pool-size");
        minIdle = plugin.getConfig().getInt("mysql.pool.minimum-idle");
        idleTimeout = plugin.getConfig().getInt("mysql.pool.idle-timeout");
        maxLifetime = plugin.getConfig().getInt("mysql.pool.max-lifetime");
    }

    public void connect() {
        try {
            if (!plugin.getConfig().getBoolean("mysql.enable")) {
                if (!plugin.getDataFolder().exists()) {
                    plugin.getDataFolder().mkdirs();
                }
                Class.forName("org.sqlite.JDBC");
                String fileName = "data.db";
                File dbFile = new File(plugin.getDataFolder(), fileName);

                if (!dbFile.exists()) {
                    dbFile.createNewFile();
                }
                connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath());
                createTable();
                plugin.getLogger().info("SQLite Conectado");
            } else {
                HikariConfig config = new HikariConfig();

                config.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + database + "?useSSL=false&autoReconnect=true&characterEncoding=UTF-8");
                config.setUsername(username);
                config.setPassword(password);

                config.setMaximumPoolSize(maxPoolSize);
                config.setMaxLifetime(maxLifetime);
                config.setMinimumIdle(minIdle);
                config.setIdleTimeout(idleTimeout);

                dataSource = new HikariDataSource(config);
                createTable();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Connection getConnection() throws SQLException {
        return plugin.getConfig().getBoolean("mysql.enable") ? dataSource.getConnection() : connection ;
    }

    public void createTable() {
        try (Statement statement = getConnection().createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS player_tags (" +
                    "uuid VARCHAR(36) PRIMARY KEY," +
                    "tag VARCHAR(50)" +
                    ");");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setPlayerTag(UUID uuid, String tag) {
        boolean mysql = plugin.getConfig().getBoolean("mysql.enable");

        String sql = mysql
                ? "INSERT INTO player_tags (uuid, tag) VALUES (?, ?) ON DUPLICATE KEY UPDATE tag=?"
                : "INSERT OR REPLACE INTO player_tags (uuid, tag) VALUES (?, ?)";

        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            statement.setString(1, uuid.toString());
            statement.setString(2, tag);
            if (mysql) {
                statement.setString(3, tag);
            }
            statement.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String getPlayerTag(UUID uuid) {
        String sql = "SELECT tag FROM player_tags WHERE uuid = ?;";

        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            statement.setString(1, uuid.toString());
            ResultSet rs = statement.executeQuery();

            if (rs.next()) {
                return rs.getString("tag");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return  null;
    }

    public void close() {
        try {
            if (!plugin.getConfig().getBoolean("mysql.enable")) {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                    plugin.getLogger().info("Conexão SQLite fechada.");
                }
            } else {
                if (dataSource != null && !dataSource.isClosed()) {
                    dataSource.close();
                    plugin.getLogger().info("Conexão MySQL fechada!");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
