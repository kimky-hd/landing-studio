package com.studio.gateway.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages the singleton HikariCP connection pool for the MySQL lead gateway database.
 * Configuration resolution order: JVM system properties (-DDB_*) -> OS environment variables
 * (DB_*) -> optional gitignored classpath resource (db.local.properties).
 * Note: DB_PASS has no hardcoded fallback and must be explicitly configured.
 */
public final class DBContext {

    private static final Logger LOGGER = LoggerFactory.getLogger(DBContext.class);

    private static final String DEFAULT_DB_URL =
            "jdbc:mysql://localhost:3306/landingleadgateway?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh&characterEncoding=UTF-8";
    private static final String DEFAULT_DB_USER = "root";
    private static final String LOCAL_PROPERTIES_RESOURCE = "db.local.properties";

    private static volatile HikariDataSource dataSource;

    private DBContext() {
    }

    /**
     * Borrows a JDBC connection from the singleton HikariCP pool.
     */
    public static Connection getConnection() throws SQLException {
        return getOrCreateDataSource().getConnection();
    }

    /**
     * Closes the underlying HikariCP data source during application shutdown.
     */
    public static void shutdown() {
        HikariDataSource ds = dataSource;
        if (ds != null && !ds.isClosed()) {
            ds.close();
            dataSource = null;
            LOGGER.info("Closed HikariCP connection pool.");
        }
    }

    private static HikariDataSource getOrCreateDataSource() throws SQLException {
        HikariDataSource current = dataSource;
        if (current != null && !current.isClosed()) {
            return current;
        }
        synchronized (DBContext.class) {
            if (dataSource == null || dataSource.isClosed()) {
                dataSource = createDataSource();
            }
            return dataSource;
        }
    }

    private static HikariDataSource createDataSource() throws SQLException {
        Properties localProps = loadLocalProperties();

        String dbUrl = resolveSetting("DB_URL", localProps, DEFAULT_DB_URL, false);
        String dbUser = resolveSetting("DB_USER", localProps, DEFAULT_DB_USER, false);
        String dbPass = resolvePassword(localProps);

        HikariConfig config = new HikariConfig();
        config.setDriverClassName("com.mysql.cj.jdbc.Driver");
        config.setJdbcUrl(dbUrl);
        config.setUsername(dbUser);
        config.setPassword(dbPass);
        config.setPoolName("LandingLeadGatewayPool");
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(5000);
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        try {
            HikariDataSource ds = new HikariDataSource(config);
            LOGGER.info("Initialized HikariCP connection pool '{}' for URL {}", config.getPoolName(), dbUrl);
            return ds;
        } catch (RuntimeException ex) {
            if (ex.getCause() instanceof SQLException sqlEx) {
                throw sqlEx;
            }
            throw new SQLException("Failed to initialize HikariCP pool for URL " + dbUrl, ex);
        }
    }

    private static Properties loadLocalProperties() {
        Properties props = new Properties();
        ClassLoader loader = DBContext.class.getClassLoader();
        try (InputStream stream = loader.getResourceAsStream(LOCAL_PROPERTIES_RESOURCE)) {
            if (stream != null) {
                props.load(stream);
            }
        } catch (IOException ex) {
            LOGGER.warn("Could not load optional {} file", LOCAL_PROPERTIES_RESOURCE, ex);
        }
        return props;
    }


    
    static String resolvePassword(Properties localProps) throws SQLException {
        String sysProp = System.getProperty("DB_PASS");
        if (sysProp != null) {
            return sysProp;
        }

        String envVar = System.getenv("DB_PASS");
        if (envVar != null) {
            return envVar;
        }

        if (localProps != null) {
            String fileProp = localProps.getProperty("DB_PASS");
            if (fileProp != null) {
                return fileProp;
            }
        }

        throw new SQLException(
                "DB_PASS is not configured. Set -DDB_PASS, environment variable DB_PASS, "
                        + "or DB_PASS in gitignored src/main/resources/db.local.properties."
        );
    }

    private static String resolveSetting(
            String key,
            Properties localProps,
            String fallback,
            boolean allowEmpty
    ) {
        String sysProp = System.getProperty(key);
        if (sysProp != null && (allowEmpty || !sysProp.isBlank())) {
            return allowEmpty ? sysProp : sysProp.trim();
        }

        String envVar = System.getenv(key);
        if (envVar != null && (allowEmpty || !envVar.isBlank())) {
            return allowEmpty ? envVar : envVar.trim();
        }

        String fileProp = localProps.getProperty(key);
        if (fileProp != null && (allowEmpty || !fileProp.isBlank())) {
            return allowEmpty ? fileProp : fileProp.trim();
        }

        return fallback;
    }
}
