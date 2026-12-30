package ru.javaroot.vanillareload.storage;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import ru.javaroot.vanillareload.model.ModuleId;
import ru.javaroot.vanillareload.model.PlayerPrefs;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class SqliteStorage implements DataStorage {

    private final HikariDataSource dataSource;
    private final Logger logger;

    public SqliteStorage(File dbFile, Logger logger) {
        this.logger = logger;
        File parent = dbFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        HikariConfig hikari = new HikariConfig();
        hikari.setPoolName("VanillaReload-SQLite");
        hikari.setJdbcUrl("jdbc:sqlite:" + dbFile.getAbsolutePath());
        hikari.setMaximumPoolSize(1);
        hikari.setConnectionInitSql("PRAGMA journal_mode=WAL; PRAGMA busy_timeout=5000; PRAGMA synchronous=NORMAL;");
        this.dataSource = new HikariDataSource(hikari);
    }

    @Override
    public void init() {
        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS vr_meta (k VARCHAR(64) PRIMARY KEY, v VARCHAR(128) NOT NULL)");
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS vr_prefs (player_uuid VARCHAR(36) PRIMARY KEY, actionbar INT NOT NULL, sounds INT NOT NULL, pings INT NOT NULL, disabled_modules TEXT NOT NULL)");
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS vr_placed_blocks (world VARCHAR(64) NOT NULL, chunk_x INT NOT NULL, chunk_z INT NOT NULL, pos BIGINT NOT NULL, PRIMARY KEY (world, chunk_x, chunk_z, pos))");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_vr_placed_chunk ON vr_placed_blocks (world, chunk_x, chunk_z)");
            try (PreparedStatement meta = conn.prepareStatement("INSERT OR IGNORE INTO vr_meta (k, v) VALUES (?, ?)")) {
                meta.setString(1, "schema_version");
                meta.setString(2, "1");
                meta.executeUpdate();
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Не удалось инициализировать SQLite хранилище VanillaReload", ex);
        }
    }

    @Override
    public PlayerPrefs.Snapshot loadPrefs(UUID playerId) {
        String sql = "SELECT actionbar, sounds, pings, disabled_modules FROM vr_prefs WHERE player_uuid = ?";
        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, playerId.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new PlayerPrefs.Snapshot(
                            rs.getInt(1) != 0,
                            rs.getInt(2) != 0,
                            rs.getInt(3) != 0,
                            parseDisabled(rs.getString(4))
                    );
                }
            }
        } catch (SQLException ex) {
            logger.log(Level.WARNING, "Ошибка чтения настроек игрока из SQLite", ex);
        }
        return new PlayerPrefs.Snapshot(true, true, true, Set.of());
    }

    @Override
    public void savePrefs(UUID playerId, PlayerPrefs.Snapshot prefs) {
        String sql = "INSERT INTO vr_prefs (player_uuid, actionbar, sounds, pings, disabled_modules) VALUES (?, ?, ?, ?, ?) "
                + "ON CONFLICT(player_uuid) DO UPDATE SET actionbar = excluded.actionbar, sounds = excluded.sounds, pings = excluded.pings, disabled_modules = excluded.disabled_modules";
        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, playerId.toString());
            ps.setInt(2, prefs.actionbar() ? 1 : 0);
            ps.setInt(3, prefs.sounds() ? 1 : 0);
            ps.setInt(4, prefs.pings() ? 1 : 0);
            ps.setString(5, joinDisabled(prefs.disabledModules()));
            ps.executeUpdate();
        } catch (SQLException ex) {
            logger.log(Level.WARNING, "Ошибка сохранения настроек игрока в SQLite", ex);
        }
    }

    @Override
    public Set<Long> loadPlacedBlocks(String worldName, int chunkX, int chunkZ) {
        Set<Long> set = new HashSet<>();
        String sql = "SELECT pos FROM vr_placed_blocks WHERE world = ? AND chunk_x = ? AND chunk_z = ?";
        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, worldName);
            ps.setInt(2, chunkX);
            ps.setInt(3, chunkZ);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    set.add(rs.getLong(1));
                }
            }
        } catch (SQLException ex) {
            logger.log(Level.WARNING, "Ошибка чтения трекера блоков из SQLite", ex);
        }
        return set;
    }

    @Override
    public void addPlacedBlock(String worldName, int chunkX, int chunkZ, long packedPos) {
        String sql = "INSERT OR IGNORE INTO vr_placed_blocks (world, chunk_x, chunk_z, pos) VALUES (?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, worldName);
            ps.setInt(2, chunkX);
            ps.setInt(3, chunkZ);
            ps.setLong(4, packedPos);
            ps.executeUpdate();
        } catch (SQLException ex) {
            logger.log(Level.WARNING, "Ошибка записи блока в SQLite", ex);
        }
    }

    @Override
    public void removePlacedBlock(String worldName, int chunkX, int chunkZ, long packedPos) {
        String sql = "DELETE FROM vr_placed_blocks WHERE world = ? AND chunk_x = ? AND chunk_z = ? AND pos = ?";
        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, worldName);
            ps.setInt(2, chunkX);
            ps.setInt(3, chunkZ);
            ps.setLong(4, packedPos);
            ps.executeUpdate();
        } catch (SQLException ex) {
            logger.log(Level.WARNING, "Ошибка удаления блока из SQLite", ex);
        }
    }

    @Override
    public void close() {
        dataSource.close();
    }

    static Set<ModuleId> parseDisabled(String raw) {
        Set<ModuleId> set = new HashSet<>();
        if (raw == null || raw.isBlank()) {
            return set;
        }
        for (String part : raw.split(",")) {
            ModuleId id = ModuleId.byKey(part.trim());
            if (id != null) {
                set.add(id);
            }
        }
        return set;
    }

    static String joinDisabled(Set<ModuleId> disabled) {
        if (disabled == null || disabled.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (ModuleId id : disabled) {
            if (!sb.isEmpty()) {
                sb.append(',');
            }
            sb.append(id.key());
        }
        return sb.toString();
    }
}
