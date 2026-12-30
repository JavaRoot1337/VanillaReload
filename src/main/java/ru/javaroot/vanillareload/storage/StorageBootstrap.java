package ru.javaroot.vanillareload.storage;

import ru.javaroot.vanillareload.config.MainConfig;

import java.io.File;
import java.util.logging.Logger;

public final class StorageBootstrap {

    private StorageBootstrap() {
    }

    public static DataStorage create(File dataFolder, MainConfig.StorageSettings settings, Logger logger) {
        if ("mysql".equals(settings.type()) || "mariadb".equals(settings.type())) {
            MysqlStorage mysql = new MysqlStorage(settings, logger);
            mysql.init();
            return mysql;
        }
        SqliteStorage sqlite = new SqliteStorage(new File(dataFolder, settings.sqliteFile()), logger);
        sqlite.init();
        return sqlite;
    }
}
